package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GvpsRepository(
    private val dao: GvpsDao,
    private val sessionStore: SessionStore
) {
    val activeUserIdFlow: Flow<String?> = sessionStore.activeUserIdFlow
    val hasAdminFlow: Flow<Boolean> = dao.observeAdminCount().map { it > 0 }
    val schoolProfileFlow: Flow<SchoolProfile> = dao.observeSchoolProfile().map { it ?: SchoolProfile() }

    fun observeAccount(userId: String): Flow<SchoolAccount?> = dao.observeAccountById(userId)
    fun observeAllAccounts(): Flow<List<SchoolAccount>> = dao.observeAllAccounts()
    fun observeStudents(): Flow<List<SchoolAccount>> = dao.observeAccountsByRole(UserRole.STUDENT.name)
    fun observeTeachers(): Flow<List<SchoolAccount>> = dao.observeAccountsByRole(UserRole.TEACHER.name)

    fun observeSchedules(account: SchoolAccount): Flow<List<ClassSchedule>> =
        when (account.parsedRole) {
            UserRole.ADMIN, UserRole.TEACHER -> dao.observeAllSchedules()
            UserRole.STUDENT -> dao.observeSchedulesForSection(account.gradeSection)
        }

    fun observeAssignments(account: SchoolAccount): Flow<List<Assignment>> =
        when (account.parsedRole) {
            UserRole.ADMIN, UserRole.TEACHER -> dao.observeAllAssignments()
            UserRole.STUDENT -> dao.observeAssignmentsForSection(account.gradeSection)
        }

    fun observeAssignmentProgress(userId: String): Flow<Map<String, AssignmentProgress>> =
        dao.observeAssignmentProgress(userId).map { list -> list.associateBy { it.assignmentId } }

    fun observeAttendance(account: SchoolAccount): Flow<List<AttendanceRecord>> =
        when (account.parsedRole) {
            UserRole.ADMIN, UserRole.TEACHER -> dao.observeAllAttendance()
            UserRole.STUDENT -> dao.observeAttendanceForStudent(account.userId)
        }

    fun observeNotices(account: SchoolAccount): Flow<List<Notice>> =
        when (account.parsedRole) {
            UserRole.ADMIN, UserRole.TEACHER -> dao.observeAllNotices()
            UserRole.STUDENT -> dao.observeNoticesForStudent(account.gradeSection)
        }

    fun observeThreads(account: SchoolAccount): Flow<List<MessageThread>> =
        if (account.parsedRole == UserRole.ADMIN) dao.observeAllThreads()
        else dao.observeThreadsForParticipant(account.userId)

    fun observeMessages(threadId: String): Flow<List<ThreadMessage>> =
        dao.observeMessagesForThread(threadId)

    // --- Authentication & First-Run Admin Claim ---

    suspend fun claimInitialAdmin(
        rawUserId: String,
        fullName: String,
        rawPassword: String
    ): Result<SchoolAccount> {
        return runCatching {
            check(dao.getAdminCount() == 0) { "An Admin account has already been initialized." }
            val normalizedId = PasswordSecurity.normalizeUserId(rawUserId)
            require(PasswordSecurity.isValidUserId(normalizedId)) {
                "Admin User ID must be 3–32 letters or digits (e.g. GVPSADM01)."
            }
            val cleanName = fullName.trim()
            val cleanPass = rawPassword.trim()
            require(cleanName.length in 2..80) { "Enter admin full name (2–80 characters)." }
            require(cleanPass.length >= 4) { "Admin password must be at least 4 characters." }

            val salt = PasswordSecurity.generateSaltHex()
            val hash = PasswordSecurity.hashPassword(cleanPass, salt)
            val admin = SchoolAccount(
                userId = normalizedId,
                fullName = cleanName,
                role = UserRole.ADMIN.name,
                gradeSection = "Administration",
                department = "Principal Office",
                passwordSalt = salt,
                passwordHash = hash,
                active = true,
                notificationsEnabled = true,
                createdByUserId = normalizedId
            )
            dao.upsertSchoolProfile(SchoolProfile())
            dao.insertAccount(admin)
            sessionStore.saveSession(admin.userId)
            admin
        }
    }

    suspend fun loginWithCredentials(
        rawUserId: String,
        rawPassword: String
    ): Result<SchoolAccount> {
        return runCatching {
            val normalizedId = PasswordSecurity.normalizeUserId(rawUserId)
            require(normalizedId.isNotBlank() && rawPassword.isNotBlank()) {
                "Enter both User ID and Password."
            }
            val account = dao.getAccountById(normalizedId)
                ?: throw IllegalArgumentException("Invalid User ID or password.")
            if (!account.active) {
                throw IllegalStateException("This account ($normalizedId) has been suspended by the School Admin.")
            }
            val verified = PasswordSecurity.verifyPassword(rawPassword, account.passwordSalt, account.passwordHash)
            if (!verified) {
                throw IllegalArgumentException("Invalid User ID or password.")
            }
            sessionStore.saveSession(account.userId)
            account
        }
    }

    suspend fun signOut() {
        sessionStore.clearSession()
    }

    // --- Role-Guarded Account Provisioning (Admin: All Roles; Teacher: Students like GVPS0001) ---

    suspend fun createAccount(
        actor: SchoolAccount,
        rawUserId: String,
        fullName: String,
        targetRole: UserRole,
        gradeSection: String,
        department: String,
        rawPassword: String
    ): Result<String> {
        return runCatching {
            when (actor.parsedRole) {
                UserRole.ADMIN -> Unit
                UserRole.TEACHER -> require(targetRole == UserRole.STUDENT) {
                    "Teachers can only create Student IDs (e.g. GVPS0001)."
                }
                UserRole.STUDENT -> error("Students cannot create accounts.")
            }
            val normalizedId = PasswordSecurity.normalizeUserId(rawUserId)
            require(PasswordSecurity.isValidUserId(normalizedId)) {
                "User ID must be 3–32 letters or digits (e.g. GVPS0001)."
            }
            require(dao.getAccountById(normalizedId) == null) {
                "User ID $normalizedId already exists."
            }
            val cleanName = fullName.trim()
            val cleanPass = rawPassword.trim()
            require(cleanName.length in 2..80) { "Full name must be 2–80 characters." }
            require(cleanPass.length >= 4) { "Password must be at least 4 characters." }

            val salt = PasswordSecurity.generateSaltHex()
            val hash = PasswordSecurity.hashPassword(cleanPass, salt)
            dao.insertAccount(
                SchoolAccount(
                    userId = normalizedId,
                    fullName = cleanName,
                    role = targetRole.name,
                    gradeSection = gradeSection.trim().ifBlank {
                        when (targetRole) {
                            UserRole.STUDENT -> "Class 10-A"
                            UserRole.TEACHER -> "Faculty"
                            UserRole.ADMIN -> "Administration"
                        }
                    },
                    department = department.trim(),
                    passwordSalt = salt,
                    passwordHash = hash,
                    active = true,
                    notificationsEnabled = true,
                    createdByUserId = actor.userId
                )
            )
            normalizedId
        }
    }

    suspend fun resetPassword(
        actor: SchoolAccount,
        target: SchoolAccount,
        newPassword: String
    ): Result<Unit> {
        return runCatching {
            when (actor.parsedRole) {
                UserRole.ADMIN -> Unit
                UserRole.TEACHER -> require(target.parsedRole == UserRole.STUDENT) {
                    "Teachers can only reset Student passwords."
                }
                UserRole.STUDENT -> error("Unauthorized.")
            }
            require(newPassword.trim().length >= 4) { "Password must be at least 4 characters." }
            val salt = PasswordSecurity.generateSaltHex()
            val hash = PasswordSecurity.hashPassword(newPassword, salt)
            dao.updateAccountPassword(target.userId, salt, hash)
        }
    }

    suspend fun setAccountActive(
        actor: SchoolAccount,
        target: SchoolAccount,
        active: Boolean
    ): Result<Unit> {
        return runCatching {
            require(actor.parsedRole == UserRole.ADMIN) { "Only School Admin can suspend or restore accounts." }
            require(actor.userId != target.userId) { "You cannot suspend your own Admin account." }
            dao.updateAccountStatus(target.userId, active)
        }
    }

    suspend fun removeAccount(actor: SchoolAccount, target: SchoolAccount): Result<Unit> {
        return runCatching {
            require(actor.parsedRole == UserRole.ADMIN) { "Only School Admin can remove User IDs." }
            require(actor.userId != target.userId) { "You cannot remove your own active Admin ID." }
            dao.deleteAccountById(target.userId)
        }
    }

    suspend fun toggleNotifications(userId: String, enabled: Boolean): Result<Unit> = runCatching {
        dao.updateNotificationsEnabled(userId, enabled)
    }

    suspend fun saveSchoolBranding(
        actor: SchoolAccount,
        schoolName: String,
        motto: String,
        academicYear: String,
        contactEmail: String
    ): Result<Unit> = runCatching {
        require(actor.parsedRole == UserRole.ADMIN) { "Only School Admin can edit school settings." }
        require(schoolName.trim().length in 2..80) { "School name must be 2–80 characters." }
        dao.upsertSchoolProfile(
            SchoolProfile(
                id = 1,
                schoolName = schoolName.trim(),
                motto = motto.trim(),
                academicYear = academicYear.trim().ifBlank { AcademicYears.CURRENT },
                contactEmail = contactEmail.trim(),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    // --- Class Schedules ---

    suspend fun addSchedule(
        actor: SchoolAccount,
        title: String,
        subjectCode: String,
        gradeSection: String,
        dayOfWeek: Int,
        startTime: String,
        endTime: String,
        room: String,
        teacherName: String
    ): Result<Unit> = runCatching {
        require(actor.parsedRole != UserRole.STUDENT) { "Only Teachers and Admins can add classes." }
        require(title.trim().length >= 2) { "Subject name is required." }
        dao.upsertSchedule(
            ClassSchedule(
                title = title.trim(),
                subjectCode = subjectCode.trim().uppercase().ifBlank { title.trim().take(4).uppercase() },
                gradeSection = gradeSection.trim().ifBlank { "Class 10-A" },
                dayOfWeek = dayOfWeek.coerceIn(1, 7),
                startTime = startTime.trim(),
                endTime = endTime.trim(),
                room = room.trim().ifBlank { "Room 101" },
                teacherName = teacherName.trim().ifBlank { actor.fullName },
                teacherUserId = if (actor.parsedRole == UserRole.TEACHER) actor.userId else "",
                createdByUserId = actor.userId
            )
        )
    }

    suspend fun deleteSchedule(actor: SchoolAccount, id: String): Result<Unit> = runCatching {
        require(actor.parsedRole != UserRole.STUDENT) { "Unauthorized." }
        dao.deleteScheduleById(id)
    }

    // --- Assignments & Student Progress ---

    suspend fun addAssignment(
        actor: SchoolAccount,
        title: String,
        description: String,
        subject: String,
        gradeSection: String,
        dueAtMillis: Long,
        dueDateLabel: String,
        priority: AssignmentPriority
    ): Result<Unit> = runCatching {
        require(actor.parsedRole != UserRole.STUDENT) { "Only Teachers and Admins can publish assignments." }
        require(title.trim().length >= 2 && subject.trim().length >= 2) { "Title and subject are required." }
        dao.upsertAssignment(
            Assignment(
                title = title.trim(),
                description = description.trim(),
                subject = subject.trim(),
                gradeSection = gradeSection.trim().ifBlank { "Class 10-A" },
                dueAtMillis = dueAtMillis,
                dueDateLabel = dueDateLabel.trim(),
                priority = priority.name,
                teacherName = actor.fullName,
                createdByUserId = actor.userId
            )
        )
    }

    suspend fun deleteAssignment(actor: SchoolAccount, id: String): Result<Unit> = runCatching {
        require(actor.parsedRole != UserRole.STUDENT) { "Unauthorized." }
        dao.deleteAssignmentById(id)
    }

    suspend fun updateProgress(
        userId: String,
        assignmentId: String,
        status: ProgressStatus,
        reminderEnabled: Boolean
    ): Result<Unit> = runCatching {
        dao.upsertAssignmentProgress(
            AssignmentProgress(
                userId = userId,
                assignmentId = assignmentId,
                status = status.name,
                reminderEnabled = reminderEnabled
            )
        )
    }

    // --- Multi-Year Attendance (Current + Previous 1, 2, 3 Years) ---

    suspend fun recordAttendance(
        actor: SchoolAccount,
        studentUserId: String,
        studentName: String,
        gradeSection: String,
        subject: String,
        academicYear: String,
        dateLabel: String,
        status: AttendanceStatus,
        remarks: String
    ): Result<Unit> = runCatching {
        require(actor.parsedRole != UserRole.STUDENT) { "Only Teachers and Admins can mark attendance." }
        val normId = PasswordSecurity.normalizeUserId(studentUserId)
        require(normId.length >= 3 && studentName.trim().length >= 2 && subject.trim().length >= 2) {
            "Student ID, name, and subject are required."
        }
        dao.insertAttendance(
            AttendanceRecord(
                studentUserId = normId,
                studentName = studentName.trim(),
                gradeSection = gradeSection.trim().ifBlank { "Class 10-A" },
                subject = subject.trim(),
                academicYear = academicYear.trim().ifBlank { AcademicYears.CURRENT },
                dateLabel = dateLabel.trim(),
                status = status.name,
                remarks = remarks.trim(),
                recordedByUserId = actor.userId,
                recordedByName = actor.fullName
            )
        )
    }

    suspend fun deleteAttendance(actor: SchoolAccount, id: String): Result<Unit> = runCatching {
        require(actor.parsedRole != UserRole.STUDENT) { "Unauthorized." }
        dao.deleteAttendanceById(id)
    }

    // --- Official Notices ---

    suspend fun postNotice(
        actor: SchoolAccount,
        title: String,
        body: String,
        category: NoticeCategory,
        priority: NoticePriority,
        targetAudience: String,
        pinned: Boolean
    ): Result<Unit> = runCatching {
        require(actor.parsedRole != UserRole.STUDENT) { "Only Teachers and Admins can publish notices." }
        require(title.trim().length >= 2 && body.trim().length >= 2) { "Notice headline and body are required." }
        dao.insertNotice(
            Notice(
                title = title.trim(),
                body = body.trim(),
                category = category.name,
                priority = priority.name,
                targetAudience = targetAudience.trim().ifBlank { "ALL" },
                authorUserId = actor.userId,
                authorName = actor.fullName,
                authorRole = actor.role,
                pinned = pinned
            )
        )
    }

    suspend fun deleteNotice(actor: SchoolAccount, id: String): Result<Unit> = runCatching {
        require(actor.parsedRole != UserRole.STUDENT) { "Unauthorized." }
        dao.deleteNoticeById(id)
    }

    // --- Direct Student <-> Teacher Messaging (Monitored by Admin) ---

    suspend fun startThread(
        actor: SchoolAccount,
        target: SchoolAccount,
        subject: String,
        firstMessage: String
    ): Result<String> = runCatching {
        val cleanSubject = subject.trim()
        val cleanBody = firstMessage.trim()
        require(cleanSubject.length >= 2 && cleanBody.isNotEmpty()) { "Subject and message are required." }
        val isActorStudent = actor.parsedRole == UserRole.STUDENT
        val student = if (isActorStudent) actor else target
        val teacher = if (isActorStudent) target else actor
        val now = System.currentTimeMillis()
        val thread = MessageThread(
            studentUserId = student.userId,
            studentName = student.fullName,
            teacherUserId = teacher.userId,
            teacherName = teacher.fullName,
            subject = cleanSubject,
            lastMessagePreview = cleanBody.take(180),
            lastSenderName = actor.fullName,
            flagged = false,
            status = ThreadStatus.OPEN.name,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.upsertThread(thread)
        dao.insertMessage(
            ThreadMessage(
                threadId = thread.id,
                senderUserId = actor.userId,
                senderName = actor.fullName,
                senderRole = actor.role,
                body = cleanBody,
                createdAtMillis = now
            )
        )
        thread.id
    }

    suspend fun sendMessage(
        actor: SchoolAccount,
        thread: MessageThread,
        body: String
    ): Result<Unit> = runCatching {
        val cleanBody = body.trim()
        require(cleanBody.isNotEmpty()) { "Message cannot be empty." }
        if (thread.parsedStatus == ThreadStatus.CLOSED && actor.parsedRole != UserRole.ADMIN) {
            error("This thread has been closed by School Admin.")
        }
        val now = System.currentTimeMillis()
        dao.insertMessage(
            ThreadMessage(
                threadId = thread.id,
                senderUserId = actor.userId,
                senderName = actor.fullName,
                senderRole = actor.role,
                body = cleanBody,
                createdAtMillis = now
            )
        )
        dao.updateThreadPreview(thread.id, cleanBody.take(180), actor.fullName, now)
    }

    suspend fun moderateThread(
        actor: SchoolAccount,
        threadId: String,
        flagged: Boolean,
        status: ThreadStatus
    ): Result<Unit> = runCatching {
        require(actor.parsedRole == UserRole.ADMIN) { "Only School Admin can moderate threads." }
        dao.moderateThread(threadId, flagged, status.name, System.currentTimeMillis())
    }

    suspend fun deleteThread(actor: SchoolAccount, threadId: String): Result<Unit> = runCatching {
        require(actor.parsedRole == UserRole.ADMIN) { "Only School Admin can delete threads." }
        dao.deleteMessagesForThread(threadId)
        dao.deleteThreadById(threadId)
    }
}
