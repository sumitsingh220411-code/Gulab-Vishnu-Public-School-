package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.PersonAdd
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttendanceStatus
import com.example.data.PasswordSecurity
import com.example.data.SchoolAccount
import com.example.data.UserRole
import com.example.ui.theme.AdminAmber
import com.example.ui.theme.AdminViolet
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusAbsentContainer
import com.example.ui.theme.StatusExcused
import com.example.ui.theme.StatusLate
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StudentCyan
import com.example.ui.theme.TeacherEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.roleAccentColor
import com.example.ui.theme.roleContainerColor
import com.example.viewmodel.IssuedCredentialSlip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Modifier.techGridBackground(accentColor: Color): Modifier = this.drawBehind {
    drawRect(color = ObsidianCanvas)
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.16f),
                accentColor.copy(alpha = 0.04f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.5f, 0f),
            radius = size.maxDimension * 0.72f
        )
    )
    val gridStep = 28.dp.toPx()
    val lineColor = Color.White.copy(alpha = 0.03f)
    var x = 0f
    while (x <= size.width) {
        drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += gridStep
    }
    var y = 0f
    while (y <= size.height) {
        drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += gridStep
    }
}

@Composable
fun TechCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ObsidianBorder,
    containerColor: Color = ObsidianCard,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    } else {
        modifier
    }
    Surface(
        modifier = cardModifier,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun GvpsLogoBadge(
    size: Dp = 52.dp,
    ringColor: Color = StudentCyan,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White)
            .border(2.dp, ringColor.copy(alpha = 0.85f), CircleShape)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_gvps_logo),
            contentDescription = "Gulab Vishnu Public School Logo",
            modifier = Modifier
                .size(size - 4.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun RoleBadge(
    role: UserRole,
    modifier: Modifier = Modifier
) {
    val accent = roleAccentColor(role)
    val bg = roleContainerColor(role)
    val icon = when (role) {
        UserRole.STUDENT -> Icons.Filled.School
        UserRole.TEACHER -> Icons.Filled.Badge
        UserRole.ADMIN -> Icons.Filled.AdminPanelSettings
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = role.label,
                tint = accent,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = role.label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun UserIdChip(
    userId: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Text(
            text = userId,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelMedium,
            fontFamily = JetBrainsMonoFont,
            color = accent,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun AttendanceRing(
    percentage: Int,
    size: Dp = 74.dp,
    strokeWidth: Dp = 7.dp,
    accentColor: Color = attendancePercentColor(percentage),
    modifier: Modifier = Modifier
) {
    val clamped = percentage.coerceIn(0, 100)
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = ObsidianBorder,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = accentColor,
                startAngle = -90f,
                sweepAngle = 360f * (clamped / 100f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$clamped%",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = JetBrainsMonoFont,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun MetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    TechCard(
        modifier = modifier,
        borderColor = accent.copy(alpha = 0.3f),
        containerColor = ObsidianCard
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = JetBrainsMonoFont,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EmptySectionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color = StudentCyan,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    TechCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = ObsidianBorder,
        containerColor = ObsidianCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier
                        .padding(14.dp)
                        .size(26.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onAction,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
                ) {
                    Text(actionLabel, color = accent)
                }
            }
        }
    }
}

@Composable
fun ErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = StatusAbsentContainer,
        border = BorderStroke(1.dp, StatusAbsent.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = "Error",
                tint = StatusAbsent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFFFD9E0)
            )
        }
    }
}

@Composable
fun IssuedCredentialSlipDialog(
    slip: IssuedCredentialSlip,
    onDismiss: () -> Unit,
    onCopied: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val accent = roleAccentColor(slip.role)
    val shareText = buildString {
        appendLine("Gulab Vishnu Public School — Portal Login")
        appendLine("Name: ${slip.fullName}")
        appendLine("Role: ${slip.role.label} (${slip.gradeSection})")
        appendLine("User ID: ${slip.userId}")
        appendLine("Password: ${slip.password}")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        icon = {
            GvpsLogoBadge(size = 54.dp, ringColor = accent)
        },
        title = {
            Text(
                text = if (slip.isPasswordReset) "Password Reset Complete" else "GVPS Credentials Issued",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Share these credentials directly with ${slip.fullName}. For security, the plaintext password is shown once now.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianCanvas,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ROLE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            RoleBadge(role = slip.role)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("USER ID", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(
                                text = slip.userId,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = JetBrainsMonoFont,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("PASSWORD", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(
                                text = slip.password,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = JetBrainsMonoFont,
                                color = AdminAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("CLASS / UNIT", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(
                                text = slip.gradeSection,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    clipboard.setText(AnnotatedString(shareText))
                    onCopied()
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.testTag("copy_credentials_button")
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Copy Slip")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = TextSecondary)
            }
        }
    )
}

@Composable
fun CreateAccountDialog(
    allowAllRoles: Boolean,
    suggestNextId: (UserRole) -> String,
    onDismiss: () -> Unit,
    onCreate: (
        userId: String,
        fullName: String,
        role: UserRole,
        gradeSection: String,
        department: String,
        password: String
    ) -> Unit
) {
    var selectedRole by remember { mutableStateOf(UserRole.STUDENT) }
    var userId by remember { mutableStateOf(suggestNextId(UserRole.STUDENT)) }
    var fullName by remember { mutableStateOf("") }
    var gradeSection by remember { mutableStateOf("Class 10-A") }
    var department by remember { mutableStateOf("Science") }
    var password by remember { mutableStateOf(PasswordSecurity.generateTemporaryPassword(8)) }
    var showPassword by remember { mutableStateOf(true) }

    val accent = roleAccentColor(selectedRole)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        icon = {
            Icon(
                imageVector = Icons.Outlined.PersonAdd,
                contentDescription = null,
                tint = accent
            )
        },
        title = {
            Text(
                text = if (allowAllRoles) "Create GVPS User ID" else "Add Student ID (GVPS)",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (allowAllRoles) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        UserRole.entries.forEach { role ->
                            val rAccent = roleAccentColor(role)
                            FilterChip(
                                selected = selectedRole == role,
                                onClick = {
                                    selectedRole = role
                                    userId = suggestNextId(role)
                                    gradeSection = when (role) {
                                        UserRole.STUDENT -> "Class 10-A"
                                        UserRole.TEACHER -> "Senior Wing"
                                        UserRole.ADMIN -> "Administration"
                                    }
                                },
                                label = {
                                    Text(
                                        when (role) {
                                            UserRole.STUDENT -> "Student"
                                            UserRole.TEACHER -> "Teacher"
                                            UserRole.ADMIN -> "Admin"
                                        },
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = rAccent.copy(alpha = 0.2f),
                                    selectedLabelColor = rAccent
                                )
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Issue a new Student User ID (e.g. GVPS0001) and login password.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                OutlinedTextField(
                    value = userId,
                    onValueChange = { userId = it.uppercase() },
                    label = { Text("User ID (e.g. GVPS0001)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_user_id_input")
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_full_name_input")
                )

                OutlinedTextField(
                    value = gradeSection,
                    onValueChange = { gradeSection = it },
                    label = {
                        Text(if (selectedRole == UserRole.STUDENT) "Class & Section (e.g. Class 10-A)" else "Wing / Office")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (selectedRole != UserRole.STUDENT) {
                    OutlinedTextField(
                        value = department,
                        onValueChange = { department = it },
                        label = { Text("Subject / Department") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Login Password") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        Row {
                            IconButton(onClick = {
                                password = PasswordSecurity.generateTemporaryPassword(8)
                            }) {
                                Icon(Icons.Filled.Casino, contentDescription = "Generate password", tint = accent)
                            }
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = "Toggle password"
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_password_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(userId, fullName, selectedRole, gradeSection, department, password)
                },
                enabled = userId.trim().length >= 3 && fullName.trim().length >= 2 && password.trim().length >= 4,
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.testTag("confirm_create_account_button")
            ) {
                Text("Create ID")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun ResetPasswordDialog(
    target: SchoolAccount,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var newPassword by remember { mutableStateOf(PasswordSecurity.generateTemporaryPassword(8)) }
    val accent = roleAccentColor(target.parsedRole)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        icon = { Icon(Icons.Filled.Key, contentDescription = null, tint = AdminAmber) },
        title = { Text("Reset Password • ${target.userId}", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Set a new password for ${target.fullName} (${target.parsedRole.label}).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("New Password") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = {
                            newPassword = PasswordSecurity.generateTemporaryPassword(8)
                        }) {
                            Icon(Icons.Filled.Casino, contentDescription = "Randomize", tint = accent)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(newPassword) },
                enabled = newPassword.trim().length >= 4,
                colors = ButtonDefaults.buttonColors(containerColor = AdminAmber, contentColor = ObsidianCanvas)
            ) {
                Text("Update Password")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

fun attendanceStatusColor(status: AttendanceStatus): Color = when (status) {
    AttendanceStatus.PRESENT -> StatusPresent
    AttendanceStatus.LATE -> StatusLate
    AttendanceStatus.EXCUSED -> StatusExcused
    AttendanceStatus.ABSENT -> StatusAbsent
}

fun attendancePercentColor(percentage: Int): Color = when {
    percentage >= 85 -> StatusPresent
    percentage >= 75 -> StudentCyan
    percentage >= 60 -> StatusLate
    else -> StatusAbsent
}

fun formatDayOfWeek(day: Int): String = when (day) {
    1 -> "Mon"
    2 -> "Tue"
    3 -> "Wed"
    4 -> "Thu"
    5 -> "Fri"
    6 -> "Sat"
    7 -> "Sun"
    else -> "Mon"
}

fun formatShortTimestamp(millis: Long): String {
    return SimpleDateFormat("dd MMM • hh:mm a", Locale.getDefault()).format(Date(millis))
}
