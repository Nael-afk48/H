package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CommentsDisabled
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccountType
import com.example.data.Community
import com.example.data.HavenCircle
import com.example.data.Post
import com.example.data.PostComment
import com.example.data.StoryItem
import com.example.data.ThreadAiBrief
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.AlertsSkeletonList
import com.example.ui.components.AvatarBadge
import com.example.ui.components.BlockUserConfirmDialog
import com.example.ui.components.EmptySanctuaryCard
import com.example.ui.components.FeedSkeletonList
import com.example.ui.components.MentionSuggestionsStrip
import com.example.ui.components.PostCard
import com.example.ui.components.ReportPostDialog
import com.example.ui.components.RepostPostDialog
import com.example.ui.components.ThreadSkeleton
import com.example.ui.components.icon
import com.example.ui.components.rememberRelativeTimeTicker
import com.example.util.LocalHavenHaptics
import com.example.util.MentionUtils
import com.example.util.formatRelativeTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    currentProfile: UserProfile,
    feedState: UiState<List<Post>>,
    stories: List<StoryItem> = emptyList(),
    selectedCircle: HavenCircle?,
    followingOnly: Boolean = false,
    hasFollowing: Boolean = false,
    searchQuery: String,
    matchingFriends: List<UserProfile>,
    likedPostIds: Set<String>,
    savedPostIds: Set<String> = emptySet(),
    reportedPostIds: Set<String> = emptySet(),
    isRefreshing: Boolean,
    isOffline: Boolean = false,
    isManualOffline: Boolean = false,
    isDarkMode: Boolean = false,
    zenMode: Boolean = false,
    listState: LazyListState = rememberLazyListState(),
    onRefresh: () -> Unit,
    onSelectCircle: (HavenCircle?) -> Unit,
    onToggleFollowingOnly: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit,
    onToggleTheme: () -> Unit = {},
    onToggleZenMode: () -> Unit = {},
    onOpenMessages: () -> Unit = {},
    onCreateStory: () -> Unit = {},
    onViewStory: (StoryItem) -> Unit = {},
    onDisableManualOffline: () -> Unit = {},
    onOpenUserSearch: () -> Unit = {},
    onCreateClick: () -> Unit,
    onOpenThread: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onMentionClick: (String) -> Unit = {},
    onHashtagClick: (String) -> Unit = {},
    onToggleReaction: (Post, Boolean) -> Unit,
    onToggleSave: (Post, Boolean) -> Unit = { _, _ -> },
    onSharePost: (Post) -> Unit = {},
    onTogglePin: (Post) -> Unit = {},
    onToggleArchive: (Post) -> Unit = {},
    onOpenCommunities: () -> Unit = {},
    onOpenStudio: () -> Unit = {},
    onRepostPost: (Post, String) -> Unit = { _, _ -> },
    onVotePoll: (Post, Int) -> Unit = { _, _ -> },
    onToggleCommentsDisabled: (Post) -> Unit = {},
    userPollVoteFlow: (String) -> Flow<Int?> = { flowOf(null) },
    onReportPost: (Post, String, Boolean) -> Unit,
    onBlockUser: (String, String) -> Unit,
    onEditPostCaption: (String, String) -> Unit,
    onDeletePost: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = searchQuery.isNotBlank()) {
        onSearchQueryChange("")
    }

    var reportTargetPost by remember { mutableStateOf<Post?>(null) }
    var repostTargetPost by remember { mutableStateOf<Post?>(null) }
    var blockTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    val pullToRefreshState = rememberPullToRefreshState()
    val nowMillis = rememberRelativeTimeTicker()
    val haptics = LocalHavenHaptics.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (selectedCircle != null || followingOnly) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = selectedCircle?.label ?: "Following",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            haptics.tap()
                            onOpenMessages()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("feed_messages_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MailOutline,
                            contentDescription = "Direct messages",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            haptics.tick()
                            onToggleZenMode()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("feed_zen_toggle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = if (zenMode) "Exit Zen mode" else "Enter Zen mode",
                            tint = if (zenMode) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    IconButton(
                        onClick = {
                            haptics.tap()
                            onOpenUserSearch()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("feed_user_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonSearch,
                            contentDescription = "Explore and search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            haptics.tick()
                            onToggleTheme()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("feed_theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (isDarkMode) "Switch to light mode" else "Switch to dark mode",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .minimumInteractiveComponentSize()
                            .clip(MaterialTheme.shapes.large)
                            .clickable {
                                haptics.tap()
                                onOpenProfile(currentProfile.uid)
                            }
                            .testTag("feed_top_avatar")
                    ) {
                        AvatarBadge(
                            alias = currentProfile.alias,
                            avatarBase64 = currentProfile.avatarBase64,
                            size = 32.dp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    haptics.tap()
                    onCreateClick()
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("feed_create_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Create new moment"
                )
            }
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
                AnimatedVisibility(
                    visible = isOffline,
                    enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(180)) + fadeOut(tween(150))
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 6.dp)
                            .testTag("offline_mode_banner")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isManualOffline) {
                                    "Offline mode · Using cached moments"
                                } else {
                                    "No connection · Showing cached moments"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            if (isManualOffline) {
                                TextButton(
                                    onClick = onDisableManualOffline,
                                    modifier = Modifier.testTag("offline_banner_go_online")
                                ) {
                                    Text("Go online")
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = zenMode,
                    enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(180)) + fadeOut(tween(150))
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp)
                            .testTag("zen_mode_banner")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Spa,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Zen mode · Counts & alert badges paused",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    haptics.tick()
                                    onToggleZenMode()
                                },
                                modifier = Modifier.testTag("zen_banner_exit")
                            ) {
                                Text("Exit")
                            }
                        }
                    }
                }

                DiscreetSearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    FilterChip(
                        selected = selectedCircle == null && !followingOnly,
                        onClick = {
                            haptics.tick()
                            onSelectCircle(null)
                            if (followingOnly) onToggleFollowingOnly()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Layers,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("All Circles") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("filter_circle_ALL")
                    )
                    if (hasFollowing || followingOnly) {
                        FilterChip(
                            selected = followingOnly,
                            onClick = {
                                haptics.tick()
                                onToggleFollowingOnly()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Group,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Following") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.testTag("filter_following_only")
                        )
                    }
                    HavenCircle.entries.forEach { circle ->
                        FilterChip(
                            selected = selectedCircle == circle,
                            onClick = {
                                haptics.tick()
                                onSelectCircle(circle)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = circle.icon(),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(circle.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("filter_circle_${circle.name}")
                        )
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                )

                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    state = pullToRefreshState,
                    indicator = {
                        PullToRefreshDefaults.Indicator(
                            state = pullToRefreshState,
                            isRefreshing = isRefreshing,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("feed_pull_to_refresh")
                ) {
                    when (feedState) {
                        is UiState.Loading -> {
                            FeedSkeletonList()
                        }

                        is UiState.Error -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(20.dp)
                            ) {
                                EmptySanctuaryCard(
                                    title = "Unable to refresh feed",
                                    subtitle = feedState.message,
                                    actionLabel = "Try Again",
                                    onActionClick = onRefresh
                                )
                            }
                        }

                        is UiState.Success -> {
                            val posts = feedState.data
                            val trimmedQuery = searchQuery.trim()
                            val isSearching = trimmedQuery.isNotBlank()
                            if (posts.isEmpty() && (!isSearching || matchingFriends.isEmpty())) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(20.dp)
                                ) {
                                    EmptySanctuaryCard(
                                        title = if (isSearching) "No matches found" else stringResource(R.string.feed_empty_title),
                                        subtitle = when {
                                            isSearching -> "Nothing matched \"$trimmedQuery\". Try another keyword, circle, or @alias."
                                            selectedCircle != null -> "No moments in ${selectedCircle.label} yet. Share one or view all circles."
                                            else -> stringResource(R.string.feed_empty_body)
                                        },
                                        actionLabel = when {
                                            isSearching -> "Clear Search"
                                            selectedCircle != null -> "View All Circles"
                                            else -> "Share a Moment"
                                        },
                                        onActionClick = {
                                            when {
                                                isSearching -> onSearchQueryChange("")
                                                selectedCircle != null -> onSelectCircle(null)
                                                else -> onCreateClick()
                                            }
                                        }
                                    )
                                }
                            } else {
                                LazyColumn(
                                    state = listState,
                                    contentPadding = PaddingValues(
                                        start = 16.dp,
                                        end = 16.dp,
                                        top = 12.dp,
                                        bottom = 96.dp
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    if (!isSearching) {
                                        item(key = "quick_share_bar") {
                                            QuickSharePromptBar(
                                                profile = currentProfile,
                                                circleLabel = selectedCircle?.label,
                                                onClick = onCreateClick
                                            )
                                        }
                                         item(key = "stories_strip_item") {
                                             StoriesStrip(
                                                 stories = stories,
                                                 currentProfile = currentProfile,
                                                 onCreateStory = onCreateStory,
                                                 onViewStory = onViewStory
                                             )
                                         }
                                         item(key = "quick_hubs_row") {
                                             Row(
                                                 horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                 modifier = Modifier.fillMaxWidth()
                                             ) {
                                                 OutlinedButton(
                                                     onClick = {
                                                         haptics.tap()
                                                         onOpenCommunities()
                                                     },
                                                     shape = MaterialTheme.shapes.medium,
                                                     modifier = Modifier
                                                         .weight(1f)
                                                         .testTag("feed_communities_button")
                                                 ) {
                                                     Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                                                     Spacer(modifier = Modifier.width(6.dp))
                                                     Text("Communities", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                 }
                                                 OutlinedButton(
                                                     onClick = {
                                                         haptics.tap()
                                                         onOpenStudio()
                                                     },
                                                     shape = MaterialTheme.shapes.medium,
                                                     modifier = Modifier
                                                         .weight(1f)
                                                         .testTag("feed_studio_button")
                                                 ) {
                                                     Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                                     Spacer(modifier = Modifier.width(6.dp))
                                                     Text("Studio & AI", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                 }
                                             }
                                         }
                                     }

                                     if (isSearching && matchingFriends.isNotEmpty()) {
                                         item(key = "matching_friends_strip") {
                                             FriendsSearchSection(
                                                 friends = matchingFriends,
                                                 onFriendClick = onOpenProfile
                                             )
                                         }
                                     }

                                     if (isSearching && posts.isEmpty()) {
                                         item(key = "search_no_posts_hint") {
                                             Text(
                                                 text = "No matching posts for \"$trimmedQuery\"",
                                                 style = MaterialTheme.typography.bodySmall,
                                                 color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                 modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                                             )
                                         }
                                     }

                                     items(posts, key = { it.id }) { post ->
                                         val isLiked = post.id in likedPostIds
                                         val isSaved = post.id in savedPostIds
                                         val selectedPollOpt by remember(post.id) {
                                             userPollVoteFlow(post.id)
                                         }.collectAsStateWithLifecycle(initialValue = null)
                                         PostCard(
                                             post = post,
                                             isLiked = isLiked,
                                             isSaved = isSaved,
                                             isOwnPost = post.authorId == currentProfile.uid,
                                             isReported = post.id in reportedPostIds,
                                             zenMode = zenMode,
                                             selectedPollOption = selectedPollOpt,
                                             onVotePoll = { optIdx -> onVotePoll(post, optIdx) },
                                             onRepostClick = { repostTargetPost = post },
                                             onToggleCommentsDisabled = if (post.authorId == currentProfile.uid) {
                                                 { onToggleCommentsDisabled(post) }
                                             } else null,
                                             onCommunityClick = { onOpenCommunities() },
                                             onLocationClick = { loc -> onSearchQueryChange(loc) },
                                             onPostClick = { onOpenThread(post.id) },
                                             onAuthorClick = { onOpenProfile(post.authorId) },
                                             onToggleReaction = { onToggleReaction(post, isLiked) },
                                             onCommentClick = { onOpenThread(post.id) },
                                             onToggleSave = { onToggleSave(post, isSaved) },
                                             onShareClick = { onSharePost(post) },
                                             onReportClick = { reportTargetPost = post },
                                             onBlockClick = { blockTarget = post.authorId to post.authorAlias },
                                             onDeleteClick = { onDeletePost(post.id) },
                                             onEditCaption = { newCaption ->
                                                 onEditPostCaption(post.id, newCaption)
                                             },
                                             onTogglePin = { onTogglePin(post) },
                                             onToggleArchive = { onToggleArchive(post) },
                                             onMentionClick = onMentionClick,
                                             onHashtagClick = onHashtagClick,
                                             nowMillis = nowMillis,
                                             modifier = Modifier.animateItem()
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

     reportTargetPost?.let { target ->
         ReportPostDialog(
             targetAlias = target.authorAlias,
             postPreview = target.previewText(),
             onDismiss = { reportTargetPost = null },
             onSubmit = { reason, alsoBlockAuthor ->
                 onReportPost(target, reason, alsoBlockAuthor)
                 reportTargetPost = null
             }
         )
     }

     repostTargetPost?.let { target ->
         RepostPostDialog(
             post = target,
             onDismiss = { repostTargetPost = null },
             onConfirm = { note ->
                 onRepostPost(target, note)
                 repostTargetPost = null
             }
         )
     }

     blockTarget?.let { (targetUid, targetAlias) ->
         BlockUserConfirmDialog(
             targetAlias = targetAlias,
             onDismiss = { blockTarget = null },
             onConfirm = {
                 onBlockUser(targetUid, targetAlias)
                 blockTarget = null
             }
         )
     }
 }

@Composable
private fun QuickSharePromptBar(
    profile: UserProfile,
    circleLabel: String?,
    onClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("feed_quick_share_bar")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            AvatarBadge(
                alias = profile.alias,
                avatarBase64 = profile.avatarBase64,
                size = 34.dp
            )
            Text(
                text = if (circleLabel != null) {
                    "Share a moment in $circleLabel…"
                } else {
                    "Share a quiet moment, @${profile.alias}…"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = "Share photo or note",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun DiscreetSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = 1.dp,
            color = if (isFocused) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 14.dp, end = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = if (isFocused || query.isNotEmpty()) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 11.dp)
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search posts or @friends…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { if (it.length <= 60) onQueryChange(it) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                        .testTag("feed_search_input")
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = {
                        onQueryChange("")
                        focusManager.clearFocus()
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("feed_search_clear")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(10.dp))
            }
        }
    }
}

@Composable
private fun FriendsSearchSection(
    friends: List<UserProfile>,
    onFriendClick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Friends",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(friends, key = { it.uid }) { friend ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .widthIn(min = 140.dp, max = 210.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onFriendClick(friend.uid) }
                        .testTag("search_friend_card_${friend.uid}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        AvatarBadge(
                            alias = friend.alias,
                            avatarBase64 = friend.avatarBase64,
                            size = 34.dp
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "@${friend.alias}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (friend.displayName.isNotBlank() &&
                                !friend.displayName.equals(friend.alias, ignoreCase = true)
                            ) {
                                Text(
                                    text = friend.displayName,
                                    style = MaterialTheme.typography.bodySmall,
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
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ThreadScreen(
    currentProfile: UserProfile,
    mentionCandidates: List<UserProfile> = emptyList(),
    postState: UiState<Post?>,
    commentsState: UiState<List<PostComment>>,
    likedPostIds: Set<String>,
    savedPostIds: Set<String> = emptySet(),
    reportedPostIds: Set<String> = emptySet(),
    zenMode: Boolean = false,
    aiThreadBriefState: UiState<ThreadAiBrief?> = UiState.Success(null),
    isBusy: Boolean,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onMentionClick: (String) -> Unit = {},
    onHashtagClick: (String) -> Unit = {},
    onToggleReaction: (Post, Boolean) -> Unit,
    onToggleSave: (Post, Boolean) -> Unit = { _, _ -> },
    onSharePost: (Post) -> Unit = {},
    selectedPollOption: Int? = null,
    onVotePoll: (Post, Int) -> Unit = { _, _ -> },
    onRepostPost: (Post, String) -> Unit = { _, _ -> },
    onToggleCommentsDisabled: (Post) -> Unit = {},
    onSummarizeThreadWithAi: (Post, List<PostComment>) -> Unit = { _, _ -> },
    onClearThreadAi: () -> Unit = {},
    onSendReply: (Post, String, onSent: () -> Unit) -> Unit,
    onDeleteComment: (Post, PostComment) -> Unit,
    onReportPost: (Post, String, Boolean) -> Unit,
    onBlockUser: (String, String) -> Unit,
    onEditPostCaption: (String, String) -> Unit,
    onDeletePost: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    DisposableEffect(Unit) {
        onDispose { onClearThreadAi() }
    }

    var replyText by remember { mutableStateOf("") }
    var replyingToAlias by remember { mutableStateOf<String?>(null) }
    var newestRepliesFirst by remember { mutableStateOf(false) }
    var reportTargetPost by remember { mutableStateOf<Post?>(null) }
    var repostTargetPost by remember { mutableStateOf<Post?>(null) }
    var blockTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var seenInitialCommentIds by remember { mutableStateOf<Set<String>?>(null) }
    var newlyArrivedCommentIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val nowMillis = rememberRelativeTimeTicker()
    val threadListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val haptics = LocalHavenHaptics.current

    val currentComments = (commentsState as? UiState.Success)?.data
    LaunchedEffect(currentComments) {
        if (currentComments != null) {
            val currentIds = currentComments.map { it.id }.toSet()
            val baseline = seenInitialCommentIds
            if (baseline == null) {
                seenInitialCommentIds = currentIds
            } else {
                val added = currentIds - baseline - newlyArrivedCommentIds
                if (added.isNotEmpty()) {
                    newlyArrivedCommentIds = newlyArrivedCommentIds + added
                    seenInitialCommentIds = baseline + added
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.thread_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("thread_back_button")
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
        modifier = modifier.imePadding()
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
                when (postState) {
                    is UiState.Loading -> {
                        ThreadSkeleton()
                    }

                    is UiState.Error -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp)
                        ) {
                            EmptySanctuaryCard(
                                title = "Thread unavailable",
                                subtitle = postState.message
                            )
                        }
                    }

                    is UiState.Success -> {
                        val post = postState.data
                        if (post == null) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp)
                            ) {
                                EmptySanctuaryCard(
                                    title = "Moment removed",
                                    subtitle = "This post is no longer available."
                                )
                            }
                        } else {
                            LazyColumn(
                                state = threadListState,
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                item(key = "header_${post.id}") {
                                    val isLiked = post.id in likedPostIds
                                    val isSaved = post.id in savedPostIds
                                    PostCard(
                                        post = post,
                                        isLiked = isLiked,
                                        isSaved = isSaved,
                                        isOwnPost = post.authorId == currentProfile.uid,
                                        isReported = post.id in reportedPostIds,
                                        zenMode = zenMode,
                                        selectedPollOption = selectedPollOption,
                                        onVotePoll = { optIdx -> onVotePoll(post, optIdx) },
                                        onRepostClick = { repostTargetPost = post },
                                        onToggleCommentsDisabled = if (post.authorId == currentProfile.uid) {
                                            { onToggleCommentsDisabled(post) }
                                        } else null,
                                        onPostClick = {},
                                        onAuthorClick = { onOpenProfile(post.authorId) },
                                        onToggleReaction = { onToggleReaction(post, isLiked) },
                                        onCommentClick = {},
                                        onToggleSave = { onToggleSave(post, isSaved) },
                                        onShareClick = { onSharePost(post) },
                                        onReportClick = { reportTargetPost = post },
                                        onBlockClick = { blockTarget = post.authorId to post.authorAlias },
                                        onDeleteClick = { onDeletePost(post.id) },
                                        onEditCaption = { newCaption ->
                                            onEditPostCaption(post.id, newCaption)
                                        },
                                        onMentionClick = onMentionClick,
                                        onHashtagClick = onHashtagClick,
                                        nowMillis = nowMillis
                                    )
                                }

                                item(key = "replies_header") {
                                    val commentList = (commentsState as? UiState.Success)?.data ?: emptyList()
                                    val replyCount = (commentsState as? UiState.Success)?.data?.size
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Replies",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (!zenMode && replyCount != null) {
                                                AnimatedContent(
                                                    targetState = replyCount,
                                                    transitionSpec = {
                                                        if (targetState >= initialState) {
                                                            (slideInVertically(tween(180)) { it / 2 } + fadeIn(tween(150)))
                                                                .togetherWith(
                                                                    slideOutVertically(tween(140)) { -it / 2 } + fadeOut(tween(120))
                                                                )
                                                        } else {
                                                            (slideInVertically(tween(180)) { -it / 2 } + fadeIn(tween(150)))
                                                                .togetherWith(
                                                                    slideOutVertically(tween(140)) { it / 2 } + fadeOut(tween(120))
                                                                )
                                                        }
                                                    },
                                                    label = "reply_header_count"
                                                ) { count ->
                                                    Surface(
                                                        shape = MaterialTheme.shapes.extraSmall,
                                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                                    ) {
                                                        Text(
                                                            text = "$count",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (commentList.size > 1) {
                                                FilterChip(
                                                    selected = newestRepliesFirst,
                                                    onClick = {
                                                        haptics.tick()
                                                        newestRepliesFirst = !newestRepliesFirst
                                                    },
                                                    label = {
                                                        Text(if (newestRepliesFirst) "Newest" else "Oldest")
                                                    },
                                                    modifier = Modifier.testTag("thread_sort_toggle")
                                                )
                                            }
                                            if (!post.commentsDisabled) {
                                                TextButton(
                                                    enabled = aiThreadBriefState !is UiState.Loading,
                                                    onClick = {
                                                        haptics.tap()
                                                        onSummarizeThreadWithAi(post, commentList)
                                                    },
                                                    modifier = Modifier.testTag("thread_ai_brief_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.AutoAwesome,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        if (aiThreadBriefState is UiState.Loading) "Thinking…" else "AI Brief"
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (aiThreadBriefState is UiState.Loading ||
                                    aiThreadBriefState is UiState.Error ||
                                    (aiThreadBriefState is UiState.Success && aiThreadBriefState.data != null)
                                ) {
                                    item(key = "thread_ai_brief_card") {
                                        Surface(
                                            shape = MaterialTheme.shapes.medium,
                                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("thread_ai_brief_card")
                                        ) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.padding(12.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.AutoAwesome,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                        Text(
                                                            text = "AI Thread Brief",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = onClearThreadAi,
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Close,
                                                            contentDescription = "Dismiss AI brief",
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                    }
                                                }
                                                when (aiThreadBriefState) {
                                                    is UiState.Loading -> {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                                            Text(
                                                                text = "Summarizing conversation & drafting replies…",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                    is UiState.Error -> {
                                                        Text(
                                                            text = aiThreadBriefState.message,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.error
                                                        )
                                                    }
                                                    is UiState.Success -> {
                                                        val brief = aiThreadBriefState.data
                                                        if (brief != null) {
                                                            Text(
                                                                text = brief.summary,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                            if (brief.suggestedReplies.isNotEmpty() && !post.commentsDisabled) {
                                                                FlowRow(
                                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                                ) {
                                                                    brief.suggestedReplies.forEachIndexed { idx, suggestion ->
                                                                        FilterChip(
                                                                            selected = replyText.trim() == suggestion,
                                                                            onClick = {
                                                                                haptics.tick()
                                                                                replyText = suggestion.take(280)
                                                                            },
                                                                            label = {
                                                                                Text(
                                                                                    text = suggestion,
                                                                                    maxLines = 2,
                                                                                    overflow = TextOverflow.Ellipsis
                                                                                )
                                                                            },
                                                                            modifier = Modifier.testTag("thread_ai_reply_chip_$idx")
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

                                when (commentsState) {
                                    is UiState.Loading -> {
                                        item(key = "comments_loading") {
                                            AlertsSkeletonList(count = 2)
                                        }
                                    }

                                    is UiState.Error -> {
                                        item(key = "comments_error") {
                                            Text(
                                                text = commentsState.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }

                                    is UiState.Success -> {
                                        val comments = if (newestRepliesFirst) {
                                            commentsState.data.asReversed()
                                        } else {
                                            commentsState.data
                                        }
                                        if (comments.isEmpty()) {
                                            item(key = "comments_empty") {
                                                Surface(
                                                    shape = MaterialTheme.shapes.medium,
                                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .animateItem(
                                                            fadeInSpec = tween(220),
                                                            fadeOutSpec = tween(160)
                                                        )
                                                ) {
                                                    Text(
                                                        text = "No replies yet. Start a thoughtful conversation below.",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(16.dp)
                                                    )
                                                }
                                            }
                                        } else {
                                            items(comments, key = { it.id }) { comment ->
                                                CommentRow(
                                                    comment = comment,
                                                    isNewlyAdded = comment.id in newlyArrivedCommentIds,
                                                    canReply = !post.commentsDisabled,
                                                    canDelete = comment.authorId == currentProfile.uid ||
                                                        post.authorId == currentProfile.uid,
                                                    nowMillis = nowMillis,
                                                    onAuthorClick = { onOpenProfile(comment.authorId) },
                                                    onReplyClick = {
                                                        haptics.tap()
                                                        replyingToAlias = comment.authorAlias
                                                        val prefix = "@${comment.authorAlias} "
                                                        if (!replyText.startsWith(prefix, ignoreCase = true)) {
                                                            replyText = (prefix + replyText.trimStart()).take(280)
                                                        }
                                                    },
                                                    onMentionClick = onMentionClick,
                                                    onHashtagClick = onHashtagClick,
                                                    onDeleteClick = {
                                                        haptics.warning()
                                                        onDeleteComment(post, comment)
                                                    },
                                                    modifier = Modifier.animateItem(
                                                        fadeInSpec = tween(durationMillis = 220),
                                                        placementSpec = spring(
                                                            dampingRatio = 0.78f,
                                                            stiffness = 420f
                                                        ),
                                                        fadeOutSpec = tween(durationMillis = 180)
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            if (post.commentsDisabled) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("thread_comments_disabled_banner")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CommentsDisabled,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Replies are turned off for this moment",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                            val canSend = replyText.isNotBlank() && !isBusy
                            val sendScale by animateFloatAsState(
                                targetValue = if (canSend) 1.06f else 0.94f,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = 460f),
                                label = "send_button_scale"
                            )
                            val sendContainerColor by animateColorAsState(
                                targetValue = if (canSend) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                },
                                animationSpec = tween(200),
                                label = "send_container_color"
                            )
                            val sendIconTint by animateColorAsState(
                                targetValue = if (canSend) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                animationSpec = tween(200),
                                label = "send_icon_tint"
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                AnimatedVisibility(visible = replyingToAlias != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 6.dp)
                                            .testTag("thread_replying_to_banner")
                                    ) {
                                        Text(
                                            text = "Replying to @${replyingToAlias.orEmpty()}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        IconButton(
                                            onClick = { replyingToAlias = null },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Clear reply target",
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                                val trailingMention = remember(replyText) {
                                    MentionUtils.extractTrailingMentionQuery(replyText)
                                }
                                val replyMentionCandidates = remember(mentionCandidates, trailingMention) {
                                    if (trailingMention == null) emptyList()
                                    else MentionUtils.filterMentionCandidates(mentionCandidates, trailingMention)
                                }
                                AnimatedVisibility(visible = replyMentionCandidates.isNotEmpty()) {
                                    MentionSuggestionsStrip(
                                        candidates = replyMentionCandidates,
                                        onSelectAlias = { alias ->
                                            replyText = MentionUtils.insertMention(replyText, alias).take(280)
                                        },
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = replyText,
                                        onValueChange = { if (it.length <= 280) replyText = it },
                                        placeholder = { Text(stringResource(R.string.thread_reply_hint)) },
                                        maxLines = 3,
                                        shape = MaterialTheme.shapes.large,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("thread_reply_input")
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = sendContainerColor,
                                        modifier = Modifier
                                            .scale(sendScale)
                                            .minimumInteractiveComponentSize()
                                            .clip(CircleShape)
                                            .clickable(enabled = canSend) {
                                                val trimmed = replyText.trim()
                                                if (trimmed.isNotEmpty()) {
                                                    haptics.confirm()
                                                    onSendReply(post, trimmed) {
                                                        replyText = ""
                                                        replyingToAlias = null
                                                        coroutineScope.launch {
                                                            val targetIdx = if (newestRepliesFirst) {
                                                                1
                                                            } else {
                                                                (threadListState.layoutInfo.totalItemsCount - 1)
                                                                    .coerceAtLeast(0)
                                                            }
                                                            threadListState.animateScrollToItem(targetIdx)
                                                        }
                                                    }
                                                }
                                            }
                                            .testTag("send_reply_button")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            if (isBusy) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(18.dp),
                                                    strokeWidth = 2.dp
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                                    contentDescription = "Send reply",
                                                    tint = sendIconTint,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                AnimatedVisibility(
                                    visible = replyText.isNotEmpty(),
                                    enter = expandVertically(tween(180)) + fadeIn(tween(150)),
                                    exit = shrinkVertically(tween(150)) + fadeOut(tween(120)),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text(
                                        text = "${replyText.length}/280",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(end = 52.dp, top = 4.dp)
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

    reportTargetPost?.let { target ->
        ReportPostDialog(
            targetAlias = target.authorAlias,
            postPreview = target.previewText(),
            onDismiss = { reportTargetPost = null },
            onSubmit = { reason, alsoBlockAuthor ->
                onReportPost(target, reason, alsoBlockAuthor)
                reportTargetPost = null
            }
        )
    }

    repostTargetPost?.let { target ->
        RepostPostDialog(
            post = target,
            onDismiss = { repostTargetPost = null },
            onConfirm = { note ->
                onRepostPost(target, note)
                repostTargetPost = null
            }
        )
    }

    blockTarget?.let { (targetUid, targetAlias) ->
        BlockUserConfirmDialog(
            targetAlias = targetAlias,
            onDismiss = { blockTarget = null },
            onConfirm = {
                onBlockUser(targetUid, targetAlias)
                blockTarget = null
            }
        )
    }
}

@Composable
private fun CommentRow(
    comment: PostComment,
    isNewlyAdded: Boolean,
    canReply: Boolean = true,
    canDelete: Boolean,
    nowMillis: Long,
    onAuthorClick: () -> Unit,
    onReplyClick: () -> Unit = {},
    onMentionClick: (String) -> Unit,
    onHashtagClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHavenHaptics.current
    val entranceScale = remember(comment.id) { Animatable(if (isNewlyAdded) 0.96f else 1f) }
    val entranceAlpha = remember(comment.id) { Animatable(if (isNewlyAdded) 0.35f else 1f) }
    var highlightAccent by remember(comment.id) { mutableStateOf(isNewlyAdded) }

    LaunchedEffect(comment.id, isNewlyAdded) {
        if (isNewlyAdded) {
            launch {
                entranceAlpha.animateTo(1f, tween(durationMillis = 220))
            }
            launch {
                entranceScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.68f, stiffness = 460f)
                )
            }
            delay(850L)
            highlightAccent = false
        }
    }

    val borderColor by animateColorAsState(
        targetValue = if (highlightAccent) {
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        animationSpec = tween(durationMillis = 480),
        label = "comment_highlight_border"
    )
    val containerColor by animateColorAsState(
        targetValue = if (highlightAccent) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        animationSpec = tween(durationMillis = 480),
        label = "comment_highlight_bg"
    )

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = entranceScale.value
                scaleY = entranceScale.value
                alpha = entranceAlpha.value
            }
            .testTag("comment_row_${comment.id}")
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            AvatarBadge(
                alias = comment.authorAlias,
                avatarBase64 = comment.authorAvatarBase64,
                size = 34.dp,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .clickable(onClick = onAuthorClick)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "@${comment.authorAlias}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable(onClick = onAuthorClick)
                    )
                    Text(
                        text = formatRelativeTime(comment.createdAt, nowMillis),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                val mentionColor = MaterialTheme.colorScheme.secondary
                val hashtagColor = MaterialTheme.colorScheme.primary
                val annotatedBody = remember(comment.body, mentionColor, hashtagColor) {
                    MentionUtils.buildMentionAnnotatedString(
                        text = comment.body,
                        mentionColor = mentionColor,
                        hashtagColor = hashtagColor,
                        onMentionClick = { alias ->
                            haptics.tap()
                            onMentionClick(alias)
                        },
                        onHashtagClick = { tag ->
                            haptics.tap()
                            onHashtagClick(tag)
                        }
                    )
                }
                Text(
                    text = annotatedBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (canReply) {
                    IconButton(
                        onClick = onReplyClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("reply_comment_${comment.id}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Reply,
                            contentDescription = "Reply to @${comment.authorAlias}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (canDelete) {
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("delete_comment_${comment.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete reply",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private enum class ExploreCategory(val label: String) {
    ALL("All"),
    PEOPLE("People"),
    CREATORS("Creators"),
    BUSINESSES("Businesses"),
    COMMUNITIES("Communities"),
    LOCATIONS("Locations")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserSearchScreen(
    discoverableProfiles: List<UserProfile>,
    initialQuery: String = "",
    explorePosts: List<Post> = emptyList(),
    communities: List<Community> = emptyList(),
    trendingHashtags: List<Pair<String, Int>> = emptyList(),
    recentSearches: List<String> = emptyList(),
    likedPostIds: Set<String> = emptySet(),
    savedPostIds: Set<String> = emptySet(),
    reportedPostIds: Set<String> = emptySet(),
    currentUserId: String = "",
    zenMode: Boolean = false,
    onBack: () -> Unit,
    onRecordSearch: (String) -> Unit = {},
    onRemoveRecentSearch: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    onSelectUser: (String) -> Unit,
    onOpenThread: (String) -> Unit = {},
    onOpenCommunities: () -> Unit = {},
    onJoinCommunity: (Community) -> Unit = {},
    onMentionClick: (String) -> Unit = {},
    onToggleReaction: (Post, Boolean) -> Unit = { _, _ -> },
    onToggleSave: (Post, Boolean) -> Unit = { _, _ -> },
    onSharePost: (Post) -> Unit = {},
    onVotePoll: (Post, Int) -> Unit = { _, _ -> },
    onRepostPost: (Post, String) -> Unit = { _, _ -> },
    userPollVoteFlow: (String) -> Flow<Int?> = { flowOf(null) },
    onReportPost: (Post, String, Boolean) -> Unit = { _, _, _ -> },
    onBlockUser: (String, String) -> Unit = { _, _ -> },
    onEditPostCaption: (String, String) -> Unit = { _, _ -> },
    onDeletePost: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val haptics = LocalHavenHaptics.current
    val nowMillis = rememberRelativeTimeTicker()
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    var selectedCategory by remember { mutableStateOf(ExploreCategory.ALL) }
    var reportTargetPost by remember { mutableStateOf<Post?>(null) }
    var repostTargetPost by remember { mutableStateOf<Post?>(null) }
    var blockTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    val trimmed = query.trim()
    val isTagQuery = trimmed.startsWith("#")
    val normalizedTag = trimmed.removePrefix("#").lowercase()
    val normalizedUser = trimmed.removePrefix("@")

    val filteredProfiles = remember(discoverableProfiles, normalizedUser, isTagQuery, selectedCategory) {
        if (isTagQuery || selectedCategory == ExploreCategory.COMMUNITIES || selectedCategory == ExploreCategory.LOCATIONS) {
            emptyList()
        } else {
            val base = when (selectedCategory) {
                ExploreCategory.CREATORS -> discoverableProfiles.filter { it.parsedAccountType() == AccountType.CREATOR }
                ExploreCategory.BUSINESSES -> discoverableProfiles.filter {
                    val t = it.parsedAccountType()
                    t == AccountType.BUSINESS || t == AccountType.ORGANIZATION
                }
                else -> discoverableProfiles
            }
            if (normalizedUser.isBlank()) base
            else base.filter { profile ->
                profile.alias.contains(normalizedUser, ignoreCase = true) ||
                    profile.displayName.contains(normalizedUser, ignoreCase = true) ||
                    profile.bio.contains(normalizedUser, ignoreCase = true) ||
                    profile.categoryLabel.contains(normalizedUser, ignoreCase = true) ||
                    profile.locationCity.contains(normalizedUser, ignoreCase = true)
            }
        }
    }

    val filteredCommunities = remember(communities, trimmed, selectedCategory, isTagQuery) {
        if (isTagQuery || (selectedCategory != ExploreCategory.ALL && selectedCategory != ExploreCategory.COMMUNITIES)) {
            emptyList()
        } else if (trimmed.isBlank()) {
            communities.take(4)
        } else {
            communities.filter {
                it.name.contains(trimmed, ignoreCase = true) ||
                    it.description.contains(trimmed, ignoreCase = true) ||
                    it.parsedCircle().label.contains(trimmed, ignoreCase = true)
            }
        }
    }

    val filteredPosts = remember(explorePosts, trimmed, isTagQuery, normalizedTag, selectedCategory) {
        if (selectedCategory == ExploreCategory.PEOPLE ||
            selectedCategory == ExploreCategory.CREATORS ||
            selectedCategory == ExploreCategory.BUSINESSES ||
            selectedCategory == ExploreCategory.COMMUNITIES
        ) {
            emptyList()
        } else {
            val base = if (selectedCategory == ExploreCategory.LOCATIONS) {
                explorePosts.filter { !it.locationLabel.isNullOrBlank() }
            } else {
                explorePosts
            }
            if (trimmed.isBlank()) {
                base.take(8)
            } else if (isTagQuery) {
                if (normalizedTag.isBlank()) base
                else base.filter { post ->
                    normalizedTag in MentionUtils.extractHashtags(post.caption)
                }
            } else {
                base.filter { post ->
                    post.caption.contains(trimmed, ignoreCase = true) ||
                        post.authorAlias.contains(normalizedUser, ignoreCase = true) ||
                        post.parsedCircle().label.contains(trimmed, ignoreCase = true) ||
                        (post.locationLabel?.contains(trimmed, ignoreCase = true) == true) ||
                        (post.productTagTitle?.contains(trimmed, ignoreCase = true) == true)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Explore & directories",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("user_search_back_button")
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
                    .padding(horizontal = 16.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { if (it.length <= 50) query = it },
                    placeholder = { Text("Search @people, creators, businesses, locations, #tags…") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (trimmed.length >= 2) {
                                onRecordSearch(trimmed)
                            }
                        }
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 8.dp)
                        .testTag("user_search_input")
                )

                if (trimmed.isBlank() && recentSearches.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Recent searches",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = {
                                haptics.tick()
                                onClearRecentSearches()
                            },
                            modifier = Modifier.testTag("clear_recent_searches_button")
                        ) {
                            Text("Clear")
                        }
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("recent_searches_row")
                    ) {
                        items(recentSearches, key = { "recent_$it" }) { term ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    haptics.tap()
                                    query = term
                                    onRecordSearch(term)
                                },
                                label = { Text(term) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove $term",
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable { onRemoveRecentSearch(term) }
                                    )
                                },
                                modifier = Modifier.testTag("recent_search_chip_$term")
                            )
                        }
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    items(ExploreCategory.entries, key = { it.name }) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                haptics.tick()
                                selectedCategory = cat
                            },
                            label = { Text(cat.label) },
                            modifier = Modifier.testTag("explore_cat_${cat.name}")
                        )
                    }
                }

                if (trendingHashtags.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("explore_trending_hashtags")
                    ) {
                        items(trendingHashtags, key = { it.first }) { (tag, count) ->
                            val selected = isTagQuery && normalizedTag == tag
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    haptics.tick()
                                    query = if (selected) "" else "#$tag"
                                    selectedCategory = ExploreCategory.ALL
                                    if (!selected) onRecordSearch("#$tag")
                                },
                                label = {
                                    Text(if (zenMode) "#$tag" else "#$tag · $count")
                                },
                                modifier = Modifier.testTag("hashtag_chip_$tag")
                            )
                        }
                    }
                }

                if (filteredProfiles.isEmpty() && filteredCommunities.isEmpty() && filteredPosts.isEmpty()) {
                    EmptySanctuaryCard(
                        title = if (trimmed.isBlank()) "Nothing to explore here yet" else "No matches found",
                        subtitle = if (trimmed.isBlank()) {
                            "Creators, businesses, communities, locations, and #hashtags appear here."
                        } else {
                            "Try another @alias, #hashtag, city, or keyword."
                        },
                        actionLabel = if (trimmed.isNotBlank()) "Clear Search" else null,
                        onActionClick = if (trimmed.isNotBlank()) ({ query = "" }) else null
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (filteredProfiles.isNotEmpty()) {
                            item(key = "explore_people_header") {
                                Text(
                                    text = "${selectedCategory.label} directory (${filteredProfiles.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            items(filteredProfiles, key = { "user_${it.uid}" }) { person ->
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(MaterialTheme.shapes.large)
                                        .clickable {
                                            if (trimmed.length >= 2) onRecordSearch(trimmed)
                                            onSelectUser(person.uid)
                                        }
                                        .animateItem()
                                        .testTag("user_search_card_${person.uid}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.padding(14.dp)
                                    ) {
                                        AvatarBadge(
                                            alias = person.alias,
                                            avatarBase64 = person.avatarBase64,
                                            size = 44.dp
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
                                                    text = "@${person.alias}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (person.parsedAccountType() != AccountType.PERSONAL) {
                                                    Surface(
                                                        shape = MaterialTheme.shapes.extraSmall,
                                                        color = MaterialTheme.colorScheme.secondaryContainer
                                                    ) {
                                                        Text(
                                                            text = person.parsedAccountType().label,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            val subtitle = listOfNotNull(
                                                person.categoryLabel.takeIf { it.isNotBlank() },
                                                person.locationCity.takeIf { it.isNotBlank() }
                                            ).joinToString(" · ").ifBlank {
                                                person.bio.ifBlank { "Sharing quietly on haven" }
                                            }
                                            Text(
                                                text = subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = "Open @${person.alias} profile",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (filteredCommunities.isNotEmpty()) {
                            item(key = "explore_communities_header") {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Communities & channels (${filteredCommunities.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TextButton(onClick = onOpenCommunities) {
                                        Text("See all")
                                    }
                                }
                            }
                            items(filteredCommunities, key = { "comm_${it.id}" }) { comm ->
                                val joined = currentUserId in comm.memberIds
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(MaterialTheme.shapes.large)
                                        .clickable { onOpenCommunities() }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.padding(14.dp)
                                    ) {
                                        Icon(Icons.Rounded.Forum, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(comm.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                            Text(
                                                text = "${comm.parsedType().label} · ${comm.memberCount} members",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (comm.ownerId != currentUserId) {
                                            OutlinedButton(onClick = { onJoinCommunity(comm) }) {
                                                Text(if (joined) "Joined" else "Join")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (filteredPosts.isNotEmpty()) {
                            item(key = "explore_posts_header") {
                                Text(
                                    text = when {
                                        isTagQuery -> "Moments tagged #$normalizedTag (${filteredPosts.size})"
                                        selectedCategory == ExploreCategory.LOCATIONS -> "Places & locations (${filteredPosts.size})"
                                        trimmed.isBlank() -> "Discover moments"
                                        else -> "Matching moments (${filteredPosts.size})"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            items(filteredPosts, key = { "explore_post_${it.id}" }) { post ->
                                val isLiked = post.id in likedPostIds
                                val isSaved = post.id in savedPostIds
                                val selectedPollOpt by remember(post.id) {
                                    userPollVoteFlow(post.id)
                                }.collectAsStateWithLifecycle(initialValue = null)
                                PostCard(
                                    post = post,
                                    isLiked = isLiked,
                                    isSaved = isSaved,
                                    isOwnPost = post.authorId == currentUserId,
                                    isReported = post.id in reportedPostIds,
                                    zenMode = zenMode,
                                    selectedPollOption = selectedPollOpt,
                                    onVotePoll = { optIdx -> onVotePoll(post, optIdx) },
                                    onRepostClick = { repostTargetPost = post },
                                    onCommunityClick = { onOpenCommunities() },
                                    onLocationClick = { loc -> query = loc },
                                    onPostClick = { onOpenThread(post.id) },
                                    onAuthorClick = { onSelectUser(post.authorId) },
                                    onToggleReaction = { onToggleReaction(post, isLiked) },
                                    onCommentClick = { onOpenThread(post.id) },
                                    onToggleSave = { onToggleSave(post, isSaved) },
                                    onShareClick = { onSharePost(post) },
                                    onReportClick = { reportTargetPost = post },
                                    onBlockClick = { blockTarget = post.authorId to post.authorAlias },
                                    onDeleteClick = { onDeletePost(post.id) },
                                    onEditCaption = if (post.authorId == currentUserId) {
                                        { newCaption -> onEditPostCaption(post.id, newCaption) }
                                    } else null,
                                    onMentionClick = onMentionClick,
                                    onHashtagClick = { tag -> query = "#$tag" },
                                    nowMillis = nowMillis,
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    reportTargetPost?.let { target ->
        ReportPostDialog(
            targetAlias = target.authorAlias,
            postPreview = target.previewText(),
            onDismiss = { reportTargetPost = null },
            onSubmit = { reason, alsoBlockAuthor ->
                onReportPost(target, reason, alsoBlockAuthor)
                reportTargetPost = null
            }
        )
    }

    repostTargetPost?.let { target ->
        RepostPostDialog(
            post = target,
            onDismiss = { repostTargetPost = null },
            onConfirm = { note ->
                onRepostPost(target, note)
                repostTargetPost = null
            }
        )
    }

    blockTarget?.let { (targetUid, targetAlias) ->
        BlockUserConfirmDialog(
            targetAlias = targetAlias,
            onDismiss = { blockTarget = null },
            onConfirm = {
                onBlockUser(targetUid, targetAlias)
                blockTarget = null
            }
        )
    }
}

