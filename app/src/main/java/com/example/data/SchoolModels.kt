package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

object AcademicYears {
    const val CURRENT = "2026-27"
    val ALL_YEARS = listOf("2026-27", "2025-26", "2024-25", "2023-24")

    fun labelFor(year: String): String = when (year) {
        "2026-27" -> "2026–27 (Current)"
        "2025-26" -> "2025–26 (1 Yr Ago)"
        "2024-25" -> "2024–25 (2 Yrs Ago)"
        "2023-24" -> "2023–24 (3 Yrs Ago)"
        else -> year
    }
}

enum class UserRole(val label: String) {
    STUDENT("Student"),
    TEACHER("Teacher"),
    ADMIN("School Admin");

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name == raw } ?: STUDENT
    }
}

enum class AssignmentPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High");

    companion object {
        fun fromRaw(raw: String?): AssignmentPriority =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class ProgressStatus(val label: String) {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    SUBMITTED("Submitted");

    companion object {
        fun fromRaw(raw: String?): ProgressStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class AttendanceStatus(val label: String, val shortCode: String) {
    PRESENT("Present", "P"),
    ABSENT("Absent", "A"),
    LATE("Late", "L"),
    EXCUSED("Excused", "E");

    companion object {
        fun fromRaw(raw: String?): AttendanceStatus =
            entries.firstOrNull { it.name == raw } ?: PRESENT
    }
}

enum class NoticeCategory(val label: String) {
    ACADEMIC("Academic"),
    DEADLINE("Deadline"),
    EVENT("Event"),
    GENERAL("General");

    companion object {
        fun fromRaw(raw: String?): NoticeCategory =
            entries.firstOrNull { it.name == raw } ?: GENERAL
    }
}

enum class NoticePriority(val label: String) {
    NORMAL("Normal"),
    IMPORTANT("Important"),
    URGENT("Urgent");

    companion object {
        fun fromRaw(raw: String?): NoticePriority =
            entries.firstOrNull { it.name == raw } ?: NORMAL
    }
}

enum class ThreadStatus(val label: String) {
    OPEN("Open"),
    CLOSED("Closed");

    companion object {
        fun fromRaw(raw: String?): ThreadStatus =
            entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

@Entity(tableName = "school_profile")
data class SchoolProfile(
    @PrimaryKey val id: Int = 1,
    val schoolName: String = "Gulab Vishnu Public School",
    val motto: String = "Where Humanity Matters • Estd. 2023",
    val academicYear: String = AcademicYears.CURRENT,
    val contactEmail: String = "office@gvps.edu.in",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "school_accounts")
data class SchoolAccount(
    @PrimaryKey val userId: String,
    val fullName: String,
    val role: String,
    val gradeSection: String,
    val department: String,
    val passwordSalt: String,
    val passwordHash: String,
    val active: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val createdByUserId: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val parsedRole: UserRole get() = UserRole.fromRaw(role)
}

@Entity(tableName = "class_schedules")
data class ClassSchedule(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subjectCode: String,
    val gradeSection: String,
    val dayOfWeek: Int,
    val startTime: String,
    val endTime: String,
    val room: String,
    val teacherName: String,
    val teacherUserId: String = "",
    val createdByUserId: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "assignments")
data class Assignment(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val subject: String,
    val gradeSection: String,
    val dueAtMillis: Long,
    val dueDateLabel: String,
    val priority: String = AssignmentPriority.MEDIUM.name,
    val teacherName: String,
    val createdByUserId: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val parsedPriority: AssignmentPriority get() = AssignmentPriority.fromRaw(priority)
}

@Entity(tableName = "assignment_progress", primaryKeys = ["userId", "assignmentId"])
data class AssignmentProgress(
    val userId: String,
    val assignmentId: String,
    val status: String = ProgressStatus.PENDING.name,
    val reminderEnabled: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val parsedStatus: ProgressStatus get() = ProgressStatus.fromRaw(status)
}

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val studentUserId: String,
    val studentName: String,
    val gradeSection: String,
    val subject: String,
    val academicYear: String = AcademicYears.CURRENT,
    val dateLabel: String,
    val status: String = AttendanceStatus.PRESENT.name,
    val remarks: String = "",
    val recordedByUserId: String = "",
    val recordedByName: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val parsedStatus: AttendanceStatus get() = AttendanceStatus.fromRaw(status)
}

@Entity(tableName = "notices")
data class Notice(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val category: String = NoticeCategory.GENERAL.name,
    val priority: String = NoticePriority.NORMAL.name,
    val targetAudience: String = "ALL",
    val authorUserId: String,
    val authorName: String,
    val authorRole: String,
    val pinned: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val parsedCategory: NoticeCategory get() = NoticeCategory.fromRaw(category)
    val parsedPriority: NoticePriority get() = NoticePriority.fromRaw(priority)
    val parsedAuthorRole: UserRole get() = UserRole.fromRaw(authorRole)
}

@Entity(tableName = "message_threads")
data class MessageThread(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val studentUserId: String,
    val studentName: String,
    val teacherUserId: String,
    val teacherName: String,
    val subject: String,
    val lastMessagePreview: String = "",
    val lastSenderName: String = "",
    val flagged: Boolean = false,
    val status: String = ThreadStatus.OPEN.name,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val parsedStatus: ThreadStatus get() = ThreadStatus.fromRaw(status)
}

@Entity(tableName = "thread_messages")
data class ThreadMessage(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val threadId: String,
    val senderUserId: String,
    val senderName: String,
    val senderRole: String,
    val body: String,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val parsedSenderRole: UserRole get() = UserRole.fromRaw(senderRole)
}

data class SubjectAttendanceSummary(
    val subject: String,
    val presentCount: Int,
    val lateCount: Int,
    val excusedCount: Int,
    val absentCount: Int,
    val records: List<AttendanceRecord>
) {
    val totalClasses: Int get() = presentCount + lateCount + excusedCount + absentCount
    val attendedCount: Int get() = presentCount + lateCount + excusedCount
    val percentage: Int
        get() = if (totalClasses == 0) 100 else ((attendedCount * 100.0) / totalClasses).toInt()
}

data class YearlyAttendanceSummary(
    val academicYear: String,
    val totalClasses: Int,
    val attendedClasses: Int,
    val presentCount: Int,
    val lateCount: Int,
    val excusedCount: Int,
    val absentCount: Int
) {
    val percentage: Int
        get() = if (totalClasses == 0) 0 else ((attendedClasses * 100.0) / totalClasses).toInt()
}
