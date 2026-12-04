package com.example.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.NoticePriority
import com.example.data.UserRole
import com.example.notifications.DeadlineNotificationHelper
import com.example.ui.theme.GvpsTechTheme
import com.example.viewmodel.SchoolPortalViewModel

@Composable
fun MainPortalScreen(viewModel: SchoolPortalViewModel) {
    val context = LocalContext.current
    val hasAdmin by viewModel.hasAdmin.collectAsStateWithLifecycle()
    val schoolProfile by viewModel.schoolProfile.collectAsStateWithLifecycle()
    val activeAccount by viewModel.activeAccount.collectAsStateWithLifecycle()
    val allAccounts by viewModel.allAccounts.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val teachers by viewModel.teachers.collectAsStateWithLifecycle()
    val schedules by viewModel.schedules.collectAsStateWithLifecycle()
    val assignments by viewModel.assignments.collectAsStateWithLifecycle()
    val progressMap by viewModel.progressMap.collectAsStateWithLifecycle()
    val attendanceRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val notices by viewModel.notices.collectAsStateWithLifecycle()
    val threads by viewModel.threads.collectAsStateWithLifecycle()
    val selectedThreadId by viewModel.selectedThreadId.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val authLoading by viewModel.authLoading.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val issuedSlip by viewModel.issuedSlip.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var lastAlertedNoticeId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    LaunchedEffect(notices, activeAccount?.notificationsEnabled) {
        val account = activeAccount ?: return@LaunchedEffect
        if (!account.notificationsEnabled) return@LaunchedEffect
        val urgent = notices.firstOrNull { it.parsedPriority == NoticePriority.URGENT }
        if (urgent != null && urgent.id != lastAlertedNoticeId) {
            lastAlertedNoticeId = urgent.id
            DeadlineNotificationHelper.showNotification(
                context = context,
                notificationId = urgent.id.hashCode() and 0x7FFFFFFF,
                title = "Urgent GVPS Notice: ${urgent.title}",
                body = urgent.body
            )
        }
    }

    GvpsTechTheme(accentRole = activeAccount?.parsedRole) {
        val account = activeAccount
        if (account == null) {
            AuthEntryScreen(
                hasAdmin = hasAdmin,
                schoolProfile = schoolProfile,
                loading = authLoading,
                errorMessage = authError,
                onClearError = viewModel::clearAuthError,
                onClaimInitialAdmin = viewModel::claimInitialAdmin,
                onLogin = viewModel::login
            )
        } else {
            when (account.parsedRole) {
                UserRole.STUDENT -> StudentPortalScreen(
                    student = account,
                    schoolProfile = schoolProfile,
                    schedules = schedules,
                    assignments = assignments,
                    progressMap = progressMap,
                    attendanceRecords = attendanceRecords,
                    notices = notices,
                    threads = threads,
                    teachers = teachers,
                    selectedThreadId = selectedThreadId,
                    activeMessages = activeMessages,
                    snackbarHostState = snackbarHostState,
                    onToggleNotifications = viewModel::toggleNotifications,
                    onUpdateProgress = viewModel::updateAssignmentProgress,
                    onSelectThread = viewModel::selectThread,
                    onStartThread = viewModel::startThread,
                    onSendMessage = viewModel::sendMessage,
                    onShowMessage = viewModel::showMessage,
                    onSignOut = viewModel::signOut
                )

                UserRole.TEACHER -> TeacherPortalScreen(
                    teacher = account,
                    schoolProfile = schoolProfile,
                    students = students,
                    schedules = schedules,
                    assignments = assignments,
                    attendanceRecords = attendanceRecords,
                    notices = notices,
                    threads = threads,
                    selectedThreadId = selectedThreadId,
                    activeMessages = activeMessages,
                    snackbarHostState = snackbarHostState,
                    suggestNextStudentId = { viewModel.suggestedNextId(UserRole.STUDENT) },
                    onCreateStudent = { id, name, section, password, onDone ->
                        viewModel.createAccount(
                            rawUserId = id,
                            fullName = name,
                            targetRole = UserRole.STUDENT,
                            gradeSection = section,
                            department = "",
                            rawPassword = password,
                            onCreated = onDone
                        )
                    },
                    onResetStudentPassword = viewModel::resetPassword,
                    onAddSchedule = viewModel::addSchedule,
                    onDeleteSchedule = viewModel::deleteSchedule,
                    onAddAssignment = viewModel::addAssignment,
                    onDeleteAssignment = viewModel::deleteAssignment,
                    onMarkAttendance = viewModel::recordAttendance,
                    onDeleteAttendance = viewModel::deleteAttendance,
                    onPostNotice = viewModel::postNotice,
                    onDeleteNotice = viewModel::deleteNotice,
                    onSelectThread = viewModel::selectThread,
                    onStartThread = viewModel::startThread,
                    onSendMessage = viewModel::sendMessage,
                    onShowMessage = viewModel::showMessage,
                    onSignOut = viewModel::signOut
                )

                UserRole.ADMIN -> AdminPortalScreen(
                    admin = account,
                    schoolProfile = schoolProfile,
                    allAccounts = allAccounts,
                    students = students,
                    schedules = schedules,
                    assignments = assignments,
                    attendanceRecords = attendanceRecords,
                    notices = notices,
                    threads = threads,
                    selectedThreadId = selectedThreadId,
                    activeMessages = activeMessages,
                    snackbarHostState = snackbarHostState,
                    suggestNextId = viewModel::suggestedNextId,
                    onCreateAccount = viewModel::createAccount,
                    onResetPassword = viewModel::resetPassword,
                    onToggleAccountActive = viewModel::toggleAccountActive,
                    onRemoveAccount = viewModel::removeAccount,
                    onSaveBranding = viewModel::saveBranding,
                    onAddSchedule = viewModel::addSchedule,
                    onDeleteSchedule = viewModel::deleteSchedule,
                    onAddAssignment = viewModel::addAssignment,
                    onDeleteAssignment = viewModel::deleteAssignment,
                    onMarkAttendance = viewModel::recordAttendance,
                    onDeleteAttendance = viewModel::deleteAttendance,
                    onPostNotice = viewModel::postNotice,
                    onDeleteNotice = viewModel::deleteNotice,
                    onSelectThread = viewModel::selectThread,
                    onSendMessage = viewModel::sendMessage,
                    onModerateThread = viewModel::moderateThread,
                    onDeleteThread = viewModel::deleteThread,
                    onShowMessage = viewModel::showMessage,
                    onSignOut = viewModel::signOut
                )
            }
        }

        issuedSlip?.let { slip ->
            IssuedCredentialSlipDialog(
                slip = slip,
                onDismiss = viewModel::dismissIssuedSlip,
                onCopied = {
                    viewModel.showMessage("Copied login credentials for ${slip.userId}.")
                    viewModel.dismissIssuedSlip()
                }
            )
        }
    }
}
