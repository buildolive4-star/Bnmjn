package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlanPriority
import com.example.ui.SmartCampusUiState
import com.example.ui.components.EmptyCampusStateCard
import com.example.ui.components.Glass3DCard
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCampusColors

@Composable
fun ImprovementPlanScreen(
    state: SmartCampusUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCampusColors.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("improvement_plan_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("improvement_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.neonCyan
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Improvement Plan",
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

        if (state.improvementPlans.isEmpty()) {
            item {
                EmptyCampusStateCard(
                    icon = Icons.Default.TrackChanges,
                    title = "No Improvement Plans Assigned",
                    subtitle = "Personalized faculty study plans, focus chapters, and score targets sent from the Teacher Panel will appear here.",
                    accentColor = colors.neonViolet
                )
            }
        } else {
            items(state.improvementPlans, key = { it.id }) { plan ->
                val accent = when (plan.priorityEnum) {
                    PlanPriority.HIGH -> colors.crimson
                    PlanPriority.MEDIUM -> colors.amber
                    PlanPriority.LOW -> colors.emerald
                }
                Glass3DCard(
                    modifier = Modifier.testTag("improvement_card_${plan.id}"),
                    accentColor = accent,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SUBJECT: ${plan.subjectName.uppercase()}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.neonCyan
                        )
                        NeonStatusPill(label = plan.priorityEnum.label.uppercase(), color = accent)
                    }

                    Spacer(Modifier.height(12.dp))

                    // Current vs Target Score Progress
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Current: ${plan.currentScorePercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Target: ${plan.targetScorePercent}%",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.emerald
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = {
                            if (plan.targetScorePercent > 0) {
                                (plan.currentScorePercent.toFloat() / plan.targetScorePercent.toFloat()).coerceIn(0f, 1f)
                            } else 0f
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = accent,
                        trackColor = Color.White.copy(alpha = 0.12f)
                    )

                    Spacer(Modifier.height(14.dp))

                    // Recommended Focus Chapters
                    Text(
                        text = "RECOMMENDED FOCUS CHAPTERS",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.neonCyan
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        plan.focusChapters.forEachIndexed { idx, chapter ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.22f))
                                        .border(1.dp, accent, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = accent
                                        )
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = chapter,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Teacher's Message Callout
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.deepBackground.copy(alpha = 0.72f))
                            .border(1.dp, colors.neonViolet.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.FormatQuote,
                                    contentDescription = null,
                                    tint = colors.neonViolet,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "TEACHER'S MESSAGE • ${plan.teacherName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.neonViolet
                                )
                            }
                            Text(
                                text = "\"${plan.teacherMessage}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Suggested Study Activities
                    Text(
                        text = "SUGGESTED STUDY ACTIVITIES",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.emerald
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        plan.suggestedActivities.forEach { activity ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircleOutline,
                                    contentDescription = null,
                                    tint = colors.emerald,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = activity,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
