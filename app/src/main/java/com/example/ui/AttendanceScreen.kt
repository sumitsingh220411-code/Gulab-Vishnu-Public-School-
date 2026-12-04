package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AcademicYears
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.SchoolAccount
import com.example.data.SubjectAttendanceSummary
import com.example.data.UserRole
import com.example.data.YearlyAttendanceSummary
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusExcused
import com.example.ui.theme.StatusLate
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StudentCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.roleAccentColor
import com.example.viewmodel.SchoolPortalViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StudentMultiYearAttendanceSection(
    student: SchoolAccount,
    records: List<AttendanceRecord>
) {
    var selectedYear by remember { mutableStateOf("ALL") }
    val yearlySummaries = remember(records) {
        SchoolPortalViewModel.computeYearlySummaries(records)
    }
    val filteredRecords = remember(records, selectedYear) {
        if (selectedYear == "ALL") records else records.filter { it.academicYear == selectedYear }
    }
    val subjectSummaries = remember(filteredRecords) {
        SchoolPortalViewModel.computeSubjectSummaries(filteredRecords)
    }
    val present = filteredRecords.count { it.parsedStatus == AttendanceStatus.PRESENT }
    val late = filteredRecords.count { it.parsedStatus == AttendanceStatus.LATE }
    val excused = filteredRecords.count { it.parsedStatus == AttendanceStatus.EXCUSED }
    val absent = filteredRecords.count { it.parsedStatus == AttendanceStatus.ABSENT }
    val total = filteredRecords.size
    val overallPercent = if (total == 0) 0 else (((present + late + excused) * 100.0) / total).toInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Multi-Year Attendance",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = "${student.userId} • Current & Previous 1–3 Academic Years",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Academic Year Switcher (All + Current + Prev 1, 2, 3 Years)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedYear == "ALL",
                    onClick = { selectedYear = "ALL" },
                    label = { Text("All Years (1–3+ Yrs)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudentCyan.copy(alpha = 0.2f),
                        selectedLabelColor = StudentCyan
                    ),
                    modifier = Modifier.testTag("attendance_year_all")
                )
                AcademicYears.ALL_YEARS.forEach { yr ->
                    FilterChip(
                        selected = selectedYear == yr,
                        onClick = { selectedYear = yr },
                        label = { Text(AcademicYears.labelFor(yr)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StudentCyan.copy(alpha = 0.2f),
                            selectedLabelColor = StudentCyan
                        ),
                        modifier = Modifier.testTag("attendance_year_$yr")
                    )
                }
            }
        }

        // Overall KPI Ring Card
        item {
            TechCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = StudentCyan.copy(alpha = 0.45f),
                containerColor = ObsidianCardElevated
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AttendanceRing(
                        percentage = if (total == 0) 0 else overallPercent,
                        size = 86.dp,
                        strokeWidth = 8.dp
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (selectedYear == "ALL") "Cumulative Attendance" else "Session $selectedYear",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (total == 0) "No sessions recorded for this period yet."
                            else "${present + late + excused} attended out of $total sessions",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MiniStatusStat("P", present, StatusPresent)
                            MiniStatusStat("L", late, StatusLate)
                            MiniStatusStat("E", excused, StatusExcused)
                            MiniStatusStat("A", absent, StatusAbsent)
                        }
                    }
                }
            }
        }

        // 3-Year Historical Comparison Chart
        item {
            MultiYearAttendanceChartCard(
                summaries = yearlySummaries,
                selectedYear = selectedYear,
                onSelectYear = { selectedYear = it }
            )
        }

        // Subject-Wise Breakdown
        if (subjectSummaries.isEmpty()) {
            item {
                EmptySectionCard(
                    icon = Icons.Filled.History,
                    title = "No records for ${if (selectedYear == "ALL") "any year" else selectedYear}",
                    subtitle = "Attendance marked by your teachers or school admin for current or previous academic years will appear here immediately.",
                    accent = StudentCyan
                )
            }
        } else {
            item {
                Text(
                    text = "Subject Breakdown (${subjectSummaries.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
            items(subjectSummaries, key = { it.subject }) { summary ->
                SubjectAttendanceCard(summary = summary)
            }
        }
    }
}

@Composable
private fun MultiYearAttendanceChartCard(
    summaries: List<YearlyAttendanceSummary>,
    selectedYear: String,
    onSelectYear: (String) -> Unit
) {
    val chronological = remember(summaries) { summaries.reversed() }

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
            Text(
                text = "3-Year Attendance Trend",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = "2023–2027",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFont,
                color = StudentCyan
            )
        }
        Spacer(Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val barCount = chronological.size
                if (barCount == 0) return@Canvas
                val slotWidth = size.width / barCount
                val barWidth = (slotWidth * 0.44f).coerceAtMost(42.dp.toPx())
                val chartHeight = size.height - 8.dp.toPx()

                // Horizontal 50% & 75% guide lines
                listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
                    val y = chartHeight * (1f - frac)
                    drawLine(
                        color = ObsidianBorder.copy(alpha = 0.65f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }

                chronological.forEachIndexed { idx, summary ->
                    val centerX = slotWidth * idx + slotWidth / 2f
                    val left = centerX - barWidth / 2f
                    // Track
                    drawRoundRect(
                        color = ObsidianCardElevated,
                        topLeft = Offset(left, 0f),
                        size = Size(barWidth, chartHeight),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                    // Filled bar
                    val fillFrac = (summary.percentage / 100f).coerceIn(0f, 1f)
                    if (summary.totalClasses > 0 && fillFrac > 0f) {
                        val barH = (chartHeight * fillFrac).coerceAtLeast(8.dp.toPx())
                        val isSelected = selectedYear == summary.academicYear || selectedYear == "ALL"
                        val barColor = if (isSelected) attendancePercentColor(summary.percentage)
                        else attendancePercentColor(summary.percentage).copy(alpha = 0.4f)
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(left, chartHeight - barH),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            chronological.forEach { summary ->
                val isSelected = selectedYear == summary.academicYear
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = if (summary.totalClasses == 0) "—" else "${summary.percentage}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFont,
                        color = if (summary.totalClasses == 0) TextMuted else attendancePercentColor(summary.percentage),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = summary.academicYear,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFont,
                        color = if (isSelected) StudentCyan else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectAttendanceCard(summary: SubjectAttendanceSummary) {
    var expanded by remember { mutableStateOf(false) }

    TechCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = attendancePercentColor(summary.percentage).copy(alpha = 0.35f),
        containerColor = ObsidianCard,
        onClick = { expanded = !expanded }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                AttendanceRing(
                    percentage = summary.percentage,
                    size = 56.dp,
                    strokeWidth = 5.dp
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = summary.subject,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${summary.attendedCount}/${summary.totalClasses} classes • P:${summary.presentCount} L:${summary.lateCount} A:${summary.absentCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = "Toggle history",
                tint = TextSecondary
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HorizontalDivider(color = ObsidianBorder)
                summary.records.forEach { rec ->
                    val statusColor = attendanceStatusColor(rec.parsedStatus)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${rec.dateLabel} • ${rec.academicYear}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = JetBrainsMonoFont,
                                color = TextPrimary
                            )
                            if (rec.remarks.isNotBlank()) {
                                Text(
                                    text = rec.remarks,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = statusColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = rec.parsedStatus.label.uppercase(),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFont,
                                color = statusColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StaffAttendanceRollCallSection(
    actor: SchoolAccount,
    students: List<SchoolAccount>,
    records: List<AttendanceRecord>,
    onMarkAttendance: (
        student: SchoolAccount,
        subject: String,
        academicYear: String,
        dateLabel: String,
        status: AttendanceStatus,
        remarks: String
    ) -> Unit,
    onDeleteRecord: (String) -> Unit
) {
    val accent = roleAccentColor(actor.parsedRole)
    var selectedYear by remember { mutableStateOf(AcademicYears.CURRENT) }
    var subject by remember { mutableStateOf("Mathematics") }
    var dateLabel by remember {
        mutableStateOf(SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()))
    }
    var searchQuery by remember { mutableStateOf("") }

    val filteredStudents = remember(students, searchQuery) {
        val q = searchQuery.trim()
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
            Column {
                Text(
                    text = "Attendance Roll Call",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = "Select Academic Year (Current or Prev 1–3 Yrs) and tap P / A / L / E",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Session Configuration Card
        item {
            TechCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = accent.copy(alpha = 0.4f),
                containerColor = ObsidianCardElevated
            ) {
                Text("Academic Year", style = MaterialTheme.typography.labelMedium, color = accent)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AcademicYears.ALL_YEARS.forEach { yr ->
                        FilterChip(
                            selected = selectedYear == yr,
                            onClick = { selectedYear = yr },
                            label = { Text(yr, fontFamily = JetBrainsMonoFont) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent.copy(alpha = 0.22f),
                                selectedLabelColor = accent
                            )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = dateLabel,
                        onValueChange = { dateLabel = it },
                        label = { Text("Date") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Filter student by ID (GVPS0001) or name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (filteredStudents.isEmpty()) {
            item {
                EmptySectionCard(
                    icon = Icons.Filled.People,
                    title = "No students found",
                    subtitle = "Add Student IDs (e.g. GVPS0001) in the Student IDs tab before marking attendance.",
                    accent = accent
                )
            }
        } else {
            items(filteredStudents, key = { it.userId }) { student ->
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
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                UserIdChip(userId = student.userId, accent = StudentCyan)
                                Text(
                                    text = student.gradeSection,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = student.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AttendanceStatus.entries.forEach { st ->
                                val stColor = attendanceStatusColor(st)
                                Surface(
                                    onClick = {
                                        if (subject.trim().length >= 2) {
                                            onMarkAttendance(student, subject, selectedYear, dateLabel, st, "")
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = stColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, stColor.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .size(38.dp)
                                        .testTag("mark_${student.userId}_${st.shortCode}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = st.shortCode,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontFamily = JetBrainsMonoFont,
                                            color = stColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (records.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.FactCheck, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Recent Attendance Log (${records.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
            }
            items(records.take(30), key = { it.id }) { rec ->
                val stColor = attendanceStatusColor(rec.parsedStatus)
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
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                UserIdChip(userId = rec.studentUserId, accent = StudentCyan)
                                Text(rec.studentName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            }
                            Text(
                                text = "${rec.subject} • ${rec.dateLabel} • ${rec.academicYear}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = stColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, stColor.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = rec.parsedStatus.label,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = stColor
                                )
                            }
                            if (actor.parsedRole != UserRole.STUDENT) {
                                IconButton(onClick = { onDeleteRecord(rec.id) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete record", tint = TextMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatusStat(code: String, count: Int, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Text(
            text = "$code:$count",
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = JetBrainsMonoFont,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}
