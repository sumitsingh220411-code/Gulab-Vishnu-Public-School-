package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AcademicYears
import com.example.data.Assignment
import com.example.data.AssignmentPriority
import com.example.data.AssignmentProgress
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.ClassSchedule
import com.example.data.GvpsRepository
import com.example.data.MessageThread
import com.example.data.Notice
import com.example.data.NoticeCategory
import com.example.data.NoticePriority
import com.example.data.PasswordSecurity
import com.example.data.ProgressStatus
import com.example.data.SchoolAccount
import com.example.data.SchoolProfile
import com.example.data.SubjectAttendanceSummary
import com.example.data.ThreadMessage
import com.example.data.ThreadStatus
import com.example.data.UserRole
import com.example.data.YearlyAttendanceSummary
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class IssuedCredentialSlip(
    val userId: String,
    val fullName: String,
    val role: UserRole,
    val password: String,
    val gradeSection: String,
    val isPasswordReset: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class SchoolPortalViewModel(
    private val repository: GvpsRepository
) : ViewModel() {

    val hasAdmin: StateFlow<Boolean?> = repository.hasAdminFlow
        .map<Boolean, Boolean?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val schoolProfile: StateFlow<SchoolProfile> = repository.schoolProfileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SchoolProfile())

    val activeAccount: StateFlow<SchoolAccount?> = repository.activeUserIdFlow
        .flatMapLatest { userId ->
            if (userId.isNullOrBlank()) flowOf(null)
            else repository.observeAccount(userId)
        }
        .map { account -> if (account?.active == true) account else null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allAccounts: StateFlow<List<SchoolAccount>> = repository.observeAllAccounts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val students: StateFlow<List<SchoolAccount>> = repository.observeStudents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val teachers: StateFlow<List<SchoolAccount>> = repository.observeTeachers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val schedules: StateFlow<List<ClassSchedule>> = activeAccount
        .flatMapLatest { account ->
            if (account == null) flowOf(emptyList())
            else repository.observeSchedules(account)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val assignments: StateFlow<List<Assignment>> = activeAccount
        .flatMapLatest { account ->
            if (account == null) flowOf(emptyList())
            else repository.observeAssignments(account)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val progressMap: StateFlow<Map<String, AssignmentProgress>> = activeAccount
        .flatMapLatest { account ->
            if (account == null) flowOf(emptyMap())
            else repository.observeAssignmentProgress(account.userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val attendanceRecords: StateFlow<List<AttendanceRecord>> = activeAccount
        .flatMapLatest { account ->
            if (account == null) flowOf(emptyList())
            else repository.observeAttendance(account)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notices: StateFlow<List<Notice>> = activeAccount
        .flatMapLatest { account ->
            if (account == null) flowOf(emptyList())
            else repository.observeNotices(account)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val threads: StateFlow<List<MessageThread>> = activeAccount
        .flatMapLatest { account ->
            if (account == null) flowOf(emptyList())
            else repository.observeThreads(account)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedThreadId = MutableStateFlow<String?>(null)
    val selectedThreadId: StateFlow<String?> = _selectedThreadId.asStateFlow()

    val activeMessages: StateFlow<List<ThreadMessage>> = _selectedThreadId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList())
            else repository.observeMessages(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _issuedSlip = MutableStateFlow<IssuedCredentialSlip?>(null)
    val issuedSlip: StateFlow<IssuedCredentialSlip?> = _issuedSlip.asStateFlow()

    fun suggestedNextId(role: UserRole): String {
        return PasswordSecurity.suggestNextUserId(role, allAccounts.value.map { it.userId })
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun dismissIssuedSlip() {
        _issuedSlip.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun selectThread(threadId: String?) {
        _selectedThreadId.value = threadId
    }

    // --- Auth Actions ---

    fun claimInitialAdmin(userId: String, fullName: String, password: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            repository.claimInitialAdmin(userId, fullName, password)
                .onSuccess { admin ->
                    _snackbarMessage.value = "School Admin ${admin.userId} initialized."
                }
                .onFailure { err ->
                    _authError.value = err.message ?: "Unable to initialize admin account."
                }
            _authLoading.value = false
        }
    }

    fun login(userId: String, password: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            repository.loginWithCredentials(userId, password)
                .onSuccess { account ->
                    _snackbarMessage.value = "Welcome back, ${account.fullName} (${account.userId})"
                }
                .onFailure { err ->
                    _authError.value = err.message ?: "Invalid credentials."
                }
            _authLoading.value = false
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _selectedThreadId.value = null
            repository.signOut()
        }
    }

    // --- Account Provisioning & Management ---

    fun createAccount(
        rawUserId: String,
        fullName: String,
        targetRole: UserRole,
        gradeSection: String,
        department: String,
        rawPassword: String,
        onCreated: () -> Unit = {}
    ) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.createAccount(
                actor = actor,
                rawUserId = rawUserId,
                fullName = fullName,
                targetRole = targetRole,
                gradeSection = gradeSection,
                department = department,
                rawPassword = rawPassword
            ).onSuccess { createdId ->
                _issuedSlip.value = IssuedCredentialSlip(
                    userId = createdId,
                    fullName = fullName.trim(),
                    role = targetRole,
                    password = rawPassword.trim(),
                    gradeSection = gradeSection.trim().ifBlank {
                        when (targetRole) {
                            UserRole.STUDENT -> "Class 10-A"
                            UserRole.TEACHER -> "Faculty"
                            UserRole.ADMIN -> "Administration"
                        }
                    },
                    isPasswordReset = false
                )
                onCreated()
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Failed to create account."
            }
        }
    }

    fun resetPassword(target: SchoolAccount, newPassword: String, onDone: () -> Unit = {}) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.resetPassword(actor, target, newPassword)
                .onSuccess {
                    _issuedSlip.value = IssuedCredentialSlip(
                        userId = target.userId,
                        fullName = target.fullName,
                        role = target.parsedRole,
                        password = newPassword.trim(),
                        gradeSection = target.gradeSection,
                        isPasswordReset = true
                    )
                    onDone()
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.message ?: "Unable to reset password."
                }
        }
    }

    fun toggleAccountActive(target: SchoolAccount) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            val nextActive = !target.active
            repository.setAccountActive(actor, target, nextActive)
                .onSuccess {
                    _snackbarMessage.value = if (nextActive) {
                        "${target.userId} restored to active access."
                    } else {
                        "${target.userId} suspended."
                    }
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.message ?: "Unable to update account status."
                }
        }
    }

    fun removeAccount(target: SchoolAccount) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.removeAccount(actor, target)
                .onSuccess {
                    _snackbarMessage.value = "Removed User ID ${target.userId}."
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.message ?: "Unable to remove User ID."
                }
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.toggleNotifications(actor.userId, enabled)
                .onSuccess {
                    _snackbarMessage.value = if (enabled) "Deadline & notice alerts enabled." else "Alerts muted."
                }
        }
    }

    fun saveBranding(schoolName: String, motto: String, academicYear: String, contactEmail: String) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.saveSchoolBranding(actor, schoolName, motto, academicYear, contactEmail)
                .onSuccess {
                    _snackbarMessage.value = "School profile updated."
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.message ?: "Unable to save school settings."
                }
        }
    }

    // --- Schedules ---

    fun addSchedule(
        title: String,
        subjectCode: String,
        gradeSection: String,
        dayOfWeek: Int,
        startTime: String,
        endTime: String,
        room: String,
        teacherName: String,
        onDone: () -> Unit = {}
    ) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.addSchedule(actor, title, subjectCode, gradeSection, dayOfWeek, startTime, endTime, room, teacherName)
                .onSuccess {
                    _snackbarMessage.value = "Class added to timetable."
                    onDone()
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.message ?: "Unable to add class."
                }
        }
    }

    fun deleteSchedule(id: String) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.deleteSchedule(actor, id)
                .onSuccess { _snackbarMessage.value = "Class removed." }
                .onFailure { _snackbarMessage.value = it.message ?: "Failed to remove class." }
        }
    }

    // --- Assignments ---

    fun addAssignment(
        title: String,
        description: String,
        subject: String,
        gradeSection: String,
        dueAtMillis: Long,
        dueDateLabel: String,
        priority: AssignmentPriority,
        onDone: () -> Unit = {}
    ) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.addAssignment(actor, title, description, subject, gradeSection, dueAtMillis, dueDateLabel, priority)
                .onSuccess {
                    _snackbarMessage.value = "Assignment published."
                    onDone()
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.message ?: "Unable to publish assignment."
                }
        }
    }

    fun deleteAssignment(id: String) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.deleteAssignment(actor, id)
                .onSuccess { _snackbarMessage.value = "Assignment removed." }
                .onFailure { _snackbarMessage.value = it.message ?: "Failed to remove assignment." }
        }
    }

    fun updateAssignmentProgress(
        assignmentId: String,
        status: ProgressStatus,
        reminderEnabled: Boolean
    ) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.updateProgress(actor.userId, assignmentId, status, reminderEnabled)
        }
    }

    // --- Multi-Year Attendance ---

    fun recordAttendance(
        student: SchoolAccount,
        subject: String,
        academicYear: String,
        dateLabel: String,
        status: AttendanceStatus,
        remarks: String = ""
    ) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.recordAttendance(
                actor = actor,
                studentUserId = student.userId,
                studentName = student.fullName,
                gradeSection = student.gradeSection,
                subject = subject,
                academicYear = academicYear,
                dateLabel = dateLabel,
                status = status,
                remarks = remarks
            ).onSuccess {
                _snackbarMessage.value = "${student.userId} marked ${status.label} ($academicYear)."
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Unable to record attendance."
            }
        }
    }

    fun deleteAttendance(id: String) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.deleteAttendance(actor, id)
                .onSuccess { _snackbarMessage.value = "Attendance entry deleted." }
        }
    }

    // --- Notices ---

    fun postNotice(
        title: String,
        body: String,
        category: NoticeCategory,
        priority: NoticePriority,
        targetAudience: String,
        pinned: Boolean,
        onDone: () -> Unit = {}
    ) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.postNotice(actor, title, body, category, priority, targetAudience, pinned)
                .onSuccess {
                    _snackbarMessage.value = "Notice published."
                    onDone()
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.message ?: "Unable to publish notice."
                }
        }
    }

    fun deleteNotice(id: String) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.deleteNotice(actor, id)
                .onSuccess { _snackbarMessage.value = "Notice removed." }
        }
    }

    // --- Direct Messaging & Admin Moderation ---

    fun startThread(
        target: SchoolAccount,
        subject: String,
        firstMessage: String,
        onCreated: (String) -> Unit = {}
    ) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.startThread(actor, target, subject, firstMessage)
                .onSuccess { threadId ->
                    _selectedThreadId.value = threadId
                    onCreated(threadId)
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.message ?: "Unable to start conversation."
                }
        }
    }

    fun sendMessage(thread: MessageThread, body: String, onSent: () -> Unit = {}) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.sendMessage(actor, thread, body)
                .onSuccess { onSent() }
                .onFailure { err ->
                    _snackbarMessage.value = err.message ?: "Unable to send message."
                }
        }
    }

    fun moderateThread(thread: MessageThread, flagged: Boolean, status: ThreadStatus) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.moderateThread(actor, thread.id, flagged, status)
                .onSuccess { _snackbarMessage.value = "Thread moderation updated." }
        }
    }

    fun deleteThread(threadId: String) {
        val actor = activeAccount.value ?: return
        viewModelScope.launch {
            repository.deleteThread(actor, threadId)
                .onSuccess {
                    if (_selectedThreadId.value == threadId) _selectedThreadId.value = null
                    _snackbarMessage.value = "Conversation deleted."
                }
        }
    }

    companion object {
        fun computeYearlySummaries(records: List<AttendanceRecord>): List<YearlyAttendanceSummary> {
            return AcademicYears.ALL_YEARS.map { year ->
                val list = records.filter { it.academicYear == year }
                val present = list.count { it.parsedStatus == AttendanceStatus.PRESENT }
                val late = list.count { it.parsedStatus == AttendanceStatus.LATE }
                val excused = list.count { it.parsedStatus == AttendanceStatus.EXCUSED }
                val absent = list.count { it.parsedStatus == AttendanceStatus.ABSENT }
                YearlyAttendanceSummary(
                    academicYear = year,
                    totalClasses = list.size,
                    attendedClasses = present + late + excused,
                    presentCount = present,
                    lateCount = late,
                    excusedCount = excused,
                    absentCount = absent
                )
            }
        }

        fun computeSubjectSummaries(records: List<AttendanceRecord>): List<SubjectAttendanceSummary> {
            return records.groupBy { it.subject }
                .entries
                .map { (subject, list) ->
                    SubjectAttendanceSummary(
                        subject = subject,
                        presentCount = list.count { it.parsedStatus == AttendanceStatus.PRESENT },
                        lateCount = list.count { it.parsedStatus == AttendanceStatus.LATE },
                        excusedCount = list.count { it.parsedStatus == AttendanceStatus.EXCUSED },
                        absentCount = list.count { it.parsedStatus == AttendanceStatus.ABSENT },
                        records = list.sortedByDescending { it.createdAtMillis }
                    )
                }
                .sortedBy { it.subject }
        }

        fun provideFactory(repository: GvpsRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SchoolPortalViewModel(repository) as T
                }
            }
    }
}
