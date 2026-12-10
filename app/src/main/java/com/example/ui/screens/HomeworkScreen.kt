package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.HomeworkDisplayStatus
import com.example.ui.HomeworkItemUi
import com.example.ui.SmartCampusUiState
import com.example.ui.components.EmptyCampusStateCard
import com.example.ui.components.Glass3DCard
import com.example.ui.components.Icon3DBadge
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.LocalCampusColors

@Composable
fun HomeworkScreen(
    state: SmartCampusUiState,
    onSubmitAnswer: (homeworkId: String, answerText: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCampusColors.current
    var selectedFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedHomework by remember { mutableStateOf<HomeworkItemUi?>(null) }

    val filtered = remember(state.homeworkItems, selectedFilter) {
        if (selectedFilter == null) state.homeworkItems
        else state.homeworkItems.filter { it.status.name == selectedFilter }
    }

    // Complete Question Reader & Answer Submission Dialog
    selectedHomework?.let { hwItem ->
        HomeworkDetailDialog(
            item = hwItem,
            onSubmit = { answer ->
                onSubmitAnswer(hwItem.assignment.id, answer)
                selectedHomework = null
            },
            onDismiss = { selectedHomework = null }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("homework_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Daily Practice Problems (DPPs)",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${state.pendingHomeworkCount} pending • ${state.completedHomeworkCount} submitted",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.amber
                )
            }
        }

        // Status Filter Row: All, New, Pending, Completed, Overdue
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterPillChip(
                    label = "All (${state.homeworkItems.size})",
                    selected = selectedFilter == null,
                    accent = colors.neonCyan,
                    onClick = { selectedFilter = null }
                )
                HomeworkDisplayStatus.entries.forEach { st ->
                    val accent = homeworkStatusColor(st)
                    FilterPillChip(
                        label = st.label,
                        selected = selectedFilter == st.name,
                        accent = accent,
                        onClick = { selectedFilter = st.name }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyCampusStateCard(
                    icon = Icons.AutoMirrored.Filled.Assignment,
                    title = "No Assignments Here",
                    subtitle = "Teacher-assigned homework questions and submission portals sync here in real time.",
                    accentColor = colors.amber
                )
            }
        } else {
            items(filtered, key = { it.assignment.id }) { item ->
                val statusColor = homeworkStatusColor(item.status)
                Glass3DCard(
                    modifier = Modifier.testTag("homework_card_${item.assignment.id}"),
                    accentColor = statusColor,
                    onClick = { selectedHomework = item }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.assignment.subjectName.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.neonCyan
                        )
                        NeonStatusPill(label = item.status.label.uppercase(), color = statusColor)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = item.assignment.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${item.assignment.questions.size} Question(s) • Tap to view full questions",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Assigned: ${item.assignment.assignedDateLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Due: ${item.assignment.deadlineLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (item.status == HomeworkDisplayStatus.OVERDUE) colors.crimson else colors.amber
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Faculty: ${item.assignment.teacherName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeworkDetailDialog(
    item: HomeworkItemUi,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalCampusColors.current
    var answerText by remember(item.assignment.id) {
        mutableStateOf(item.submission?.answerText ?: "")
    }
    val isReviewed = item.submission?.status.equals("REVIEWED", ignoreCase = true)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.deepBackground.copy(alpha = 0.96f))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Glass3DCard(
                accentColor = homeworkStatusColor(item.status),
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon3DBadge(
                            icon = Icons.AutoMirrored.Filled.Assignment,
                            contentDescription = null,
                            accentColor = homeworkStatusColor(item.status)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.assignment.subjectName,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.neonCyan
                            )
                            Text(
                                text = item.assignment.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        NeonStatusPill(label = item.status.label.uppercase(), color = homeworkStatusColor(item.status))
                        Text(
                            text = "Deadline: ${item.assignment.deadlineLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.amber
                        )
                    }

                    // Complete Questions List
                    Text(
                        text = "ASSIGNMENT QUESTIONS",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.neonCyan
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.deepBackground.copy(alpha = 0.7f))
                            .border(1.dp, colors.borderSubtle, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item.assignment.questions.forEachIndexed { idx, q ->
                            Text(
                                text = if (q.trim().startsWith("${idx + 1}.")) q else "${idx + 1}. $q",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Teacher Feedback if reviewed
                    if (!item.submission?.teacherFeedback.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.emerald.copy(alpha = 0.14f))
                                .border(1.dp, colors.emerald.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "TEACHER FEEDBACK",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.emerald
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = item.submission?.teacherFeedback ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Student Answer Submission Box (only when teacher enabled submission)
                    if (item.assignment.submissionEnabled) {
                        Text(
                            text = if (isReviewed) "YOUR REVIEWED ANSWER" else "YOUR ANSWER SUBMISSION",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.neonViolet
                        )
                        OutlinedTextField(
                            value = answerText,
                            onValueChange = { if (!isReviewed) answerText = it },
                            enabled = !isReviewed,
                            placeholder = { Text("Type your detailed answers here...") },
                            minLines = 4,
                            maxLines = 8,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.neonCyan,
                                unfocusedBorderColor = colors.borderSubtle,
                                focusedContainerColor = colors.deepBackground,
                                unfocusedContainerColor = colors.deepBackground
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("homework_answer_input")
                        )

                        if (!isReviewed) {
                            NeonGlowButton(
                                text = if (item.submission != null) "Update Submitted Answer" else stringResource(id = R.string.submit_answer_cta),
                                icon = if (item.submission != null) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.Send,
                                enabled = answerText.trim().isNotEmpty(),
                                onClick = { onSubmit(answerText.trim()) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("homework_submit_button")
                            )
                        }
                    } else {
                        Text(
                            text = "Online answer submission is disabled for this assignment. Submit directly in class to ${item.assignment.teacherName}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun homeworkStatusColor(status: HomeworkDisplayStatus): Color {
    val colors = LocalCampusColors.current
    return when (status) {
        HomeworkDisplayStatus.NEW -> colors.neonCyan
        HomeworkDisplayStatus.PENDING -> colors.amber
        HomeworkDisplayStatus.COMPLETED -> colors.emerald
        HomeworkDisplayStatus.OVERDUE -> colors.crimson
    }
}
