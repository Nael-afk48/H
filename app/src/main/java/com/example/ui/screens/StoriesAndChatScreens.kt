package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.Conversation
import com.example.data.DirectMessage
import com.example.data.StoryAudience
import com.example.data.StoryItem
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.AlertsSkeletonList
import com.example.ui.components.AvatarBadge
import com.example.ui.components.EmptySanctuaryCard
import com.example.ui.components.InAppCameraCaptureDialog
import com.example.ui.components.rememberDecodedBitmap
import com.example.ui.components.rememberRelativeTimeTicker
import com.example.util.ImageUtils
import com.example.util.LocalHavenHaptics
import com.example.util.VoiceNotePlayer
import com.example.util.VoiceNoteRecorder
import com.example.util.formatRelativeTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun StoriesStrip(
    stories: List<StoryItem>,
    currentProfile: UserProfile,
    onCreateStory: () -> Unit,
    onViewStory: (StoryItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHavenHaptics.current
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "24h Stories & Notes",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("stories_strip")
        ) {
            item(key = "add_story_tile") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .width(68.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .clickable {
                            haptics.tap()
                            onCreateStory()
                        }
                        .padding(vertical = 2.dp)
                        .testTag("add_story_button")
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        AvatarBadge(
                            alias = currentProfile.alias,
                            avatarBase64 = currentProfile.avatarBase64,
                            size = 56.dp
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.background),
                            modifier = Modifier.size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add 24h story or note",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "Your note",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            items(stories, key = { it.id }) { story ->
                val isCloseFriends = story.parsedAudience() == StoryAudience.CLOSE_FRIENDS
                val ringColor = if (isCloseFriends) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .width(72.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .clickable {
                            haptics.tap()
                            onViewStory(story)
                        }
                        .padding(vertical = 2.dp)
                        .testTag("story_ring_${story.id}")
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .border(width = 2.dp, color = ringColor, shape = CircleShape)
                                .padding(3.dp)
                        ) {
                            AvatarBadge(
                                alias = story.authorAlias,
                                avatarBase64 = story.authorAvatarBase64,
                                size = 54.dp
                            )
                        }
                        if (isCloseFriends) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondary,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.background),
                                modifier = Modifier.size(18.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = "Close Friends story",
                                        tint = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = if (story.authorId == currentProfile.uid) "You" else "@${story.authorAlias}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (story.noteText.isNotBlank()) {
                        Text(
                            text = story.noteText,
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

@Composable
fun CreateStoryDialog(
    closeFriendsCount: Int,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onPublish: (noteText: String, imageBase64: String?, audience: StoryAudience, musicLabel: String?, stickerText: String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHavenHaptics.current

    var noteText by remember { mutableStateOf("") }
    var imageBase64 by remember { mutableStateOf<String?>(null) }
    var audience by remember { mutableStateOf(StoryAudience.PUBLIC) }
    var musicLabel by remember { mutableStateOf("") }
    var stickerText by remember { mutableStateOf("") }
    var isProcessingPhoto by remember { mutableStateOf(false) }
    var showInAppCamera by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var statusError by remember { mutableStateOf<String?>(null) }
    val previewBitmap = rememberDecodedBitmap(imageBase64)

    fun processUri(uri: Uri) {
        scope.launch {
            isProcessingPhoto = true
            statusError = null
            val encoded = ImageUtils.compressUriToBase64(context, uri)
            isProcessingPhoto = false
            if (encoded == null) {
                statusError = "Could not load selected photo."
            } else {
                imageBase64 = encoded
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) processUri(uri) }

    val takePicture = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { ok ->
        val uri = pendingCameraUri
        if (ok && uri != null) processUri(uri)
    }

    val cameraPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) showInAppCamera = true
        else statusError = "Camera permission is required to capture a photo."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share 24h story or note") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Disappears automatically after 24 hours.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StoryAudience.entries.forEach { option ->
                        FilterChip(
                            selected = audience == option,
                            onClick = {
                                haptics.tick()
                                audience = option
                            },
                            label = {
                                Text(
                                    if (option == StoryAudience.CLOSE_FRIENDS) {
                                        "Close Friends ($closeFriendsCount)"
                                    } else {
                                        option.label
                                    }
                                )
                            },
                            modifier = Modifier.testTag("story_audience_${option.name}")
                        )
                    }
                }

                if (previewBitmap != null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            bitmap = previewBitmap.asImageBitmap(),
                            contentDescription = "Story photo preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(MaterialTheme.shapes.medium)
                        )
                        if (stickerText.isNotBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = stickerText.trim(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.inverseOnSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { imageBase64 = null },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove story photo")
                        }
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) showInAppCamera = true
                                else cameraPermission.launch(Manifest.permission.CAMERA)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("story_camera_button")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Camera")
                        }
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("story_gallery_button")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Photo")
                        }
                    }
                }

                if (isProcessingPhoto) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp))
                }
                if (statusError != null) {
                    Text(
                        text = statusError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { if (it.length <= 180) noteText = it },
                    label = { Text("Quick note") },
                    placeholder = { Text("What are you noticing today?") },
                    minLines = 2,
                    maxLines = 4,
                    supportingText = { Text("${noteText.length}/180") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("story_note_input")
                )

                Text(
                    text = "Music mood & sticker (optional)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Morning Acoustic", "Rainy Lo-Fi", "Warm Piano", "Sunset Synth")) { mood ->
                        FilterChip(
                            selected = musicLabel == mood,
                            onClick = { musicLabel = if (musicLabel == mood) "" else mood },
                            leadingIcon = { Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(14.dp)) },
                            label = { Text(mood) }
                        )
                    }
                }
                OutlinedTextField(
                    value = stickerText,
                    onValueChange = { if (it.length <= 60) stickerText = it.replace("\n", " ") },
                    label = { Text("Sticker badge") },
                    placeholder = { Text("e.g. 📍 Kyoto · Coffee break") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("story_sticker_input")
                )
            }
        },
        confirmButton = {
            Button(
                enabled = (noteText.isNotBlank() || !imageBase64.isNullOrBlank()) && !isBusy && !isProcessingPhoto,
                onClick = {
                    haptics.confirm()
                    onPublish(
                        noteText.trim(),
                        imageBase64,
                        audience,
                        musicLabel.trim().ifBlank { null },
                        stickerText.trim().ifBlank { null }
                    )
                },
                modifier = Modifier.testTag("publish_story_button")
            ) {
                Text("Share")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showInAppCamera) {
        InAppCameraCaptureDialog(
            onCaptured = { uri ->
                showInAppCamera = false
                processUri(uri)
            },
            onUseSystemCameraFallback = {
                showInAppCamera = false
                val uri = ImageUtils.createCameraPhotoUri(context)
                pendingCameraUri = uri
                takePicture.launch(uri)
            },
            onDismiss = { showInAppCamera = false }
        )
    }
}

@Composable
fun StoryViewerDialog(
    stories: List<StoryItem>,
    initialStoryId: String,
    currentUserId: String,
    onDismiss: () -> Unit,
    onOpenAuthor: (String) -> Unit,
    onDeleteStory: (String) -> Unit,
    onSaveHighlight: (title: String, story: StoryItem) -> Unit = { _, _ -> },
    onReplyStory: (story: StoryItem, message: String) -> Unit = { _, _ -> }
) {
    if (stories.isEmpty()) {
        onDismiss()
        return
    }
    val initialIndex = remember(initialStoryId, stories) {
        stories.indexOfFirst { it.id == initialStoryId }.coerceAtLeast(0)
    }
    var currentIndex by remember(initialStoryId) { mutableIntStateOf(initialIndex) }
    val safeIndex = currentIndex.coerceIn(0, stories.lastIndex)
    val story = stories[safeIndex]
    val isOwnStory = story.authorId == currentUserId
    val bitmap = rememberDecodedBitmap(story.imageBase64)
    val nowMillis = rememberRelativeTimeTicker()
    val haptics = LocalHavenHaptics.current

    var progress by remember(story.id) { mutableFloatStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var replyText by remember(story.id) { mutableStateOf("") }
    var showHighlightDialog by remember { mutableStateOf(false) }
    var highlightTitle by remember { mutableStateOf("Favorites") }

    val timerPaused = isHolding || replyText.isNotBlank() || showHighlightDialog

    LaunchedEffect(story.id, timerPaused) {
        val totalMs = 5_000L
        val stepMs = 50L
        while (progress < 1f) {
            delay(stepMs)
            if (!timerPaused) {
                progress = (progress + (stepMs.toFloat() / totalMs.toFloat())).coerceAtMost(1f)
            }
        }
        if (safeIndex < stories.lastIndex) {
            currentIndex = safeIndex + 1
        } else {
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .widthIn(max = 520.dp)
                .pointerInput(safeIndex, stories.size) {
                    detectTapGestures(
                        onPress = {
                            isHolding = true
                            tryAwaitRelease()
                            isHolding = false
                        },
                        onTap = { offset ->
                            if (offset.x < size.width * 0.35f) {
                                if (safeIndex > 0) currentIndex = safeIndex - 1
                                else progress = 0f
                            } else if (offset.x > size.width * 0.65f) {
                                if (safeIndex < stories.lastIndex) currentIndex = safeIndex + 1
                                else onDismiss()
                            }
                        }
                    )
                }
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                // Multi-story progress segments
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    stories.forEachIndexed { idx, _ ->
                        val segProgress = when {
                            idx < safeIndex -> 1f
                            idx == safeIndex -> progress
                            else -> 0f
                        }
                        LinearProgressIndicator(
                            progress = { segProgress },
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(CircleShape)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.small)
                            .clickable {
                                onDismiss()
                                onOpenAuthor(story.authorId)
                            }
                    ) {
                        AvatarBadge(
                            alias = story.authorAlias,
                            avatarBase64 = story.authorAvatarBase64,
                            size = 38.dp
                        )
                        Column {
                            Text(
                                text = "@${story.authorAlias}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${formatRelativeTime(story.createdAt, nowMillis)} · ${story.parsedAudience().label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (isOwnStory) {
                        TextButton(
                            onClick = { showHighlightDialog = true },
                            modifier = Modifier.testTag("save_story_highlight_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Highlight")
                        }
                        IconButton(
                            onClick = {
                                onDeleteStory(story.id)
                                if (stories.size <= 1) onDismiss()
                            },
                            modifier = Modifier.testTag("delete_story_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete story"
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close story")
                    }
                }

                if (!story.musicLabel.isNullOrBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.testTag("story_music_chip")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(14.dp))
                            Text(
                                text = story.musicLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                if (bitmap != null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = story.noteText.ifBlank { "Story photo" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(MaterialTheme.shapes.large)
                        )
                        if (!story.stickerText.isNullOrBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.74f),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = story.stickerText,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.inverseOnSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                } else if (!story.stickerText.isNullOrBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = story.stickerText,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                if (story.noteText.isNotBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = story.noteText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                if (!isOwnStory) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("🤍", "🔥", "👏", "✨").forEach { emoji ->
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable {
                                            haptics.confirm()
                                            onReplyStory(story, "Reacted $emoji to your story")
                                        }
                                ) {
                                    Text(
                                        text = emoji,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = replyText,
                                onValueChange = { if (it.length <= 200) replyText = it },
                                placeholder = { Text("Reply to @${story.authorAlias}…") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("story_dm_reply_input")
                            )
                            IconButton(
                                enabled = replyText.trim().isNotEmpty(),
                                onClick = {
                                    val msg = replyText.trim()
                                    if (msg.isNotEmpty()) {
                                        haptics.confirm()
                                        onReplyStory(story, msg)
                                        replyText = ""
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("story_dm_reply_send")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send story reply")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showHighlightDialog) {
        AlertDialog(
            onDismissRequest = { showHighlightDialog = false },
            title = { Text("Save to Story Highlight") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Favorites", "Travel", "Daily Calm", "Studio")) { preset ->
                            FilterChip(
                                selected = highlightTitle == preset,
                                onClick = { highlightTitle = preset },
                                label = { Text(preset) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = highlightTitle,
                        onValueChange = { if (it.length <= 32) highlightTitle = it },
                        label = { Text("Highlight name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("highlight_title_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = highlightTitle.trim().isNotEmpty(),
                    onClick = {
                        onSaveHighlight(highlightTitle.trim(), story)
                        showHighlightDialog = false
                    },
                    modifier = Modifier.testTag("confirm_save_highlight_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showHighlightDialog = false }) { Text("Cancel") }
            }
        )
    }
}

private enum class InboxFilter(val label: String) {
    ALL("All"),
    FOLLOWING("Following"),
    REQUESTS("Requests")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ConversationsScreen(
    currentUserId: String,
    conversations: List<Conversation>,
    availableContacts: List<UserProfile>,
    followingIds: Set<String> = emptySet(),
    onBack: () -> Unit,
    onOpenChat: (peerUid: String, peerAlias: String) -> Unit,
    onOpenGroupChat: (conversationId: String, title: String) -> Unit = { _, _ -> },
    onCreateGroupChat: (members: List<UserProfile>, groupName: String, initialMsg: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val haptics = LocalHavenHaptics.current
    val nowMillis = rememberRelativeTimeTicker()
    var showNewChatDialog by remember { mutableStateOf(false) }
    var showGroupDialog by remember { mutableStateOf(false) }
    var inboxFilter by remember { mutableStateOf(InboxFilter.ALL) }

    val filteredConversations = remember(conversations, inboxFilter, followingIds, currentUserId) {
        when (inboxFilter) {
            InboxFilter.ALL -> conversations
            InboxFilter.FOLLOWING -> conversations.filter { conv ->
                conv.isGroup || conv.peerUid(currentUserId) in followingIds
            }
            InboxFilter.REQUESTS -> conversations.filter { conv ->
                !conv.isGroup && conv.peerUid(currentUserId) !in followingIds
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Direct messages", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            haptics.tap()
                            onBack()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("messages_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (availableContacts.size >= 2) {
                        IconButton(
                            onClick = { showGroupDialog = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("new_group_chat_button")
                        ) {
                            Icon(Icons.Rounded.GroupAdd, contentDescription = "New group chat")
                        }
                    }
                    TextButton(
                        onClick = { showNewChatDialog = true },
                        modifier = Modifier.testTag("new_message_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New")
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
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    InboxFilter.entries.forEach { tab ->
                        FilterChip(
                            selected = inboxFilter == tab,
                            onClick = {
                                haptics.tick()
                                inboxFilter = tab
                            },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("inbox_filter_${tab.name}")
                        )
                    }
                }

                if (filteredConversations.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        EmptySanctuaryCard(
                            title = if (inboxFilter == InboxFilter.REQUESTS) "No message requests" else "No messages yet",
                            subtitle = if (inboxFilter == InboxFilter.REQUESTS) {
                                "Messages from people you don't follow appear here."
                            } else {
                                "Start a quiet one-to-one or group conversation with someone from your circles."
                            },
                            actionLabel = if (availableContacts.isNotEmpty() && inboxFilter != InboxFilter.REQUESTS) "Start Conversation" else null,
                            onActionClick = if (availableContacts.isNotEmpty() && inboxFilter != InboxFilter.REQUESTS) ({ showNewChatDialog = true }) else null
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredConversations, key = { it.id }) { conv ->
                            val peerUid = conv.peerUid(currentUserId)
                            val peerAlias = conv.peerAlias(currentUserId)
                            val peerAvatar = conv.peerAvatar(currentUserId)
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.large)
                                    .clickable {
                                        haptics.tap()
                                        if (conv.isGroup) {
                                            onOpenGroupChat(conv.id, peerAlias)
                                        } else {
                                            onOpenChat(peerUid, peerAlias)
                                        }
                                    }
                                    .animateItem()
                                    .testTag("conversation_card_${conv.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    if (conv.isGroup) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Group,
                                                    contentDescription = "Group chat",
                                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            }
                                        }
                                    } else {
                                        AvatarBadge(alias = peerAlias, avatarBase64 = peerAvatar, size = 44.dp)
                                    }
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = if (conv.isGroup) peerAlias else "@$peerAlias",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = formatRelativeTime(conv.updatedAt, nowMillis),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = if (conv.lastMessageSenderId == currentUserId) {
                                                "You: ${conv.lastMessageText}"
                                            } else {
                                                conv.lastMessageText
                                            },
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
    }

    if (showNewChatDialog) {
        var filter by remember { mutableStateOf("") }
        val filtered = remember(availableContacts, filter) {
            val clean = filter.trim().removePrefix("@")
            if (clean.isBlank()) availableContacts.take(12)
            else availableContacts.filter {
                it.alias.contains(clean, ignoreCase = true) ||
                    it.displayName.contains(clean, ignoreCase = true)
            }.take(12)
        }
        AlertDialog(
            onDismissRequest = { showNewChatDialog = false },
            title = { Text("Start a direct message") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = filter,
                        onValueChange = { filter = it.take(40) },
                        placeholder = { Text("Search @alias…") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (filtered.isEmpty()) {
                        Text(
                            text = "No matching discoverable members.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            filtered.take(6).forEach { person ->
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(MaterialTheme.shapes.medium)
                                        .clickable {
                                            showNewChatDialog = false
                                            onOpenChat(person.uid, person.alias)
                                        }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.padding(10.dp)
                                    ) {
                                        AvatarBadge(
                                            alias = person.alias,
                                            avatarBase64 = person.avatarBase64,
                                            size = 32.dp
                                        )
                                        Text(
                                            text = "@${person.alias}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNewChatDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showGroupDialog) {
        var groupName by remember { mutableStateOf("") }
        var initialMsg by remember { mutableStateOf("") }
        var selectedIds by remember { mutableStateOf(setOf<String>()) }

        AlertDialog(
            onDismissRequest = { showGroupDialog = false },
            title = { Text("New group conversation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { if (it.length <= 40) groupName = it },
                        label = { Text("Group name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = initialMsg,
                        onValueChange = { if (it.length <= 200) initialMsg = it },
                        label = { Text("Opening message") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Select at least 2 members (${selectedIds.size} selected):",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    availableContacts.take(6).forEach { person ->
                        val checked = person.uid in selectedIds
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .clickable {
                                    selectedIds = if (checked) selectedIds - person.uid else selectedIds + person.uid
                                }
                                .padding(vertical = 2.dp)
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    selectedIds = if (checked) selectedIds - person.uid else selectedIds + person.uid
                                }
                            )
                            Text("@${person.alias}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                val chosenMembers = availableContacts.filter { it.uid in selectedIds }
                Button(
                    enabled = chosenMembers.size >= 2 && groupName.trim().length >= 2 && initialMsg.isNotBlank(),
                    onClick = {
                        showGroupDialog = false
                        onCreateGroupChat(chosenMembers, groupName.trim(), initialMsg.trim())
                    },
                    modifier = Modifier.testTag("confirm_group_chat_button")
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGroupDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DirectChatScreen(
    currentProfile: UserProfile,
    peerProfile: UserProfile?,
    conversation: Conversation? = null,
    groupTitle: String? = null,
    initialDraft: String = "",
    messagesState: UiState<List<DirectMessage>>,
    aiDmRepliesState: UiState<List<String>> = UiState.Success(emptyList()),
    isBusy: Boolean,
    onBack: () -> Unit,
    onOpenPeerProfile: () -> Unit,
    onUpdateDisappearingTimer: (hours: Int) -> Unit = {},
    onToggleReaction: (DirectMessage, String) -> Unit = { _, _ -> },
    onSuggestDmReplies: (String, List<DirectMessage>) -> Unit = { _, _ -> },
    onClearDmSuggestions: () -> Unit = {},
    onSendVoiceNote: (audioBase64: String, durationSec: Int, onSent: () -> Unit) -> Unit = { _, _, _ -> },
    onSendMessage: (String, onSent: () -> Unit) -> Unit,
    onSendRichMessage: (
        body: String,
        imageBase64: String?,
        locationLabel: String?,
        replyToCaption: String?,
        onSent: () -> Unit
    ) -> Unit = { body, _, _, _, done -> onSendMessage(body, done) },
    onDeleteMessage: (DirectMessage) -> Unit = {},
    onOpenSharedPost: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHavenHaptics.current
    val nowMillis = rememberRelativeTimeTicker()
    val listState = rememberLazyListState()
    var messageInput by remember(initialDraft) { mutableStateOf(initialDraft) }
    var attachedImageBase64 by remember { mutableStateOf<String?>(null) }
    var attachedLocationLabel by remember { mutableStateOf<String?>(null) }
    var replyingToCaption by remember { mutableStateOf<String?>(null) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var locationDraft by remember { mutableStateOf("") }
    var showTimerMenu by remember { mutableStateOf(false) }
    var reactingToMessage by remember { mutableStateOf<DirectMessage?>(null) }
    var playingAudioId by remember { mutableStateOf<String?>(null) }

    val chatPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = ImageUtils.compressUriToBase64(context, uri, maxDimension = 840, maxBase64Length = 220_000)
                if (encoded != null) {
                    attachedImageBase64 = encoded
                }
            }
        }
    }

    val recorder = remember(context) { VoiceNoteRecorder(context) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSec by remember { mutableIntStateOf(0) }
    var audioError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            recorder.stopAndCleanup()
            VoiceNotePlayer.stop()
            onClearDmSuggestions()
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSec = 0
            while (isRecording) {
                delay(1000L)
                recordingSec += 1
                if (recordingSec >= 30) {
                    val result = recorder.stopRecording()
                    isRecording = false
                    if (result != null) {
                        onSendVoiceNote(result.base64, result.durationSec) {}
                    }
                }
            }
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (recorder.startRecording()) {
                isRecording = true
                audioError = null
            } else {
                audioError = "Unable to start microphone recording."
            }
        } else {
            audioError = "Microphone permission is needed to record voice notes."
        }
    }

    val isGroup = conversation?.isGroup == true || !groupTitle.isNullOrBlank()
    val headerTitle = when {
        !groupTitle.isNullOrBlank() -> groupTitle
        conversation?.isGroup == true -> conversation.peerAlias(currentProfile.uid)
        peerProfile != null -> "@${peerProfile.alias}"
        else -> "Conversation"
    }
    val disappearingHours = conversation?.disappearingHours ?: 0

    val messageCount = (messagesState as? UiState.Success)?.data?.size ?: 0
    LaunchedEffect(messageCount) {
        if (messageCount > 0) {
            listState.animateScrollToItem(messageCount - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .then(
                                if (!isGroup && peerProfile != null) {
                                    Modifier.clickable(onClick = onOpenPeerProfile)
                                } else Modifier
                            )
                    ) {
                        if (isGroup) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Group,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        } else if (peerProfile != null) {
                            AvatarBadge(
                                alias = peerProfile.alias,
                                avatarBase64 = peerProfile.avatarBase64,
                                size = 32.dp
                            )
                        }
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("chat_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Box {
                        IconButton(
                            onClick = { showTimerMenu = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("chat_timer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = "Disappearing messages timer",
                                tint = if (disappearingHours > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        DropdownMenu(
                            expanded = showTimerMenu,
                            onDismissRequest = { showTimerMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Disappearing: Off${if (disappearingHours == 0) " ✓" else ""}") },
                                onClick = {
                                    showTimerMenu = false
                                    onUpdateDisappearingTimer(0)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Disappearing: 24 hours${if (disappearingHours == 24) " ✓" else ""}") },
                                onClick = {
                                    showTimerMenu = false
                                    onUpdateDisappearingTimer(24)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Disappearing: 7 days${if (disappearingHours == 168) " ✓" else ""}") },
                                onClick = {
                                    showTimerMenu = false
                                    onUpdateDisappearingTimer(168)
                                }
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
                if (disappearingHours > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(14.dp))
                            Text(
                                text = if (disappearingHours == 24) {
                                    "Disappearing messages active · New messages vanish after 24h"
                                } else {
                                    "Disappearing messages active · New messages vanish after 7 days"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                if (audioError != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = audioError ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }

                when (messagesState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            AlertsSkeletonList(count = 4)
                        }
                    }

                    is UiState.Error -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            EmptySanctuaryCard(
                                title = "Messages unavailable",
                                subtitle = messagesState.message
                            )
                        }
                    }

                    is UiState.Success -> {
                        val messages = messagesState.data.filterNot { it.isExpired(nowMillis) }
                        if (messages.isEmpty()) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                EmptySanctuaryCard(
                                    title = "Say hello in $headerTitle",
                                    subtitle = "Private messages, voice notes, and reactions stay in this conversation."
                                )
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                items(messages, key = { it.id }) { msg ->
                                    val isMe = msg.senderId == currentProfile.uid
                                    val reactionList = msg.reactions.values.filter { it.isNotBlank() }
                                    Column(
                                        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateItem()
                                    ) {
                                        Surface(
                                            shape = MaterialTheme.shapes.large,
                                            color = if (isMe) {
                                                MaterialTheme.colorScheme.primaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerLowest
                                            },
                                            border = if (isMe) null else BorderStroke(
                                                1.dp,
                                                MaterialTheme.colorScheme.outlineVariant
                                            ),
                                            modifier = Modifier
                                                .widthIn(max = 310.dp)
                                                .clip(MaterialTheme.shapes.large)
                                                .clickable {
                                                    reactingToMessage = if (reactingToMessage?.id == msg.id) null else msg
                                                }
                                                .testTag("dm_bubble_${msg.id}")
                                        ) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                            ) {
                                                if (isGroup && !isMe && msg.senderAlias.isNotBlank()) {
                                                    Text(
                                                        text = "@${msg.senderAlias}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                }
                                                if (!msg.replyToCaption.isNullOrBlank()) {
                                                    Surface(
                                                        shape = MaterialTheme.shapes.small,
                                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text(
                                                            text = "↩ ${msg.replyToCaption}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                                val msgBmp = rememberDecodedBitmap(msg.imageBase64)
                                                if (msgBmp != null) {
                                                    Image(
                                                        bitmap = msgBmp.asImageBitmap(),
                                                        contentDescription = "Shared chat photo",
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .aspectRatio(4f / 3f)
                                                            .clip(MaterialTheme.shapes.medium)
                                                    )
                                                }
                                                if (!msg.locationLabel.isNullOrBlank()) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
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
                                                                modifier = Modifier.size(13.dp)
                                                            )
                                                            Text(
                                                                text = msg.locationLabel,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                        }
                                                    }
                                                }
                                                if (!msg.sharedPostId.isNullOrBlank()) {
                                                    Surface(
                                                        shape = MaterialTheme.shapes.medium,
                                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(MaterialTheme.shapes.medium)
                                                            .clickable { onOpenSharedPost(msg.sharedPostId) }
                                                            .testTag("dm_shared_post_${msg.id}")
                                                    ) {
                                                        Column(
                                                            verticalArrangement = Arrangement.spacedBy(3.dp),
                                                            modifier = Modifier.padding(10.dp)
                                                        ) {
                                                            Text(
                                                                text = "Shared post by @${msg.sharedPostAuthorAlias?.ifBlank { "member" } ?: "member"}",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                            if (!msg.sharedPostPreview.isNullOrBlank()) {
                                                                Text(
                                                                    text = msg.sharedPostPreview,
                                                                    style = MaterialTheme.typography.bodySmall,
                                                                    maxLines = 2,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                if (!msg.audioBase64.isNullOrBlank()) {
                                                    val isPlaying = playingAudioId == msg.id
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                                        modifier = Modifier
                                                            .clip(CircleShape)
                                                            .clickable {
                                                                if (isPlaying) {
                                                                    VoiceNotePlayer.stop()
                                                                    playingAudioId = null
                                                                } else {
                                                                    val ok = VoiceNotePlayer.play(
                                                                        context = context,
                                                                        messageId = msg.id,
                                                                        audioBase64 = msg.audioBase64
                                                                    ) {
                                                                        playingAudioId = null
                                                                    }
                                                                    if (ok) playingAudioId = msg.id
                                                                }
                                                            }
                                                            .testTag("dm_voice_play_${msg.id}")
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                                                contentDescription = if (isPlaying) "Stop voice note" else "Play voice note",
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                            Text(
                                                                text = "Voice note · ${msg.audioDurationSec.coerceAtLeast(1)}s",
                                                                style = MaterialTheme.typography.labelMedium
                                                            )
                                                        }
                                                    }
                                                }
                                                if (msg.body.isNotBlank() &&
                                                    msg.audioBase64.isNullOrBlank() &&
                                                    !(msg.body == "[Photo]" && !msg.imageBase64.isNullOrBlank()) &&
                                                    !(msg.body.startsWith("[Location:") && !msg.locationLabel.isNullOrBlank())
                                                ) {
                                                    Text(
                                                        text = msg.body,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = if (isMe) {
                                                            MaterialTheme.colorScheme.onPrimaryContainer
                                                        } else {
                                                            MaterialTheme.colorScheme.onSurface
                                                        }
                                                    )
                                                }
                                                Text(
                                                    text = formatRelativeTime(msg.createdAt, nowMillis),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Normal,
                                                    color = if (isMe) {
                                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f)
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                )
                                            }
                                        }
                                        if (reactionList.isNotEmpty()) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                modifier = Modifier.padding(top = 2.dp, start = 6.dp, end = 6.dp)
                                            ) {
                                                Text(
                                                    text = reactionList.distinct().joinToString(" ") +
                                                        if (reactionList.size > 1) " ${reactionList.size}" else "",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        if (reactingToMessage?.id == msg.id) {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.padding(top = 4.dp)
                                            ) {
                                                listOf("🤍", "👍", "✨", "😊").forEach { emoji ->
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                        modifier = Modifier
                                                            .clip(CircleShape)
                                                            .clickable {
                                                                haptics.tick()
                                                                onToggleReaction(msg, emoji)
                                                                reactingToMessage = null
                                                            }
                                                    ) {
                                                        Text(
                                                            text = emoji,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                                Surface(
                                                    shape = CircleShape,
                                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .clickable {
                                                            replyingToCaption = msg.body.ifBlank {
                                                                msg.locationLabel ?: "Attachment"
                                                            }.take(80)
                                                            reactingToMessage = null
                                                        }
                                                        .testTag("dm_reply_action_${msg.id}")
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    ) {
                                                        Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null, modifier = Modifier.size(14.dp))
                                                        Text("Reply", style = MaterialTheme.typography.labelSmall)
                                                    }
                                                }
                                                if (msg.body.isNotBlank()) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                        modifier = Modifier
                                                            .clip(CircleShape)
                                                            .clickable {
                                                                clipboard.setText(AnnotatedString(msg.body))
                                                                reactingToMessage = null
                                                            }
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                        ) {
                                                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                                            Text("Copy", style = MaterialTheme.typography.labelSmall)
                                                        }
                                                    }
                                                }
                                                if (isMe) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.errorContainer,
                                                        modifier = Modifier
                                                            .clip(CircleShape)
                                                            .clickable {
                                                                haptics.warning()
                                                                onDeleteMessage(msg)
                                                                reactingToMessage = null
                                                            }
                                                            .testTag("dm_unsend_${msg.id}")
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Rounded.DeleteOutline,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Text(
                                                                "Unsend",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onErrorContainer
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

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                AnimatedVisibility(visible = replyingToCaption != null || attachedImageBase64 != null || attachedLocationLabel != null) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        replyingToCaption?.let { quote ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Replying to: $quote",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { replyingToCaption = null },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Cancel reply", modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                        val attachedBmp = rememberDecodedBitmap(attachedImageBase64)
                        if (attachedBmp != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    bitmap = attachedBmp.asImageBitmap(),
                                    contentDescription = "Attached photo preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(MaterialTheme.shapes.small)
                                )
                                Text("Photo attached", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                                IconButton(
                                    onClick = { attachedImageBase64 = null },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove attached photo", modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                        attachedLocationLabel?.let { loc ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                    Text(loc, style = MaterialTheme.typography.labelSmall)
                                }
                                IconButton(
                                    onClick = { attachedLocationLabel = null },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove location", modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }

                if (isRecording) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "Recording voice note… ${recordingSec}s / 30s",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = {
                                recorder.stopAndCleanup()
                                isRecording = false
                            }) {
                                Text("Cancel")
                            }
                            Button(onClick = {
                                scope.launch {
                                    val result = recorder.stopRecording()
                                    isRecording = false
                                    if (result != null) {
                                        onSendVoiceNote(result.base64, result.durationSec) {}
                                    } else {
                                        audioError = "Voice note was too short or empty."
                                    }
                                }
                            }) {
                                Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Send")
                            }
                        }
                    }
                } else {
                    val activeMessages = (messagesState as? UiState.Success)?.data
                        ?.filterNot { it.isExpired(nowMillis) }
                        ?: emptyList()
                    if (activeMessages.isNotEmpty()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextButton(
                                    enabled = aiDmRepliesState !is UiState.Loading,
                                    onClick = {
                                        haptics.tap()
                                        onSuggestDmReplies(headerTitle.removePrefix("@"), activeMessages)
                                    },
                                    modifier = Modifier.testTag("chat_ai_suggest_replies_button")
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (aiDmRepliesState is UiState.Loading) "Drafting replies…" else "Suggest replies (AI)",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                                if (aiDmRepliesState is UiState.Success && aiDmRepliesState.data.isNotEmpty()) {
                                    IconButton(
                                        onClick = onClearDmSuggestions,
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Hide suggestions", modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                            if (aiDmRepliesState is UiState.Error) {
                                Text(
                                    text = aiDmRepliesState.message,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else if (aiDmRepliesState is UiState.Success && aiDmRepliesState.data.isNotEmpty()) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(aiDmRepliesState.data) { suggestion ->
                                        FilterChip(
                                            selected = messageInput == suggestion,
                                            onClick = {
                                                haptics.tick()
                                                messageInput = suggestion.take(500)
                                            },
                                            label = { Text(suggestion, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            modifier = Modifier.testTag("dm_ai_suggestion_chip")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        IconButton(
                            onClick = {
                                chatPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("chat_photo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = "Attach photo",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                locationDraft = attachedLocationLabel.orEmpty()
                                showLocationDialog = true
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("chat_location_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "Share location",
                                tint = if (attachedLocationLabel != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    if (recorder.startRecording()) {
                                        isRecording = true
                                        audioError = null
                                    } else {
                                        audioError = "Unable to start microphone recording."
                                    }
                                } else {
                                    recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("chat_voice_note_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = "Record voice note",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedTextField(
                            value = messageInput,
                            onValueChange = { if (it.length <= 500) messageInput = it },
                            placeholder = { Text("Message $headerTitle…") },
                            maxLines = 4,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input")
                        )
                        val canSend = (messageInput.isNotBlank() || attachedImageBase64 != null || attachedLocationLabel != null) && !isBusy
                        IconButton(
                            enabled = canSend,
                            onClick = {
                                val trimmed = messageInput.trim()
                                val img = attachedImageBase64
                                val loc = attachedLocationLabel
                                val replyCap = replyingToCaption
                                if (trimmed.isNotEmpty() || img != null || loc != null) {
                                    haptics.confirm()
                                    val fallbackBody = when {
                                        trimmed.isNotEmpty() -> trimmed
                                        img != null -> "[Photo]"
                                        else -> "[Location: $loc]"
                                    }
                                    onSendRichMessage(fallbackBody, img, loc, replyCap) {
                                        messageInput = ""
                                        attachedImageBase64 = null
                                        attachedLocationLabel = null
                                        replyingToCaption = null
                                    }
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("chat_send_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Send message",
                                    tint = if (canSend) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLocationDialog) {
        AlertDialog(
            onDismissRequest = { showLocationDialog = false },
            title = { Text("Share location in chat") },
            text = {
                OutlinedTextField(
                    value = locationDraft,
                    onValueChange = { if (it.length <= 80) locationDraft = it },
                    label = { Text("Place or neighborhood") },
                    placeholder = { Text("e.g. Blue Bottle Coffee, Kyoto") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_location_input")
                )
            },
            confirmButton = {
                Button(
                    enabled = locationDraft.trim().isNotEmpty(),
                    onClick = {
                        attachedLocationLabel = locationDraft.trim()
                        showLocationDialog = false
                    },
                    modifier = Modifier.testTag("confirm_chat_location_button")
                ) {
                    Text("Attach")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocationDialog = false }) { Text("Cancel") }
            }
        )
    }
}


