package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Post
import com.example.data.UiState
import com.example.ui.components.AvatarBadge
import com.example.ui.components.EmptySanctuaryCard
import com.example.ui.components.FeedSkeletonList
import com.example.ui.components.rememberDecodedBitmap
import com.example.util.LocalHavenHaptics
import com.example.util.MentionUtils
import com.example.util.VoiceNotePlayer
import kotlinx.coroutines.delay

@Composable
fun ReelsScreen(
    reelsState: UiState<List<Post>>,
    likedPostIds: Set<String>,
    savedPostIds: Set<String>,
    reportedPostIds: Set<String>,
    zenMode: Boolean,
    onOpenThread: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onMentionClick: (String) -> Unit,
    onHashtagClick: (String) -> Unit,
    onToggleReaction: (Post, Boolean) -> Unit,
    onToggleSave: (Post, Boolean) -> Unit,
    onSharePost: (Post) -> Unit,
    onCreateReelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHavenHaptics.current
    var clipsOnly by remember { mutableStateOf(false) }
    var playingPostId by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            VoiceNotePlayer.stop()
            playingPostId = null
        }
    }

    val allVisualPosts = remember(reelsState, reportedPostIds) {
        ((reelsState as? UiState.Success)?.data ?: emptyList())
            .filter { it.id !in reportedPostIds && !it.archived }
    }
    val clipPosts = remember(allVisualPosts) { allVisualPosts.filter { it.isClip() } }
    val displayedPosts = remember(allVisualPosts, clipPosts, clipsOnly) {
        if (clipsOnly) clipPosts else allVisualPosts
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim)
            .testTag("reels_screen")
    ) {
        when (reelsState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(top = 56.dp)
                ) {
                    FeedSkeletonList()
                }
            }

            is UiState.Error -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(24.dp)
                ) {
                    EmptySanctuaryCard(
                        title = "Unable to load Reels",
                        subtitle = reelsState.message
                    )
                }
            }

            is UiState.Success -> {
                if (displayedPosts.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(24.dp)
                    ) {
                        EmptySanctuaryCard(
                            title = if (clipsOnly) "No Reel clips yet" else "No visual moments yet",
                            subtitle = "Create a vertical Reel Clip or share a photo with music to watch it in full screen.",
                            actionLabel = "Create Reel",
                            onActionClick = onCreateReelClick
                        )
                    }
                } else {
                    val pagerState = rememberPagerState(pageCount = { displayedPosts.size })

                    LaunchedEffect(pagerState.currentPage, displayedPosts) {
                        val currentId = displayedPosts.getOrNull(pagerState.currentPage)?.id
                        if (playingPostId != null && playingPostId != currentId) {
                            VoiceNotePlayer.stop()
                            playingPostId = null
                        }
                    }

                    VerticalPager(
                        state = pagerState,
                        beyondViewportPageCount = 1,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("reels_vertical_pager")
                    ) { page ->
                        val post = displayedPosts[page]
                        val isActivePage = pagerState.currentPage == page
                        ReelPageItem(
                            post = post,
                            isActivePage = isActivePage,
                            isLiked = post.id in likedPostIds,
                            isSaved = post.id in savedPostIds,
                            isPlayingAudio = playingPostId == post.id,
                            zenMode = zenMode,
                            onOpenThread = { onOpenThread(post.id) },
                            onOpenProfile = { onOpenProfile(post.authorId) },
                            onMentionClick = onMentionClick,
                            onHashtagClick = onHashtagClick,
                            onDoubleTapLike = {
                                if (post.id !in likedPostIds) {
                                    onToggleReaction(post, true)
                                }
                            },
                            onToggleReaction = { onToggleReaction(post, post.id !in likedPostIds) },
                            onToggleSave = { onToggleSave(post, post.id !in savedPostIds) },
                            onShareClick = { onSharePost(post) },
                            onToggleAudio = {
                                val audio = post.audioBase64 ?: return@ReelPageItem
                                if (playingPostId == post.id) {
                                    VoiceNotePlayer.stop()
                                    playingPostId = null
                                } else {
                                    val started = VoiceNotePlayer.play(context, post.id, audio) {
                                        playingPostId = null
                                    }
                                    if (started) playingPostId = post.id
                                }
                            }
                        )
                    }
                }
            }
        }

        // Top overlay header with format filter chips + create button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.scrim.copy(alpha = 0.65f),
                            Color.Transparent
                        )
                    )
                )
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !clipsOnly,
                    onClick = {
                        haptics.tick()
                        clipsOnly = false
                    },
                    label = { Text("All visuals (${allVisualPosts.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.25f),
                        labelColor = MaterialTheme.colorScheme.inverseOnSurface,
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("reels_filter_all")
                )
                FilterChip(
                    selected = clipsOnly,
                    onClick = {
                        haptics.tick()
                        clipsOnly = true
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("Clips (${clipPosts.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.25f),
                        labelColor = MaterialTheme.colorScheme.inverseOnSurface,
                        iconColor = MaterialTheme.colorScheme.inverseOnSurface,
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("reels_filter_clips")
                )
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable {
                        haptics.tap()
                        onCreateReelClick()
                    }
                    .testTag("reels_create_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Create Reel Clip",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ReelPageItem(
    post: Post,
    isActivePage: Boolean,
    isLiked: Boolean,
    isSaved: Boolean,
    isPlayingAudio: Boolean,
    zenMode: Boolean,
    onOpenThread: () -> Unit,
    onOpenProfile: () -> Unit,
    onMentionClick: (String) -> Unit,
    onHashtagClick: (String) -> Unit,
    onDoubleTapLike: () -> Unit,
    onToggleReaction: () -> Unit,
    onToggleSave: () -> Unit,
    onShareClick: () -> Unit,
    onToggleAudio: () -> Unit
) {
    val haptics = LocalHavenHaptics.current
    val images = remember(post) { post.allImages() }
    var slideIdx by remember(post.id) { mutableIntStateOf(0) }
    var showHeartBurst by remember(post.id) { mutableStateOf(false) }

    LaunchedEffect(isActivePage, images.size) {
        if (isActivePage && images.size > 1) {
            while (true) {
                delay(3200L)
                slideIdx = (slideIdx + 1) % images.size
            }
        } else {
            slideIdx = 0
        }
    }

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(750L)
            showHeartBurst = false
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "reel_ken_burns")
    val kenBurnsScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns_scale"
    )
    val activeScale by animateFloatAsState(
        targetValue = if (isActivePage) kenBurnsScale else 1f,
        label = "active_scale"
    )

    val currentBitmap = rememberDecodedBitmap(images.getOrNull(slideIdx))
    val scrimColor = MaterialTheme.colorScheme.scrim

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(post.id) {
                detectTapGestures(
                    onDoubleTap = {
                        haptics.confirm()
                        showHeartBurst = true
                        onDoubleTapLike()
                    }
                )
            }
            .testTag("reel_page_${post.id}")
    ) {
        if (currentBitmap != null) {
            Image(
                bitmap = currentBitmap.asImageBitmap(),
                contentDescription = post.caption.ifBlank { "Reel by @${post.authorAlias}" },
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = activeScale
                        scaleY = activeScale
                    }
            )
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer
                            )
                        )
                    )
                    .padding(32.dp)
            ) {
                Text(
                    text = post.caption.ifBlank { "Audio moment" },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        // Bottom gradient scrim for readable overlay text
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, scrimColor.copy(alpha = 0.85f))
                    )
                )
        )

        // Carousel slide indicators if >1 image
        if (images.size > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 64.dp, start = 20.dp, end = 20.dp)
                    .fillMaxWidth()
            ) {
                repeat(images.size) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(
                                if (idx == slideIdx) MaterialTheme.colorScheme.inverseOnSurface
                                else MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.35f)
                            )
                    )
                }
            }
        }

        // Double-tap heart burst
        AnimatedVisibility(
            visible = showHeartBurst,
            enter = scaleIn(
                initialScale = 0.4f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            ) + fadeIn(),
            exit = scaleOut(targetScale = 1.25f) + fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.inverseOnSurface,
                modifier = Modifier.size(96.dp)
            )
        }

        // Right-side action rail
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 24.dp)
        ) {
            ReelRailAction(
                icon = if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                tint = if (isLiked) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.inverseOnSurface,
                label = if (zenMode) null else "${post.reactionCount}",
                contentDescription = if (isLiked) "Unlike" else "Like",
                onClick = {
                    haptics.toggle(!isLiked)
                    onToggleReaction()
                },
                testTag = "reel_like_${post.id}"
            )
            ReelRailAction(
                icon = Icons.Outlined.ChatBubbleOutline,
                tint = MaterialTheme.colorScheme.inverseOnSurface,
                label = if (zenMode) null else "${post.commentCount}",
                contentDescription = "Comments",
                onClick = {
                    haptics.tap()
                    onOpenThread()
                },
                testTag = "reel_comments_${post.id}"
            )
            ReelRailAction(
                icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                tint = if (isSaved) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.inverseOnSurface,
                label = "Save",
                contentDescription = if (isSaved) "Remove bookmark" else "Save bookmark",
                onClick = {
                    haptics.toggle(!isSaved)
                    onToggleSave()
                },
                testTag = "reel_save_${post.id}"
            )
            ReelRailAction(
                icon = Icons.Rounded.Share,
                tint = MaterialTheme.colorScheme.inverseOnSurface,
                label = "Share",
                contentDescription = "Share Reel",
                onClick = {
                    haptics.tap()
                    onShareClick()
                },
                testTag = "reel_share_${post.id}"
            )
        }

        // Bottom-left author, metadata, caption, and soundtrack pill
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 82.dp, bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .clickable {
                        haptics.tap()
                        onOpenProfile()
                    }
                    .padding(vertical = 2.dp)
            ) {
                AvatarBadge(
                    alias = post.authorAlias,
                    avatarBase64 = post.authorAvatarBase64,
                    size = 34.dp
                )
                Text(
                    text = "@${post.authorAlias}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.inverseOnSurface
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = post.parsedCircle().label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            if (post.caption.isNotBlank()) {
                val mentionColor = MaterialTheme.colorScheme.primaryContainer
                val hashtagColor = MaterialTheme.colorScheme.secondaryContainer
                val annotated = remember(post.caption, mentionColor, hashtagColor) {
                    MentionUtils.buildMentionAnnotatedString(
                        text = post.caption,
                        mentionColor = mentionColor,
                        hashtagColor = hashtagColor,
                        onMentionClick = onMentionClick,
                        onHashtagClick = onHashtagClick
                    )
                }
                Text(
                    text = annotated,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable(onClick = onOpenThread)
                )
            }

            if (!post.musicLabel.isNullOrBlank() || !post.audioBase64.isNullOrBlank()) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .clip(CircleShape)
                        .then(
                            if (!post.audioBase64.isNullOrBlank()) {
                                Modifier.clickable {
                                    haptics.tap()
                                    onToggleAudio()
                                }
                            } else Modifier
                        )
                        .testTag("reel_audio_pill_${post.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                isPlayingAudio -> Icons.Rounded.Stop
                                !post.audioBase64.isNullOrBlank() -> Icons.Rounded.PlayArrow
                                else -> Icons.Rounded.MusicNote
                            },
                            contentDescription = if (isPlayingAudio) "Stop audio" else "Soundtrack",
                            tint = MaterialTheme.colorScheme.inverseOnSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        if (isPlayingAudio) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        val label = post.musicLabel?.takeIf { it.isNotBlank() }
                            ?: "Original audio · ${post.audioDurationSec ?: 1}s"
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReelRailAction(
    icon: ImageVector,
    tint: Color,
    label: String?,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(4.dp)
            .testTag(testTag)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.42f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.inverseOnSurface,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
