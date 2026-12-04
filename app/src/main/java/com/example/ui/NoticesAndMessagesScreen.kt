package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MessageThread
import com.example.data.Notice
import com.example.data.NoticeCategory
import com.example.data.NoticePriority
import com.example.data.SchoolAccount
import com.example.data.ThreadMessage
import com.example.data.ThreadStatus
import com.example.data.UserRole
import com.example.ui.theme.AdminAmber
import com.example.ui.theme.AdminViolet
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianBorder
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

@Composable
fun NoticesAndMessagesSection(
    account: SchoolAccount,
    notices: List<Notice>,
    threads: List<MessageThread>,
    selectedThreadId: String?,
    activeMessages: List<ThreadMessage>,
    contactTargets: List<SchoolAccount>,
    initialSubTab: Int = 0,
    onPostNotice: (
        title: String,
        body: String,
        category: NoticeCategory,
        priority: NoticePriority,
        targetAudience: String,
        pinned: Boolean,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onSelectThread: (String?) -> Unit,
    onStartThread: (target: SchoolAccount, subject: String, firstMessage: String, onCreated: (String) -> Unit) -> Unit,
    onSendMessage: (thread: MessageThread, body: String, onSent: () -> Unit) -> Unit,
    onModerateThread: (thread: MessageThread, flagged: Boolean, status: ThreadStatus) -> Unit,
    onDeleteThread: (String) -> Unit
) {
    val accent = roleAccentColor(account.parsedRole)
    val canPostNotice = account.parsedRole != UserRole.STUDENT
    var subTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab) }
    var showNoticeDialog by remember { mutableStateOf(false) }
    var showNewChatDialog by remember { mutableStateOf(false) }

    val activeThread = remember(threads, selectedThreadId) {
        threads.firstOrNull { it.id == selectedThreadId }
    }

    if (activeThread != null) {
        ThreadConversationView(
            account = account,
            thread = activeThread,
            messages = activeMessages,
            onBack = { onSelectThread(null) },
            onSend = { body, onSent -> onSendMessage(activeThread, body, onSent) },
            onModerate = { flagged, status -> onModerateThread(activeThread, flagged, status) },
            onDelete = { onDeleteThread(activeThread.id) }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                label = { Text("Notices (${notices.size})") },
                leadingIcon = { Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(16.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent.copy(alpha = 0.2f),
                    selectedLabelColor = accent
                ),
                modifier = Modifier.testTag("tab_notices")
            )
            FilterChip(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                label = { Text("Messages (${threads.size})") },
                leadingIcon = { Icon(Icons.Filled.Forum, contentDescription = null, modifier = Modifier.size(16.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent.copy(alpha = 0.2f),
                    selectedLabelColor = accent
                ),
                modifier = Modifier.testTag("tab_messages")
            )
            Spacer(Modifier.weight(1f))
            if (subTab == 0 && canPostNotice) {
                Button(
                    onClick = { showNoticeDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("post_notice_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Post")
                }
            } else if (subTab == 1 && account.parsedRole != UserRole.ADMIN) {
                Button(
                    onClick = { showNewChatDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("new_chat_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Message")
                }
            }
        }

        if (subTab == 0) {
            NoticesFeed(
                notices = notices,
                canDelete = canPostNotice,
                accent = accent,
                onDelete = onDeleteNotice,
                onOpenComposer = if (canPostNotice) ({ showNoticeDialog = true }) else null
            )
        } else {
            ThreadsFeed(
                account = account,
                threads = threads,
                accent = accent,
                onSelect = { onSelectThread(it.id) },
                onStartChat = if (account.parsedRole != UserRole.ADMIN) ({ showNewChatDialog = true }) else null
            )
        }
    }

    if (showNoticeDialog) {
        PublishNoticeDialog(
            accent = accent,
            onDismiss = { showNoticeDialog = false },
            onPost = { title, body, category, priority, audience, pinned ->
                onPostNotice(title, body, category, priority, audience, pinned) {
                    showNoticeDialog = false
                }
            }
        )
    }

    if (showNewChatDialog) {
        NewMessageThreadDialog(
            actor = account,
            targets = contactTargets,
            accent = accent,
            onDismiss = { showNewChatDialog = false },
            onStart = { target, subject, body ->
                onStartThread(target, subject, body) {
                    showNewChatDialog = false
                }
            }
        )
    }
}

@Composable
private fun NoticesFeed(
    notices: List<Notice>,
    canDelete: Boolean,
    accent: Color,
    onDelete: (String) -> Unit,
    onOpenComposer: (() -> Unit)?
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (notices.isEmpty()) {
            item {
                EmptySectionCard(
                    icon = Icons.Filled.Campaign,
                    title = "No notices published",
                    subtitle = if (canDelete) "Broadcast circulars, exam updates, or holiday notices to students and faculty."
                    else "Official announcements from Gulab Vishnu Public School will appear here.",
                    accent = accent,
                    actionLabel = if (canDelete) "Publish Notice" else null,
                    onAction = onOpenComposer
                )
            }
        } else {
            items(notices, key = { it.id }) { notice ->
                val priorityColor = when (notice.parsedPriority) {
                    NoticePriority.URGENT -> StatusAbsent
                    NoticePriority.IMPORTANT -> AdminAmber
                    NoticePriority.NORMAL -> StudentCyan
                }
                TechCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (notice.pinned || notice.parsedPriority == NoticePriority.URGENT) {
                        priorityColor.copy(alpha = 0.55f)
                    } else ObsidianBorder,
                    containerColor = ObsidianCard
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (notice.pinned) {
                                Icon(Icons.Filled.PushPin, contentDescription = "Pinned", tint = AdminAmber, modifier = Modifier.size(14.dp))
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = priorityColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, priorityColor.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = notice.parsedPriority.label.uppercase(),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFont,
                                    color = priorityColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${notice.parsedCategory.label} • ${notice.targetAudience}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        if (canDelete) {
                            IconButton(
                                onClick = { onDelete(notice.id) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete notice", tint = TextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(notice.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(notice.body, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoleBadge(role = notice.parsedAuthorRole)
                        Text(
                            text = "${notice.authorName} • ${formatShortTimestamp(notice.createdAtMillis)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThreadsFeed(
    account: SchoolAccount,
    threads: List<MessageThread>,
    accent: Color,
    onSelect: (MessageThread) -> Unit,
    onStartChat: (() -> Unit)?
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (threads.isEmpty()) {
            item {
                EmptySectionCard(
                    icon = Icons.Filled.Forum,
                    title = "No messages yet",
                    subtitle = if (account.parsedRole == UserRole.ADMIN) {
                        "All student–teacher conversations will be monitored here."
                    } else {
                        "Start a direct conversation with a teacher or student."
                    },
                    accent = accent,
                    actionLabel = if (onStartChat != null) "Start Conversation" else null,
                    onAction = onStartChat
                )
            }
        } else {
            items(threads, key = { it.id }) { thread ->
                val counterpart = when (account.parsedRole) {
                    UserRole.STUDENT -> "${thread.teacherName} (${thread.teacherUserId})"
                    UserRole.TEACHER -> "${thread.studentName} (${thread.studentUserId})"
                    UserRole.ADMIN -> "${thread.studentName} ↔ ${thread.teacherName}"
                }
                TechCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (thread.flagged) StatusAbsent.copy(alpha = 0.6f) else ObsidianBorder,
                    containerColor = ObsidianCard,
                    onClick = { onSelect(thread) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(thread.subject, style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (thread.flagged) {
                                Icon(Icons.Filled.Flag, contentDescription = "Flagged", tint = StatusAbsent, modifier = Modifier.size(16.dp))
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (thread.parsedStatus == ThreadStatus.OPEN) StatusPresent.copy(alpha = 0.16f) else StatusLate.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = thread.parsedStatus.label.uppercase(),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (thread.parsedStatus == ThreadStatus.OPEN) StatusPresent else StatusLate
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(counterpart, style = MaterialTheme.typography.labelMedium, color = accent)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${thread.lastSenderName}: ${thread.lastMessagePreview}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Composable
fun ThreadConversationView(
    account: SchoolAccount,
    thread: MessageThread,
    messages: List<ThreadMessage>,
    onBack: () -> Unit,
    onSend: (String, () -> Unit) -> Unit,
    onModerate: (Boolean, ThreadStatus) -> Unit,
    onDelete: () -> Unit
) {
    BackHandler(onBack = onBack)
    val accent = roleAccentColor(account.parsedRole)
    val isAdmin = account.parsedRole == UserRole.ADMIN
    var draft by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = ObsidianCardElevated,
            border = BorderStroke(1.dp, ObsidianBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to messages", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(thread.subject, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        text = "${thread.studentUserId} (${thread.studentName}) ↔ ${thread.teacherUserId} (${thread.teacherName})",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                if (isAdmin) {
                    IconButton(onClick = { onModerate(!thread.flagged, thread.parsedStatus) }) {
                        Icon(
                            Icons.Filled.Flag,
                            contentDescription = "Flag thread",
                            tint = if (thread.flagged) StatusAbsent else TextMuted
                        )
                    }
                    IconButton(onClick = {
                        val next = if (thread.parsedStatus == ThreadStatus.OPEN) ThreadStatus.CLOSED else ThreadStatus.OPEN
                        onModerate(thread.flagged, next)
                    }) {
                        Icon(
                            if (thread.parsedStatus == ThreadStatus.OPEN) Icons.Filled.LockOpen else Icons.Filled.Lock,
                            contentDescription = "Toggle thread lock",
                            tint = AdminViolet
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete conversation", tint = StatusAbsent)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isMine = msg.senderUserId == account.userId
                val bubbleAccent = roleAccentColor(msg.parsedSenderRole)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isMine) bubbleAccent.copy(alpha = 0.16f) else ObsidianCard,
                        border = BorderStroke(1.dp, if (isMine) bubbleAccent.copy(alpha = 0.5f) else ObsidianBorder),
                        modifier = Modifier.fillMaxWidth(0.84f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${msg.senderName} (${msg.senderUserId})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = bubbleAccent
                                )
                                Text(
                                    text = formatShortTimestamp(msg.createdAtMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            Text(msg.body, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }
            }
        }

        if (thread.parsedStatus == ThreadStatus.CLOSED && !isAdmin) {
            Surface(
                color = ObsidianCardElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "This conversation has been closed by the School Admin.",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusLate
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Type your reply...") },
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val toSend = draft
                        if (toSend.isNotBlank()) {
                            onSend(toSend) { draft = "" }
                        }
                    },
                    enabled = draft.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier.height(52.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                }
            }
        }
    }
}

@Composable
fun PublishNoticeDialog(
    accent: Color,
    onDismiss: () -> Unit,
    onPost: (String, String, NoticeCategory, NoticePriority, String, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(NoticeCategory.GENERAL) }
    var priority by remember { mutableStateOf(NoticePriority.IMPORTANT) }
    var audience by remember { mutableStateOf("ALL") }
    var pinned by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = { Text("Publish School Notice", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Notice Headline") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Announcement Details") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = audience,
                    onValueChange = { audience = it },
                    label = { Text("Target (ALL or Class 10-A)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NoticeCategory.entries.forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.label) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NoticePriority.entries.forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p.label) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = pinned, onCheckedChange = { pinned = it })
                    Text("Pin to top of Notice Board", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onPost(title, body, category, priority, audience, pinned) },
                enabled = title.trim().length >= 2 && body.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Text("Publish Notice")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun NewMessageThreadDialog(
    actor: SchoolAccount,
    targets: List<SchoolAccount>,
    accent: Color,
    onDismiss: () -> Unit,
    onStart: (SchoolAccount, String, String) -> Unit
) {
    var selectedTarget by remember(targets) { mutableStateOf(targets.firstOrNull()) }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = {
            Text(
                text = if (actor.parsedRole == UserRole.STUDENT) "Message a Teacher" else "Message a Student",
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (targets.isEmpty()) {
                    Text(
                        text = if (actor.parsedRole == UserRole.STUDENT) {
                            "No teacher accounts have been created yet."
                        } else {
                            "No student accounts have been created yet."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                } else {
                    Text("Select Recipient", style = MaterialTheme.typography.labelMedium, color = accent)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        targets.forEach { person ->
                            FilterChip(
                                selected = selectedTarget?.userId == person.userId,
                                onClick = { selectedTarget = person },
                                label = { Text("${person.fullName} (${person.userId})") }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Topic / Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Message") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val t = selectedTarget
                    if (t != null) onStart(t, subject, message)
                },
                enabled = selectedTarget != null && subject.trim().length >= 2 && message.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Text("Send")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
