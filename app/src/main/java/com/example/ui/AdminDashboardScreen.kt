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
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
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
import com.example.data.ThreadStatus
import com.example.data.UserRole
import com.example.ui.theme.AdminAmber
import com.example.ui.theme.AdminViolet
import com.example.ui.theme.AdminVioletContainer
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StudentCyan
import com.example.ui.theme.TeacherEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.roleAccentColor

private enum class AdminTab(val label: String, val icon: ImageVector) {
    COMMAND("Command", Icons.Filled.Dashboard),
    ACCOUNTS("User IDs", Icons.Filled.People),
    ACADEMICS("Academics", Icons.Filled.MenuBook),
    COMMS("Notices & Chat", Icons.Filled.Campaign)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPortalScreen(
    admin: SchoolAccount,
    schoolProfile: SchoolProfile,
    allAccounts: List<SchoolAccount>,
    students: List<SchoolAccount>,
    schedules: List<ClassSchedule>,
    assignments: List<Assignment>,
    attendanceRecords: List<AttendanceRecord>,
    notices: List<Notice>,
    threads: List<MessageThread>,
    selectedThreadId: String?,
    activeMessages: List<ThreadMessage>,
    snackbarHostState: SnackbarHostState,
    suggestNextId: (UserRole) -> String,
    onCreateAccount: (String, String, UserRole, String, String, String, () -> Unit) -> Unit,
    onResetPassword: (SchoolAccount, String, () -> Unit) -> Unit,
    onToggleAccountActive: (SchoolAccount) -> Unit,
    onRemoveAccount: (SchoolAccount) -> Unit,
    onSaveBranding: (String, String, String, String) -> Unit,
    onAddSchedule: (String, String, String, Int, String, String, String, String, () -> Unit) -> Unit,
    onDeleteSchedule: (String) -> Unit,
    onAddAssignment: (String, String, String, String, Long, String, AssignmentPriority, () -> Unit) -> Unit,
    onDeleteAssignment: (String) -> Unit,
    onMarkAttendance: (SchoolAccount, String, String, String, AttendanceStatus, String) -> Unit,
    onDeleteAttendance: (String) -> Unit,
    onPostNotice: (String, String, NoticeCategory, NoticePriority, String, Boolean, () -> Unit) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onSelectThread: (String?) -> Unit,
    onSendMessage: (MessageThread, String, () -> Unit) -> Unit,
    onModerateThread: (MessageThread, Boolean, ThreadStatus) -> Unit,
    onDeleteThread: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var academicsSubTab by remember { mutableIntStateOf(0) }
    var showCreateUserDialog by remember { mutableStateOf(false) }
    var showNoticeDialog by remember { mutableStateOf(false) }
    var resetTarget by remember { mutableStateOf<SchoolAccount?>(null) }
    var removeTarget by remember { mutableStateOf<SchoolAccount?>(null) }

    if (selectedTab != 0 && selectedThreadId == null) {
        BackHandler { selectedTab = 0 }
    }

    val tabs = AdminTab.entries

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .techGridBackground(AdminViolet)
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
                            GvpsLogoBadge(size = 36.dp, ringColor = AdminViolet)
                            Column {
                                Text(
                                    text = schoolProfile.schoolName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "ADMIN COMMAND • ${admin.userId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFont,
                                    color = AdminAmber
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showCreateUserDialog = true },
                            modifier = Modifier.testTag("admin_quick_add_user")
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = "Create User ID", tint = AdminAmber)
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
                                    selectedIconColor = AdminViolet,
                                    selectedTextColor = AdminViolet,
                                    indicatorColor = AdminVioletContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("admin_nav_${tab.name.lowercase()}")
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
                                    selectedIconColor = AdminViolet,
                                    selectedTextColor = AdminViolet,
                                    indicatorColor = AdminVioletContainer
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (tabs[selectedTab]) {
                        AdminTab.COMMAND -> AdminCommandTab(
                            admin = admin,
                            schoolProfile = schoolProfile,
                            allAccounts = allAccounts,
                            attendanceCount = attendanceRecords.size,
                            noticeCount = notices.size,
                            threadCount = threads.size,
                            onCreateUser = { showCreateUserDialog = true },
                            onPostNotice = { showNoticeDialog = true },
                            onGoAccounts = { selectedTab = AdminTab.ACCOUNTS.ordinal },
                            onGoComms = { selectedTab = AdminTab.COMMS.ordinal },
                            onSaveBranding = onSaveBranding
                        )

                        AdminTab.ACCOUNTS -> AdminAccountsManagerTab(
                            admin = admin,
                            allAccounts = allAccounts,
                            onCreateAccount = { showCreateUserDialog = true },
                            onResetPassword = { resetTarget = it },
                            onToggleActive = onToggleAccountActive,
                            onRequestRemove = { removeTarget = it }
                        )

                        AdminTab.ACADEMICS -> Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Attendance", "Timetable", "Assignments").forEachIndexed { idx, title ->
                                    FilterChip(
                                        selected = academicsSubTab == idx,
                                        onClick = { academicsSubTab = idx },
                                        label = { Text(title) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AdminViolet.copy(alpha = 0.22f),
                                            selectedLabelColor = AdminViolet
                                        )
                                    )
                                }
                            }
                            when (academicsSubTab) {
                                0 -> StaffAttendanceRollCallSection(
                                    actor = admin,
                                    students = students,
                                    records = attendanceRecords,
                                    onMarkAttendance = onMarkAttendance,
                                    onDeleteRecord = onDeleteAttendance
                                )
                                1 -> ScheduleSection(
                                    account = admin,
                                    schedules = schedules,
                                    onAddSchedule = onAddSchedule,
                                    onDeleteSchedule = onDeleteSchedule
                                )
                                else -> AssignmentsSection(
                                    account = admin,
                                    assignments = assignments,
                                    progressMap = emptyMap(),
                                    onAddAssignment = onAddAssignment,
                                    onDeleteAssignment = onDeleteAssignment,
                                    onUpdateProgress = { _, _, _ -> },
                                    onShowMessage = onShowMessage
                                )
                            }
                        }

                        AdminTab.COMMS -> NoticesAndMessagesSection(
                            account = admin,
                            notices = notices,
                            threads = threads,
                            selectedThreadId = selectedThreadId,
                            activeMessages = activeMessages,
                            contactTargets = emptyList(),
                            onPostNotice = onPostNotice,
                            onDeleteNotice = onDeleteNotice,
                            onSelectThread = onSelectThread,
                            onStartThread = { _, _, _, _ -> },
                            onSendMessage = onSendMessage,
                            onModerateThread = onModerateThread,
                            onDeleteThread = onDeleteThread
                        )
                    }
                }
            }
        }
    }

    if (showCreateUserDialog) {
        CreateAccountDialog(
            allowAllRoles = true,
            suggestNextId = suggestNextId,
            onDismiss = { showCreateUserDialog = false },
            onCreate = { id, name, role, section, dept, password ->
                onCreateAccount(id, name, role, section, dept, password) {
                    showCreateUserDialog = false
                }
            }
        )
    }

    if (showNoticeDialog) {
        PublishNoticeDialog(
            accent = AdminViolet,
            onDismiss = { showNoticeDialog = false },
            onPost = { title, body, cat, prio, audience, pinned ->
                onPostNotice(title, body, cat, prio, audience, pinned) {
                    showNoticeDialog = false
                }
            }
        )
    }

    resetTarget?.let { user ->
        ResetPasswordDialog(
            target = user,
            onDismiss = { resetTarget = null },
            onConfirm = { newPass ->
                onResetPassword(user, newPass) { resetTarget = null }
            }
        )
    }

    removeTarget?.let { user ->
        AlertDialog(
            onDismissRequest = { removeTarget = null },
            containerColor = ObsidianCardElevated,
            title = { Text("Remove User ID ${user.userId}?", color = TextPrimary) },
            text = {
                Text(
                    text = "This permanently removes ${user.fullName} (${user.parsedRole.label}) from the GVPS roster and blocks future logins.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRemoveAccount(user)
                        removeTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAbsent, contentColor = Color.White)
                ) {
                    Text("Remove ID")
                }
            },
            dismissButton = {
                TextButton(onClick = { removeTarget = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun AdminCommandTab(
    admin: SchoolAccount,
    schoolProfile: SchoolProfile,
    allAccounts: List<SchoolAccount>,
    attendanceCount: Int,
    noticeCount: Int,
    threadCount: Int,
    onCreateUser: () -> Unit,
    onPostNotice: () -> Unit,
    onGoAccounts: () -> Unit,
    onGoComms: () -> Unit,
    onSaveBranding: (String, String, String, String) -> Unit
) {
    val studentCount = allAccounts.count { it.parsedRole == UserRole.STUDENT }
    val teacherCount = allAccounts.count { it.parsedRole == UserRole.TEACHER }

    var schoolName by remember(schoolProfile.schoolName) { mutableStateOf(schoolProfile.schoolName) }
    var motto by remember(schoolProfile.motto) { mutableStateOf(schoolProfile.motto) }
    var academicYear by remember(schoolProfile.academicYear) { mutableStateOf(schoolProfile.academicYear) }
    var email by remember(schoolProfile.contactEmail) { mutableStateOf(schoolProfile.contactEmail) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TechCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = AdminViolet.copy(alpha = 0.6f),
                containerColor = ObsidianCardElevated
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GvpsLogoBadge(size = 56.dp, ringColor = AdminAmber)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("MASTER ADMIN CONTROL", style = MaterialTheme.typography.labelSmall, color = AdminAmber)
                        Text(admin.fullName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            UserIdChip(userId = admin.userId, accent = AdminViolet)
                            Text("Full System Privileges", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Students", studentCount.toString(), Icons.Filled.School, StudentCyan, Modifier.weight(1f))
                MetricTile("Teachers", teacherCount.toString(), Icons.Filled.Badge, TeacherEmerald, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Attendance", attendanceCount.toString(), Icons.AutoMirrored.Filled.FactCheck, AdminViolet, Modifier.weight(1f))
                MetricTile("Notices / Chats", "$noticeCount / $threadCount", Icons.Filled.Forum, AdminAmber, Modifier.weight(1f))
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onCreateUser,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminViolet, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Issue User ID")
                }
                Button(
                    onClick = onPostNotice,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminAmber, contentColor = Color(0xFF1A1100)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Broadcast", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onGoAccounts,
                    border = BorderStroke(1.dp, AdminViolet.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Manage Roster", color = AdminViolet)
                }
                OutlinedButton(
                    onClick = onGoComms,
                    border = BorderStroke(1.dp, AdminAmber.copy(alpha = 0.5f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Monitor Chats", color = AdminAmber)
                }
            }
        }

        // School Branding Settings Card
        item {
            TechCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ObsidianBorder,
                containerColor = ObsidianCard
            ) {
                Text("School Profile & Branding", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = schoolName,
                    onValueChange = { schoolName = it },
                    label = { Text("School Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = motto,
                    onValueChange = { motto = it },
                    label = { Text("Motto & Est. Line") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = academicYear,
                        onValueChange = { academicYear = it },
                        label = { Text("Session") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Office Email") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onSaveBranding(schoolName, motto, academicYear, email) },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminViolet, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save School Identity")
                }
            }
        }
    }
}

@Composable
private fun AdminAccountsManagerTab(
    admin: SchoolAccount,
    allAccounts: List<SchoolAccount>,
    onCreateAccount: () -> Unit,
    onResetPassword: (SchoolAccount) -> Unit,
    onToggleActive: (SchoolAccount) -> Unit,
    onRequestRemove: (SchoolAccount) -> Unit
) {
    var roleFilter by remember { mutableStateOf<UserRole?>(null) }
    var search by remember { mutableStateOf("") }

    val filtered = remember(allAccounts, roleFilter, search) {
        val q = search.trim()
        allAccounts.filter { acc ->
            (roleFilter == null || acc.parsedRole == roleFilter) &&
                (q.isEmpty() || acc.userId.contains(q, ignoreCase = true) ||
                    acc.fullName.contains(q, ignoreCase = true) ||
                    acc.gradeSection.contains(q, ignoreCase = true))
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
                    Text("Master User ID Roster", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    Text("Add, reset, suspend, or remove Student, Teacher & Admin IDs", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Button(
                    onClick = onCreateAccount,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminViolet, contentColor = Color.White),
                    modifier = Modifier.testTag("admin_add_user_id_button")
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add ID")
                }
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search User ID (GVPS0001 / GVPST001) or Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = roleFilter == null,
                    onClick = { roleFilter = null },
                    label = { Text("All (${allAccounts.size})") }
                )
                UserRole.entries.forEach { role ->
                    val count = allAccounts.count { it.parsedRole == role }
                    FilterChip(
                        selected = roleFilter == role,
                        onClick = { roleFilter = role },
                        label = {
                            Text(
                                when (role) {
                                    UserRole.STUDENT -> "Students ($count)"
                                    UserRole.TEACHER -> "Teachers ($count)"
                                    UserRole.ADMIN -> "Admins ($count)"
                                }
                            )
                        }
                    )
                }
            }
        }

        items(filtered, key = { it.userId }) { acc ->
            val accent = roleAccentColor(acc.parsedRole)
            val isSelf = acc.userId == admin.userId
            TechCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (acc.active) accent.copy(alpha = 0.35f) else StatusAbsent.copy(alpha = 0.55f),
                containerColor = ObsidianCard
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UserIdChip(userId = acc.userId, accent = accent)
                        RoleBadge(role = acc.parsedRole)
                    }
                    if (!acc.active) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = StatusAbsent.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "SUSPENDED",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusAbsent
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(acc.fullName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    text = listOf(acc.gradeSection, acc.department).filter { it.isNotBlank() }.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onResetPassword(acc) },
                        border = BorderStroke(1.dp, AdminAmber.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Key, contentDescription = null, tint = AdminAmber, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset", style = MaterialTheme.typography.labelSmall, color = AdminAmber)
                    }
                    if (!isSelf) {
                        OutlinedButton(
                            onClick = { onToggleActive(acc) },
                            border = BorderStroke(
                                1.dp,
                                if (acc.active) TextMuted else StatusPresent.copy(alpha = 0.6f)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                if (acc.active) Icons.Filled.Block else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = if (acc.active) TextSecondary else StatusPresent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (acc.active) "Suspend" else "Restore",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (acc.active) TextSecondary else StatusPresent
                            )
                        }
                        IconButton(
                            onClick = { onRequestRemove(acc) },
                            modifier = Modifier.testTag("remove_user_${acc.userId}")
                        ) {
                            Icon(Icons.Filled.DeleteForever, contentDescription = "Remove ID", tint = StatusAbsent)
                        }
                    }
                }
            }
        }
    }
}
