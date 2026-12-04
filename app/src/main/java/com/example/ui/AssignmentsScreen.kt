package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Assignment
import com.example.data.AssignmentPriority
import com.example.data.AssignmentProgress
import com.example.data.ProgressStatus
import com.example.data.SchoolAccount
import com.example.data.UserRole
import com.example.notifications.DeadlineNotificationHelper
import com.example.ui.theme.AdminAmber
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusLate
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StudentCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.roleAccentColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AssignmentsSection(
    account: SchoolAccount,
    assignments: List<Assignment>,
    progressMap: Map<String, AssignmentProgress>,
    onAddAssignment: (
        title: String,
        description: String,
        subject: String,
        gradeSection: String,
        dueAtMillis: Long,
        dueDateLabel: String,
        priority: AssignmentPriority,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteAssignment: (String) -> Unit,
    onUpdateProgress: (assignmentId: String, status: ProgressStatus, reminderEnabled: Boolean) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val accent = roleAccentColor(account.parsedRole)
    val canManage = account.parsedRole != UserRole.STUDENT
    var showCreateDialog by remember { mutableStateOf(false) }
    var pendingReminderAssignment by remember { mutableStateOf<Assignment?>(null) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = pendingReminderAssignment
        pendingReminderAssignment = null
        if (granted && pending != null) {
            DeadlineNotificationHelper.scheduleAssignmentReminder(
                context = context,
                assignmentId = pending.id,
                title = pending.title,
                subject = pending.subject,
                dueDateLabel = pending.dueDateLabel,
                dueAtMillis = pending.dueAtMillis
            )
            val currentStatus = progressMap[pending.id]?.parsedStatus ?: ProgressStatus.PENDING
            onUpdateProgress(pending.id, currentStatus, true)
            onShowMessage("Push reminder armed for ${pending.title}.")
        } else if (!granted) {
            onShowMessage("Notification permission denied. Enable notifications in Settings for deadline alerts.")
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
                Column {
                    Text(
                        text = "Assignments & Deadlines",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = if (canManage) "${assignments.size} published tasks" else "Tap the bell to schedule push reminders",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                if (canManage) {
                    Button(
                        onClick = { showCreateDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier.testTag("add_assignment_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Publish")
                    }
                }
            }
        }

        if (assignments.isEmpty()) {
            item {
                EmptySectionCard(
                    icon = Icons.AutoMirrored.Filled.Assignment,
                    title = "No assignments yet",
                    subtitle = if (canManage) {
                        "Publish upcoming homework, lab tasks, or exam deadlines."
                    } else {
                        "No active deadlines for ${account.gradeSection} right now."
                    },
                    accent = accent,
                    actionLabel = if (canManage) "Publish Assignment" else null,
                    onAction = if (canManage) ({ showCreateDialog = true }) else null
                )
            }
        } else {
            items(assignments, key = { it.id }) { assignment ->
                val progress = progressMap[assignment.id]
                val status = progress?.parsedStatus ?: ProgressStatus.PENDING
                val reminderOn = progress?.reminderEnabled == true

                AssignmentCard(
                    assignment = assignment,
                    status = status,
                    reminderEnabled = reminderOn,
                    isStudent = !canManage,
                    accent = accent,
                    onToggleReminder = {
                        if (reminderOn) {
                            DeadlineNotificationHelper.cancelAssignmentReminder(context, assignment.id)
                            onUpdateProgress(assignment.id, status, false)
                            onShowMessage("Reminder disabled for ${assignment.title}.")
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !DeadlineNotificationHelper.hasNotificationPermission(context)
                        ) {
                            pendingReminderAssignment = assignment
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            DeadlineNotificationHelper.scheduleAssignmentReminder(
                                context = context,
                                assignmentId = assignment.id,
                                title = assignment.title,
                                subject = assignment.subject,
                                dueDateLabel = assignment.dueDateLabel,
                                dueAtMillis = assignment.dueAtMillis
                            )
                            onUpdateProgress(assignment.id, status, true)
                            onShowMessage("Push reminder armed for ${assignment.title}.")
                        }
                    },
                    onCycleStatus = {
                        val next = when (status) {
                            ProgressStatus.PENDING -> ProgressStatus.IN_PROGRESS
                            ProgressStatus.IN_PROGRESS -> ProgressStatus.SUBMITTED
                            ProgressStatus.SUBMITTED -> ProgressStatus.PENDING
                        }
                        onUpdateProgress(assignment.id, next, reminderOn)
                    },
                    onDelete = { onDeleteAssignment(assignment.id) }
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateAssignmentDialog(
            accent = accent,
            onDismiss = { showCreateDialog = false },
            onCreate = { title, desc, subject, section, dueMillis, dueLabel, priority ->
                onAddAssignment(title, desc, subject, section, dueMillis, dueLabel, priority) {
                    showCreateDialog = false
                }
            }
        )
    }
}

@Composable
private fun AssignmentCard(
    assignment: Assignment,
    status: ProgressStatus,
    reminderEnabled: Boolean,
    isStudent: Boolean,
    accent: Color,
    onToggleReminder: () -> Unit,
    onCycleStatus: () -> Unit,
    onDelete: () -> Unit
) {
    val priorityColor = when (assignment.parsedPriority) {
        AssignmentPriority.HIGH -> StatusAbsent
        AssignmentPriority.MEDIUM -> StatusLate
        AssignmentPriority.LOW -> StudentCyan
    }
    val statusColor = when (status) {
        ProgressStatus.SUBMITTED -> StatusPresent
        ProgressStatus.IN_PROGRESS -> StudentCyan
        ProgressStatus.PENDING -> StatusLate
    }

    TechCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = priorityColor.copy(alpha = 0.35f),
        containerColor = ObsidianCard
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = priorityColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, priorityColor.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = assignment.parsedPriority.label.uppercase(),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFont,
                            color = priorityColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${assignment.subject} • ${assignment.gradeSection}",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                }
                Text(
                    text = assignment.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                if (assignment.description.isNotBlank()) {
                    Text(
                        text = assignment.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            if (isStudent) {
                IconButton(
                    onClick = onToggleReminder,
                    modifier = Modifier.testTag("reminder_bell_${assignment.id}")
                ) {
                    Icon(
                        imageVector = if (reminderEnabled) Icons.Filled.NotificationsActive else Icons.Outlined.NotificationsNone,
                        contentDescription = if (reminderEnabled) "Disable deadline reminder" else "Enable deadline reminder",
                        tint = if (reminderEnabled) AdminAmber else TextMuted
                    )
                }
            } else {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete assignment", tint = StatusAbsent)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DUE: ${assignment.dueDateLabel} • ${assignment.teacherName}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFont,
                color = TextMuted
            )
            if (isStudent) {
                OutlinedButton(
                    onClick = onCycleStatus,
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(status.label, style = MaterialTheme.typography.labelSmall, color = statusColor)
                }
            }
        }
    }
}

@Composable
private fun CreateAssignmentDialog(
    accent: Color,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, Long, String, AssignmentPriority) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var section by remember { mutableStateOf("Class 10-A") }
    var dueInDays by remember { mutableIntStateOf(3) }
    var priority by remember { mutableStateOf(AssignmentPriority.MEDIUM) }

    val dueMillis = remember(dueInDays) {
        System.currentTimeMillis() + dueInDays * 24L * 60L * 60L * 1000L
    }
    val dueLabel = remember(dueMillis) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(dueMillis))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = { Text("Publish Assignment", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Assignment Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject (e.g. Mathematics)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = section,
                    onValueChange = { section = it },
                    label = { Text("Target Class / Section") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Instructions / Notes") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Deadline Window: $dueLabel", style = MaterialTheme.typography.labelMedium, color = accent)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1 to "1d", 3 to "3d", 7 to "7d", 14 to "14d").forEach { (days, label) ->
                        FilterChip(
                            selected = dueInDays == days,
                            onClick = { dueInDays = days },
                            label = { Text(label) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssignmentPriority.entries.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent.copy(alpha = 0.2f),
                                selectedLabelColor = accent
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(title, description, subject, section, dueMillis, dueLabel, priority) },
                enabled = title.trim().length >= 2 && subject.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Text("Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
