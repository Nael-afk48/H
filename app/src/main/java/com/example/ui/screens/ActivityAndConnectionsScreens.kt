package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ActivityActionType
import com.example.data.ActivityLogEntry
import com.example.data.FollowConnection
import com.example.data.FollowRequest
import com.example.data.UiState
import com.example.ui.components.AvatarBadge
import com.example.ui.components.EmptySanctuaryCard
import com.example.ui.components.ListRowsSkeleton
import com.example.ui.components.rememberRelativeTimeTicker
import com.example.util.LocalHavenHaptics
import com.example.util.formatRelativeTime

private enum class ActivityLogFilter(val label: String) {
    ALL("All"),
    MOMENTS("Moments"),
    INTERACTIONS("Interactions"),
    CONNECTIONS("Connections"),
    SAFETY("Safety")
}

private fun ActivityActionType.matchesFilter(filter: ActivityLogFilter): Boolean = when (filter) {
    ActivityLogFilter.ALL -> true
    ActivityLogFilter.MOMENTS -> this == ActivityActionType.POST_CREATED ||
        this == ActivityActionType.POST_SCHEDULED ||
        this == ActivityActionType.POST_ARCHIVED ||
        this == ActivityActionType.POST_PINNED ||
        this == ActivityActionType.POST_REPOSTED ||
        this == ActivityActionType.STORY_SHARED ||
        this == ActivityActionType.HIGHLIGHT_SAVED ||
        this == ActivityActionType.REEL_CREATED ||
        this == ActivityActionType.AI_STUDIO_USED ||
        this == ActivityActionType.CATALOG_UPDATED
    ActivityLogFilter.INTERACTIONS -> this == ActivityActionType.POST_LIKED ||
        this == ActivityActionType.POST_SAVED ||
        this == ActivityActionType.POLL_VOTED ||
        this == ActivityActionType.COLLECTION_CREATED ||
        this == ActivityActionType.COMMENT_ADDED ||
        this == ActivityActionType.MENTION_SENT ||
        this == ActivityActionType.MESSAGE_SENT ||
        this == ActivityActionType.VOICE_NOTE_SENT
    ActivityLogFilter.CONNECTIONS -> this == ActivityActionType.FOLLOWED_USER ||
        this == ActivityActionType.FOLLOW_REQUEST_SENT ||
        this == ActivityActionType.FOLLOW_REQUEST_ACCEPTED ||
        this == ActivityActionType.COMMUNITY_JOINED
    ActivityLogFilter.SAFETY -> this == ActivityActionType.USER_BLOCKED ||
        this == ActivityActionType.USER_REPORTED ||
        this == ActivityActionType.PRIVACY_UPDATED ||
        this == ActivityActionType.KEYWORD_MUTED ||
        this == ActivityActionType.DATA_EXPORTED
}

private fun ActivityActionType.icon(): ImageVector = when (this) {
    ActivityActionType.POST_CREATED -> Icons.Rounded.CameraAlt
    ActivityActionType.POST_SCHEDULED -> Icons.Rounded.Schedule
    ActivityActionType.POST_LIKED -> Icons.Rounded.Favorite
    ActivityActionType.POST_SAVED -> Icons.Rounded.Bookmark
    ActivityActionType.POST_ARCHIVED -> Icons.Rounded.Archive
    ActivityActionType.POST_PINNED -> Icons.Rounded.PushPin
    ActivityActionType.POST_REPOSTED -> Icons.Rounded.Repeat
    ActivityActionType.POLL_VOTED -> Icons.Rounded.Poll
    ActivityActionType.COLLECTION_CREATED -> Icons.Rounded.Folder
    ActivityActionType.COMMUNITY_JOINED -> Icons.Rounded.Groups
    ActivityActionType.AI_STUDIO_USED -> Icons.Rounded.AutoAwesome
    ActivityActionType.DATA_EXPORTED -> Icons.Rounded.Download
    ActivityActionType.CATALOG_UPDATED -> Icons.Rounded.Storefront
    ActivityActionType.VOICE_NOTE_SENT -> Icons.Rounded.Mic
    ActivityActionType.COMMENT_ADDED -> Icons.Outlined.ChatBubbleOutline
    ActivityActionType.MENTION_SENT -> Icons.Rounded.AlternateEmail
    ActivityActionType.FOLLOWED_USER -> Icons.Rounded.PersonAdd
    ActivityActionType.FOLLOW_REQUEST_SENT -> Icons.Rounded.Group
    ActivityActionType.FOLLOW_REQUEST_ACCEPTED -> Icons.Rounded.Check
    ActivityActionType.USER_BLOCKED -> Icons.Rounded.Block
    ActivityActionType.USER_REPORTED -> Icons.Rounded.Flag
    ActivityActionType.PRIVACY_UPDATED -> Icons.Rounded.Lock
    ActivityActionType.KEYWORD_MUTED -> Icons.AutoMirrored.Rounded.VolumeOff
    ActivityActionType.STORY_SHARED -> Icons.Rounded.AutoAwesome
    ActivityActionType.HIGHLIGHT_SAVED -> Icons.Rounded.Bookmark
    ActivityActionType.REEL_CREATED -> Icons.Rounded.CameraAlt
    ActivityActionType.MESSAGE_SENT -> Icons.Rounded.MailOutline
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityLogScreen(
    activityLogState: UiState<List<ActivityLogEntry>>,
    onBack: () -> Unit,
    onOpenPost: (String) -> Unit,
    onOpenUser: (String) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val haptics = LocalHavenHaptics.current
    val nowMillis = rememberRelativeTimeTicker()
    var selectedFilter by remember { mutableStateOf(ActivityLogFilter.ALL) }
    var showClearDialog by remember { mutableStateOf(false) }

    val entries = (activityLogState as? UiState.Success)?.data ?: emptyList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Activity log",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            haptics.tap()
                            onBack()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("activity_log_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    if (entries.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                haptics.warning()
                                showClearDialog = true
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("clear_activity_log_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = "Clear activity log"
                            )
                        }
                    }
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
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    ActivityLogFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = {
                                haptics.tick()
                                selectedFilter = filter
                            },
                            label = { Text(filter.label) },
                            modifier = Modifier.testTag("activity_filter_${filter.name}")
                        )
                    }
                }

                when (activityLogState) {
                    is UiState.Loading -> {
                        Box(modifier = Modifier.padding(16.dp)) {
                            ListRowsSkeleton(count = 5)
                        }
                    }

                    is UiState.Error -> {
                        Box(modifier = Modifier.padding(20.dp)) {
                            EmptySanctuaryCard(
                                title = "Unable to load activity log",
                                subtitle = activityLogState.message
                            )
                        }
                    }

                    is UiState.Success -> {
                        val filtered = remember(entries, selectedFilter) {
                            entries.filter { it.parsedType().matchesFilter(selectedFilter) }
                        }
                        if (filtered.isEmpty()) {
                            Box(modifier = Modifier.padding(20.dp)) {
                                EmptySanctuaryCard(
                                    title = "No recorded activity",
                                    subtitle = if (selectedFilter == ActivityLogFilter.ALL) {
                                        "Your recent posts, likes, replies, mentions, and connection updates will appear here."
                                    } else {
                                        "No entries in ${selectedFilter.label} yet."
                                    }
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filtered, key = { it.id }) { entry ->
                                    val actionType = entry.parsedType()
                                    val canNavigate = entry.targetId.isNotBlank() &&
                                        actionType != ActivityActionType.USER_REPORTED &&
                                        actionType != ActivityActionType.PRIVACY_UPDATED &&
                                        actionType != ActivityActionType.POST_SCHEDULED &&
                                        actionType != ActivityActionType.KEYWORD_MUTED &&
                                        actionType != ActivityActionType.STORY_SHARED
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(MaterialTheme.shapes.medium)
                                            .then(
                                                if (canNavigate) {
                                                    Modifier.clickable {
                                                        haptics.tap()
                                                        when (actionType) {
                                                            ActivityActionType.FOLLOWED_USER,
                                                            ActivityActionType.FOLLOW_REQUEST_SENT,
                                                            ActivityActionType.FOLLOW_REQUEST_ACCEPTED,
                                                            ActivityActionType.USER_BLOCKED,
                                                            ActivityActionType.MESSAGE_SENT -> onOpenUser(entry.targetId)
                                                            else -> onOpenPost(entry.targetId)
                                                        }
                                                    }
                                                } else Modifier
                                            )
                                            .animateItem()
                                            .testTag("activity_entry_${entry.id}")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.padding(14.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                                modifier = Modifier.size(38.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = actionType.icon(),
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.secondary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = actionType.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                                Text(
                                                    text = entry.summary,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = formatRelativeTime(entry.createdAt, nowMillis),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    haptics.warning()
                                                    onDeleteEntry(entry.id)
                                                },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("delete_activity_${entry.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Remove entry",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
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
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear activity log?") },
            text = {
                Text("This permanently clears your personal activity history. Your posts and connections are unaffected.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.warning()
                        showClearDialog = false
                        onClearAll()
                    },
                    modifier = Modifier.testTag("confirm_clear_activity_button")
                ) {
                    Text("Clear", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionsScreen(
    profileAlias: String,
    isOwnProfile: Boolean,
    initialTab: Int = 0,
    followers: List<FollowConnection>,
    following: List<FollowConnection>,
    incomingRequests: List<FollowRequest>,
    currentUserId: String,
    onBack: () -> Unit,
    onSelectUser: (String) -> Unit,
    onAcceptRequest: (FollowRequest) -> Unit,
    onDeclineRequest: (String) -> Unit,
    onRemoveFollower: (FollowConnection) -> Unit,
    onUnfollowUser: (FollowConnection) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val haptics = LocalHavenHaptics.current
    val nowMillis = rememberRelativeTimeTicker()
    val maxTab = if (isOwnProfile) 2 else 1
    var selectedTab by remember(initialTab, isOwnProfile) {
        mutableIntStateOf(initialTab.coerceIn(0, maxTab))
    }

    val tabTitles = if (isOwnProfile) {
        listOf(
            "Followers (${followers.size})",
            "Following (${following.size})",
            "Requests (${incomingRequests.size})"
        )
    } else {
        listOf(
            "Followers (${followers.size})",
            "Following (${following.size})"
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "@$profileAlias · Connections",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            haptics.tap()
                            onBack()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("connections_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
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
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
            ) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    tabTitles.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedTab == idx,
                            onClick = {
                                haptics.tick()
                                selectedTab = idx
                            },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = idx,
                                count = tabTitles.size
                            ),
                            modifier = Modifier.testTag("connections_tab_$idx")
                        ) {
                            Text(
                                text = label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    when (selectedTab) {
                        0 -> {
                            if (followers.isEmpty()) {
                                item(key = "followers_empty") {
                                    EmptySanctuaryCard(
                                        title = "No followers yet",
                                        subtitle = if (isOwnProfile) {
                                            "People who follow @$profileAlias will appear here."
                                        } else {
                                            "Nobody follows @$profileAlias yet."
                                        }
                                    )
                                }
                            } else {
                                items(followers, key = { "follower_${it.uid}" }) { person ->
                                    ConnectionRowCard(
                                        uid = person.uid,
                                        alias = person.alias,
                                        displayName = person.displayName,
                                        avatarBase64 = person.avatarBase64,
                                        subtitle = "Followed ${formatRelativeTime(person.createdAt, nowMillis)}",
                                        onClick = {
                                            haptics.tap()
                                            onSelectUser(person.uid)
                                        },
                                        trailingAction = if (isOwnProfile && person.uid != currentUserId) {
                                            {
                                                OutlinedButton(
                                                    onClick = {
                                                        haptics.warning()
                                                        onRemoveFollower(person)
                                                    },
                                                    modifier = Modifier.testTag("remove_follower_${person.uid}")
                                                ) {
                                                    Text("Remove")
                                                }
                                            }
                                        } else null
                                    )
                                }
                            }
                        }

                        1 -> {
                            if (following.isEmpty()) {
                                item(key = "following_empty") {
                                    EmptySanctuaryCard(
                                        title = "Not following anyone",
                                        subtitle = if (isOwnProfile) {
                                            "Discover voices in public circles or search by @alias."
                                        } else {
                                            "@$profileAlias isn't following anyone yet."
                                        }
                                    )
                                }
                            } else {
                                items(following, key = { "following_${it.uid}" }) { person ->
                                    ConnectionRowCard(
                                        uid = person.uid,
                                        alias = person.alias,
                                        displayName = person.displayName,
                                        avatarBase64 = person.avatarBase64,
                                        subtitle = "Following since ${formatRelativeTime(person.createdAt, nowMillis)}",
                                        onClick = {
                                            haptics.tap()
                                            onSelectUser(person.uid)
                                        },
                                        trailingAction = if (isOwnProfile && person.uid != currentUserId) {
                                            {
                                                OutlinedButton(
                                                    onClick = {
                                                        haptics.tick()
                                                        onUnfollowUser(person)
                                                    },
                                                    modifier = Modifier.testTag("unfollow_btn_${person.uid}")
                                                ) {
                                                    Text("Following")
                                                }
                                            }
                                        } else null
                                    )
                                }
                            }
                        }

                        else -> {
                            if (incomingRequests.isEmpty()) {
                                item(key = "requests_empty") {
                                    EmptySanctuaryCard(
                                        title = "No pending requests",
                                        subtitle = "When your account is set to Private, follow requests wait here for your approval."
                                    )
                                }
                            } else {
                                items(incomingRequests, key = { "req_${it.uid}" }) { req ->
                                    Surface(
                                        shape = MaterialTheme.shapes.large,
                                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(MaterialTheme.shapes.large)
                                            .clickable {
                                                haptics.tap()
                                                onSelectUser(req.uid)
                                            }
                                            .animateItem()
                                            .testTag("follow_request_card_${req.uid}")
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.padding(14.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                AvatarBadge(
                                                    alias = req.alias,
                                                    avatarBase64 = req.avatarBase64,
                                                    size = 44.dp
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "@${req.alias}",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "Requested ${formatRelativeTime(req.createdAt, nowMillis)}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Button(
                                                    onClick = {
                                                        haptics.confirm()
                                                        onAcceptRequest(req)
                                                    },
                                                    shape = MaterialTheme.shapes.medium,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(44.dp)
                                                        .testTag("accept_request_${req.uid}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Approve")
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        haptics.warning()
                                                        onDeclineRequest(req.uid)
                                                    },
                                                    shape = MaterialTheme.shapes.medium,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(44.dp)
                                                        .testTag("decline_request_${req.uid}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Decline")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectionRowCard(
    uid: String,
    alias: String,
    displayName: String,
    avatarBase64: String?,
    subtitle: String,
    onClick: () -> Unit,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("connection_card_$uid")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            AvatarBadge(
                alias = alias,
                avatarBase64 = avatarBase64,
                size = 42.dp
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "@$alias",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (displayName.isNotBlank() && !displayName.equals(alias, ignoreCase = true)) {
                        Text(
                            text = "· $displayName",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            trailingAction?.invoke()
        }
    }
}
