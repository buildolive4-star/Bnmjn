package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.SmartCampusUiState
import com.example.ui.components.AnimatedCircularProgressRing
import com.example.ui.components.Glass3DCard
import com.example.ui.components.Icon3DBadge
import com.example.ui.components.NeonGlowButton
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
    val infinite = rememberInfiniteTransition(label = "home_hero_float")
    val heroFloat by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_bob"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_dashboard_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. TOP SECTION: Student Profile, Course/Semester, Notifications Bell, Settings
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .border(2.dp, Brush.linearGradient(listOf(colors.neonCyan, colors.neonViolet)), CircleShape)
                        .clickable { onNavigate("profile") }
                        .testTag("home_profile_avatar")
                ) {
                    val avatarUrl = state.profile?.avatarUrl
                    if (!avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = "Student profile picture",
                            contentScale = ContentScale.Crop,
                            error = painterResource(id = R.drawable.img_student_avatar_1796885634393),
                            placeholder = painterResource(id = R.drawable.img_student_avatar_1796885634393),
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_student_avatar_1796885634393),
                            contentDescription = "Student profile picture",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.profile?.displayName?.ifBlank { "Aarav Sharma" } ?: "Aarav Sharma",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${state.profile?.course ?: "BHMS"} • ${state.profile?.semester ?: "Semester 3"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.neonCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Notification Bell with glowing unread counter
                Box(contentAlignment = Alignment.TopEnd) {
                    IconButton(
                        onClick = { onNavigate("notifications") },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colors.glassCard.copy(alpha = 0.75f))
                            .border(1.dp, colors.borderSubtle, CircleShape)
                            .testTag("home_notifications_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = colors.neonCyan
                        )
                    }
                    if (state.unreadNotificationCount > 0) {
                        Box(
                            modifier = Modifier
                                .offset(x = (-2).dp, y = 2.dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(colors.crimson)
                                .border(1.5.dp, colors.deepBackground, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (state.unreadNotificationCount > 9) "9+" else state.unreadNotificationCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = { onNavigate("profile") },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.glassCard.copy(alpha = 0.75f))
                        .border(1.dp, colors.borderSubtle, CircleShape)
                        .testTag("home_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. WELCOME SECTION WITH FLOATING 3D CAMPUS ILLUSTRATION
        item {
            Glass3DCard(
                accentColor = colors.electricBlue,
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(204.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_welcome_3d_1796885632940),
                        contentDescription = "3D education campus illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(y = heroFloat.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        colors.deepBackground.copy(alpha = 0.94f),
                                        colors.navySurface.copy(alpha = 0.56f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NeonStatusPill(
                                label = "SMART CAMPUS 3D • ${state.profile?.studentCode ?: "SC-2026-041"}",
                                color = colors.neonCyan
                            )
                            NeonStatusPill(
                                label = "● LIVE",
                                color = colors.emerald
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(id = R.string.welcome_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(id = R.string.welcome_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 3. ACADEMIC OVERVIEW (4 Premium 3D Cards)
        item {
            SectionHeader("ACADEMIC OVERVIEW", "Real-time metrics")
        }

        if (state.isLoading) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ShimmerSkeletonCard(modifier = Modifier.weight(1f), height = 160.dp)
                    ShimmerSkeletonCard(modifier = Modifier.weight(1f), height = 160.dp)
                }
            }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Card 1: Attendance with animated ring
                        Glass3DCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("overview_attendance_card"),
                            accentColor = colors.emerald,
                            onClick = { onNavigate("attendance") }
                        ) {
                            Text(
                                text = "Attendance",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(10.dp))
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedCircularProgressRing(
                                    progress = state.attendanceSummary.percentage / 100f,
                                    centerLabel = "${state.attendanceSummary.percentage.roundToInt()}%",
                                    subtitle = "OVERALL",
                                    size = 76.dp,
                                    strokeWidth = 7.dp,
                                    startColor = colors.emerald,
                                    endColor = colors.neonCyan
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                StatMiniPill("Present", "${state.attendanceSummary.presentDays}", colors.emerald)
                                StatMiniPill("Absent", "${state.attendanceSummary.absentDays}", colors.crimson)
                            }
                        }

                        // Card 2: Assignments
                        Glass3DCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("overview_assignments_card"),
                            accentColor = colors.amber,
                            onClick = { onNavigate("homework") }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Assignments",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon3DBadge(
                                    icon = Icons.AutoMirrored.Filled.Assignment,
                                    contentDescription = null,
                                    accentColor = colors.amber,
                                    size = 34.dp,
                                    iconSize = 18.dp
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "${state.pendingHomeworkCount}",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 30.sp
                                ),
                                color = colors.amber
                            )
                            Text(
                                text = "Pending Tasks",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Done: ${state.completedHomeworkCount} • Next: ${
                                    state.homeworkItems.firstOrNull { it.submission == null }?.assignment?.deadlineLabel ?: "All clear"
                                }",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.neonCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Card 3: Examinations
                        Glass3DCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("overview_exams_card"),
                            accentColor = colors.neonViolet,
                            onClick = { onNavigate("exams") }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Exams",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon3DBadge(
                                    icon = Icons.Default.Quiz,
                                    contentDescription = null,
                                    accentColor = colors.neonViolet,
                                    size = 34.dp,
                                    iconSize = 18.dp
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "${state.upcomingExamsCount}",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 30.sp
                                ),
                                color = colors.neonViolet
                            )
                            Text(
                                text = "Upcoming / Active",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = state.latestExamStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.neonCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Card 4: Academic Progress
                        Glass3DCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("overview_progress_card"),
                            accentColor = colors.neonCyan,
                            onClick = { onNavigate("results") }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Progress",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon3DBadge(
                                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    accentColor = colors.neonCyan,
                                    size = 34.dp,
                                    iconSize = 18.dp
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "${state.overallProgressPercent.roundToInt()}%",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 30.sp
                                ),
                                color = colors.neonCyan
                            )
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (state.overallProgressPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = colors.neonCyan,
                                trackColor = Color.White.copy(alpha = 0.12f)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${state.resultsSummary.subjectAverages.size} subjects tracked",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 4. QUICK ACCESS (8 Attractive 3D Shortcut Cards)
        item {
            SectionHeader("QUICK ACCESS", "All Student Modules")
        }

        item {
            val shortcuts = listOf(
                QuickShortcut("Video Lectures", Icons.Default.PlayCircle, colors.neonCyan, "learning"),
                QuickShortcut("Study Materials", Icons.AutoMirrored.Filled.MenuBook, colors.electricBlue, "materials"),
                QuickShortcut("Attendance", Icons.Default.CalendarMonth, colors.emerald, "attendance"),
                QuickShortcut("Homework", Icons.AutoMirrored.Filled.Assignment, colors.amber, "homework"),
                QuickShortcut("Examinations", Icons.Default.Quiz, colors.neonViolet, "exams"),
                QuickShortcut("Results", Icons.Default.Assessment, colors.neonCyan, "results"),
                QuickShortcut("Improvement", Icons.Default.TrackChanges, colors.crimson, "improvement"),
                QuickShortcut("Announcements", Icons.Default.Campaign, colors.electricBlue, "notifications")
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                shortcuts.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { item ->
                            Glass3DCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_access_${item.route}"),
                                accentColor = item.color,
                                cornerRadius = 18.dp,
                                contentPadding = PaddingValues(12.dp),
                                onClick = { onNavigate(item.route) }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon3DBadge(
                                        icon = item.icon,
                                        contentDescription = item.label,
                                        accentColor = item.color,
                                        size = 40.dp,
                                        iconSize = 20.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. RECENT ACTIVITY FEED
        item {
            SectionHeader("RECENT ACTIVITY", "Latest from Teachers")
        }

        if (state.recentActivity.isEmpty()) {
            item {
                Glass3DCard(accentColor = colors.electricBlue) {
                    Text(
                        text = "No recent campus updates yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "New lectures, homework assignments, exam schedules, and college announcements from your teachers will stream here automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(state.recentActivity.size) { index ->
                val activity = state.recentActivity[index]
                val tagColor = when (activity.tag) {
                    "LIVE EXAM" -> colors.crimson
                    "LECTURE" -> colors.neonCyan
                    "HOMEWORK" -> colors.amber
                    else -> colors.neonViolet
                }
                Glass3DCard(
                    accentColor = tagColor,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(14.dp),
                    onClick = { onNavigate(activity.targetRoute) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NeonStatusPill(label = activity.tag, color = tagColor)
                        Text(
                            text = activity.dateLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = activity.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = activity.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private data class QuickShortcut(
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val route: String
)

@Composable
private fun SectionHeader(title: String, trailing: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = LocalCampusColors.current.neonCyan
        )
        Text(
            text = trailing,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatMiniPill(label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = "$label: $value",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}
