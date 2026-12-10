package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.ui.SmartCampusUiState
import com.example.ui.components.AnimatedCircularProgressRing
import com.example.ui.components.EmptyCampusStateCard
import com.example.ui.components.Glass3DCard
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCampusColors
import kotlin.math.roundToInt

@Composable
fun AttendanceScreen(
    state: SmartCampusUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCampusColors.current
    val summary = state.attendanceSummary
    val recordByDay = remember(state.attendance) {
        state.attendance.associateBy { it.dayOfMonth.toInt() }
    }
    var selectedRecord by remember { mutableStateOf<AttendanceRecord?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("attendance_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with Read-Only Indicator
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("attendance_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.neonCyan
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Attendance Tracker",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Read only",
                                tint = colors.amber,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(id = R.string.read_only_teacher_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.amber
                            )
                        }
                    }
                }
            }
        }

        // Animated Circular Attendance Chart + 3 Core Counters
        item {
            Glass3DCard(
                accentColor = colors.emerald,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedCircularProgressRing(
                        progress = summary.percentage / 100f,
                        centerLabel = "${summary.percentage.roundToInt()}%",
                        subtitle = "ATTENDANCE",
                        size = 114.dp,
                        strokeWidth = 11.dp,
                        startColor = colors.emerald,
                        endColor = colors.neonCyan
                    )
                    Spacer(Modifier.width(18.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AttendanceMetricRow("Total Working Days", "${summary.totalWorkingDays}", colors.neonCyan)
                        AttendanceMetricRow("Present Days", "${summary.presentDays}", colors.emerald)
                        AttendanceMetricRow("Absent Days", "${summary.absentDays}", colors.crimson)
                        AttendanceMetricRow("Holidays", "${summary.holidayDays}", colors.holidaySlate)
                    }
                }
            }
        }

        // Monthly Calendar Grid View
        item {
            Glass3DCard(
                accentColor = colors.electricBlue,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MONTHLY ATTENDANCE",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.neonCyan
                    )
                    NeonStatusPill(
                        label = state.attendance.firstOrNull()?.monthKey ?: "2026-12",
                        color = colors.electricBlue
                    )
                }
                Spacer(Modifier.height(12.dp))

                // Legend Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CalendarLegendDot("Present", colors.emerald)
                    CalendarLegendDot("Absent", colors.crimson)
                    CalendarLegendDot("Holiday", colors.holidaySlate)
                    CalendarLegendDot("Pending", colors.amber)
                }
                Spacer(Modifier.height(14.dp))

                // Day-of-week header
                val weekDays = listOf("S", "M", "T", "W", "T", "F", "S")
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekDays.forEach { d ->
                        Text(
                            text = d,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))

                // 31-day calendar grid (5 rows x 7 cols)
                val totalCells = 35
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (row in 0 until 5) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (col in 0 until 7) {
                                val dayNum = row * 7 + col + 1
                                if (dayNum <= 31) {
                                    val rec = recordByDay[dayNum]
                                    val dayColor = when (rec?.statusEnum) {
                                        AttendanceStatus.PRESENT -> colors.emerald
                                        AttendanceStatus.ABSENT -> colors.crimson
                                        AttendanceStatus.HOLIDAY -> colors.holidaySlate
                                        AttendanceStatus.NOT_UPDATED -> colors.amber
                                        null -> colors.borderSubtle
                                    }
                                    val isSelected = selectedRecord?.dayOfMonth?.toInt() == dayNum
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (rec != null) dayColor.copy(alpha = 0.14f)
                                                else colors.glassHighlight
                                            )
                                            .border(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) colors.electricBlue else dayColor.copy(alpha = if (rec != null) 0.45f else 0.4f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable(enabled = rec != null) { selectedRecord = rec },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (rec != null) MaterialTheme.colorScheme.onSurface else colors.textMuted
                                            )
                                            if (rec != null) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(dayColor)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Selected Day Detail Card
                selectedRecord?.let { rec ->
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.deepBackground.copy(alpha = 0.75f))
                            .border(1.dp, colors.borderSubtle, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Date: ${rec.dateIso}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                NeonStatusPill(
                                    label = rec.statusEnum.label,
                                    color = when (rec.statusEnum) {
                                        AttendanceStatus.PRESENT -> colors.emerald
                                        AttendanceStatus.ABSENT -> colors.crimson
                                        AttendanceStatus.HOLIDAY -> colors.holidaySlate
                                        AttendanceStatus.NOT_UPDATED -> colors.amber
                                    }
                                )
                            }
                            if (rec.subjectName.isNotBlank()) {
                                Text(
                                    text = "Subject: ${rec.subjectName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.neonCyan
                                )
                            }
                            Text(
                                text = "Marked by: ${rec.markedBy}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Subject-Wise Attendance Breakdown
        if (summary.subjectWisePercentages.isNotEmpty()) {
            item {
                Text(
                    text = "SUBJECT-WISE ATTENDANCE",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.neonCyan
                )
            }
            item {
                Glass3DCard(
                    accentColor = colors.neonCyan,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        summary.subjectWisePercentages.forEach { (subjectName, pair) ->
                            val (present, total) = pair
                            val pct = if (total > 0) (present * 100f / total) else 0f
                            val barColor = if (pct >= 75f) colors.emerald else colors.crimson
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = subjectName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${pct.roundToInt()}% ($present/$total)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = barColor
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { (pct / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = barColor,
                                    trackColor = colors.borderSubtle
                                )
                            }
                        }
                    }
                }
            }
        } else if (state.attendance.isEmpty()) {
            item {
                EmptyCampusStateCard(
                    icon = Icons.Default.CalendarMonth,
                    title = "No Attendance Marked Yet",
                    subtitle = "Once your teachers mark daily or subject-wise attendance in the Teacher Panel, your calendar and chart update automatically.",
                    accentColor = colors.emerald
                )
            }
        }
    }
}

@Composable
private fun AttendanceMetricRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = color
            )
        )
    }
}

@Composable
private fun CalendarLegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
