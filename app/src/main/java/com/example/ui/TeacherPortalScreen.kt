package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Assignment
import com.example.data.AssignmentPriority
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.ClassSchedule
import com.example.data.MessageThread
import com.example.data.Notice
import com.example.data.NoticeCategory
import com.example.data.NoticePriority
import com.example.data.SchoolAccount
import com.example.data.SchoolProfile
import com.example.data.ThreadMessage
import com.example.data.UserRole
import com.example.ui.theme.AdminAmber
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StudentCyan
import com.example.ui.theme.TeacherEmerald
import com.example.ui.theme.TeacherEmeraldContainer
import com.example.ui.theme.TeacherOnEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class TeacherTab(val label: String, val icon: ImageVector) {
    HUB("Faculty Hub", Icons.Filled.Dashboard),
    ROLL_CALL("Attendance", Icons.AutoMirrored.Filled.FactCheck),
    STUDENTS("Student IDs", Icons.Filled.School),
    NOTICES("Notices & Chat", Icons.Filled.Campaign)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherPortalScreen(
    teacher: SchoolAccount,
    schoolProfile: SchoolProfile,
    students: List<SchoolAccount>,
    schedules: List<ClassSchedule>,
    assignments: List<Assignment>,
    attendanceRecords: List<AttendanceRecord>,
    notices: List<Notice>,
    threads: List<MessageThread>,
    selectedThreadId: String?,
    activeMessages: List<ThreadMessage>,
    snackbarHostState: SnackbarHostState,
    suggestNextStudentId: () -> String,
    onCreateStudent: (String, String, String, String, () -> Unit) -> Unit,
    onResetStudentPassword: (SchoolAccount, String, () -> Unit) -> Unit,
    onAddSchedule: (String, String, String, Int, String, String, String, String, () -> Unit) -> Unit,
    onDeleteSchedule: (String) -> Unit,
    onAddAssignment: (String, String, String, String, Long, String, AssignmentPriority, () -> Unit) -> Unit,
    onDeleteAssignment: (String) -> Unit,
    onMarkAttendance: (SchoolAccount, String, String, String, AttendanceStatus, String) -> Unit,
    onDeleteAttendance: (String) -> Unit,
    onPostNotice: (String, String, NoticeCategory, NoticePriority, String, Boolean, () -> Unit) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onSelectThread: (String?) -> Unit,
    onStartThread: (SchoolAccount, String, String, (String) -> Unit) -> Unit,
    onSendMessage: (MessageThread, String, () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var hubSubView by remember { mutableIntStateOf(0) } // 0 = Overview, 1 = Timetable, 2 = Assignments
    var showAddStudentDialog by remember { mutableStateOf(false) }
    var showQuickNoticeDialog by remember { mutableStateOf(false) }
    var resetTarget by remember { mutableStateOf<SchoolAccount?>(null) }

    if (selectedTab != 0 && selectedThreadId == null) {
        BackHandler { selectedTab = 0 }
    } else if (selectedTab == 0 && hubSubView != 0) {
        BackHandler { hubSubView = 0 }
    }

    val tabs = TeacherTab.entries

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .techGridBackground(TeacherEmerald)
    ) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianSurface.copy(alpha = 0.92f)),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GvpsLogoBadge(size = 36.dp, ringColor = TeacherEmerald)
                            Column {
                                Text(
                                    text = schoolProfile.schoolName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "FACULTY WORKSPACE • ${teacher.userId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFont,
                                    color = TeacherEmerald
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showAddStudentDialog = true },
                            modifier = Modifier.testTag("teacher_quick_add_student")
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = "Add Student ID", tint = TeacherEmerald)
                        }
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = TextSecondary)
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = ObsidianSurface) {
                        tabs.forEachIndexed { idx, tab ->
                            NavigationBarItem(
                                selected = selectedTab == idx,
                                onClick = {
                                    onSelectThread(null)
                                    selectedTab = idx
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TeacherEmerald,
                                    selectedTextColor = TeacherEmerald,
                                    indicatorColor = TeacherEmeraldContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("teacher_nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = ObsidianSurface, modifier = Modifier.fillMaxHeight()) {
                        Spacer(Modifier.height(12.dp))
                        tabs.forEachIndexed { idx, tab ->
                            NavigationRailItem(
                                selected = selectedTab == idx,
                                onClick = {
                                    onSelectThread(null)
                                    selectedTab = idx
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = TeacherEmerald,
                                    selectedTextColor = TeacherEmerald,
                                    indicatorColor = TeacherEmeraldContainer
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (tabs[selectedTab]) {
                        TeacherTab.HUB -> Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Overview", "Timetable", "Assignments").forEachIndexed { idx, label ->
                                    FilterChip(
                                        selected = hubSubView == idx,
                                        onClick = { hubSubView = idx },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = TeacherEmerald.copy(alpha = 0.2f),
                                            selectedLabelColor = TeacherEmerald
                                        )
                                    )
                                }
                            }
                            when (hubSubView) {
                                0 -> TeacherCommandOverview(
                                    teacher = teacher,
                                    studentCount = students.size,
                                    noticeCount = notices.size,
                                    threadCount = threads.size,
                                    attendanceCount = attendanceRecords.size,
                                    onGoRollCall = { selectedTab = TeacherTab.ROLL_CALL.ordinal },
                                    onAddStudent = { showAddStudentDialog = true },
                                    onPostNotice = { showQuickNoticeDialog = true },
                                    onOpenTasks = { hubSubView = 2 }
                                )
                                1 -> ScheduleSection(
                                    account = teacher,
                                    schedules = schedules,
                                    onAddSchedule = onAddSchedule,
                                    onDeleteSchedule = onDeleteSchedule
                                )
                                else -> AssignmentsSection(
                                    account = teacher,
                                    assignments = assignments,
                                    progressMap = emptyMap(),
                                    onAddAssignment = onAddAssignment,
                                    onDeleteAssignment = onDeleteAssignment,
                                    onUpdateProgress = { _, _, _ -> },
                                    onShowMessage = onShowMessage
                                )
                            }
                        }

                        TeacherTab.ROLL_CALL -> StaffAttendanceRollCallSection(
                            actor = teacher,
                            students = students,
                            records = attendanceRecords,
                            onMarkAttendance = onMarkAttendance,
                            onDeleteRecord = onDeleteAttendance
                        )

                        TeacherTab.STUDENTS -> TeacherStudentRosterTab(
                            students = students,
                            onAddStudent = { showAddStudentDialog = true },
                            onResetPassword = { resetTarget = it }
                        )

                        TeacherTab.NOTICES -> NoticesAndMessagesSection(
                            account = teacher,
                            notices = notices,
                            threads = threads,
                            selectedThreadId = selectedThreadId,
                            activeMessages = activeMessages,
                            contactTargets = students,
                            onPostNotice = onPostNotice,
                            onDeleteNotice = onDeleteNotice,
                            onSelectThread = onSelectThread,
                            onStartThread = onStartThread,
                            onSendMessage = onSendMessage,
                            onModerateThread = { _, _, _ -> },
                            onDeleteThread = {}
                        )
                    }
                }
            }
        }
    }

    if (showAddStudentDialog) {
        CreateAccountDialog(
            allowAllRoles = false,
            suggestNextId = { suggestNextStudentId() },
            onDismiss = { showAddStudentDialog = false },
            onCreate = { id, name, _, section, _, password ->
                onCreateStudent(id, name, section, password) {
                    showAddStudentDialog = false
                }
            }
        )
    }

    if (showQuickNoticeDialog) {
        PublishNoticeDialog(
            accent = TeacherEmerald,
            onDismiss = { showQuickNoticeDialog = false },
            onPost = { title, body, cat, prio, audience, pinned ->
                onPostNotice(title, body, cat, prio, audience, pinned) {
                    showQuickNoticeDialog = false
                }
            }
        )
    }

    resetTarget?.let { student ->
        ResetPasswordDialog(
            target = student,
            onDismiss = { resetTarget = null },
            onConfirm = { newPass ->
                onResetStudentPassword(student, newPass) {
                    resetTarget = null
                }
            }
        )
    }
}

@Composable
private fun TeacherCommandOverview(
    teacher: SchoolAccount,
    studentCount: Int,
    noticeCount: Int,
    threadCount: Int,
    attendanceCount: Int,
    onGoRollCall: () -> Unit,
    onAddStudent: () -> Unit,
    onPostNotice: () -> Unit,
    onOpenTasks: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TechCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = TeacherEmerald.copy(alpha = 0.55f),
                containerColor = ObsidianCardElevated
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GvpsLogoBadge(size = 52.dp, ringColor = TeacherEmerald)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("FACULTY COMMAND NODE", style = MaterialTheme.typography.labelSmall, color = TeacherEmerald)
                        Text(teacher.fullName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            UserIdChip(userId = teacher.userId, accent = TeacherEmerald)
                            Text(
                                text = teacher.department.ifBlank { teacher.gradeSection },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Students", studentCount.toString(), Icons.Filled.School, StudentCyan, Modifier.weight(1f))
                MetricTile("Attendance Logs", attendanceCount.toString(), Icons.AutoMirrored.Filled.FactCheck, TeacherEmerald, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Notices", noticeCount.toString(), Icons.Filled.Campaign, AdminAmber, Modifier.weight(1f))
                MetricTile("Student Chats", threadCount.toString(), Icons.Filled.Forum, TeacherEmerald, Modifier.weight(1f))
            }
        }

        item {
            Text("Faculty Quick Actions", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickCommandTile(
                    title = "Add Student ID",
                    subtitle = "Issue GVPS0001 + Password",
                    icon = Icons.Filled.PersonAdd,
                    accent = StudentCyan,
                    onClick = onAddStudent,
                    modifier = Modifier.weight(1f)
                )
                QuickCommandTile(
                    title = "Mark Attendance",
                    subtitle = "Current & Prev 1–3 Yrs",
                    icon = Icons.AutoMirrored.Filled.FactCheck,
                    accent = TeacherEmerald,
                    onClick = onGoRollCall,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickCommandTile(
                    title = "Publish Notice",
                    subtitle = "Alert students instantly",
                    icon = Icons.Filled.Campaign,
                    accent = AdminAmber,
                    onClick = onPostNotice,
                    modifier = Modifier.weight(1f)
                )
                QuickCommandTile(
                    title = "Assignments",
                    subtitle = "Post homework & due dates",
                    icon = Icons.AutoMirrored.Filled.Assignment,
                    accent = TeacherEmerald,
                    onClick = onOpenTasks,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickCommandTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TechCard(
        modifier = modifier,
        borderColor = accent.copy(alpha = 0.4f),
        containerColor = ObsidianCard,
        onClick = onClick
    ) {
        Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
        Spacer(Modifier.height(2.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
private fun TeacherStudentRosterTab(
    students: List<SchoolAccount>,
    onAddStudent: () -> Unit,
    onResetPassword: (SchoolAccount) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(students, query) {
        val q = query.trim()
        if (q.isEmpty()) students
        else students.filter {
            it.userId.contains(q, ignoreCase = true) ||
                it.fullName.contains(q, ignoreCase = true) ||
                it.gradeSection.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Student ID Directory", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    Text("Create GVPS student IDs & manage student passwords", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Button(
                    onClick = onAddStudent,
                    colors = ButtonDefaults.buttonColors(containerColor = TeacherEmerald, contentColor = TeacherOnEmerald),
                    modifier = Modifier.testTag("teacher_add_student_id_button")
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Add ID", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search Student ID (GVPS0001) or Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filtered.isEmpty()) {
            item {
                EmptySectionCard(
                    icon = Icons.Filled.School,
                    title = "No Student IDs yet",
                    subtitle = "Tap Add ID to create student accounts like GVPS0001 with their login password.",
                    accent = TeacherEmerald,
                    actionLabel = "Create First Student ID",
                    onAction = onAddStudent
                )
            }
        } else {
            items(filtered, key = { it.userId }) { student ->
                TechCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = ObsidianBorder,
                    containerColor = ObsidianCard
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                UserIdChip(userId = student.userId, accent = StudentCyan)
                                Text(student.gradeSection, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                            Text(student.fullName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = { onResetPassword(student) },
                            border = BorderStroke(1.dp, AdminAmber.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.Key, contentDescription = "Reset password", tint = AdminAmber, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reset", style = MaterialTheme.typography.labelSmall, color = AdminAmber)
                        }
                    }
                }
            }
        }
    }
}
