package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GvpsDao {

    // --- School Profile ---
    @Query("SELECT * FROM school_profile WHERE id = 1 LIMIT 1")
    fun observeSchoolProfile(): Flow<SchoolProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchoolProfile(profile: SchoolProfile)

    // --- Accounts (Admin / Teacher / Student) ---
    @Query("SELECT COUNT(*) FROM school_accounts WHERE role = 'ADMIN'")
    fun observeAdminCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM school_accounts WHERE role = 'ADMIN'")
    suspend fun getAdminCount(): Int

    @Query("SELECT * FROM school_accounts WHERE userId = :userId LIMIT 1")
    suspend fun getAccountById(userId: String): SchoolAccount?

    @Query("SELECT * FROM school_accounts WHERE userId = :userId LIMIT 1")
    fun observeAccountById(userId: String): Flow<SchoolAccount?>

    @Query("SELECT * FROM school_accounts ORDER BY createdAtMillis DESC")
    fun observeAllAccounts(): Flow<List<SchoolAccount>>

    @Query("SELECT * FROM school_accounts WHERE role = :role ORDER BY userId ASC")
    fun observeAccountsByRole(role: String): Flow<List<SchoolAccount>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: SchoolAccount)

    @Query("UPDATE school_accounts SET passwordSalt = :salt, passwordHash = :hash WHERE userId = :userId")
    suspend fun updateAccountPassword(userId: String, salt: String, hash: String)

    @Query("UPDATE school_accounts SET active = :active WHERE userId = :userId")
    suspend fun updateAccountStatus(userId: String, active: Boolean)

    @Query("UPDATE school_accounts SET notificationsEnabled = :enabled WHERE userId = :userId")
    suspend fun updateNotificationsEnabled(userId: String, enabled: Boolean)

    @Query("DELETE FROM school_accounts WHERE userId = :userId")
    suspend fun deleteAccountById(userId: String)

    // --- Class Schedules ---
    @Query("SELECT * FROM class_schedules ORDER BY dayOfWeek ASC, startTime ASC")
    fun observeAllSchedules(): Flow<List<ClassSchedule>>

    @Query("SELECT * FROM class_schedules WHERE gradeSection = :gradeSection ORDER BY dayOfWeek ASC, startTime ASC")
    fun observeSchedulesForSection(gradeSection: String): Flow<List<ClassSchedule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedule(schedule: ClassSchedule)

    @Query("DELETE FROM class_schedules WHERE id = :id")
    suspend fun deleteScheduleById(id: String)

    // --- Assignments & Progress ---
    @Query("SELECT * FROM assignments ORDER BY dueAtMillis ASC")
    fun observeAllAssignments(): Flow<List<Assignment>>

    @Query("SELECT * FROM assignments WHERE gradeSection = :gradeSection ORDER BY dueAtMillis ASC")
    fun observeAssignmentsForSection(gradeSection: String): Flow<List<Assignment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAssignment(assignment: Assignment)

    @Query("DELETE FROM assignments WHERE id = :id")
    suspend fun deleteAssignmentById(id: String)

    @Query("SELECT * FROM assignment_progress WHERE userId = :userId")
    fun observeAssignmentProgress(userId: String): Flow<List<AssignmentProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAssignmentProgress(progress: AssignmentProgress)

    // --- Multi-Year Attendance Records ---
    @Query("SELECT * FROM attendance_records ORDER BY academicYear DESC, dateLabel DESC, createdAtMillis DESC")
    fun observeAllAttendance(): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE studentUserId = :studentUserId ORDER BY academicYear DESC, dateLabel DESC, createdAtMillis DESC")
    fun observeAttendanceForStudent(studentUserId: String): Flow<List<AttendanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(record: AttendanceRecord)

    @Query("DELETE FROM attendance_records WHERE id = :id")
    suspend fun deleteAttendanceById(id: String)

    // --- Official Notices ---
    @Query("SELECT * FROM notices ORDER BY pinned DESC, createdAtMillis DESC")
    fun observeAllNotices(): Flow<List<Notice>>

    @Query("SELECT * FROM notices WHERE targetAudience = 'ALL' OR targetAudience = :gradeSection ORDER BY pinned DESC, createdAtMillis DESC")
    fun observeNoticesForStudent(gradeSection: String): Flow<List<Notice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: Notice)

    @Query("DELETE FROM notices WHERE id = :id")
    suspend fun deleteNoticeById(id: String)

    // --- Direct Messaging Portal ---
    @Query("SELECT * FROM message_threads ORDER BY updatedAtMillis DESC")
    fun observeAllThreads(): Flow<List<MessageThread>>

    @Query("SELECT * FROM message_threads WHERE studentUserId = :userId OR teacherUserId = :userId ORDER BY updatedAtMillis DESC")
    fun observeThreadsForParticipant(userId: String): Flow<List<MessageThread>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertThread(thread: MessageThread)

    @Query("UPDATE message_threads SET lastMessagePreview = :preview, lastSenderName = :senderName, updatedAtMillis = :updatedAt WHERE id = :threadId")
    suspend fun updateThreadPreview(threadId: String, preview: String, senderName: String, updatedAt: Long)

    @Query("UPDATE message_threads SET flagged = :flagged, status = :status, updatedAtMillis = :updatedAt WHERE id = :threadId")
    suspend fun moderateThread(threadId: String, flagged: Boolean, status: String, updatedAt: Long)

    @Query("DELETE FROM message_threads WHERE id = :threadId")
    suspend fun deleteThreadById(threadId: String)

    @Query("DELETE FROM thread_messages WHERE threadId = :threadId")
    suspend fun deleteMessagesForThread(threadId: String)

    @Query("SELECT * FROM thread_messages WHERE threadId = :threadId ORDER BY createdAtMillis ASC")
    fun observeMessagesForThread(threadId: String): Flow<List<ThreadMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ThreadMessage)
}
