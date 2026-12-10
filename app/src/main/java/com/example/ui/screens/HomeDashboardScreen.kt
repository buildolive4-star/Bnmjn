package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.VideoLecture
import com.example.ui.SmartCampusUiState
import com.example.ui.components.AnimatedCircularProgressRing
import com.example.ui.components.Glass3DCard
import com.example.ui.components.Icon3DBadge
import com.example.ui.components.NeonStatusPill
import com.example.ui.components.ShimmerSkeletonCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCampusColors
import kotlin.math.roundToInt

@Composable
fun HomeDashboardScreen(
    state: SmartCampusUiState,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCampusColors.current
    val studentName = state.profile?.displayName?.ifBlank { "Aarav Sharma" } ?: "Aarav Sharma"
    val firstName = studentName.substringBefore(" ")
    val initials = studentName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("")
    val activeExam = state.exams.firstOrNull { it.status.equals("ACTIVE", ignoreCase = true) }
    val projectedNeetScore = ((state.resultsSummary.averagePercent / 100f) * 720f).roundToInt().coerceIn(0, 720)

    Column(modifier = modifier.fillMaxSize()) {
        // PW-Style Clean White Top App Bar with Batch Selector Pill
        Surface(
            color = colors.navySurface,
            shadowElevation = 1.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Batch Selector Pill (Signature PW pattern)
                    Surface(
                        modifier = Modifier
                            .clickable { onNavigate("profile") }
                            .testTag("home_batch_selector"),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.glassHighlight,
                        border = BorderStroke(1.dp, colors.borderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.electricBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.School,
                                    contentDescription = "Batch",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "NEET UG 2026",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = state.profile?.semester ?: "Class 12 • Target Batch",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "View batch profile",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    // Study Streak Chip
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.amber.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Study streak",
                                tint = colors.amber,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "12d",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.amber
                                )
                            )
                        }
                    }

                    Spacer(Modifier.width(6.dp))

                    // Notifications Icon Button
                    Box(contentAlignment = Alignment.TopEnd) {
                        IconButton(
                            onClick = { onNavigate("notifications") },
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("home_notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (state.unreadNotificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .offset(x = (-4).dp, y = 4.dp)
                                    .size(17.dp)
                                    .clip(CircleShape)
                                    .background(colors.crimson)
                                    .border(1.5.dp, colors.navySurface, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (state.unreadNotificationCount > 9) "9+" else state.unreadNotificationCount.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(4.dp))

                    // Clean Student Initials Avatar
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.indigoSoft)
                            .border(1.dp, colors.electricBlue.copy(alpha = 0.35f), CircleShape)
                            .clickable { onNavigate("profile") }
                            .testTag("home_profile_avatar"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials.ifBlank { "AS" },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = colors.electricBlue
                            )
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = colors.borderSubtle)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_dashboard_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Greeting Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Welcome back, $firstName",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Stay consistent — your NEET 2026 syllabus is progressing well.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // PW-Style Featured Executive Dark Banner: Today's Live Test / Session
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(colors.heroDarkStart, colors.heroDarkEnd)
                            )
                        )
                        .clickable { onNavigate("exams") }
                        .testTag("home_live_test_banner")
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.crimson
                            ) {
                                Text(
                                    text = "● LIVE TEST",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "NTA +4 / -1 Pattern",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFFC7D2FE),
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                            )
                        }

                        Text(
                            text = activeExam?.title ?: "NEET Part Test 04: Electrostatics & Human Physiology",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = "${activeExam?.durationMinutes ?: 45} Mins • 45 MCQs • ${activeExam?.teacherName ?: "Prof. Vikram Verma"}",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFD1D5DB))
                        )

                        Spacer(Modifier.height(2.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Projected Score: $projectedNeetScore / 720",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = Color(0xFF93C5FD)
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White,
                                modifier = Modifier.clickable { onNavigate("exams") }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Attempt Now",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = colors.heroDarkStart,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Start test",
                                        tint = colors.heroDarkStart,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // PW-Style Study Tools 4x2 Quick Grid (Clean White Card)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Study Hub",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Glass3DCard(contentPadding = PaddingValues(14.dp)) {
                        val row1 = listOf(
                            PwShortcut("Lectures", Icons.Default.PlayCircle, colors.electricBlue, "learning"),
                            PwShortcut("Notes & PDF", Icons.AutoMirrored.Filled.MenuBook, colors.neonViolet, "materials"),
                            PwShortcut("DPPs", Icons.AutoMirrored.Filled.Assignment, colors.amber, "homework"),
                            PwShortcut("Test Series", Icons.Default.Quiz, colors.crimson, "exams")
                        )
                        val row2 = listOf(
                            PwShortcut("Attendance", Icons.Default.CalendarMonth, colors.emerald, "attendance"),
                            PwShortcut("Results", Icons.Default.Assessment, colors.neonCyan, "results"),
                            PwShortcut("Study Plan", Icons.Default.TrackChanges, colors.electricBlue, "improvement"),
                            PwShortcut("Notices", Icons.Default.Campaign, colors.amber, "notifications")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            row1.forEach { item ->
                                StudyToolTile(
                                    item = item,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onNavigate(item.route) }
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            row2.forEach { item ->
                                StudyToolTile(
                                    item = item,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onNavigate(item.route) }
                                )
                            }
                        }
                    }
                }
            }

            // PW-Style Continue Watching Horizontal Carousel
            if (state.lectures.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Continue Watching",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "See all",
                                style = MaterialTheme.typography.labelLarge.copy(color = colors.electricBlue),
                                modifier = Modifier
                                    .clickable { onNavigate("learning") }
                                    .padding(4.dp)
                            )
                        }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.lectures.take(5), key = { it.id }) { lecture ->
                                val progress = state.lectureProgressMap[lecture.id]
                                val watchedFraction = when {
                                    progress?.completed == true -> 1f
                                    progress != null && lecture.durationSeconds > 0L ->
                                        (progress.positionSeconds.toFloat() / lecture.durationSeconds.toFloat()).coerceIn(0f, 1f)
                                    else -> 0f
                                }
                                ContinueLectureCard(
                                    lecture = lecture,
                                    watchedFraction = watchedFraction,
                                    completed = progress?.completed == true,
                                    onClick = { onNavigate("learning") }
                                )
                            }
                        }
                    }
                }
            }

            // Academic Snapshot 2x2 Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "My Performance",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (state.isLoading) {
                        ShimmerSkeletonCard(height = 120.dp)
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Attendance Card
                            Glass3DCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("overview_card_attendance"),
                                contentPadding = PaddingValues(14.dp),
                                onClick = { onNavigate("attendance") }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Attendance",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AnimatedCircularProgressRing(
                                        progress = state.attendanceSummary.percentage / 100f,
                                        centerLabel = "${state.attendanceSummary.percentage.roundToInt()}%",
                                        size = 56.dp,
                                        strokeWidth = 6.dp,
                                        startColor = colors.emerald,
                                        endColor = colors.emerald
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "${state.attendanceSummary.presentDays} Present",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${state.attendanceSummary.absentDays} Absent",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.crimson
                                        )
                                    }
                                }
                            }

                            // DPPs Card
                            Glass3DCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("overview_card_homework"),
                                contentPadding = PaddingValues(14.dp),
                                onClick = { onNavigate("homework") }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Daily DPPs",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "${state.pendingHomeworkCount} Pending",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = colors.amber
                                    )
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${state.completedHomeworkCount} Submitted",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.emerald
                                )
                                Spacer(Modifier.height(8.dp))
                                val hwRatio = if (state.homeworkItems.isNotEmpty()) {
                                    state.completedHomeworkCount.toFloat() / state.homeworkItems.size.toFloat()
                                } else 0f
                                LinearProgressIndicator(
                                    progress = { hwRatio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = colors.amber,
                                    trackColor = colors.borderSubtle,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }

                        Spacer(Modifier.height(2.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // NEET Score Card
                            Glass3DCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("overview_card_progress"),
                                contentPadding = PaddingValues(14.dp),
                                onClick = { onNavigate("results") }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "NEET Score",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                        contentDescription = null,
                                        tint = colors.emerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "$projectedNeetScore/720",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = colors.electricBlue
                                    )
                                )
                                Spacer(Modifier.height(4.dp))
                                val delta = state.resultsSummary.improvementPercent.roundToInt()
                                Text(
                                    text = "${if (delta >= 0) "+" else ""}$delta% vs last test",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.emerald
                                )
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { (state.resultsSummary.averagePercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = colors.electricBlue,
                                    trackColor = colors.borderSubtle,
                                    strokeCap = StrokeCap.Round
                                )
                            }

                            // Test Series Card
                            Glass3DCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("overview_card_exams"),
                                contentPadding = PaddingValues(14.dp),
                                onClick = { onNavigate("exams") }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Test Series",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "${state.upcomingExamsCount} Active",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = colors.crimson
                                    )
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${state.completedExamsCount} Completed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                NeonStatusPill(
                                    label = state.latestExamStatus,
                                    color = colors.electricBlue
                                )
                            }
                        }
                    }
                }
            }

            // Recent Activity & Notice Board (Grouped Clean Card)
            if (state.recentActivity.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Updates",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Notice Board",
                                style = MaterialTheme.typography.labelLarge.copy(color = colors.electricBlue),
                                modifier = Modifier
                                    .clickable { onNavigate("notifications") }
                                    .padding(4.dp)
                            )
                        }
                        Glass3DCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                            state.recentActivity.forEachIndexed { idx, activity ->
                                val tagColor = when (activity.tag) {
                                    "LIVE EXAM" -> colors.crimson
                                    "LECTURE" -> colors.electricBlue
                                    "HOMEWORK" -> colors.amber
                                    else -> colors.neonViolet
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigate(activity.targetRoute) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon3DBadge(
                                        icon = when (activity.tag) {
                                            "LIVE EXAM" -> Icons.Default.Quiz
                                            "LECTURE" -> Icons.Default.PlayCircle
                                            "HOMEWORK" -> Icons.AutoMirrored.Filled.Assignment
                                            else -> Icons.Default.Campaign
                                        },
                                        contentDescription = activity.tag,
                                        accentColor = tagColor,
                                        size = 40.dp,
                                        iconSize = 20.dp
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = activity.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = activity.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        NeonStatusPill(label = activity.tag, color = tagColor)
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = activity.dateLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textMuted
                                        )
                                    }
                                }
                                if (idx < state.recentActivity.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        thickness = 1.dp,
                                        color = colors.divider
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class PwShortcut(
    val label: String,
    val icon: ImageVector,
    val accent: Color,
    val route: String
)

@Composable
private fun StudyToolTile(
    item: PwShortcut,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("quick_access_${item.route}")
            .padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon3DBadge(
            icon = item.icon,
            contentDescription = item.label,
            accentColor = item.accent,
            size = 46.dp,
            iconSize = 22.dp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ContinueLectureCard(
    lecture: VideoLecture,
    watchedFraction: Float,
    completed: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalCampusColors.current
    Glass3DCard(
        modifier = Modifier
            .width(232.dp)
            .testTag("home_continue_${lecture.id}"),
        contentPadding = PaddingValues(0.dp),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(122.dp)
                .background(colors.heroDarkStart)
        ) {
            AsyncImage(
                model = lecture.thumbnailUrl,
                contentDescription = lecture.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (completed) colors.emerald else colors.electricBlue
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                        contentDescription = "Play lecture",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            // Duration badge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.78f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = lecture.durationLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = Color.White
                    )
                )
            }
            // Bottom watch progress bar (PW / YouTube signature)
            if (watchedFraction > 0f) {
                LinearProgressIndicator(
                    progress = { watchedFraction },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp),
                    color = if (completed) colors.emerald else colors.crimson,
                    trackColor = Color.White.copy(alpha = 0.35f)
                )
            }
        }

        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "${lecture.subjectName} • Ch. ${lecture.chapterNumber}",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = colors.electricBlue,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = lecture.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = lecture.teacherName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
