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
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Schedule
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
import com.example.data.AssignmentProgress
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.ClassSchedule
import com.example.data.MessageThread
import com.example.data.Notice
import com.example.data.ProgressStatus
import com.example.data.SchoolAccount
import com.example.data.SchoolProfile
import com.example.data.ThreadMessage
import com.example.ui.theme.AdminAmber
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StudentCyan
import com.example.ui.theme.StudentCyanContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class StudentTab(val label: String, val icon: ImageVector) {
    HOME("ID Hub", Icons.Filled.Dashboard),
    ATTENDANCE("Attendance", Icons.AutoMirrored.Filled.FactCheck),
    CLASSES("Classes", Icons.Filled.Schedule),
    NOTICES("Notices", Icons.Filled.Campaign)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentPortalScreen(
    student: SchoolAccount,
    schoolProfile: SchoolProfile,
    schedules: List<ClassSchedule>,
    assignments: List<Assignment>,
    progressMap: Map<String, AssignmentProgress>,
    attendanceRecords: List<AttendanceRecord>,
    notices: List<Notice>,
    threads: List<MessageThread>,
    teachers: List<SchoolAccount>,
    selectedThreadId: String?,
    activeMessages: List<ThreadMessage>,
    snackbarHostState: SnackbarHostState,
    onToggleNotifications: (Boolean) -> Unit,
    onUpdateProgress: (String, ProgressStatus, Boolean) -> Unit,
    onSelectThread: (String?) -> Unit,
    onStartThread: (SchoolAccount, String, String, (String) -> Unit) -> Unit,
    onSendMessage: (MessageThread, String, () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var classesSubTab by remember { mutableIntStateOf(0) }

    if (selectedTab != 0 && selectedThreadId == null) {
        BackHandler { selectedTab = 0 }
    }

    val tabs = StudentTab.entries

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .techGridBackground(StudentCyan)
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
                            GvpsLogoBadge(size = 36.dp, ringColor = StudentCyan)
                            Column {
                                Text(
                                    text = schoolProfile.schoolName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "STUDENT HUD • ${student.userId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFont,
                                    color = StudentCyan
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { onToggleNotifications(!student.notificationsEnabled) }) {
                            Icon(
                                imageVector = if (student.notificationsEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                                contentDescription = "Toggle alerts",
                                tint = if (student.notificationsEnabled) StudentCyan else TextMuted
                            )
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
                                    selectedIconColor = StudentCyan,
                                    selectedTextColor = StudentCyan,
                                    indicatorColor = StudentCyanContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("student_nav_${tab.name.lowercase()}")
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
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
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
                                    selectedIconColor = StudentCyan,
                                    selectedTextColor = StudentCyan,
                                    indicatorColor = StudentCyanContainer
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (tabs[selectedTab]) {
                        StudentTab.HOME -> StudentIdHubTab(
                            student = student,
                            schoolProfile = schoolProfile,
                            schedules = schedules,
                            assignments = assignments,
                            attendanceRecords = attendanceRecords,
                            notices = notices,
                            onOpenAttendance = { selectedTab = StudentTab.ATTENDANCE.ordinal },
                            onOpenAssignments = {
                                classesSubTab = 1
                                selectedTab = StudentTab.CLASSES.ordinal
                            },
                            onOpenNotices = { selectedTab = StudentTab.NOTICES.ordinal }
                        )

                        StudentTab.ATTENDANCE -> StudentMultiYearAttendanceSection(
                            student = student,
                            records = attendanceRecords
                        )

                        StudentTab.CLASSES -> Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = classesSubTab == 0,
                                    onClick = { classesSubTab = 0 },
                                    label = { Text("Timetable (${schedules.size})") },
                                    leadingIcon = { Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = StudentCyan.copy(alpha = 0.2f),
                                        selectedLabelColor = StudentCyan
                                    )
                                )
                                FilterChip(
                                    selected = classesSubTab == 1,
                                    onClick = { classesSubTab = 1 },
                                    label = { Text("Assignments (${assignments.size})") },
                                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.Assignment, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = StudentCyan.copy(alpha = 0.2f),
                                        selectedLabelColor = StudentCyan
                                    )
                                )
                            }
                            if (classesSubTab == 0) {
                                ScheduleSection(
                                    account = student,
                                    schedules = schedules,
                                    onAddSchedule = { _, _, _, _, _, _, _, _, _ -> },
                                    onDeleteSchedule = {}
                                )
                            } else {
                                AssignmentsSection(
                                    account = student,
                                    assignments = assignments,
                                    progressMap = progressMap,
                                    onAddAssignment = { _, _, _, _, _, _, _, _ -> },
                                    onDeleteAssignment = {},
                                    onUpdateProgress = onUpdateProgress,
                                    onShowMessage = onShowMessage
                                )
                            }
                        }

                        StudentTab.NOTICES -> NoticesAndMessagesSection(
                            account = student,
                            notices = notices,
                            threads = threads,
                            selectedThreadId = selectedThreadId,
                            activeMessages = activeMessages,
                            contactTargets = teachers,
                            onPostNotice = { _, _, _, _, _, _, _ -> },
                            onDeleteNotice = {},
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
}

@Composable
private fun StudentIdHubTab(
    student: SchoolAccount,
    schoolProfile: SchoolProfile,
    schedules: List<ClassSchedule>,
    assignments: List<Assignment>,
    attendanceRecords: List<AttendanceRecord>,
    notices: List<Notice>,
    onOpenAttendance: () -> Unit,
    onOpenAssignments: () -> Unit,
    onOpenNotices: () -> Unit
) {
    val attended = attendanceRecords.count { it.parsedStatus != AttendanceStatus.ABSENT }
    val attendancePct = if (attendanceRecords.isEmpty()) 0 else ((attended * 100.0) / attendanceRecords.size).toInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Futuristic Digital GVPS Student ID Card
        item {
            TechCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = StudentCyan.copy(alpha = 0.55f),
                containerColor = ObsidianCardElevated
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        GvpsLogoBadge(size = 56.dp, ringColor = StudentCyan)
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "DIGITAL STUDENT ID",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFont,
                                color = StudentCyan
                            )
                            Text(
                                text = student.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                UserIdChip(userId = student.userId, accent = StudentCyan)
                                Text(
                                    text = student.gradeSection,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                    AttendanceRing(
                        percentage = attendancePct,
                        size = 64.dp,
                        strokeWidth = 6.dp
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${schoolProfile.schoolName} • Session ${schoolProfile.academicYear}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }

        // Quick Student Stats
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "Weekly Classes",
                    value = schedules.size.toString(),
                    icon = Icons.Filled.Schedule,
                    accent = StudentCyan,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Active Tasks",
                    value = assignments.size.toString(),
                    icon = Icons.AutoMirrored.Filled.Assignment,
                    accent = AdminAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Multi-Year Attendance Shortcut Banner
        item {
            TechCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = StudentCyan.copy(alpha = 0.4f),
                containerColor = ObsidianCard,
                onClick = onOpenAttendance
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("1–3 Year Attendance Archive", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = "Inspect attendance across 2026–27, 2025–26, 2024–25, and 2023–24",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StudentCyan.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, StudentCyan.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "VIEW",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = StudentCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Upcoming Deadlines Preview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Upcoming Deadlines", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Surface(onClick = onOpenAssignments, color = Color.Transparent) {
                    Text("See All", style = MaterialTheme.typography.labelMedium, color = StudentCyan)
                }
            }
        }
        if (assignments.isEmpty()) {
            item {
                TechCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No upcoming deadlines posted yet.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        } else {
            items(assignments.take(3), key = { it.id }) { a ->
                TechCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = ObsidianBorder,
                    onClick = onOpenAssignments
                ) {
                    Text(a.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${a.subject} • Due ${a.dueDateLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFont,
                        color = AdminAmber
                    )
                }
            }
        }

        // Latest School Notices Preview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Latest GVPS Notices", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Surface(onClick = onOpenNotices, color = Color.Transparent) {
                    Text("Board", style = MaterialTheme.typography.labelMedium, color = StudentCyan)
                }
            }
        }
        if (notices.isEmpty()) {
            item {
                TechCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No school notices yet.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        } else {
            items(notices.take(3), key = { it.id }) { n ->
                TechCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = ObsidianBorder,
                    onClick = onOpenNotices
                ) {
                    Text(n.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(Modifier.height(3.dp))
                    Text(n.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
                }
            }
        }
    }
}
