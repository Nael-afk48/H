package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AlertType
import com.example.data.BlockedUser
import com.example.data.PostReport
import com.example.data.UiState
import com.example.data.UserAlert
import com.example.ui.components.AlertsSkeletonList
import com.example.ui.components.EmptySanctuaryCard
import com.example.ui.components.rememberRelativeTimeTicker
import com.example.util.LocalHavenHaptics
import com.example.util.formatRelativeTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsAndSafetyScreen(
    alertsState: UiState<List<UserAlert>>,
    blockedUsers: List<BlockedUser>,
    reportedPosts: List<PostReport> = emptyList(),
    incomingRequestsCount: Int = 0,
    onAlertClick: (UserAlert) -> Unit,
    onMarkAllRead: () -> Unit = {},
    onOpenFollowRequests: () -> Unit = {},
    onOpenActivityLog: () -> Unit = {},
    onOpenBlockedUsers: () -> Unit = {},
    onUnblockUser: (BlockedUser) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nowMillis = rememberRelativeTimeTicker()
    val haptics = LocalHavenHaptics.current
    val hasUnreadAlerts = (alertsState as? UiState.Success)?.data?.any { !it.read } == true

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.alerts_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
            ) {
                if (incomingRequestsCount > 0) {
                    item(key = "pending_follow_requests_banner") {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.large)
                                .clickable {
                                    haptics.tap()
                                    onOpenFollowRequests()
                                }
                                .testTag("alerts_follow_requests_banner")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GroupAdd,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "$incomingRequestsCount pending follow ${if (incomingRequestsCount == 1) "request" else "requests"}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = "Tap to approve or decline",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Review requests",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                item(key = "activity_heading") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Recent notifications",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (hasUnreadAlerts) {
                                TextButton(
                                    onClick = {
                                        haptics.confirm()
                                        onMarkAllRead()
                                    },
                                    modifier = Modifier.testTag("alerts_mark_all_read_button")
                                ) {
                                    Text("Mark all read")
                                }
                            }
                            TextButton(
                                onClick = {
                                    haptics.tap()
                                    onOpenActivityLog()
                                },
                                modifier = Modifier.testTag("alerts_open_activity_log_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Activity log")
                            }
                        }
                    }
                }

                when (alertsState) {
                    is UiState.Loading -> {
                        item(key = "alerts_loading") {
                            AlertsSkeletonList(count = 4)
                        }
                    }

                    is UiState.Error -> {
                        item(key = "alerts_error") {
                            EmptySanctuaryCard(
                                title = "Unable to load alerts",
                                subtitle = alertsState.message
                            )
                        }
                    }

                    is UiState.Success -> {
                        val alerts = alertsState.data
                        if (alerts.isEmpty()) {
                            item(key = "alerts_empty") {
                                EmptySanctuaryCard(
                                    title = "No alerts yet",
                                    subtitle = "When someone reacts, replies, mentions you, or sends a follow request, it will appear here."
                                )
                            }
                        } else {
                            items(alerts, key = { it.id }) { alert ->
                                AlertItemCard(
                                    alert = alert,
                                    nowMillis = nowMillis,
                                    onClick = {
                                        haptics.tap()
                                        onAlertClick(alert)
                                    }
                                )
                            }
                        }
                    }
                }

                item(key = "safety_heading") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Safety & Session",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item(key = "activity_log_card") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .clickable {
                                haptics.tap()
                                onOpenActivityLog()
                            }
                            .testTag("safety_activity_log_card")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Personal activity log",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Inspect or clear your chronological record of posts, reactions, mentions, and privacy changes.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open activity log",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                item(key = "blocked_users_card") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Blocked users (${blockedUsers.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                TextButton(
                                    onClick = {
                                        haptics.tap()
                                        onOpenBlockedUsers()
                                    },
                                    modifier = Modifier.testTag("alerts_manage_blocked_button")
                                ) {
                                    Text("Manage")
                                }
                            }
                            if (blockedUsers.isEmpty()) {
                                Text(
                                    text = "You haven't blocked anyone. Tap Manage to block a user by @alias anytime.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                blockedUsers.take(5).forEach { blocked ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Block,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "@${blocked.blockedAlias}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "Blocked ${formatRelativeTime(blocked.createdAt, nowMillis)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        TextButton(
                                            onClick = {
                                                haptics.tap()
                                                onUnblockUser(blocked)
                                            },
                                            modifier = Modifier.testTag("unblock_button_${blocked.blockedUid}")
                                        ) {
                                            Text("Unblock")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "submitted_reports_card") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Post reports (${reportedPosts.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (reportedPosts.isEmpty()) {
                                        "You haven't reported any posts. Reported posts are hidden from your feed."
                                    } else {
                                        "Latest: ${reportedPosts.first().reason} (${formatRelativeTime(reportedPosts.first().createdAt, nowMillis)})"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                item(key = "sign_out_section") {
                    OutlinedButton(
                        onClick = {
                            haptics.warning()
                            onSignOut()
                        },
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sign out",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertItemCard(
    alert: UserAlert,
    nowMillis: Long,
    onClick: () -> Unit
) {
    val type = AlertType.fromRaw(alert.type)
    val icon = when (type) {
        AlertType.REACTION -> Icons.Rounded.Favorite
        AlertType.COMMENT -> Icons.Outlined.ChatBubbleOutline
        AlertType.MENTION -> Icons.Rounded.AlternateEmail
        AlertType.FOLLOW -> Icons.Rounded.PersonAdd
        AlertType.FOLLOW_REQUEST -> Icons.Rounded.GroupAdd
        AlertType.FOLLOW_ACCEPTED -> Icons.Rounded.Check
        AlertType.REPOST -> Icons.Rounded.Repeat
        AlertType.COLLAB -> Icons.Rounded.Handshake
        AlertType.COMMUNITY -> Icons.Rounded.Groups
    }
    val headline = when (type) {
        AlertType.REACTION -> "@${alert.actorAlias} reacted to your moment"
        AlertType.COMMENT -> "@${alert.actorAlias} replied to your moment"
        AlertType.MENTION -> "@${alert.actorAlias} mentioned you"
        AlertType.FOLLOW -> "@${alert.actorAlias} started following you"
        AlertType.FOLLOW_REQUEST -> "@${alert.actorAlias} requested to follow you"
        AlertType.FOLLOW_ACCEPTED -> "@${alert.actorAlias} accepted your follow request"
        AlertType.REPOST -> "@${alert.actorAlias} reposted your moment"
        AlertType.COLLAB -> "@${alert.actorAlias} tagged you as a collaborator"
        AlertType.COMMUNITY -> "@${alert.actorAlias} posted a community update"
    }
    val isAccent = type == AlertType.REACTION || type == AlertType.MENTION ||
        type == AlertType.FOLLOW_REQUEST || type == AlertType.COLLAB

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (alert.read) {
            MaterialTheme.colorScheme.surfaceContainerLowest
        } else {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        },
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("alert_card_${alert.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isAccent) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isAccent) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val preview = alert.commentPreview?.takeIf { it.isNotBlank() } ?: alert.postPreview
                if (preview.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = preview,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatRelativeTime(alert.createdAt, nowMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

