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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AiPostIdeaResult
import com.example.data.Community
import com.example.data.HavenCircle
import com.example.data.PostDraft
import com.example.data.PostMediaType
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.InAppCameraCaptureDialog
import com.example.ui.components.MentionSuggestionsStrip
import com.example.ui.components.PhotoEditorDialog
import com.example.ui.components.rememberDecodedBitmap
import com.example.util.ImageUtils
import com.example.util.LocalHavenHaptics
import com.example.util.MentionUtils
import com.example.util.PhotoAspectRatio
import com.example.util.PhotoEdits
import com.example.util.PhotoFilter
import com.example.util.VoiceNotePlayer
import com.example.util.VoiceNoteRecorder
import com.example.util.formatScheduleTime
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreatePostScreen(
    currentProfile: UserProfile,
    mentionCandidates: List<UserProfile> = emptyList(),
    drafts: List<PostDraft> = emptyList(),
    communities: List<Community> = emptyList(),
    aiCoachState: UiState<AiPostIdeaResult?> = UiState.Success(null),
    aiSafetyState: UiState<String?> = UiState.Success(null),
    aiAltTextState: UiState<String?> = UiState.Success(null),
    isBusy: Boolean,
    onBack: () -> Unit,
    onSaveDraft: (draftId: String?, circle: HavenCircle, caption: String, imageBase64: String?, onSaved: (String) -> Unit) -> Unit = { _, _, _, _, _ -> },
    onDeleteDraft: (String) -> Unit = {},
    onGenerateAiIdea: (topic: String, circle: HavenCircle) -> Unit = { _, _ -> },
    onAnalyzePhotoWithAi: (imageBase64: String, circle: HavenCircle) -> Unit = { _, _ -> },
    onCheckCaptionSafety: (String) -> Unit = {},
    onGenerateAltTextWithAi: (String) -> Unit = {},
    onClearAltText: () -> Unit = {},
    onClearAiIdea: () -> Unit = {},
    onPublish: (circle: HavenCircle, caption: String, imageBase64: String?, loadedDraftId: String?) -> Unit,
    onPublishDetailed: ((
        circle: HavenCircle,
        caption: String,
        leadImage: String?,
        images: List<String>,
        mediaType: PostMediaType,
        musicLabel: String?,
        audioBase64: String?,
        audioDurationSec: Int?,
        location: String?,
        pollQuestion: String?,
        pollOptions: List<String>,
        collaboratorUid: String?,
        collaboratorAlias: String?,
        sponsoredLabel: String?,
        commentsDisabled: Boolean,
        communityId: String?,
        communityName: String?,
        productTitle: String?,
        productPrice: String?,
        loadedDraftId: String?
    ) -> Unit)? = null,
    onSchedule: (circle: HavenCircle, caption: String, imageBase64: String?, scheduledForMillis: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHavenHaptics.current

    var currentDraftId by remember { mutableStateOf<String?>(null) }
    var selectedCircle by remember { mutableStateOf(HavenCircle.DAILY_CALM) }
    var isClipMode by remember { mutableStateOf(false) }
    var caption by remember { mutableStateOf("") }
    var imagesList by remember { mutableStateOf<List<String>>(emptyList()) }
    var activeImageIndex by remember { mutableIntStateOf(0) }
    var selectedFilter by remember { mutableStateOf(PhotoFilter.ORIGINAL) }
    var showPhotoEditor by remember { mutableStateOf(false) }
    var isProcessingImage by remember { mutableStateOf(false) }
    var isBakingFilter by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var showInAppCamera by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // Music & Audio Clip state
    var musicLabel by remember { mutableStateOf("") }
    var recordedAudioBase64 by remember { mutableStateOf<String?>(null) }
    var recordedAudioSec by remember { mutableStateOf<Int?>(null) }
    var isRecordingAudio by remember { mutableStateOf(false) }
    var isPlayingAudioPreview by remember { mutableStateOf(false) }
    val audioRecorder = remember(context) { VoiceNoteRecorder(context) }

    DisposableEffect(Unit) {
        onDispose {
            audioRecorder.stopAndCleanup()
            VoiceNotePlayer.stop()
            onClearAltText()
        }
    }

    // Extended post extras
    var showExtrasSection by remember { mutableStateOf(false) }
    var locationLabel by remember { mutableStateOf("") }
    var enablePoll by remember { mutableStateOf(false) }
    var pollQuestion by remember { mutableStateOf("") }
    var pollOption1 by remember { mutableStateOf("") }
    var pollOption2 by remember { mutableStateOf("") }
    var pollOption3 by remember { mutableStateOf("") }
    var pollOption4 by remember { mutableStateOf("") }
    var selectedCollaborator by remember { mutableStateOf<UserProfile?>(null) }
    var selectedCommunity by remember { mutableStateOf<Community?>(null) }
    var productTagTitle by remember { mutableStateOf("") }
    var productTagPrice by remember { mutableStateOf("") }
    var sponsoredLabel by remember { mutableStateOf("") }
    var commentsDisabled by remember { mutableStateOf(false) }

    // AI Assistant dialog state
    var showAiDialog by remember { mutableStateOf(false) }
    var aiTopicInput by remember { mutableStateOf("") }

    var isScheduleEnabled by remember { mutableStateOf(false) }
    var scheduledForMillis by remember { mutableLongStateOf(System.currentTimeMillis() + 3_600_000L) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pickedDateUtcMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val activeRawImage = imagesList.getOrNull(activeImageIndex)
    val previewBitmap = rememberDecodedBitmap(activeRawImage)
    val joinedCommunities = remember(communities, currentProfile.uid) {
        communities.filter { currentProfile.uid in it.memberIds }
    }

    fun addSingleCameraUri(uri: Uri) {
        scope.launch {
            isProcessingImage = true
            statusMessage = null
            val budget = if (imagesList.isEmpty()) 260_000 else 150_000
            val maxDim = if (imagesList.isEmpty()) 960 else 720
            val encoded = ImageUtils.compressUriToBase64(context, uri, maxDim, budget)
            isProcessingImage = false
            if (encoded == null) {
                statusMessage = "Could not process that photo. Try another one."
            } else {
                val updated = (imagesList + encoded).take(4)
                imagesList = updated
                activeImageIndex = updated.lastIndex
                selectedFilter = PhotoFilter.ORIGINAL
            }
        }
    }

    fun addMultipleUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        scope.launch {
            isProcessingImage = true
            statusMessage = null
            val remaining = (4 - imagesList.size).coerceAtLeast(1)
            val encodedList = ImageUtils.compressUrisToCarouselBase64(context, uris, maxPhotos = remaining)
            isProcessingImage = false
            if (encodedList.isEmpty()) {
                statusMessage = "Could not process selected photos. Try smaller images."
            } else {
                val updated = (imagesList + encodedList).take(4)
                imagesList = updated
                activeImageIndex = (updated.lastIndex).coerceAtLeast(0)
                selectedFilter = PhotoFilter.ORIGINAL
            }
        }
    }

    val multiPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(4)
    ) { uris ->
        if (uris.isNotEmpty()) addMultipleUris(uris)
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            addSingleCameraUri(uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showInAppCamera = true
        } else {
            statusMessage = "Camera access is needed to capture a photo. You can still choose photos from your library."
        }
    }

    fun launchCamera() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            showInAppCamera = true
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (audioRecorder.startRecording()) {
                isRecordingAudio = true
            } else {
                statusMessage = "Unable to start microphone recorder."
            }
        } else {
            statusMessage = "Microphone access is needed to record an audio clip."
        }
    }

    fun toggleAudioRecording() {
        if (isRecordingAudio) {
            isRecordingAudio = false
            scope.launch {
                val res = audioRecorder.stopRecording()
                if (res != null) {
                    recordedAudioBase64 = res.base64
                    recordedAudioSec = res.durationSec
                    if (musicLabel.isBlank()) musicLabel = "Original voiceover"
                    statusMessage = "Recorded ${res.durationSec}s audio clip."
                } else {
                    statusMessage = "Recording too short or too large."
                }
            }
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                if (audioRecorder.startRecording()) {
                    isRecordingAudio = true
                } else {
                    statusMessage = "Unable to start microphone recorder."
                }
            } else {
                recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.create_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("create_back_button")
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                if (drafts.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Saved drafts (${drafts.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("drafts_strip")
                        ) {
                            items(drafts, key = { it.id }) { draft ->
                                val isLoaded = currentDraftId == draft.id
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = if (isLoaded) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLowest
                                    },
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isLoaded) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    ),
                                    modifier = Modifier
                                        .widthIn(max = 210.dp)
                                        .clip(MaterialTheme.shapes.medium)
                                        .clickable {
                                            haptics.tap()
                                            currentDraftId = draft.id
                                            selectedCircle = draft.parsedCircle()
                                            caption = draft.caption
                                            imagesList = listOfNotNull(draft.imageBase64?.takeIf { it.isNotBlank() })
                                            activeImageIndex = 0
                                            selectedFilter = PhotoFilter.ORIGINAL
                                            statusMessage = "Loaded draft"
                                        }
                                        .testTag("draft_chip_${draft.id}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f, fill = false)) {
                                            Text(
                                                text = draft.parsedCircle().label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = draft.caption.ifBlank { "Photo draft" },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                if (currentDraftId == draft.id) currentDraftId = null
                                                onDeleteDraft(draft.id)
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Delete draft",
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Format selector: Photo / Carousel vs Reel Clip
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_media_mode_selector")
                ) {
                    SegmentedButton(
                        selected = !isClipMode,
                        onClick = {
                            haptics.tick()
                            isClipMode = false
                        },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("mode_photo_button")
                    ) {
                        Text(if (imagesList.size > 1) "Carousel (${imagesList.size})" else "Moment / Carousel")
                    }
                    SegmentedButton(
                        selected = isClipMode,
                        onClick = {
                            haptics.tick()
                            isClipMode = true
                        },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        icon = {
                            Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("mode_reel_clip_button")
                    ) {
                        Text("Reel Clip")
                    }
                }

                // Media carousel / picker surface
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (previewBitmap != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Image(
                                    bitmap = previewBitmap.asImageBitmap(),
                                    contentDescription = "Selected moment photo with ${selectedFilter.label} filter",
                                    contentScale = ContentScale.Crop,
                                    colorFilter = selectedFilter.toComposeColorFilter(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(if (isClipMode) 9f / 14f else 4f / 3f)
                                        .clip(MaterialTheme.shapes.large)
                                )
                                if (isClipMode) {
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Text("Reel Clip · 9:16", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            val updated = imagesList.filterIndexed { index, _ -> index != activeImageIndex }
                                            imagesList = updated
                                            activeImageIndex = activeImageIndex.coerceAtMost((updated.size - 1).coerceAtLeast(0))
                                            if (updated.isEmpty()) selectedFilter = PhotoFilter.ORIGINAL
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("remove_photo_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove photo"
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                            ) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    itemsIndexed(imagesList) { idx, raw ->
                                        val thumb = rememberDecodedBitmap(raw)
                                        val isCurrent = idx == activeImageIndex
                                        if (thumb != null) {
                                            Image(
                                                bitmap = thumb.asImageBitmap(),
                                                contentDescription = "Carousel photo ${idx + 1}",
                                                contentScale = ContentScale.Crop,
                                                colorFilter = if (isCurrent) selectedFilter.toComposeColorFilter() else null,
                                                modifier = Modifier
                                                    .size(52.dp)
                                                    .clip(MaterialTheme.shapes.small)
                                                    .border(
                                                        width = if (isCurrent) 2.dp else 1.dp,
                                                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                        shape = MaterialTheme.shapes.small
                                                    )
                                                    .clickable { activeImageIndex = idx }
                                            )
                                        }
                                    }
                                }
                                if (imagesList.size < 4) {
                                    OutlinedButton(
                                        onClick = {
                                            multiPhotoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        modifier = Modifier.testTag("add_more_photos_button")
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${imagesList.size}/4")
                                    }
                                }
                            }
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            if (isProcessingImage) {
                                CircularProgressIndicator(modifier = Modifier.size(28.dp))
                                Text(
                                    text = "Preparing photos…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Text(
                                    text = "Capture or pick up to 4 carousel photos (optional)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedButton(
                                        onClick = ::launchCamera,
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("take_photo_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CameraAlt,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(stringResource(R.string.create_camera))
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            multiPhotoPickerLauncher.launch(
                                                PickVisualMediaRequest(
                                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                                )
                                            )
                                        },
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("pick_photo_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PhotoLibrary,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(stringResource(R.string.create_gallery))
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = previewBitmap != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Photo filter · ${selectedFilter.label}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    haptics.tap()
                                    showPhotoEditor = true
                                },
                                modifier = Modifier.testTag("open_photo_editor_button")
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Edit Studio")
                            }
                        }
                        if (previewBitmap != null) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(vertical = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(PhotoFilter.entries, key = { it.name }) { filter ->
                                    val isSelected = selectedFilter == filter
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .clip(MaterialTheme.shapes.medium)
                                            .clickable {
                                                haptics.tick()
                                                selectedFilter = filter
                                            }
                                            .testTag("photo_filter_${filter.name}")
                                    ) {
                                        Image(
                                            bitmap = previewBitmap.asImageBitmap(),
                                            contentDescription = "${filter.label} filter preview",
                                            contentScale = ContentScale.Crop,
                                            colorFilter = filter.toComposeColorFilter(),
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(MaterialTheme.shapes.medium)
                                                .border(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) {
                                                        MaterialTheme.colorScheme.secondary
                                                    } else {
                                                        MaterialTheme.colorScheme.outlineVariant
                                                    },
                                                    shape = MaterialTheme.shapes.medium
                                                )
                                        )
                                        Text(
                                            text = filter.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.secondary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                enabled = activeRawImage != null && aiAltTextState !is UiState.Loading,
                                onClick = {
                                    val img = activeRawImage ?: return@OutlinedButton
                                    haptics.tap()
                                    onGenerateAltTextWithAi(img)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("generate_alt_text_button")
                            ) {
                                if (aiAltTextState is UiState.Loading) {
                                    CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Writing accessibility Alt-Text…")
                                } else {
                                    Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Generate Alt-Text (AI)")
                                }
                            }
                        }

                        when (aiAltTextState) {
                            is UiState.Error -> {
                                Text(
                                    text = aiAltTextState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            is UiState.Success -> {
                                val alt = aiAltTextState.data
                                if (!alt.isNullOrBlank()) {
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("ai_alt_text_card")
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "Suggested Alt-Text",
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                                IconButton(
                                                    onClick = onClearAltText,
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Close, contentDescription = "Dismiss alt-text", modifier = Modifier.size(14.dp))
                                                }
                                            }
                                            Text(
                                                text = alt,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                TextButton(
                                                    onClick = {
                                                        haptics.confirm()
                                                        clipboard.setText(AnnotatedString(alt))
                                                        statusMessage = "Alt-Text copied to clipboard"
                                                    },
                                                    modifier = Modifier.testTag("copy_alt_text_button")
                                                ) {
                                                    Text("Copy")
                                                }
                                                TextButton(
                                                    onClick = {
                                                        haptics.confirm()
                                                        val addition = "Alt: $alt"
                                                        caption = if (caption.isBlank()) {
                                                            addition.take(280)
                                                        } else {
                                                            "${caption.trimEnd()}\n$addition".take(280)
                                                        }
                                                    },
                                                    modifier = Modifier.testTag("append_alt_text_button")
                                                ) {
                                                    Text("Append to caption")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            is UiState.Loading -> Unit
                        }
                    }
                }

                if (statusMessage != null) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Circle",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HavenCircle.entries.forEach { circle ->
                            FilterChip(
                                selected = selectedCircle == circle,
                                onClick = {
                                    haptics.tick()
                                    selectedCircle = circle
                                },
                                label = { Text(circle.label) },
                                modifier = Modifier.testTag("create_circle_${circle.name}")
                            )
                        }
                    }
                }

                val trailingMentionQuery = remember(caption) {
                    MentionUtils.extractTrailingMentionQuery(caption)
                }
                val matchingMentions = remember(mentionCandidates, trailingMentionQuery) {
                    if (trailingMentionQuery == null) emptyList()
                    else MentionUtils.filterMentionCandidates(mentionCandidates, trailingMentionQuery)
                }

                AnimatedVisibility(visible = matchingMentions.isNotEmpty()) {
                    MentionSuggestionsStrip(
                        candidates = matchingMentions,
                        onSelectAlias = { alias ->
                            caption = MentionUtils.insertMention(caption, alias).take(280)
                        }
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Caption & #hashtags",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(
                        onClick = {
                            haptics.tap()
                            onClearAiIdea()
                            showAiDialog = true
                        },
                        modifier = Modifier.testTag("create_ai_assistant_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI Assistant")
                    }
                }

                OutlinedTextField(
                    value = caption,
                    onValueChange = { if (it.length <= 280) caption = it },
                    label = { Text("Caption") },
                    placeholder = { Text(stringResource(R.string.create_caption_hint)) },
                    minLines = 3,
                    maxLines = 6,
                    supportingText = {
                        Text("${caption.length}/280 • Sharing as @${currentProfile.alias} · Type @ or #")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_caption_input")
                )

                // Music & Audio Clip Card
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Music & audio clip (optional)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        val musicPresets = listOf(
                            "Rainy Lo-Fi",
                            "Warm Piano",
                            "Vinyl Dusk",
                            "Forest Ambience",
                            "Analog Tape"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(musicPresets) { preset ->
                                FilterChip(
                                    selected = musicLabel == preset,
                                    onClick = {
                                        haptics.tick()
                                        musicLabel = if (musicLabel == preset) "" else preset
                                    },
                                    label = { Text(preset) },
                                    modifier = Modifier.testTag("music_preset_${preset.replace(" ", "_")}")
                                )
                            }
                        }
                        OutlinedTextField(
                            value = musicLabel,
                            onValueChange = { if (it.length <= 80) musicLabel = it },
                            label = { Text("Soundtrack / mood label") },
                            placeholder = { Text("e.g. Debussy - Reverie") },
                            singleLine = true,
                            trailingIcon = {
                                if (musicLabel.isNotBlank()) {
                                    IconButton(onClick = { musicLabel = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear music label")
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_music_label_input")
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = ::toggleAudioRecording,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("record_post_audio_button")
                            ) {
                                Icon(
                                    imageVector = if (isRecordingAudio) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = null,
                                    tint = if (isRecordingAudio) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    when {
                                        isRecordingAudio -> "Stop recording…"
                                        recordedAudioBase64 != null -> "Re-record (${recordedAudioSec ?: 1}s)"
                                        else -> "Record voiceover / sound"
                                    }
                                )
                            }
                            if (recordedAudioBase64 != null) {
                                OutlinedButton(
                                    onClick = {
                                        val b64 = recordedAudioBase64 ?: return@OutlinedButton
                                        if (isPlayingAudioPreview) {
                                            VoiceNotePlayer.stop()
                                            isPlayingAudioPreview = false
                                        } else {
                                            isPlayingAudioPreview = VoiceNotePlayer.play(context, "draft_audio", b64) {
                                                isPlayingAudioPreview = false
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("play_post_audio_button")
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingAudioPreview) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = "Preview recorded audio"
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        VoiceNotePlayer.stop()
                                        isPlayingAudioPreview = false
                                        recordedAudioBase64 = null
                                        recordedAudioSec = null
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("remove_post_audio_button")
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove recorded audio")
                                }
                            }
                        }
                    }
                }

                // Expandable extras: Location, Poll, Collaborator, Community, Product Tag, Comment controls
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .clickable { showExtrasSection = !showExtrasSection }
                                .padding(vertical = 2.dp)
                                .testTag("create_extras_toggle")
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Post details & extras",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Add location, poll, collaborator, community, product tag, or reply lock",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (showExtrasSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Toggle extras"
                            )
                        }

                        AnimatedVisibility(visible = showExtrasSection) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = locationLabel,
                                    onValueChange = { if (it.length <= 60) locationLabel = it },
                                    label = { Text("Location (optional)") },
                                    placeholder = { Text("e.g. Kyoto Botanical Garden") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("create_location_input")
                                )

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
                                            imageVector = Icons.Rounded.Poll,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Attach interactive poll",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                    Switch(
                                        checked = enablePoll,
                                        onCheckedChange = { enablePoll = it },
                                        modifier = Modifier.testTag("create_poll_switch")
                                    )
                                }

                                AnimatedVisibility(visible = enablePoll) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = pollQuestion,
                                            onValueChange = { if (it.length <= 140) pollQuestion = it },
                                            label = { Text("Poll question") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("create_poll_question")
                                        )
                                        OutlinedTextField(
                                            value = pollOption1,
                                            onValueChange = { if (it.length <= 50) pollOption1 = it },
                                            label = { Text("Option 1") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("create_poll_opt_1")
                                        )
                                        OutlinedTextField(
                                            value = pollOption2,
                                            onValueChange = { if (it.length <= 50) pollOption2 = it },
                                            label = { Text("Option 2") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("create_poll_opt_2")
                                        )
                                        OutlinedTextField(
                                            value = pollOption3,
                                            onValueChange = { if (it.length <= 50) pollOption3 = it },
                                            label = { Text("Option 3 (optional)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = pollOption4,
                                            onValueChange = { if (it.length <= 50) pollOption4 = it },
                                            label = { Text("Option 4 (optional)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                if (mentionCandidates.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "Collaborate with co-author",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            item {
                                                FilterChip(
                                                    selected = selectedCollaborator == null,
                                                    onClick = { selectedCollaborator = null },
                                                    label = { Text("None") }
                                                )
                                            }
                                            items(mentionCandidates.take(10), key = { it.uid }) { person ->
                                                FilterChip(
                                                    selected = selectedCollaborator?.uid == person.uid,
                                                    onClick = { selectedCollaborator = person },
                                                    label = { Text("@${person.alias}") }
                                                )
                                            }
                                        }
                                    }
                                }

                                if (joinedCommunities.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "Tag joined community",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            item {
                                                FilterChip(
                                                    selected = selectedCommunity == null,
                                                    onClick = { selectedCommunity = null },
                                                    label = { Text("Feed only") }
                                                )
                                            }
                                            items(joinedCommunities, key = { it.id }) { comm ->
                                                FilterChip(
                                                    selected = selectedCommunity?.id == comm.id,
                                                    onClick = { selectedCommunity = comm },
                                                    label = { Text(comm.name) }
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = productTagTitle,
                                        onValueChange = { if (it.length <= 50) productTagTitle = it },
                                        label = { Text("Product tag") },
                                        placeholder = { Text("Ceramic vase") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1.4f)
                                    )
                                    OutlinedTextField(
                                        value = productTagPrice,
                                        onValueChange = { if (it.length <= 20) productTagPrice = it },
                                        label = { Text("Price") },
                                        placeholder = { Text("$48") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                OutlinedTextField(
                                    value = sponsoredLabel,
                                    onValueChange = { if (it.length <= 45) sponsoredLabel = it },
                                    label = { Text("Collaboration / Sponsored label (optional)") },
                                    placeholder = { Text("e.g. Paid partnership with @brand") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Turn off comments",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = "Disable replies on this moment",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = commentsDisabled,
                                        onCheckedChange = { commentsDisabled = it },
                                        modifier = Modifier.testTag("create_comments_disabled_switch")
                                    )
                                }
                            }
                        }
                    }
                }

                // Schedule card
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Schedule for later",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isScheduleEnabled) {
                                            "Queues for ${formatScheduleTime(scheduledForMillis)}"
                                        } else {
                                            "Publish immediately to your circle"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = isScheduleEnabled,
                                onCheckedChange = { enabled ->
                                    isScheduleEnabled = enabled
                                    if (enabled && scheduledForMillis <= System.currentTimeMillis() + 60_000L) {
                                        scheduledForMillis = System.currentTimeMillis() + 3_600_000L
                                    }
                                },
                                modifier = Modifier.testTag("schedule_post_switch")
                            )
                        }

                        AnimatedVisibility(visible = isScheduleEnabled) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            scheduledForMillis = System.currentTimeMillis() + 3_600_000L
                                        },
                                        label = { Text("In 1 hour") },
                                        modifier = Modifier.testTag("schedule_preset_1h")
                                    )
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            scheduledForMillis = System.currentTimeMillis() + 3 * 3_600_000L
                                        },
                                        label = { Text("In 3 hours") },
                                        modifier = Modifier.testTag("schedule_preset_3h")
                                    )
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            val cal = Calendar.getInstance().apply {
                                                add(Calendar.DAY_OF_YEAR, 1)
                                                set(Calendar.HOUR_OF_DAY, 9)
                                                set(Calendar.MINUTE, 0)
                                                set(Calendar.SECOND, 0)
                                                set(Calendar.MILLISECOND, 0)
                                            }
                                            scheduledForMillis = cal.timeInMillis
                                        },
                                        label = { Text("Tomorrow 9 AM") },
                                        modifier = Modifier.testTag("schedule_preset_tomorrow")
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showDatePicker = true },
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("pick_schedule_datetime_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Pick date & time · ${formatScheduleTime(scheduledForMillis)}")
                                }
                            }
                        }
                    }
                }

                val parsedPollOptions = listOf(pollOption1, pollOption2, pollOption3, pollOption4)
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                val hasValidPoll = enablePoll && pollQuestion.isNotBlank() && parsedPollOptions.size >= 2
                val canSubmit = (caption.isNotBlank() || imagesList.isNotEmpty() || recordedAudioBase64 != null || hasValidPoll) &&
                    !isBusy && !isProcessingImage && !isBakingFilter && !isRecordingAudio

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = {
                            haptics.tick()
                            scope.launch {
                                isBakingFilter = true
                                val lead = imagesList.firstOrNull()?.let { raw ->
                                    ImageUtils.applyFilterToBase64(raw, selectedFilter)
                                }
                                isBakingFilter = false
                                onSaveDraft(currentDraftId, selectedCircle, caption, lead) { savedId ->
                                    currentDraftId = savedId
                                    statusMessage = "Draft saved privately"
                                }
                            }
                        },
                        enabled = canSubmit,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("save_draft_button")
                    ) {
                        Text(if (currentDraftId != null) "Update draft" else "Save draft")
                    }

                    Button(
                        onClick = {
                            if (isScheduleEnabled && scheduledForMillis <= System.currentTimeMillis() + 30_000L) {
                                haptics.warning()
                                statusMessage = "Please choose a scheduled time at least 1 minute in the future."
                                return@Button
                            }
                            if (enablePoll && !hasValidPoll) {
                                haptics.warning()
                                statusMessage = "Polls need a question and at least 2 answer options."
                                return@Button
                            }
                            haptics.confirm()
                            scope.launch {
                                isBakingFilter = true
                                val finalImages = imagesList.mapIndexed { idx, raw ->
                                    if (idx == activeImageIndex) {
                                        ImageUtils.applyFilterToBase64(raw, selectedFilter)
                                    } else {
                                        raw
                                    }
                                }
                                val lead = finalImages.firstOrNull()
                                isBakingFilter = false
                                val effectiveMediaType = when {
                                    isClipMode -> PostMediaType.CLIP
                                    finalImages.size > 1 -> PostMediaType.CAROUSEL
                                    else -> PostMediaType.PHOTO
                                }
                                if (isScheduleEnabled) {
                                    onSchedule(selectedCircle, caption, lead, scheduledForMillis)
                                } else if (onPublishDetailed != null) {
                                    onPublishDetailed(
                                        selectedCircle,
                                        caption,
                                        lead,
                                        finalImages,
                                        effectiveMediaType,
                                        musicLabel.trim().ifBlank { null },
                                        recordedAudioBase64,
                                        recordedAudioSec,
                                        locationLabel.trim().ifBlank { null },
                                        if (hasValidPoll) pollQuestion.trim() else null,
                                        if (hasValidPoll) parsedPollOptions else emptyList(),
                                        selectedCollaborator?.uid,
                                        selectedCollaborator?.alias,
                                        sponsoredLabel.trim().ifBlank { null },
                                        commentsDisabled,
                                        selectedCommunity?.id,
                                        selectedCommunity?.name,
                                        productTagTitle.trim().ifBlank { null },
                                        productTagPrice.trim().ifBlank { null },
                                        currentDraftId
                                    )
                                } else {
                                    onPublish(selectedCircle, caption, lead, currentDraftId)
                                }
                            }
                        },
                        enabled = canSubmit,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("publish_post_button")
                    ) {
                        if (isBusy || isBakingFilter) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            if (isScheduleEnabled) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Schedule",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.create_publish),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showAiDialog) {
        AlertDialog(
            onDismissRequest = { showAiDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text("AI Post Assistant")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Get a refined caption, #hashtags, and timing advice tailored to ${selectedCircle.label}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = aiTopicInput,
                        onValueChange = { if (it.length <= 120) aiTopicInput = it },
                        label = { Text("Topic, mood, or context") },
                        placeholder = { Text("e.g. Rainy Sunday espresso and analog film") },
                        singleLine = false,
                        maxLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_topic_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            enabled = aiTopicInput.trim().length >= 3 && aiCoachState !is UiState.Loading,
                            onClick = { onGenerateAiIdea(aiTopicInput, selectedCircle) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_generate_idea_button")
                        ) {
                            Text("Generate idea")
                        }
                        if (activeRawImage != null) {
                            OutlinedButton(
                                enabled = aiCoachState !is UiState.Loading,
                                onClick = { onAnalyzePhotoWithAi(activeRawImage, selectedCircle) },
                                modifier = Modifier.testTag("ai_analyze_photo_button")
                            ) {
                                Text("Analyze photo")
                            }
                        }
                    }
                    if (caption.trim().length >= 3) {
                        OutlinedButton(
                            enabled = aiSafetyState !is UiState.Loading,
                            onClick = { onCheckCaptionSafety(caption) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_check_safety_button")
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Check tone & safety with AI")
                        }
                    }
                    when (aiSafetyState) {
                        is UiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Text("Checking tone & guidelines…", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        is UiState.Error -> {
                            Text(aiSafetyState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                        is UiState.Success -> {
                            aiSafetyState.data?.takeIf { it.isNotBlank() }?.let { note ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                    when (aiCoachState) {
                        is UiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text("Composing editorial suggestion…", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        is UiState.Error -> {
                            Text(
                                text = aiCoachState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        is UiState.Success -> {
                            val result = aiCoachState.data
                            if (result != null) {
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Text(
                                            text = result.caption,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (result.hashtags.isNotEmpty()) {
                                            Text(
                                                text = result.hashtags.joinToString(" "),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        if (result.bestTimeWindow.isNotBlank()) {
                                            Text(
                                                text = "Best window: ${result.bestTimeWindow}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (result.bestFormatTip.isNotBlank()) {
                                            Text(
                                                text = result.bestFormatTip,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                val result = (aiCoachState as? UiState.Success)?.data
                if (result != null) {
                    Button(
                        onClick = {
                            val tags = result.hashtags.joinToString(" ")
                            val merged = listOf(result.caption, tags)
                                .filter { it.isNotBlank() }
                                .joinToString("\n\n")
                                .take(280)
                            caption = merged
                            showAiDialog = false
                        },
                        modifier = Modifier.testTag("ai_apply_caption_button")
                    ) {
                        Text("Apply caption & #tags")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showAiDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showPhotoEditor && previewBitmap != null && activeRawImage != null) {
        PhotoEditorDialog(
            bitmap = previewBitmap,
            initialEdits = PhotoEdits(
                filter = selectedFilter,
                aspectRatio = if (isClipMode) PhotoAspectRatio.VERTICAL_9_16 else PhotoAspectRatio.ORIGINAL
            ),
            onDismiss = { showPhotoEditor = false },
            onApply = { appliedEdits ->
                showPhotoEditor = false
                scope.launch {
                    isBakingFilter = true
                    val baked = ImageUtils.applyEditsToBase64(activeRawImage, appliedEdits)
                    imagesList = imagesList.mapIndexed { idx, old ->
                        if (idx == activeImageIndex) baked else old
                    }
                    selectedFilter = PhotoFilter.ORIGINAL
                    isBakingFilter = false
                    statusMessage = "Applied Edit Studio adjustments."
                }
            }
        )
    }

    if (showInAppCamera) {
        InAppCameraCaptureDialog(
            onCaptured = { uri ->
                showInAppCamera = false
                addSingleCameraUri(uri)
            },
            onUseSystemCameraFallback = {
                showInAppCamera = false
                val uri = ImageUtils.createCameraPhotoUri(context)
                pendingCameraUri = uri
                takePictureLauncher.launch(uri)
            },
            onDismiss = { showInAppCamera = false }
        )
    }

    if (showDatePicker) {
        val todayStartUtc = remember {
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = scheduledForMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= todayStartUtc
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickedDateUtcMillis = datePickerState.selectedDateMillis ?: scheduledForMillis
                        showDatePicker = false
                        showTimePicker = true
                    }
                ) {
                    Text("Next")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val currentCal = remember(scheduledForMillis) {
            Calendar.getInstance().apply { timeInMillis = scheduledForMillis }
        }
        val timePickerState = rememberTimePickerState(
            initialHour = currentCal.get(Calendar.HOUR_OF_DAY),
            initialMinute = currentCal.get(Calendar.MINUTE),
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Choose publish time") },
            text = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                            timeInMillis = pickedDateUtcMillis
                        }
                        val localCal = Calendar.getInstance().apply {
                            set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                            set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                            set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                            set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                            set(Calendar.MINUTE, timePickerState.minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        scheduledForMillis = localCal.timeInMillis
                        statusMessage = null
                        showTimePicker = false
                    }
                ) {
                    Text("Set time")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
