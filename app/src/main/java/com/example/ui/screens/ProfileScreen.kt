package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.SmartCampusUiState
import com.example.ui.components.Glass3DCard
import com.example.ui.components.Icon3DBadge
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCampusColors

@Composable
fun ProfileScreen(
    state: SmartCampusUiState,
    onUpdateProfile: (displayName: String, course: String, semester: String, collegeName: String, phone: String) -> Unit,
    onUpdatePreferences: (lectures: Boolean, homework: Boolean, exams: Boolean, announcements: Boolean, privacy: Boolean) -> Unit,
    onResetPrototype: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCampusColors.current
    val profile = state.profile

    var showEditDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showSecurityDialog by remember { mutableStateOf(false) }

    if (showEditDialog && profile != null) {
        var name by remember(profile.displayName) { mutableStateOf(profile.displayName) }
        var course by remember(profile.course) { mutableStateOf(profile.course) }
        var semester by remember(profile.semester) { mutableStateOf(profile.semester) }
        var college by remember(profile.collegeName) { mutableStateOf(profile.collegeName) }
        var phone by remember(profile.phone) { mutableStateOf(profile.phone) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = colors.navySurface,
            title = { Text("Edit Profile Details", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = course, onValueChange = { course = it }, label = { Text("Target Exam") }, singleLine = true)
                    OutlinedTextField(value = semester, onValueChange = { semester = it }, label = { Text("Batch / Class") }, singleLine = true)
                    OutlinedTextField(value = college, onValueChange = { college = it }, label = { Text("Academy / Institute") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Number") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateProfile(name, course, semester, college, phone)
                        showEditDialog = false
                    },
                    modifier = Modifier.testTag("save_profile_button")
                ) {
                    Text("Save", color = colors.neonCyan, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", color = colors.textMuted)
                }
            }
        )
    }

    if (showSecurityDialog) {
        AlertDialog(
            onDismissRequest = { showSecurityDialog = false },
            containerColor = colors.navySurface,
            title = { Text("Password & Account Security", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Text(
                    text = "Smart Campus is currently running in standalone high-fidelity prototype mode.\n\nWhen connected to the campus cloud backend, students can update passwords and enable 2-step verification directly from this panel.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = { showSecurityDialog = false }) {
                    Text("Close", color = colors.neonCyan)
                }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = colors.navySurface,
            title = { Text("Smart Campus Help & Support", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Text(
                    text = "Attendance, exam results, improvement plans, and study materials are read-only in the Student Panel and designed to sync live from the upcoming Teacher Panel.\n\nYou can freely explore YouTube lectures, Google Drive notes, homework submissions, exam portal previews, and profile settings in this prototype.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("Got it", color = colors.neonCyan)
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Student Profile",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Student Identity Card
        item {
            Glass3DCard(
                accentColor = colors.neonCyan,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .border(2.dp, Brush.linearGradient(listOf(colors.neonCyan, colors.neonViolet)), CircleShape)
                    ) {
                        val avatarUrl = profile?.avatarUrl
                        if (!avatarUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = avatarUrl,
                                contentDescription = "Student avatar",
                                contentScale = ContentScale.Crop,
                                error = painterResource(id = R.drawable.img_student_avatar_1796885634393),
                                placeholder = painterResource(id = R.drawable.img_student_avatar_1796885634393),
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_student_avatar_1796885634393),
                                contentDescription = "Student avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName?.ifBlank { "Aarav Sharma" } ?: "Aarav Sharma",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        NeonStatusPill(
                            label = "ID: ${profile?.studentCode ?: "NEET-2026-041"}",
                            color = colors.neonCyan
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = profile?.email ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                ProfileDetailRow("Target Exam", profile?.course ?: "NEET UG 2026 (Medical)")
                ProfileDetailRow("Batch", profile?.semester ?: "Class 12 • Target Batch")
                ProfileDetailRow("Institute", profile?.collegeName ?: "Smart Campus NEET Academy")
                ProfileDetailRow("Contact", profile?.phone?.ifBlank { "Not added" } ?: "Not added")

                Spacer(Modifier.height(14.dp))

                NeonGlowButton(
                    text = "Edit Permitted Profile Details",
                    icon = Icons.Default.Edit,
                    onClick = { showEditDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_button")
                )
            }
        }

        // Notification Preferences
        if (profile != null) {
            item {
                Glass3DCard(
                    accentColor = colors.electricBlue,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "NOTIFICATION PREFERENCES",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.neonCyan
                    )
                    Spacer(Modifier.height(10.dp))
                    PreferenceToggleRow(
                        title = "New Video Lectures",
                        subtitle = "Alert when teachers upload YouTube classes",
                        checked = profile.notifyLectures,
                        onCheckedChange = {
                            onUpdatePreferences(it, profile.notifyHomework, profile.notifyExams, profile.notifyAnnouncements, profile.privacyShowActivity)
                        }
                    )
                    PreferenceToggleRow(
                        title = "Homework & Deadlines",
                        subtitle = "Instant alerts for new assignments",
                        checked = profile.notifyHomework,
                        onCheckedChange = {
                            onUpdatePreferences(profile.notifyLectures, it, profile.notifyExams, profile.notifyAnnouncements, profile.privacyShowActivity)
                        }
                    )
                    PreferenceToggleRow(
                        title = "Examinations & Results",
                        subtitle = "Alerts for active exams and published marks",
                        checked = profile.notifyExams,
                        onCheckedChange = {
                            onUpdatePreferences(profile.notifyLectures, profile.notifyHomework, it, profile.notifyAnnouncements, profile.privacyShowActivity)
                        }
                    )
                    PreferenceToggleRow(
                        title = "College Announcements",
                        subtitle = "Important faculty & campus notices",
                        checked = profile.notifyAnnouncements,
                        onCheckedChange = {
                            onUpdatePreferences(profile.notifyLectures, profile.notifyHomework, profile.notifyExams, it, profile.privacyShowActivity)
                        }
                    )
                }
            }

            // Privacy & Account Settings
            item {
                Glass3DCard(
                    accentColor = colors.neonViolet,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "PRIVACY & SECURITY",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.neonViolet
                    )
                    Spacer(Modifier.height(10.dp))
                    PreferenceToggleRow(
                        title = "Share Learning Progress with Faculty",
                        subtitle = "Allows teachers to tailor improvement plans",
                        checked = profile.privacyShowActivity,
                        onCheckedChange = {
                            onUpdatePreferences(profile.notifyLectures, profile.notifyHomework, profile.notifyExams, profile.notifyAnnouncements, it)
                        }
                    )
                    Spacer(Modifier.height(10.dp))

                    SettingsActionRow(
                        icon = Icons.Default.Security,
                        title = "Change Password & Security",
                        subtitle = "Student credential & 2FA protection",
                        accent = colors.neonCyan,
                        onClick = { showSecurityDialog = true }
                    )
                    Spacer(Modifier.height(8.dp))
                    SettingsActionRow(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        title = "Help & Campus Support",
                        subtitle = "Role permissions & Teacher Panel sync FAQ",
                        accent = colors.emerald,
                        onClick = { showHelpDialog = true }
                    )
                }
            }
        }

        // Role Security Banner + Reset Prototype Button
        item {
            Glass3DCard(
                accentColor = colors.emerald,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon3DBadge(
                        icon = Icons.Default.Shield,
                        contentDescription = "Role Protected",
                        accentColor = colors.emerald,
                        size = 40.dp,
                        iconSize = 20.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Student Role-Based Access Active",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Attendance, results, and teacher improvement plans are strictly view-only for students.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                NeonGlowButton(
                    text = "Reset Prototype Demo Data",
                    icon = Icons.Default.RestartAlt,
                    startColor = colors.electricBlue,
                    endColor = colors.neonViolet,
                    onClick = onResetPrototype,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_prototype_button")
                )
            }
        }
    }
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalCampusColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.electricBlue,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = colors.borderSubtle
            )
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit
) {
    Glass3DCard(
        accentColor = accent,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(12.dp),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon3DBadge(icon = icon, contentDescription = title, accentColor = accent, size = 38.dp, iconSize = 19.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
