package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NotificationCategory
import com.example.ui.SmartCampusUiState
import com.example.ui.components.EmptyCampusStateCard
import com.example.ui.components.Glass3DCard
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.LocalCampusColors

@Composable
fun NotificationsScreen(
    state: SmartCampusUiState,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCampusColors.current
    var activeTab by rememberSaveable { mutableStateOf(0) } // 0 = Notifications, 1 = Announcements
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }

    val filteredNotifications = remember(state.notifications, selectedCategory) {
        if (selectedCategory == null) state.notifications
        else state.notifications.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("notifications_screen_list"),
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
                    modifier = Modifier.testTag("notifications_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.neonCyan
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Alerts & Notices",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${state.unreadNotificationCount} unread • Real-time campus updates",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.neonCyan
                    )
                }
                if (activeTab == 0 && state.unreadNotificationCount > 0) {
                    TextButton(
                        onClick = onMarkAllRead,
                        modifier = Modifier.testTag("mark_all_read_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "Mark all read",
                            tint = colors.emerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Read All", color = colors.emerald, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Mode Switcher: Notifications | Announcements
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.navySurface)
                    .border(1.dp, colors.borderSubtle, RoundedCornerShape(18.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AlertModeChip(
                    label = "Notifications (${state.unreadNotificationCount})",
                    selected = activeTab == 0,
                    accent = colors.neonCyan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_notifications"),
                    onClick = { activeTab = 0 }
                )
                AlertModeChip(
                    label = "Announcements (${state.announcements.size})",
                    selected = activeTab == 1,
                    accent = colors.neonViolet,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_announcements"),
                    onClick = { activeTab = 1 }
                )
            }
        }

        if (activeTab == 0) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterPillChip(
                        label = "All",
                        selected = selectedCategory == null,
                        accent = colors.neonCyan,
                        onClick = { selectedCategory = null }
                    )
                    NotificationCategory.entries.forEach { cat ->
                        FilterPillChip(
                            label = cat.label,
                            selected = selectedCategory == cat.name,
                            accent = colors.electricBlue,
                            onClick = { selectedCategory = cat.name }
                        )
                    }
                }
            }

            if (filteredNotifications.isEmpty()) {
                item {
                    EmptyCampusStateCard(
                        icon = Icons.Default.Notifications,
                        title = "All Caught Up!",
                        subtitle = "Instant alerts for new lectures, homework, exams, attendance, and results appear here.",
                        accentColor = colors.neonCyan
                    )
                }
            } else {
                items(filteredNotifications, key = { it.id }) { notif ->
                    val catColor = when (notif.categoryEnum) {
                        NotificationCategory.EXAM -> colors.crimson
                        NotificationCategory.HOMEWORK -> colors.amber
                        NotificationCategory.RESULT -> colors.emerald
                        NotificationCategory.LECTURE -> colors.neonCyan
                        else -> colors.neonViolet
                    }
                    Glass3DCard(
                        modifier = Modifier.testTag("notification_card_${notif.id}"),
                        accentColor = if (!notif.read) catColor else colors.borderSubtle,
                        onClick = { if (!notif.read) onMarkRead(notif.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!notif.read) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(colors.neonCyan)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                                NeonStatusPill(label = notif.categoryEnum.label.uppercase(), color = catColor)
                            }
                            Text(
                                text = notif.dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = notif.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (!notif.read) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = notif.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "From: ${notif.senderName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                            Text(
                                text = if (notif.read) "Read" else "Tap to mark read",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (notif.read) colors.textMuted else colors.neonCyan
                            )
                        }
                    }
                }
            }
        } else {
            if (state.announcements.isEmpty()) {
                item {
                    EmptyCampusStateCard(
                        icon = Icons.Default.Campaign,
                        title = "No College Announcements",
                        subtitle = "Important announcements from faculty and campus administration appear here instantly.",
                        accentColor = colors.neonViolet
                    )
                }
            } else {
                items(state.announcements, key = { it.id }) { ann ->
                    val accent = if (ann.pinned) colors.neonCyan else colors.neonViolet
                    Glass3DCard(
                        modifier = Modifier.testTag("announcement_card_${ann.id}"),
                        accentColor = accent
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (ann.pinned) {
                                    Icon(
                                        imageVector = Icons.Default.PushPin,
                                        contentDescription = "Pinned",
                                        tint = colors.neonCyan,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                }
                                NeonStatusPill(label = ann.category, color = accent)
                            }
                            Text(
                                text = ann.dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = ann.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = ann.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Published by ${ann.authorName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.neonCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertModeChip(
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.24f) else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) accent else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
