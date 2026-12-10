package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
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
    initialTab: Int = 0, // 0 = Video Lectures, 1 = Study Materials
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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("learning_hub_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Mode Switcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selectedSubject != null) {
                        IconButton(
                            onClick = { selectedSubjectId = null },
                            modifier = Modifier.testTag("learning_back_subjects")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to subjects",
                                tint = colors.neonCyan
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedSubject?.name ?: "Learning Studio",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = selectedSubject?.let { "${it.code} • ${it.teacherName}" }
                                ?: "Subject-wise YouTube Lectures & Google Drive Library",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.neonCyan
                        )
                    }
                }

                // Segmented Toggle: Video Lectures | Study Materials
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.navySurface.copy(alpha = 0.9f))
                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(18.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SegmentTabButton(
                        label = "Video Lectures",
                        icon = Icons.Default.PlayCircle,
                        selected = activeSegment == 0,
                        accent = colors.neonCyan,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("learning_tab_lectures"),
                        onClick = { activeSegment = 0 }
                    )
                    SegmentTabButton(
                        label = "Study Materials",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        selected = activeSegment == 1,
                        accent = colors.neonViolet,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("learning_tab_materials"),
                        onClick = { activeSegment = 1 }
                    )
                }
            }
        }

        // Visual 3D Banner when viewing All Subjects
        if (selectedSubject == null) {
            item {
                Glass3DCard(
                    accentColor = if (activeSegment == 0) colors.neonCyan else colors.neonViolet,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(138.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_medical_banner_1796885633761),
                            contentDescription = "Medical curriculum digital library banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(colors.deepBackground.copy(alpha = 0.92f), Color.Transparent)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(16.dp)
                        ) {
                            NeonStatusPill(
                                label = if (activeSegment == 0) "IN-APP YOUTUBE PLAYER" else "GOOGLE DRIVE LIBRARY",
                                color = if (activeSegment == 0) colors.neonCyan else colors.neonViolet
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (activeSegment == 0) {
                                    "${state.lectures.size} Video Lectures • ${state.subjects.size} Subjects"
                                } else {
                                    "${state.materials.size} Study Resources • Chapter-wise"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = if (activeSegment == 0) "Tap Physics, Chemistry, Botany or Zoology to watch"
                                else "Open NCERT PDFs, NEET PYQs & formula sheets in-app",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
                            title = "No Subjects Synced Yet",
                            subtitle = "Your enrolled subjects and YouTube lectures from the Teacher Panel will appear here automatically."
                        )
                    }
                } else {
                    items(state.subjects, key = { it.id }) { subject ->
                        val lecList = state.lectures.filter { it.subjectId == subject.id }
                        val completedCount = lecList.count { state.lectureProgressMap[it.id]?.completed == true }
                        SubjectCard3D(
                            subject = subject,
                            metricPrimary = "${lecList.size} Lectures",
                            metricSecondary = "$completedCount Completed",
                            onClick = { selectedSubjectId = subject.id }
                        )
                    }
                }
            } else {
                // Subject Intro Card
                item {
                    Glass3DCard(accentColor = parseAccentColor(selectedSubject.accentHex, colors.neonCyan)) {
                        Text(
                            text = selectedSubject.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NeonStatusPill("${subjectLectures.size} Videos", colors.neonCyan)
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
                            title = "No Video Lectures Yet",
                            subtitle = "Lectures uploaded by ${selectedSubject.teacherName} for ${selectedSubject.name} will stream here."
                        )
                    }
                } else {
                    if (activeLectures.isNotEmpty()) {
                        item {
                            Text(
                                text = "CHAPTER-WISE LECTURES",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.neonCyan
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
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "COMPLETED LECTURES (${completedLectures.size})",
                                style = MaterialTheme.typography.labelLarge,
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
                    placeholder = { Text("Search PDF notes, chapters, PYQs...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search materials", tint = colors.neonCyan)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.neonCyan,
                        unfocusedBorderColor = colors.borderSubtle,
                        focusedContainerColor = colors.navySurface.copy(alpha = 0.85f),
                        unfocusedContainerColor = colors.navySurface.copy(alpha = 0.7f)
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
                            accent = colors.neonCyan,
                            onClick = { selectedSubjectId = null }
                        )
                        state.subjects.forEach { subj ->
                            FilterPillChip(
                                label = subj.name,
                                selected = selectedSubjectId == subj.id,
                                accent = parseAccentColor(subj.accentHex, colors.electricBlue),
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
                        subtitle = "Teacher-uploaded Google Drive PDFs, important questions, and practical notes will appear here.",
                        accentColor = colors.neonViolet
                    )
                }
            } else {
                val groupedByChapter = filteredMaterials.groupBy { "${it.subjectName} • Chapter ${it.chapterNumber}: ${it.chapterTitle}" }
                groupedByChapter.forEach { (chapterHeading, mats) ->
                    item {
                        Text(
                            text = chapterHeading.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.neonCyan,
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

@Composable
private fun SegmentTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) accent.copy(alpha = 0.65f) else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SubjectCard3D(
    subject: Subject,
    metricPrimary: String,
    metricSecondary: String,
    onClick: () -> Unit
) {
    val accent = parseAccentColor(subject.accentHex, LocalCampusColors.current.neonCyan)
    Glass3DCard(
        modifier = Modifier.testTag("subject_card_${subject.id}"),
        accentColor = accent,
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon3DBadge(
                icon = Icons.Default.PlayCircle,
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
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    NeonStatusPill(label = subject.code, color = accent)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subject.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = subject.teacherName,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    Text(
                        text = "$metricPrimary • $metricSecondary",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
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
        accentColor = if (completed) colors.emerald else colors.neonCyan,
        contentPadding = PaddingValues(12.dp),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // YouTube Thumbnail with Play Overlay & Duration Pill
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(78.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.deepBackground)
                    .border(1.dp, colors.borderSubtle, RoundedCornerShape(14.dp))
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
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (completed) colors.emerald.copy(alpha = 0.9f) else colors.electricBlue.copy(alpha = 0.9f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                            contentDescription = "Play lecture",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
                        .clip(RoundedCornerShape(6.dp))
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
                    text = "Ch. ${lecture.chapterNumber}: ${lecture.chapterTitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.neonCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = lecture.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${lecture.teacherName} • ${lecture.uploadedDateLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (resumeSec > 0 && !completed) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Resume at ${formatSeconds(resumeSec)}",
                        style = MaterialTheme.typography.labelSmall,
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
        accentColor = colors.neonViolet,
        contentPadding = PaddingValues(14.dp),
        onClick = onOpen
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon3DBadge(
                icon = Icons.Default.Description,
                contentDescription = material.categoryEnum.label,
                accentColor = colors.neonViolet,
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
                    NeonStatusPill(label = material.categoryEnum.label, color = colors.neonViolet)
                    Text(
                        text = material.fileSizeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = material.title,
                    style = MaterialTheme.typography.titleMedium,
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (material.allowDownload) Icons.Default.Download else Icons.Default.CloudDone,
                            contentDescription = if (material.allowDownload) "Downloadable" else "View only",
                            tint = if (material.allowDownload) colors.emerald else colors.neonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (material.allowDownload) "Drive • PDF" else "View Only",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (material.allowDownload) colors.emerald else colors.neonCyan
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
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) accent.copy(alpha = 0.24f) else LocalCampusColors.current.navySurface.copy(alpha = 0.8f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) accent else Color.White.copy(alpha = 0.14f)
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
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
