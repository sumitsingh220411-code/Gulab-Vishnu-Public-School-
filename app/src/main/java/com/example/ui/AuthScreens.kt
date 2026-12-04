package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.SchoolProfile
import com.example.ui.theme.AdminViolet
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.StudentCyan
import com.example.ui.theme.StudentOnCyan
import com.example.ui.theme.TeacherEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AuthEntryScreen(
    hasAdmin: Boolean?,
    schoolProfile: SchoolProfile,
    loading: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onClaimInitialAdmin: (userId: String, fullName: String, password: String) -> Unit,
    onLogin: (userId: String, password: String) -> Unit
) {
    val accent = if (hasAdmin == false) AdminViolet else StudentCyan

    Box(
        modifier = Modifier
            .fillMaxSize()
            .techGridBackground(accent)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        if (hasAdmin == null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GvpsLogoBadge(size = 84.dp, ringColor = StudentCyan)
                CircularProgressIndicator(color = StudentCyan, strokeWidth = 3.dp)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Header Emblem & School Identity
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (hasAdmin) "GVPS SECURE ID ACCESS" else "FIRST-RUN ADMIN INITIALIZATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                }

                GvpsLogoBadge(size = 104.dp, ringColor = accent)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = schoolProfile.schoolName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = schoolProfile.motto,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    ErrorBanner(message = errorMessage)
                }

                if (!hasAdmin) {
                    FirstRunAdminSetupCard(
                        loading = loading,
                        onClearError = onClearError,
                        onSubmit = onClaimInitialAdmin
                    )
                } else {
                    UserIdLoginCard(
                        loading = loading,
                        onClearError = onClearError,
                        onLogin = onLogin
                    )
                }

                // 3 Distinct Role Interface Preview Strip
                RoleTiersStrip()
            }
        }
    }
}

@Composable
private fun FirstRunAdminSetupCard(
    loading: Boolean,
    onClearError: () -> Unit,
    onSubmit: (userId: String, fullName: String, password: String) -> Unit
) {
    var adminId by remember { mutableStateOf("GVPSADM01") }
    var fullName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var localMismatch by remember { mutableStateOf<String?>(null) }

    TechCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = AdminViolet.copy(alpha = 0.55f),
        containerColor = ObsidianCardElevated
    ) {
        Text(
            text = "Create School Admin Account",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Set up the master Administrator ID and password. After signing in, you can create Student IDs (GVPS0001) and Teacher IDs (GVPST001).",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = adminId,
            onValueChange = {
                adminId = it.uppercase()
                onClearError()
            },
            label = { Text("Admin User ID") },
            leadingIcon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = AdminViolet) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("setup_admin_id_input")
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = fullName,
            onValueChange = {
                fullName = it
                onClearError()
            },
            label = { Text("Principal / Admin Full Name") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = AdminViolet) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("setup_admin_name_input")
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                localMismatch = null
                onClearError()
            },
            label = { Text("Choose Admin Password (min 4 chars)") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = AdminViolet) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = "Toggle password"
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("setup_admin_password_input")
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                localMismatch = null
            },
            label = { Text("Confirm Password") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = AdminViolet) },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("setup_admin_confirm_input")
        )

        if (localMismatch != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = localMismatch!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                if (password.trim() != confirmPassword.trim()) {
                    localMismatch = "Passwords do not match."
                } else {
                    onSubmit(adminId, fullName, password)
                }
            },
            enabled = !loading && adminId.trim().length >= 3 && fullName.trim().length >= 2 && password.trim().length >= 4,
            colors = ButtonDefaults.buttonColors(containerColor = AdminViolet, contentColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("setup_admin_submit_button")
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text("Initialize School Admin", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun UserIdLoginCard(
    loading: Boolean,
    onClearError: () -> Unit,
    onLogin: (userId: String, password: String) -> Unit
) {
    var userId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val submit = {
        if (!loading && userId.isNotBlank() && password.isNotBlank()) {
            onLogin(userId, password)
        }
    }

    TechCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = StudentCyan.copy(alpha = 0.45f),
        containerColor = ObsidianCardElevated
    ) {
        Text(
            text = "Sign In with School User ID",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Enter the personal User ID and password issued by your school Admin or Teacher.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = userId,
            onValueChange = {
                userId = it.uppercase()
                onClearError()
            },
            label = { Text("School User ID (e.g. GVPS0001)") },
            leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null, tint = StudentCyan) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_user_id_input")
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                onClearError()
            },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = StudentCyan) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = "Toggle password"
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_password_input")
        )

        Spacer(Modifier.height(18.dp))
        Button(
            onClick = submit,
            enabled = !loading && userId.isNotBlank() && password.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = StudentCyan, contentColor = StudentOnCyan),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("login_submit_button")
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ObsidianCanvas, strokeWidth = 2.dp)
            } else {
                Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Access GVPS Portal", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RoleTiersStrip() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RoleTierMiniCard(
            title = "Student",
            code = "GVPS0001",
            icon = Icons.Filled.School,
            accent = StudentCyan,
            modifier = Modifier.weight(1f)
        )
        RoleTierMiniCard(
            title = "Teacher",
            code = "GVPST001",
            icon = Icons.Filled.Badge,
            accent = TeacherEmerald,
            modifier = Modifier.weight(1f)
        )
        RoleTierMiniCard(
            title = "Admin",
            code = "GVPSADM01",
            icon = Icons.Filled.AdminPanelSettings,
            accent = AdminViolet,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RoleTierMiniCard(
    title: String,
    code: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            Text(
                text = code,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFont,
                color = TextMuted
            )
        }
    }
}
