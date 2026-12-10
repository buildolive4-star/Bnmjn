package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.SmartCampusUiState
import com.example.ui.components.AnimatedCircularProgressRing
import com.example.ui.components.EmptyCampusStateCard
import com.example.ui.components.Glass3DCard
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCampusColors
import kotlin.math.roundToInt

@Composable
fun ResultsScreen(
    state: SmartCampusUiState,
    onOpenImprovementPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCampusColors.current
    val summary = state.resultsSummary

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("results_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Results & Analytics",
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

        // Futuristic 3D Holographic Medical Analytics Hero Banner
        item {
            Glass3DCard(
                accentColor = colors.neonCyan,
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_anatomy_3d_hero_1796886684213),
                        contentDescription = "3D holographic medical performance visual",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, colors.deepBackground.copy(alpha = 0.88f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            NeonStatusPill(label = "CHAPTER INTELLIGENCE", color = colors.neonCyan)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "BHMS Performance Matrix",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                        val deltaSign = if (summary.improvementPercent >= 0f) "+" else ""
                        NeonStatusPill(
                            label = "$deltaSign${summary.improvementPercent.roundToInt()}% GROWTH",
                            color = colors.emerald
                        )
                    }
                }
            }
        }

        if (state.results.isEmpty()) {
            item {
                EmptyCampusStateCard(
                    icon = Icons.Default.Assessment,
                    title = "No Exam Results Published Yet",
                    subtitle = "Once teachers upload chapter-wise scores, your animated charts, strong/weak chapters, and exam comparisons appear here.",
                    accentColor = colors.neonCyan
                )
            }
        } else {
            // 1. Overall Performance Hero Card
            item {
                Glass3DCard(
                    accentColor = colors.neonCyan,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedCircularProgressRing(
                            progress = summary.averagePercent / 100f,
                            centerLabel = "${summary.averagePercent.roundToInt()}%",
                            subtitle = "AVERAGE",
                            size = 110.dp,
                            strokeWidth = 10.dp,
                            startColor = colors.neonCyan,
                            endColor = colors.neonViolet
                        )
                        Spacer(Modifier.width(18.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ResultStatLine("Total Exams", "${summary.totalExams}", colors.electricBlue)
                            ResultStatLine("Highest Marks", "${summary.highestPercent.roundToInt()}%", colors.emerald)
                            val deltaSign = if (summary.improvementPercent >= 0f) "+" else ""
                            ResultStatLine(
                                "Improvement",
                                "$deltaSign${summary.improvementPercent.roundToInt()}%",
                                if (summary.improvementPercent >= 0f) colors.emerald else colors.crimson
                            )
                        }
                    }
                }
            }

            // 2. Animated Subject-Wise Bar Chart
            if (summary.subjectAverages.isNotEmpty()) {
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
                                text = "SUBJECT PERFORMANCE CHART",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.neonCyan
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = colors.emerald,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(145.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            summary.subjectAverages.entries.forEachIndexed { idx, (subjectName, pct) ->
                                val animFrac by animateFloatAsState(
                                    targetValue = (pct / 100f).coerceIn(0.08f, 1f),
                                    animationSpec = tween(750 + idx * 120, easing = FastOutSlowInEasing),
                                    label = "bar_$subjectName"
                                )
                                val barColor = when {
                                    pct >= 80f -> colors.emerald
                                    pct >= 65f -> colors.neonCyan
                                    else -> colors.amber
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Text(
                                        text = "${pct.roundToInt()}%",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            color = barColor
                                        )
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(26.dp)
                                            .height((96f * animFrac).dp)
                                            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(barColor, barColor.copy(alpha = 0.25f))
                                                )
                                            )
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = subjectName.take(6),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Previous vs Current Exam Comparison Trend Graph
            val trendPoints = state.results.filter { it.previousMarksPercent > 0.0 }
            if (trendPoints.size >= 2) {
                item {
                    Glass3DCard(
                        accentColor = colors.neonViolet,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PREVIOUS VS CURRENT TREND",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.neonViolet
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("● Prev", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                                Text("● Now", style = MaterialTheme.typography.labelSmall, color = colors.neonCyan)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val stepX = w / (trendPoints.size - 1).coerceAtLeast(1)

                            // Horizontal guide lines
                            for (i in 0..2) {
                                val y = h * (i / 2f)
                                drawLine(
                                    color = Color.White.copy(alpha = 0.08f),
                                    start = Offset(0f, y),
                                    end = Offset(w, y),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }

                            val prevPath = Path()
                            val currPath = Path()
                            trendPoints.forEachIndexed { idx, res ->
                                val x = idx * stepX
                                val prevY = h - (res.previousMarksPercent.toFloat().coerceIn(0f, 100f) / 100f) * h
                                val currY = h - (res.percentage.coerceIn(0f, 100f) / 100f) * h
                                if (idx == 0) {
                                    prevPath.moveTo(x, prevY)
                                    currPath.moveTo(x, currY)
                                } else {
                                    prevPath.lineTo(x, prevY)
                                    currPath.lineTo(x, currY)
                                }
                            }

                            drawPath(
                                path = prevPath,
                                color = colors.textMuted.copy(alpha = 0.7f),
                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawPath(
                                path = currPath,
                                brush = Brush.horizontalGradient(listOf(colors.neonCyan, colors.neonViolet)),
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                            trendPoints.forEachIndexed { idx, res ->
                                val x = idx * stepX
                                val currY = h - (res.percentage.coerceIn(0f, 100f) / 100f) * h
                                drawCircle(
                                    color = colors.neonCyan,
                                    radius = 4.5.dp.toPx(),
                                    center = Offset(x, currY)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Strong vs Weak Chapters Insight
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Glass3DCard(
                        modifier = Modifier.weight(1f),
                        accentColor = colors.emerald,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        NeonStatusPill("STRONG CHAPTERS", colors.emerald)
                        Spacer(Modifier.height(8.dp))
                        if (summary.strongChapters.isEmpty()) {
                            Text("Keep studying!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            summary.strongChapters.take(3).forEach { ch ->
                                Text(
                                    text = "• ${ch.chapterTitle} (${ch.percentage.roundToInt()}%)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Glass3DCard(
                        modifier = Modifier.weight(1f),
                        accentColor = colors.crimson,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        NeonStatusPill("FOCUS AREAS", colors.crimson)
                        Spacer(Modifier.height(8.dp))
                        if (summary.weakChapters.isEmpty()) {
                            Text("All chapters strong!", style = MaterialTheme.typography.bodySmall, color = colors.emerald)
                        } else {
                            summary.weakChapters.take(3).forEach { ch ->
                                Text(
                                    text = "• ${ch.chapterTitle} (${ch.percentage.roundToInt()}%)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 5. Chapter-Wise Breakdown Grouped by Subject
            item {
                Text(
                    text = "CHAPTER-WISE ANALYSIS",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.neonCyan
                )
            }

            val bySubject = state.results.groupBy { it.subjectName }
            bySubject.forEach { (subjectName, chapters) ->
                item {
                    Glass3DCard(
                        accentColor = colors.electricBlue,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Text(
                            text = subjectName.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.neonCyan
                        )
                        Spacer(Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            chapters.forEach { ch ->
                                val barColor = when {
                                    ch.percentage >= 80f -> colors.emerald
                                    ch.percentage >= 65f -> colors.neonCyan
                                    else -> colors.crimson
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.deepBackground.copy(alpha = 0.65f))
                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Chapter ${ch.chapterNumber}: ${ch.chapterTitle}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${formatMarks(ch.marksObtained)}/${formatMarks(ch.maxMarks)}",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = barColor
                                            )
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { (ch.percentage / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = barColor,
                                        trackColor = Color.White.copy(alpha = 0.1f)
                                    )
                                    if (ch.remarks.isNotBlank()) {
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = ch.remarks,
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

            // Direct link to Personalized Teacher Improvement Plan
            item {
                NeonGlowButton(
                    text = "View Personalized Improvement Plan",
                    icon = Icons.Default.TrackChanges,
                    onClick = onOpenImprovementPlan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("results_open_improvement_button")
                )
            }
        }
    }
}

@Composable
private fun ResultStatLine(label: String, value: String, color: Color) {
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

private fun formatMarks(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else String.format("%.1f", value)
}
