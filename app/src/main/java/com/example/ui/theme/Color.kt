package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.UserRole

// Deep Obsidian Tech Surfaces
val ObsidianCanvas = Color(0xFF090E17)
val ObsidianSurface = Color(0xFF0E1523)
val ObsidianCard = Color(0xFF131D2F)
val ObsidianCardElevated = Color(0xFF1A273E)
val ObsidianInput = Color(0xFF101929)
val ObsidianBorder = Color(0xFF243552)
val ObsidianBorderBright = Color(0xFF334B73)

// High-Contrast Text Tokens
val TextPrimary = Color(0xFFF1F5FF)
val TextSecondary = Color(0xFF9EB0CE)
val TextMuted = Color(0xFF6B7E9E)

// Role Signature Accents
val StudentCyan = Color(0xFF00D4FF)
val StudentCyanContainer = Color(0xFF082D3E)
val StudentOnCyan = Color(0xFF001C26)

val TeacherEmerald = Color(0xFF10B981)
val TeacherEmeraldContainer = Color(0xFF072D22)
val TeacherOnEmerald = Color(0xFF002116)

val AdminViolet = Color(0xFF8B5CF6)
val AdminVioletContainer = Color(0xFF231545)
val AdminOnViolet = Color(0xFF160738)
val AdminAmber = Color(0xFFF59E0B)
val AdminAmberContainer = Color(0xFF362506)

// Semantic Status & Attendance Accents
val StatusPresent = Color(0xFF10B981)
val StatusLate = Color(0xFFF59E0B)
val StatusExcused = Color(0xFF38BDF8)
val StatusAbsent = Color(0xFFF43F5E)
val StatusAbsentContainer = Color(0xFF3C0E1A)

fun roleAccentColor(role: UserRole): Color = when (role) {
    UserRole.STUDENT -> StudentCyan
    UserRole.TEACHER -> TeacherEmerald
    UserRole.ADMIN -> AdminViolet
}

fun roleContainerColor(role: UserRole): Color = when (role) {
    UserRole.STUDENT -> StudentCyanContainer
    UserRole.TEACHER -> TeacherEmeraldContainer
    UserRole.ADMIN -> AdminVioletContainer
}

fun roleOnAccentColor(role: UserRole): Color = when (role) {
    UserRole.STUDENT -> StudentOnCyan
    UserRole.TEACHER -> TeacherOnEmerald
    UserRole.ADMIN -> Color.White
}
