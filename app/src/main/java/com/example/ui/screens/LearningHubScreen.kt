package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.MaterialCategory
import com.example.data.StudyMaterial
import com.example.data.Subject
import com.example.data.VideoLecture
import com.example.ui.SmartCampusUiState
import com.example.ui.components.EmptyCampusStateCard
import com.example.ui.components.Glass3DCard
import com.example.ui.components.Icon3DBadge
import com.example.ui.components.IntegratedWebViewerDialog
import com.example.ui.components.NeonStatusPill
import com.example.ui.components.YouTubeLecturePlayerDialog
import com.example.ui.components.formatSeconds
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCampusColors

@Composable
fun LearningHubScreen(
    state: SmartCampusUiState,
    initialTab: Int = 0, // 0 = All Classes, 1 = Notes & PYQs
    onSaveLectureProgress: (lectureId: String, subjectId: String, posSec: Long, completed: Boolean, speed: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCampusColors.current
    var activeSegment by rememberSaveable(initialTab) { mutableStateOf(initialTab) }
    var selectedSubjectId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeLectureId by remember { mutableStateOf<String?>(null) }
    var activeMaterial by remember { mutableStateOf<StudyMaterial?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedSubject = state.subjects.firstOrNull { it.id == selectedSubjectId }
    val subjectLectures = remember(state.lectures, selectedSubjectId) {
        if (selectedSubjectId == null) state.lectures
        else state.lectures.filter { it.subjectId == selectedSubjectId }
    }

    // Active YouTube Video Player Dialog
    val activeLecture = activeLectureId?.let { id -> state.lectures.firstOrNull { it.id == id } }
    if (activeLecture != null) {
        val playlist = state.lectures.filter { it.subjectId == activeLecture.subjectId }
        val currentIdx = playlist.indexOfFirst { it.id == activeLecture.id }
        YouTubeLecturePlayerDialog(
            lecture = activeLecture,
            initialProgress = state.lectureProgressMap[activeLecture.id],
            hasPrevious = currentIdx > 0,
            hasNext = currentIdx >= 0 && currentIdx < playlist.lastIndex,
            onPrevious = {
                if (currentIdx > 0) activeLectureId = playlist[currentIdx - 1].id
            },
            onNext = {
                if (currentIdx >= 0 && currentIdx < playlist.lastIndex) activeLectureId = playlist[currentIdx + 1].id
            },
            onSaveProgress = { pos, completed, speed ->
                onSaveLectureProgress(activeLecture.id, activeLecture.subjectId, pos, completed, speed)
            },
            onDismiss = { activeLectureId = null }
        )
    }

    // Active Google Drive / PDF Viewer Dialog
    activeMaterial?.let { mat ->
        IntegratedWebViewerDialog(
            title = mat.title,
            subtitle = "${mat.subjectName} • Ch. ${mat.chapterNumber} (${mat.fileSizeLabel})",
            url = mat.driveUrl,
            allowDownload = mat.allowDownload,
            onDismiss = { activeMaterial = null }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        // PW-Style Clean White Top Header + Underline/Pill Tabs
        Surface(
            color = colors.navySurface,
            shadowElevation = 1.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selectedSubject != null) {
                        IconButton(
                            onClick = { selectedSubjectId = null },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("learning_back_subjects")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to subjects",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedSubject?.name ?: "My Classroom",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = selectedSubject?.let { "${it.code} • ${it.teacherName}" }
                                ?: "NEET UG 2026 • Video Lectures & NCERT Library",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Segmented Toggle: All Classes | Notes & PYQs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.glassHighlight)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SegmentTabButton(
                        label = "All Classes",
                        icon = Icons.Default.PlayCircle,
                        selected = activeSegment == 0,
                        accent = colors.electricBlue,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("learning_tab_lectures"),
                        onClick = { activeSegment = 0 }
                    )
                    SegmentTabButton(
                        label = "Notes & PYQs",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        selected = activeSegment == 1,
                        accent = colors.electricBlue,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("learning_tab_materials"),
                        onClick = { activeSegment = 1 }
                    )
                }
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(thickness = 1.dp, color = colors.borderSubtle)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("learning_hub_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Clean Batch Progress Summary Strip (NO AI clipart!)
            if (selectedSubject == null) {
                item {
                    val completedTotal = state.lectures.count { state.lectureProgressMap[it.id]?.completed == true }
                    val ratio = if (state.lectures.isNotEmpty()) completedTotal.toFloat() / state.lectures.size.toFloat() else 0f
                    Glass3DCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (activeSegment == 0) "NEET 2026 Syllabus Progress" else "NCERT & NTA Digital Library",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (activeSegment == 0) {
                                        "$completedTotal of ${state.lectures.size} lectures completed across ${state.subjects.size} subjects"
                                    } else {
                                        "${state.materials.size} verified chapter-wise PDFs, PYQs & formula sheets"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            NeonStatusPill(
                                label = if (activeSegment == 0) "${(ratio * 100).toInt()}%" else "${state.materials.size} PDFs",
                                color = colors.electricBlue
                            )
                        }
                        if (activeSegment == 0) {
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = colors.electricBlue,
                                trackColor = colors.borderSubtle,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            // --- TAB 0: VIDEO LECTURES ---
            if (activeSegment == 0) {
                if (selectedSubject == null) {
                    if (state.subjects.isEmpty()) {
                        item {
                            EmptyCampusStateCard(
                                icon = Icons.Default.PlayCircle,
                                title = "No Subjects Available",
                                subtitle = "Your enrolled NEET subjects and lectures will appear here."
                            )
                        }
                    } else {
                        item {
                            Text(
                                text = "Select Subject",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        items(state.subjects, key = { it.id }) { subject ->
                            val lecList = state.lectures.filter { it.subjectId == subject.id }
                            val completedCount = lecList.count { state.lectureProgressMap[it.id]?.completed == true }
                            SubjectCard3D(
                                subject = subject,
                                lectureCount = lecList.size,
                                completedCount = completedCount,
                                onClick = { selectedSubjectId = subject.id }
                            )
                        }
                    }
                } else {
                    // Subject Intro Card
                    item {
                        Glass3DCard(contentPadding = PaddingValues(14.dp)) {
                            Text(
                                text = selectedSubject.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NeonStatusPill("${subjectLectures.size} Lectures", colors.electricBlue)
                                NeonStatusPill("${selectedSubject.chapterCount} Chapters", colors.neonViolet)
                            }
                        }
                    }

                    val activeLectures = subjectLectures.filter { state.lectureProgressMap[it.id]?.completed != true }
                    val completedLectures = subjectLectures.filter { state.lectureProgressMap[it.id]?.completed == true }

                    if (subjectLectures.isEmpty()) {
                        item {
                            EmptyCampusStateCard(
                                icon = Icons.Default.PlayCircle,
                                title = "No Lectures Uploaded Yet",
                                subtitle = "Lectures by ${selectedSubject.teacherName} for ${selectedSubject.name} will stream here."
                            )
                        }
                    } else {
                        if (activeLectures.isNotEmpty()) {
                            item {
                                Text(
                                    text = "CHAPTER LECTURES",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            items(activeLectures, key = { it.id }) { lecture ->
                                LectureCard3D(
                                    lecture = lecture,
                                    resumeSec = state.lectureProgressMap[lecture.id]?.positionSeconds ?: 0L,
                                    completed = false,
                                    onClick = { activeLectureId = lecture.id }
                                )
                            }
                        }
                        if (completedLectures.isNotEmpty()) {
                            item {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "COMPLETED (${completedLectures.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.emerald
                                )
                            }
                            items(completedLectures, key = { "done_${it.id}" }) { lecture ->
                                LectureCard3D(
                                    lecture = lecture,
                                    resumeSec = state.lectureProgressMap[lecture.id]?.positionSeconds ?: 0L,
                                    completed = true,
                                    onClick = { activeLectureId = lecture.id }
                                )
                            }
                        }
                    }
                }
            } else {
                // --- TAB 1: STUDY MATERIALS (GOOGLE DRIVE DIGITAL LIBRARY) ---
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search NCERT notes, formulas, PYQs...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search materials", tint = colors.textMuted)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.electricBlue,
                            unfocusedBorderColor = colors.borderSubtle,
                            focusedContainerColor = colors.navySurface,
                            unfocusedContainerColor = colors.navySurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("materials_search_input")
                    )
                }

                // Subject Filter Chips
                if (state.subjects.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterPillChip(
                                label = "All Subjects",
                                selected = selectedSubjectId == null,
                                accent = colors.electricBlue,
                                onClick = { selectedSubjectId = null }
                            )
                            state.subjects.forEach { subj ->
                                FilterPillChip(
                                    label = subj.name,
                                    selected = selectedSubjectId == subj.id,
                                    accent = colors.electricBlue,
                                    onClick = { selectedSubjectId = subj.id }
                                )
                            }
                        }
                    }
                }

                // Category Filter Chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterPillChip(
                            label = "All Types",
                            selected = selectedCategory == null,
                            accent = colors.neonViolet,
                            onClick = { selectedCategory = null }
                        )
                        MaterialCategory.entries.forEach { cat ->
                            FilterPillChip(
                                label = cat.label,
                                selected = selectedCategory == cat.name,
                                accent = colors.neonViolet,
                                onClick = { selectedCategory = cat.name }
                            )
                        }
                    }
                }

                val filteredMaterials = state.materials.filter { mat ->
                    val matchesSubject = selectedSubjectId == null || mat.subjectId == selectedSubjectId
                    val matchesCat = selectedCategory == null || mat.category.equals(selectedCategory, ignoreCase = true)
                    val q = searchQuery.trim()
                    val matchesQuery = q.isEmpty() ||
                        mat.title.contains(q, ignoreCase = true) ||
                        mat.chapterTitle.contains(q, ignoreCase = true) ||
                        mat.subjectName.contains(q, ignoreCase = true)
                    matchesSubject && matchesCat && matchesQuery
                }

                if (filteredMaterials.isEmpty()) {
                    item {
                        EmptyCampusStateCard(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            title = "No Study Materials Found",
                            subtitle = "Try clearing filters or searching another chapter."
                        )
                    }
                } else {
                    val groupedByChapter = filteredMaterials.groupBy { "${it.subjectName} • Ch. ${it.chapterNumber}: ${it.chapterTitle}" }
                    groupedByChapter.forEach { (chapterHeading, mats) ->
                        item {
                            Text(
                                text = chapterHeading,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.electricBlue,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        items(mats, key = { it.id }) { mat ->
                            StudyMaterialCard3D(
                                material = mat,
                                onOpen = { activeMaterial = mat }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalCampusColors.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(9.dp),
        color = if (selected) colors.navySurface else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

private fun subjectIconAndTint(subjectId: String): Pair<ImageVector, Color> = when (subjectId) {
    "physics" -> Icons.Default.Bolt to Color(0xFF5A4BDA)
    "chemistry" -> Icons.Default.Science to Color(0xFF2563EB)
    "botany" -> Icons.Default.Eco to Color(0xFF16A34A)
    "zoology" -> Icons.Default.Biotech to Color(0xFF7C3AED)
    else -> Icons.Default.PlayCircle to Color(0xFF5A4BDA)
}

@Composable
private fun SubjectCard3D(
    subject: Subject,
    lectureCount: Int,
    completedCount: Int,
    onClick: () -> Unit
) {
    val colors = LocalCampusColors.current
    val (icon, accent) = subjectIconAndTint(subject.id)
    val progress = if (lectureCount > 0) completedCount.toFloat() / lectureCount.toFloat() else 0f

    Glass3DCard(
        modifier = Modifier.testTag("subject_card_${subject.id}"),
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon3DBadge(
                icon = icon,
                contentDescription = subject.name,
                accentColor = accent,
                size = 50.dp,
                iconSize = 26.dp
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$lectureCount Lectures",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${subject.teacherName} • ${subject.chapterCount} Chapters",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50)),
                        color = accent,
                        trackColor = colors.borderSubtle,
                        strokeCap = StrokeCap.Round
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "$completedCount/$lectureCount done",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open subject",
                tint = colors.textMuted
            )
        }
    }
}

@Composable
private fun LectureCard3D(
    lecture: VideoLecture,
    resumeSec: Long,
    completed: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalCampusColors.current
    Glass3DCard(
        modifier = Modifier.testTag("lecture_card_${lecture.id}"),
        contentPadding = PaddingValues(12.dp),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(124.dp)
                    .height(76.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.heroDarkStart)
            ) {
                AsyncImage(
                    model = lecture.thumbnailUrl,
                    contentDescription = "Thumbnail for ${lecture.title}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (completed) colors.emerald else colors.electricBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                            contentDescription = "Play lecture",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color.Black.copy(alpha = 0.78f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = lecture.durationLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = Color.White
                        )
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ch. ${lecture.chapterNumber} • ${lecture.chapterTitle}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = colors.electricBlue,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = lecture.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "${lecture.teacherName} • ${lecture.uploadedDateLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (resumeSec > 0 && !completed) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Resume from ${formatSeconds(resumeSec)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.amber
                    )
                }
            }
        }
    }
}

@Composable
private fun StudyMaterialCard3D(
    material: StudyMaterial,
    onOpen: () -> Unit
) {
    val colors = LocalCampusColors.current
    Glass3DCard(
        modifier = Modifier.testTag("material_card_${material.id}"),
        contentPadding = PaddingValues(14.dp),
        onClick = onOpen
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon3DBadge(
                icon = Icons.Default.Description,
                contentDescription = material.categoryEnum.label,
                accentColor = colors.crimson,
                size = 44.dp,
                iconSize = 22.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeonStatusPill(label = material.categoryEnum.label, color = colors.electricBlue)
                    Text(
                        text = material.fileSizeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = colors.textMuted
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = material.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${material.teacherName} • ${material.uploadedDateLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (material.allowDownload) Icons.Default.Download else Icons.Default.CloudDone,
                            contentDescription = if (material.allowDownload) "Downloadable" else "View only",
                            tint = if (material.allowDownload) colors.emerald else colors.electricBlue,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (material.allowDownload) "PDF" else "View Only",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (material.allowDownload) colors.emerald else colors.electricBlue
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterPillChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val colors = LocalCampusColors.current
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) accent else colors.navySurface,
        border = BorderStroke(
            1.dp,
            if (selected) accent else colors.borderSubtle
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
        )
    }
}

fun parseAccentColor(hex: String, fallback: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}
