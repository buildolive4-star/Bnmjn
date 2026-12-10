package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExamStatus
import com.example.data.Examination
import com.example.ui.SmartCampusUiState
import com.example.ui.components.EmptyCampusStateCard
import com.example.ui.components.Glass3DCard
import com.example.ui.components.IntegratedWebViewerDialog
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.LocalCampusColors

@Composable
fun ExaminationsScreen(
    state: SmartCampusUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCampusColors.current
    var filterStatus by rememberSaveable { mutableStateOf<String?>(null) }
    var activeExamPortal by remember { mutableStateOf<Examination?>(null) }

    activeExamPortal?.let { exam ->
        IntegratedWebViewerDialog(
            title = exam.title,
            subtitle = "${exam.subjectName} • ${exam.durationMinutes} min Exam Portal",
            url = exam.examUrl,
            allowDownload = false,
            examDurationMinutes = exam.durationMinutes.toInt(),
            onDismiss = { activeExamPortal = null }
        )
    }

    val filteredExams = remember(state.exams, filterStatus) {
        val list = if (filterStatus == null) state.exams else state.exams.filter { it.status.equals(filterStatus, ignoreCase = true) }
        list.sortedBy {
            when (it.statusEnum) {
                ExamStatus.ACTIVE -> 0
                ExamStatus.UPCOMING -> 1
                ExamStatus.COMPLETED -> 2
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("examinations_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("exams_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.neonCyan
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NEET Test Series",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${state.upcomingExamsCount} active/upcoming • ${state.completedExamsCount} completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.electricBlue
                    )
                }
            }
        }

        // Filter Chips: All, Active, Upcoming, Completed
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterPillChip(
                    label = "All Exams (${state.exams.size})",
                    selected = filterStatus == null,
                    accent = colors.neonCyan,
                    onClick = { filterStatus = null }
                )
                ExamStatus.entries.forEach { st ->
                    FilterPillChip(
                        label = st.label,
                        selected = filterStatus == st.name,
                        accent = examStatusColor(st),
                        onClick = { filterStatus = st.name }
                    )
                }
            }
        }

        if (filteredExams.isEmpty()) {
            item {
                EmptyCampusStateCard(
                    icon = Icons.Default.Quiz,
                    title = "No Examinations Scheduled",
                    subtitle = "Exam schedules, instructions, and live exam links published by teachers will appear here.",
                    accentColor = colors.neonViolet
                )
            }
        } else {
            items(filteredExams, key = { it.id }) { exam ->
                val accent = examStatusColor(exam.statusEnum)
                Glass3DCard(
                    modifier = Modifier.testTag("exam_card_${exam.id}"),
                    accentColor = accent,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = exam.subjectName.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.neonCyan
                        )
                        NeonStatusPill(
                            label = if (exam.statusEnum == ExamStatus.ACTIVE) "● LIVE ACTIVE" else exam.statusEnum.label.uppercase(),
                            color = accent
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = exam.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ExamMetaChip(Icons.Default.CalendarToday, exam.dateLabel, colors.neonCyan)
                        ExamMetaChip(Icons.Default.AccessTime, exam.startTimeLabel, colors.amber)
                        ExamMetaChip(Icons.Default.Timer, "${exam.durationMinutes}m", colors.neonViolet)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Instructions: ${exam.instructions}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Examiner: ${exam.teacherName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                    if (exam.statusEnum != ExamStatus.COMPLETED && exam.examUrl.isNotBlank()) {
                        Spacer(Modifier.height(14.dp))
                        NeonGlowButton(
                            text = if (exam.statusEnum == ExamStatus.ACTIVE) stringResource(id = R.string.start_exam_cta) else "OPEN EXAM PORTAL",
                            icon = Icons.Default.PlayArrow,
                            startColor = if (exam.statusEnum == ExamStatus.ACTIVE) colors.emerald else colors.electricBlue,
                            endColor = if (exam.statusEnum == ExamStatus.ACTIVE) colors.emerald else colors.electricBlue,
                            onClick = { activeExamPortal = exam },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_exam_button_${exam.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamMetaChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun examStatusColor(status: ExamStatus): Color {
    val colors = LocalCampusColors.current
    return when (status) {
        ExamStatus.ACTIVE -> colors.emerald
        ExamStatus.UPCOMING -> colors.amber
        ExamStatus.COMPLETED -> colors.neonViolet
    }
}
