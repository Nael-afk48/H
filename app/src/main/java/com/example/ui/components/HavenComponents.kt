package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CommentsDisabled
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.example.data.Conversation
import com.example.data.HavenCircle
import com.example.data.Post
import com.example.data.ProfileStats
import com.example.data.UserProfile
import com.example.util.ImageUtils
import com.example.util.LocalHavenHaptics
import com.example.util.MentionUtils
import com.example.util.VoiceNotePlayer
import com.example.util.formatRelativeTime

@Composable
fun rememberDecodedBitmap(base64: String?): Bitmap? =
    remember(base64) { ImageUtils.decodeBase64ToBitmap(base64) }

@Composable
fun rememberRelativeTimeTicker(intervalMillis: Long = 30_000L): Long {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(intervalMillis) {
        while (true) {
            delay(intervalMillis)
            nowMillis = System.currentTimeMillis()
        }
    }
    return nowMillis
}

fun HavenCircle.icon(): ImageVector = when (this) {
    HavenCircle.DAILY_CALM -> Icons.Rounded.Contrast
    HavenCircle.PHOTOGRAPHY -> Icons.Rounded.PhotoCamera
    HavenCircle.BOOKS_MUSIC -> Icons.Rounded.MenuBook
    HavenCircle.MAKERS -> Icons.Rounded.Handyman
    HavenCircle.OUTDOORS -> Icons.Rounded.Landscape
}

@Composable
fun AvatarBadge(
    alias: String,
    avatarBase64: String?,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val bitmap = rememberDecodedBitmap(avatarBase64)
    val initial = alias.trim().removePrefix("@").firstOrNull()?.uppercaseChar()?.toString() ?: "H"

    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "@$alias avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostCard(
    post: Post,
    isLiked: Boolean,
    isSaved: Boolean = false,
    isOwnPost: Boolean,
    isReported: Boolean = false,
    zenMode: Boolean = false,
    selectedPollOption: Int? = null,
    onVotePoll: ((Int) -> Unit)? = null,
    onRepostClick: (() -> Unit)? = null,
    onToggleCommentsDisabled: (() -> Unit)? = null,
    onCommunityClick: ((String) -> Unit)? = null,
    onLocationClick: ((String) -> Unit)? = null,
    onPostClick: () -> Unit,
    onAuthorClick: () -> Unit,
    onToggleReaction: () -> Unit,
    onCommentClick: () -> Unit,
    onToggleSave: (() -> Unit)? = null,
    onShareClick: (() -> Unit)? = null,
    onReportClick: () -> Unit,
    onBlockClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditCaption: ((String) -> Unit)? = null,
    onTogglePin: (() -> Unit)? = null,
    onToggleArchive: (() -> Unit)? = null,
    onMentionClick: ((String) -> Unit)? = null,
    onHashtagClick: ((String) -> Unit)? = null,
    nowMillis: Long = System.currentTimeMillis(),
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showInsightsDialog by remember { mutableStateOf(false) }
    var triggerHeartBurst by remember(post.id) { mutableStateOf(false) }
    var isPlayingAudio by remember(post.id) { mutableStateOf(false) }
    val context = LocalContext.current
    val haptics = LocalHavenHaptics.current

    LaunchedEffect(triggerHeartBurst) {
        if (triggerHeartBurst) {
            delay(700L)
            triggerHeartBurst = false
        }
    }

    DisposableEffect(post.id) {
        onDispose {
            if (VoiceNotePlayer.currentPlayingId() == "post_audio_${post.id}") {
                VoiceNotePlayer.stop()
            }
        }
    }

    val savePulse = remember(post.id) { Animatable(1f) }
    var previousSaved by remember(post.id) { mutableStateOf(isSaved) }
    LaunchedEffect(isSaved) {
        if (isSaved != previousSaved) {
            previousSaved = isSaved
            if (isSaved) {
                savePulse.snapTo(1f)
                savePulse.animateTo(1.22f, spring(dampingRatio = 0.45f, stiffness = 500f))
                savePulse.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 360f))
            }
        }
    }

    val heartPulse = remember(post.id) { Animatable(1f) }
    val commentPulse = remember(post.id) { Animatable(1f) }
    var previousCommentCount by remember(post.id) { mutableLongStateOf(post.commentCount) }
    LaunchedEffect(post.commentCount) {
        if (post.commentCount > previousCommentCount) {
            commentPulse.snapTo(1f)
            commentPulse.animateTo(
                targetValue = 1.2f,
                animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f)
            )
            commentPulse.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = 360f)
            )
        }
        previousCommentCount = post.commentCount
    }
    var previousLiked by remember(post.id) { mutableStateOf(isLiked) }
    LaunchedEffect(isLiked) {
        if (isLiked != previousLiked) {
            previousLiked = isLiked
            if (isLiked) {
                heartPulse.snapTo(1f)
                heartPulse.animateTo(
                    targetValue = 1.24f,
                    animationSpec = spring(dampingRatio = 0.45f, stiffness = 520f)
                )
                heartPulse.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.6f, stiffness = 360f)
                )
            } else {
                heartPulse.snapTo(0.88f)
                heartPulse.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f)
                )
            }
        }
    }

    val likeContainerColor by animateColorAsState(
        targetValue = if (isLiked) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "like_container_color"
    )
    val likeContentColor by animateColorAsState(
        targetValue = if (isLiked) {
            MaterialTheme.colorScheme.secondary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 220),
        label = "like_content_color"
    )
    val likeBorderColor by animateColorAsState(
        targetValue = if (isLiked) {
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "like_border_color"
    )
    val images = remember(post.id, post.imageBase64, post.imagesBase64) { post.allImages() }
    val circle = post.parsedCircle()

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onPostClick)
            .testTag("post_card_${post.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(MaterialTheme.shapes.small)
                        .clickable(onClick = onAuthorClick)
                        .padding(vertical = 4.dp)
                        .testTag("post_author_${post.id}")
                ) {
                    AvatarBadge(
                        alias = post.authorAlias,
                        avatarBase64 = post.authorAvatarBase64,
                        size = 42.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "@${post.authorAlias}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!post.collaboratorAlias.isNullOrBlank()) {
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                                ) {
                                    Text(
                                        text = "with @${post.collaboratorAlias}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            if (isOwnPost) {
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "You",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            } else if (isReported) {
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                                ) {
                                    Text(
                                        text = "Reported",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            if (post.pinned && !post.archived) {
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PushPin,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Text(
                                            text = "Pinned",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                            if (post.archived) {
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "Archived",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = circle.icon(),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = circle.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            val relativeTime = formatRelativeTime(post.createdAt, nowMillis)
                            Text(
                                text = "·",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                            Text(
                                text = relativeTime,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                maxLines = 1,
                                modifier = Modifier
                                    .semantics { contentDescription = "Posted $relativeTime" }
                                    .testTag("post_timestamp_${post.id}")
                            )
                        }
                    }
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("post_menu_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Post options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        if (isOwnPost) {
                            DropdownMenuItem(
                                text = { Text("View insights") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.AutoGraph, contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    showInsightsDialog = true
                                }
                            )
                            if (onEditCaption != null) {
                                DropdownMenuItem(
                                    text = { Text("Edit caption") },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Edit, contentDescription = null)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        showEditDialog = true
                                    }
                                )
                            }
                            if (onTogglePin != null && !post.archived) {
                                DropdownMenuItem(
                                    text = { Text(if (post.pinned) "Unpin from profile" else "Pin to profile") },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.PushPin, contentDescription = null)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onTogglePin()
                                    }
                                )
                            }
                            if (onToggleArchive != null) {
                                DropdownMenuItem(
                                    text = { Text(if (post.archived) "Restore to profile" else "Archive moment") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (post.archived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onToggleArchive()
                                    }
                                )
                            }
                            if (onToggleCommentsDisabled != null) {
                                DropdownMenuItem(
                                    text = { Text(if (post.commentsDisabled) "Enable replies" else "Turn off replies") },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.CommentsDisabled, contentDescription = null)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onToggleCommentsDisabled()
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Delete post") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteClick()
                                }
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text(if (isReported) "Already reported" else "Report post") },
                                enabled = !isReported,
                                leadingIcon = {
                                    Icon(Icons.Rounded.Flag, contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onReportClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Block @${post.authorAlias}") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Block, contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onBlockClick()
                                }
                            )
                        }
                    }
                }
            }

            val hasMetadataBadges = post.isClip() ||
                !post.musicLabel.isNullOrBlank() ||
                !post.audioBase64.isNullOrBlank() ||
                !post.locationLabel.isNullOrBlank() ||
                !post.communityName.isNullOrBlank() ||
                !post.sponsoredLabel.isNullOrBlank() ||
                !post.productTagTitle.isNullOrBlank()
            if (hasMetadataBadges) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (post.isClip()) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.testTag("post_clip_badge_${post.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SlowMotionVideo,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Reel Clip",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                    if (!post.musicLabel.isNullOrBlank() || !post.audioBase64.isNullOrBlank()) {
                        val hasAudio = !post.audioBase64.isNullOrBlank()
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (isPlayingAudio) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.small)
                                .then(
                                    if (hasAudio) {
                                        Modifier.clickable {
                                            haptics.tap()
                                            val audio = post.audioBase64 ?: return@clickable
                                            val playKey = "post_audio_${post.id}"
                                            if (isPlayingAudio) {
                                                VoiceNotePlayer.stop()
                                                isPlayingAudio = false
                                            } else {
                                                isPlayingAudio = VoiceNotePlayer.play(context, playKey, audio) {
                                                    isPlayingAudio = false
                                                }
                                            }
                                        }
                                    } else Modifier
                                )
                                .testTag("post_music_badge_${post.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        isPlayingAudio -> Icons.Rounded.Stop
                                        hasAudio -> Icons.Rounded.PlayArrow
                                        else -> Icons.Rounded.MusicNote
                                    },
                                    contentDescription = if (hasAudio) "Play audio" else null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                if (isPlayingAudio) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                val label = buildString {
                                    append(post.musicLabel?.takeIf { it.isNotBlank() } ?: "Audio clip")
                                    if (post.audioDurationSec != null) {
                                        append(" · ${post.audioDurationSec}s")
                                    }
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (!post.locationLabel.isNullOrBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.small)
                                .then(
                                    if (onLocationClick != null) {
                                        Modifier.clickable { onLocationClick(post.locationLabel) }
                                    } else Modifier
                                )
                                .testTag("post_location_badge_${post.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = post.locationLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (!post.communityName.isNullOrBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.small)
                                .then(
                                    if (onCommunityClick != null && !post.communityId.isNullOrBlank()) {
                                        Modifier.clickable { onCommunityClick(post.communityId) }
                                    } else Modifier
                                )
                                .testTag("post_community_badge_${post.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Forum,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = post.communityName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (!post.productTagTitle.isNullOrBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.testTag("post_product_badge_${post.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storefront,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                val pricePart = post.productTagPrice?.takeIf { it.isNotBlank() }?.let { " · $it" } ?: ""
                                Text(
                                    text = "${post.productTagTitle}$pricePart",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (!post.sponsoredLabel.isNullOrBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = post.sponsoredLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            if (images.size > 1) {
                Spacer(modifier = Modifier.height(12.dp))
                val pagerState = rememberPagerState(pageCount = { images.size })
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(post.id, isLiked) {
                                detectTapGestures(
                                    onTap = { onPostClick() },
                                    onDoubleTap = {
                                        haptics.confirm()
                                        triggerHeartBurst = true
                                        if (!isLiked) onToggleReaction()
                                    }
                                )
                            }
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(if (post.isClip()) 9f / 12f else 4f / 3f)
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .testTag("post_carousel_${post.id}")
                        ) { page ->
                            val bmp = rememberDecodedBitmap(images[page])
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Photo ${page + 1} of ${images.size} by @${post.authorAlias}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "${pagerState.currentPage + 1}/${images.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        androidx.compose.animation.AnimatedVisibility(
                            visible = triggerHeartBurst,
                            enter = scaleIn(
                                initialScale = 0.45f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            ) + fadeIn(),
                            exit = scaleOut(targetScale = 1.25f) + fadeOut(),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.inverseOnSurface,
                                modifier = Modifier.size(72.dp)
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        repeat(images.size) { idx ->
                            val active = pagerState.currentPage == idx
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(if (active) 7.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (active) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant
                                    )
                            )
                        }
                    }
                }
            } else if (images.size == 1) {
                val postBitmap = rememberDecodedBitmap(images.first())
                if (postBitmap != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(post.id, isLiked) {
                                detectTapGestures(
                                    onTap = { onPostClick() },
                                    onDoubleTap = {
                                        haptics.confirm()
                                        triggerHeartBurst = true
                                        if (!isLiked) onToggleReaction()
                                    }
                                )
                            }
                    ) {
                        Image(
                            bitmap = postBitmap.asImageBitmap(),
                            contentDescription = post.caption.ifBlank { "Shared photo by @${post.authorAlias}" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(if (post.isClip()) 9f / 12f else 4f / 3f)
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                        androidx.compose.animation.AnimatedVisibility(
                            visible = triggerHeartBurst,
                            enter = scaleIn(
                                initialScale = 0.45f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            ) + fadeIn(),
                            exit = scaleOut(targetScale = 1.25f) + fadeOut(),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.inverseOnSurface,
                                modifier = Modifier.size(72.dp)
                            )
                        }
                    }
                }
            }

            if (post.caption.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                val mentionColor = MaterialTheme.colorScheme.secondary
                val hashtagColor = MaterialTheme.colorScheme.primary
                val annotatedCaption = remember(post.caption, mentionColor, hashtagColor, onMentionClick, onHashtagClick) {
                    MentionUtils.buildMentionAnnotatedString(
                        text = post.caption,
                        mentionColor = mentionColor,
                        hashtagColor = hashtagColor,
                        onMentionClick = onMentionClick?.let { callback ->
                            { alias ->
                                haptics.tap()
                                callback(alias)
                            }
                        },
                        onHashtagClick = onHashtagClick?.let { callback ->
                            { tag ->
                                haptics.tap()
                                callback(tag)
                            }
                        }
                    )
                }
                Text(
                    text = annotatedCaption,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (!post.repostedAuthorAlias.isNullOrBlank() && !post.repostedCaption.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quoted_repost_${post.id}")
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Repeat,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Reposted from @${post.repostedAuthorAlias}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Text(
                            text = post.repostedCaption,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (post.hasPoll()) {
                Spacer(modifier = Modifier.height(12.dp))
                val totalVotes = post.totalPollVotes()
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_poll_${post.id}")
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Poll,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = post.pollQuestion.orEmpty(),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        post.pollOptions.forEachIndexed { idx, optionLabel ->
                            val votes = post.pollVotes[idx.toString()] ?: 0L
                            val isSelected = selectedPollOption == idx
                            val fraction = if (totalVotes > 0L) votes.toFloat() / totalVotes.toFloat() else 0f
                            val animatedFraction by animateFloatAsState(
                                targetValue = if (selectedPollOption != null && !zenMode) fraction else 0f,
                                animationSpec = tween(320),
                                label = "poll_bar_$idx"
                            )
                            val pct = if (totalVotes > 0L) ((votes * 100L) / totalVotes).toInt() else 0
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable(enabled = onVotePoll != null) {
                                        haptics.tick()
                                        onVotePoll?.invoke(idx)
                                    }
                                    .testTag("poll_option_${post.id}_$idx")
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (animatedFraction > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(animatedFraction.coerceIn(0f, 1f))
                                                .matchParentSize()
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                                )
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 9.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Selected option",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                            Text(
                                                text = optionLabel,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        if (!zenMode && selectedPollOption != null) {
                                            Text(
                                                text = "$pct%",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (!zenMode) {
                            Text(
                                text = if (totalVotes == 1L) "1 vote" else "$totalVotes votes",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (post.commentsDisabled) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CommentsDisabled,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Replies turned off",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = likeContainerColor,
                    border = BorderStroke(1.dp, likeBorderColor),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(role = Role.Button) {
                            haptics.toggle(!isLiked)
                            onToggleReaction()
                        }
                        .semantics {
                            selected = isLiked
                            contentDescription = if (isLiked) {
                                "Liked, ${post.reactionCount} likes. Tap to unlike"
                            } else {
                                "Like post, ${post.reactionCount} likes"
                            }
                        }
                        .testTag("react_button_${post.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        AnimatedContent(
                            targetState = isLiked,
                            transitionSpec = {
                                (fadeIn(tween(150)) + scaleIn(initialScale = 0.78f, animationSpec = tween(160)))
                                    .togetherWith(
                                        fadeOut(tween(110)) + scaleOut(targetScale = 0.78f, animationSpec = tween(110))
                                    )
                            },
                            label = "heart_icon_transition"
                        ) { liked ->
                            Icon(
                                imageVector = if (liked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                tint = likeContentColor,
                                modifier = Modifier
                                    .size(18.dp)
                                    .scale(heartPulse.value)
                            )
                        }
                        if (!zenMode) {
                            Spacer(modifier = Modifier.width(6.dp))
                            AnimatedContent(
                                targetState = post.reactionCount,
                                transitionSpec = {
                                    if (targetState >= initialState) {
                                        (slideInVertically(tween(180)) { it / 2 } + fadeIn(tween(150)))
                                            .togetherWith(
                                                slideOutVertically(tween(150)) { -it / 2 } + fadeOut(tween(120))
                                            )
                                    } else {
                                        (slideInVertically(tween(180)) { -it / 2 } + fadeIn(tween(150)))
                                            .togetherWith(
                                                slideOutVertically(tween(150)) { it / 2 } + fadeOut(tween(120))
                                            )
                                    }
                                },
                                label = "like_count_transition"
                            ) { count ->
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isLiked) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onCommentClick)
                        .testTag("comment_button_${post.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Open replies",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(18.dp)
                                .scale(commentPulse.value)
                        )
                        if (!zenMode) {
                            Spacer(modifier = Modifier.width(6.dp))
                            AnimatedContent(
                                targetState = post.commentCount,
                                transitionSpec = {
                                    if (targetState >= initialState) {
                                        (slideInVertically(tween(180)) { it / 2 } + fadeIn(tween(150)))
                                            .togetherWith(
                                                slideOutVertically(tween(150)) { -it / 2 } + fadeOut(tween(120))
                                            )
                                    } else {
                                        (slideInVertically(tween(180)) { -it / 2 } + fadeIn(tween(150)))
                                            .togetherWith(
                                                slideOutVertically(tween(150)) { it / 2 } + fadeOut(tween(120))
                                            )
                                    }
                                },
                                label = "comment_count_transition"
                            ) { count ->
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (onRepostClick != null) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(role = Role.Button) {
                                haptics.tap()
                                onRepostClick()
                            }
                            .semantics { contentDescription = "Repost moment" }
                            .testTag("repost_button_${post.id}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Repeat,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (onToggleSave != null) {
                    val saveContainer by animateColorAsState(
                        targetValue = if (isSaved) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        animationSpec = tween(200),
                        label = "save_container_color"
                    )
                    val saveTint by animateColorAsState(
                        targetValue = if (isSaved) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(200),
                        label = "save_icon_tint"
                    )
                    Surface(
                        shape = CircleShape,
                        color = saveContainer,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(role = Role.Button) {
                                haptics.toggle(!isSaved)
                                onToggleSave()
                            }
                            .semantics {
                                selected = isSaved
                                contentDescription = if (isSaved) "Remove bookmark" else "Save bookmark"
                            }
                            .testTag("save_button_${post.id}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                tint = saveTint,
                                modifier = Modifier
                                    .size(18.dp)
                                    .scale(savePulse.value)
                            )
                        }
                    }
                }

                if (onShareClick != null) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(role = Role.Button) {
                                haptics.tap()
                                onShareClick()
                            }
                            .semantics { contentDescription = "Share post" }
                            .testTag("share_button_${post.id}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog && onEditCaption != null) {
        var editedText by remember(post.caption) { mutableStateOf(post.caption) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit caption") },
            text = {
                OutlinedTextField(
                    value = editedText,
                    onValueChange = { if (it.length <= 280) editedText = it },
                    label = { Text("Caption") },
                    minLines = 2,
                    maxLines = 5,
                    supportingText = { Text("${editedText.length}/280") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_caption_input")
                )
            },
            confirmButton = {
                TextButton(
                    enabled = editedText.trim().isNotEmpty(),
                    onClick = {
                        onEditCaption(editedText.trim())
                        showEditDialog = false
                    },
                    modifier = Modifier.testTag("save_caption_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showInsightsDialog) {
        PostInsightsDialog(
            post = post,
            onDismiss = { showInsightsDialog = false }
        )
    }
}

@Composable
fun ReportPostDialog(
    targetAlias: String,
    postPreview: String = "",
    onDismiss: () -> Unit,
    onSubmit: (reason: String, alsoBlockAuthor: Boolean) -> Unit
) {
    val presetReasons = listOf(
        "Spam or unwanted promotion",
        "Harassment or unkind behavior",
        "Sensitive or inappropriate content",
        "Misleading or impersonation",
        "Other"
    )
    var selectedReason by remember { mutableStateOf(presetReasons.first()) }
    var customNote by remember { mutableStateOf("") }
    var alsoBlockAuthor by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Report @$targetAlias's post",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (postPreview.isNotBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "\"$postPreview\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
                Text(
                    text = "Reported posts are hidden from your feed. Choose a reason:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                presetReasons.forEach { reason ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable { selectedReason = reason }
                            .padding(vertical = 3.dp)
                            .testTag("report_reason_${reason.take(8).lowercase().replace(" ", "_")}")
                    ) {
                        RadioButton(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = reason, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (selectedReason == "Other") {
                    OutlinedTextField(
                        value = customNote,
                        onValueChange = { if (it.length <= 200) customNote = it },
                        label = { Text("Brief reason") },
                        supportingText = { Text("${customNote.length}/200") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("report_custom_reason_input")
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { alsoBlockAuthor = !alsoBlockAuthor }
                        .padding(vertical = 4.dp)
                        .testTag("report_also_block_toggle")
                ) {
                    Checkbox(
                        checked = alsoBlockAuthor,
                        onCheckedChange = { alsoBlockAuthor = it }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "Also block @$targetAlias",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Hide all their posts and replies",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            val finalReason = if (selectedReason == "Other") customNote.trim() else selectedReason
            TextButton(
                enabled = finalReason.length >= 3,
                onClick = { onSubmit(finalReason, alsoBlockAuthor) },
                modifier = Modifier.testTag("submit_report_button")
            ) {
                Text("Submit Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun BlockUserConfirmDialog(
    targetAlias: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Block @$targetAlias?",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = "You won't see posts, replies, or alerts from @$targetAlias. You can unblock them anytime in Privacy or Safety settings.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_block_user_button")
            ) {
                Text("Block")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun EmptySanctuaryCard(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Diamond,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onActionClick,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.testTag("empty_state_action_button")
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun ProfileStatsCard(
    stats: ProfileStats,
    isOwnProfile: Boolean,
    modifier: Modifier = Modifier
) {
    val momentsCount by animateIntAsState(stats.totalMoments, tween(450), label = "stat_moments")
    val reactionsCount by animateIntAsState(stats.totalReactions, tween(450), label = "stat_reactions")
    val repliesCount by animateIntAsState(stats.totalReplies, tween(450), label = "stat_replies")
    val fourthValue by animateIntAsState(
        if (isOwnProfile) stats.totalSaved else stats.circleBreakdown.size,
        tween(450),
        label = "stat_fourth"
    )

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_stats_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(16.dp)
        ) {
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
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Activity indicator",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (isOwnProfile && stats.scheduledCount > 0) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "${stats.scheduledCount} scheduled",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatMetricTile(
                    value = momentsCount,
                    label = "Moments",
                    modifier = Modifier.weight(1f)
                )
                StatMetricTile(
                    value = reactionsCount,
                    label = "Likes",
                    modifier = Modifier.weight(1f)
                )
                StatMetricTile(
                    value = repliesCount,
                    label = "Replies",
                    modifier = Modifier.weight(1f)
                )
                StatMetricTile(
                    value = fourthValue,
                    label = if (isOwnProfile) "Saved" else "Circles",
                    modifier = Modifier.weight(1f)
                )
            }

            if (stats.circleBreakdown.isNotEmpty() && stats.totalMoments > 0) {
                val segmentColors = listOf(
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.secondary,
                    MaterialTheme.colorScheme.tertiary,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    ) {
                        stats.circleBreakdown.forEachIndexed { index, (_, count) ->
                            val fraction = (count.toFloat() / stats.totalMoments.toFloat()).coerceAtLeast(0.05f)
                            Box(
                                modifier = Modifier
                                    .weight(fraction)
                                    .fillMaxSize()
                                    .background(segmentColors[index % segmentColors.size])
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        stats.circleBreakdown.take(3).forEachIndexed { index, (circle, count) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(segmentColors[index % segmentColors.size])
                                )
                                Text(
                                    text = "${circle.label} · $count",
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
    }
}

@Composable
private fun StatMetricTile(
    value: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
        ) {
            Text(
                text = "$value",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun MentionSuggestionsStrip(
    candidates: List<UserProfile>,
    onSelectAlias: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (candidates.isEmpty()) return
    val haptics = LocalHavenHaptics.current
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("mention_suggestions_strip")
    ) {
        items(candidates, key = { it.uid }) { person ->
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        haptics.tick()
                        onSelectAlias(person.alias)
                    }
                    .testTag("mention_suggestion_${person.alias}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    AvatarBadge(
                        alias = person.alias,
                        avatarBase64 = person.avatarBase64,
                        size = 22.dp
                    )
                    Text(
                        text = "@${person.alias}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun RepostPostDialog(
    post: Post,
    onDismiss: () -> Unit,
    onConfirm: (note: String) -> Unit
) {
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Repost @${post.authorAlias}'s moment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = post.previewText(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 220) note = it },
                    label = { Text("Add a thought (optional)") },
                    placeholder = { Text("Why this resonated with you…") },
                    minLines = 2,
                    maxLines = 4,
                    supportingText = { Text("${note.length}/220") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("repost_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(note.trim()) },
                modifier = Modifier.testTag("confirm_repost_button")
            ) {
                Text("Repost")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SharePostSheetDialog(
    post: Post,
    currentUserId: String,
    conversations: List<Conversation>,
    contacts: List<UserProfile>,
    onDismiss: () -> Unit,
    onSendToPeer: (peer: UserProfile, note: String) -> Unit,
    onSendToConversation: (conversation: Conversation, note: String) -> Unit,
    onShareExternal: () -> Unit
) {
    var note by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }

    val filteredPeers = remember(contacts, search, currentUserId) {
        contacts.filter { it.uid != currentUserId }
            .filter {
                search.isBlank() ||
                    it.alias.contains(search.trim(), ignoreCase = true) ||
                    it.displayName.contains(search.trim(), ignoreCase = true)
            }
            .take(8)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share @${post.authorAlias}'s moment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 160) note = it },
                    label = { Text("Add a message (optional)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_dm_note_input")
                )
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Filter friends or groups…") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_dm_search_input")
                )
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                ) {
                    val matchingConvs = conversations.filter { conv ->
                        search.isBlank() || conv.peerAlias(currentUserId).contains(search.trim(), ignoreCase = true)
                    }.take(4)
                    items(matchingConvs, key = { "conv_${it.id}" }) { conv ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable {
                                    onSendToConversation(conv, note.trim())
                                }
                                .testTag("share_conv_${conv.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    AvatarBadge(
                                        alias = conv.peerAlias(currentUserId),
                                        avatarBase64 = if (conv.isGroup) null else conv.peerAvatar(currentUserId),
                                        size = 32.dp
                                    )
                                    Text(
                                        text = if (conv.isGroup) conv.peerAlias(currentUserId) else "@${conv.peerAlias(currentUserId)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Send in DM",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    items(filteredPeers, key = { "peer_${it.uid}" }) { person ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable {
                                    onSendToPeer(person, note.trim())
                                }
                                .testTag("share_peer_${person.uid}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    AvatarBadge(
                                        alias = person.alias,
                                        avatarBase64 = person.avatarBase64,
                                        size = 32.dp
                                    )
                                    Text(
                                        text = "@${person.alias}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Send in DM",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                HorizontalDivider()
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onShareExternal()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_external_sheet_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share outside haven")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}



