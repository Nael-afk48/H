package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AccountType
import com.example.data.AutoArchivePolicy
import com.example.data.BlockedUser
import com.example.data.CatalogItem
import com.example.data.DailyUsageState
import com.example.data.FollowRelationState
import com.example.data.MutedKeyword
import com.example.data.PersonalDataSummary
import com.example.data.Post
import com.example.data.ProfileStats
import com.example.data.SavedCollection
import com.example.data.SavedPost
import com.example.data.ScheduledPost
import com.example.data.ScreenTimeHelper
import com.example.data.StoryHighlight
import com.example.data.TagPermission
import com.example.data.ThemePreference
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.AlertsSkeletonList
import com.example.ui.components.AvatarBadge
import com.example.ui.components.BlockUserConfirmDialog
import com.example.ui.components.EmptySanctuaryCard
import com.example.ui.components.PostCard
import com.example.ui.components.ProfileIdentityCardDialog
import com.example.ui.components.ProfileSkeleton
import com.example.ui.components.ProfileStatsCard
import com.example.ui.components.ReportPostDialog
import com.example.ui.components.RepostPostDialog
import com.example.ui.components.icon
import com.example.ui.components.rememberDecodedBitmap
import com.example.ui.components.rememberRelativeTimeTicker
import com.example.util.ImageUtils
import com.example.util.LocalHavenHaptics
import com.example.util.ShareUtils
import com.example.util.formatRelativeTime
import com.example.util.formatScheduleTime
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

private enum class ProfileTab {
    GRID,
    LIST,
    TAGGED,
    SAVED,
    ARCHIVED
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    isOwnProfile: Boolean,
    profileState: UiState<UserProfile?>,
    postsState: UiState<List<Post>>,
    stats: ProfileStats = ProfileStats(),
    followersCount: Int = 0,
    followingCount: Int = 0,
    incomingRequestsCount: Int = 0,
    followRelationState: FollowRelationState = FollowRelationState.NOT_FOLLOWING,
    zenMode: Boolean = false,
    isCloseFriend: Boolean = false,
    likedPostIds: Set<String>,
    savedPosts: List<Post> = emptyList(),
    savedPostMeta: List<SavedPost> = emptyList(),
    savedCollections: List<SavedCollection> = emptyList(),
    catalogItems: List<CatalogItem> = emptyList(),
    archivedPosts: List<Post> = emptyList(),
    highlights: List<StoryHighlight> = emptyList(),
    taggedPosts: List<Post> = emptyList(),
    savedPostIds: Set<String> = emptySet(),
    scheduledPosts: List<ScheduledPost> = emptyList(),
    reportedPostIds: Set<String> = emptySet(),
    isBlockedUser: Boolean,
    onBack: (() -> Unit)? = null,
    onOpenPrivacySettings: () -> Unit,
    onOpenStudio: () -> Unit = {},
    onOpenConnections: (tabIndex: Int) -> Unit = {},
    onOpenActivityLog: () -> Unit = {},
    onDeleteHighlight: (String) -> Unit = {},
    onCreateCollection: (String) -> Unit = {},
    onDeleteCollection: (String, String) -> Unit = { _, _ -> },
    onAssignSavedToCollection: (String, SavedCollection?) -> Unit = { _, _ -> },
    onFollowOrRequest: () -> Unit = {},
    onUnfollow: () -> Unit = {},
    onCancelFollowRequest: () -> Unit = {},
    onToggleCloseFriend: () -> Unit = {},
    onOpenDirectChat: () -> Unit = {},
    onInquireCatalogItem: (CatalogItem) -> Unit = {},
    onMentionClick: (String) -> Unit = {},
    onHashtagClick: (String) -> Unit = {},
    onUpdateProfile: (bio: String, avatarBase64: String?) -> Unit,
    onOpenThread: (String) -> Unit,
    onToggleReaction: (Post, Boolean) -> Unit,
    onToggleSave: (Post, Boolean) -> Unit = { _, _ -> },
    onSharePost: (Post) -> Unit = {},
    onVotePoll: (Post, Int) -> Unit = { _, _ -> },
    onRepostPost: (Post, String) -> Unit = { _, _ -> },
    onToggleCommentsDisabled: (Post) -> Unit = {},
    userPollVoteFlow: (String) -> Flow<Int?> = { flowOf(null) },
    onTogglePin: (Post) -> Unit = {},
    onToggleArchive: (Post) -> Unit = {},
    onPublishScheduledNow: (ScheduledPost) -> Unit = {},
    onCancelScheduledPost: (String) -> Unit = {},
    onReportPost: (Post, String, Boolean) -> Unit,
    onBlockUser: (String, String) -> Unit,
    onUnblockUser: (String, String) -> Unit,
    onEditPostCaption: (String, String) -> Unit,
    onDeletePost: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHavenHaptics.current
    var selectedTab by remember { mutableStateOf(ProfileTab.GRID) }
    var selectedCollectionId by remember { mutableStateOf<String?>(null) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showIdentityCardDialog by remember { mutableStateOf(false) }
    var viewingHighlight by remember { mutableStateOf<StoryHighlight?>(null) }
    var reportTargetPost by remember { mutableStateOf<Post?>(null) }
    var repostTargetPost by remember { mutableStateOf<Post?>(null) }
    var blockTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    val nowMillis = rememberRelativeTimeTicker()

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && profileState is UiState.Success) {
            val currentBio = profileState.data?.bio ?: ""
            scope.launch {
                val encoded = ImageUtils.compressUriToBase64(
                    context = context,
                    uri = uri,
                    maxDimension = 320,
                    maxBase64Length = 90_000
                )
                if (encoded != null) {
                    onUpdateProfile(currentBio, encoded)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val titleText = if (profileState is UiState.Success && profileState.data != null) {
                        "@${profileState.data.alias}"
                    } else {
                        "Profile"
                    }
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                actions = {
                    if (profileState is UiState.Success && profileState.data != null) {
                        IconButton(
                            onClick = {
                                haptics.tap()
                                showIdentityCardDialog = true
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("profile_qr_card_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = "Open identity card"
                            )
                        }
                    }
                    if (isOwnProfile) {
                        IconButton(
                            onClick = {
                                haptics.tap()
                                onOpenActivityLog()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("profile_activity_log_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = "Activity log"
                            )
                        }
                        IconButton(
                            onClick = {
                                haptics.tap()
                                onOpenPrivacySettings()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("privacy_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Privacy settings"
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
            when (profileState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxSize()
                    ) {
                        ProfileSkeleton()
                    }
                }

                is UiState.Error -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        EmptySanctuaryCard(
                            title = "Profile hidden or unavailable",
                            subtitle = profileState.message
                        )
                    }
                }

                is UiState.Success -> {
                    val profile = profileState.data
                    if (profile == null) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxSize()
                                .padding(20.dp)
                        ) {
                            EmptySanctuaryCard(
                                title = "Profile not visible",
                                subtitle = "This user's profile is private or does not exist."
                            )
                        }
                    } else {
                        val posts = (postsState as? UiState.Success)?.data ?: emptyList()

                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxSize()
                        ) {
                            item(key = "profile_header") {
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(20.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(MaterialTheme.shapes.extraLarge)
                                                .then(
                                                    if (isOwnProfile) {
                                                        Modifier.clickable {
                                                            avatarPicker.launch(
                                                                PickVisualMediaRequest(
                                                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                                                )
                                                            )
                                                        }
                                                    } else Modifier
                                                )
                                                .testTag("profile_avatar")
                                        ) {
                                            AvatarBadge(
                                                alias = profile.alias,
                                                avatarBase64 = profile.avatarBase64,
                                                size = 84.dp
                                            )
                                        }

                                        if (isOwnProfile) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Tap photo to update",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        if (profile.displayName.isNotBlank() &&
                                            !profile.displayName.equals(profile.alias, ignoreCase = true)
                                        ) {
                                            Text(
                                                text = profile.displayName,
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.testTag("profile_display_name")
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "@${profile.alias}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else {
                                            Text(
                                                text = "@${profile.alias}",
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        if (profile.parsedAccountType() != AccountType.PERSONAL || profile.categoryLabel.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Surface(
                                                shape = MaterialTheme.shapes.small,
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                                            ) {
                                                val badgeText = listOfNotNull(
                                                    profile.parsedAccountType().takeIf { it != AccountType.PERSONAL }?.label,
                                                    profile.categoryLabel.takeIf { it.isNotBlank() },
                                                    profile.locationCity.takeIf { it.isNotBlank() }
                                                ).joinToString(" · ")
                                                Text(
                                                    text = badgeText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        if (profile.privateAccount || (profile.profileHidden && isOwnProfile)) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Surface(
                                                shape = MaterialTheme.shapes.small,
                                                color = MaterialTheme.colorScheme.secondaryContainer,
                                                modifier = Modifier
                                                    .clip(MaterialTheme.shapes.small)
                                                    .then(
                                                        if (isOwnProfile) {
                                                            Modifier.clickable {
                                                                haptics.tap()
                                                                onOpenPrivacySettings()
                                                            }
                                                        } else Modifier
                                                    )
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Lock,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(14.dp),
                                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = when {
                                                            profile.profileHidden && isOwnProfile -> "Profile hidden · Privacy"
                                                            profile.privateAccount -> "Private account"
                                                            else -> "Privacy"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = profile.bio.ifBlank {
                                                if (isOwnProfile) "Tap to add a one-line bio about yourself." else "Quietly sharing on haven."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (profile.bio.isBlank()) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            textAlign = TextAlign.Center,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .clip(MaterialTheme.shapes.small)
                                                .then(
                                                    if (isOwnProfile) {
                                                        Modifier
                                                            .clickable {
                                                                haptics.tap()
                                                                showEditProfileDialog = true
                                                            }
                                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                                    } else Modifier
                                                )
                                                .testTag("profile_bio_text")
                                        )
                                        if (profile.websiteUrl.isNotBlank() || profile.contactEmail.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                if (profile.websiteUrl.isNotBlank()) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                                        modifier = Modifier
                                                            .clip(CircleShape)
                                                            .clickable {
                                                                haptics.tap()
                                                                ShareUtils.openExternalUrl(context, profile.websiteUrl)
                                                            }
                                                            .testTag("profile_website_action")
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Language,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.secondary,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Text(
                                                                text = profile.websiteUrl.removePrefix("https://").removePrefix("http://"),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }
                                                if (profile.contactEmail.isNotBlank()) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                                        modifier = Modifier
                                                            .clip(CircleShape)
                                                            .clickable {
                                                                haptics.tap()
                                                                ShareUtils.openEmailClient(
                                                                    context = context,
                                                                    email = profile.contactEmail,
                                                                    subject = "Inquiry via haven (@${profile.alias})"
                                                                )
                                                            }
                                                            .testTag("profile_email_action")
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.MailOutline,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Text(
                                                                text = "Email",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        val tagSetting = TagPermission.fromRaw(profile.tagPermission)
                                        if (isOwnProfile || tagSetting == TagPermission.NOBODY) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = if (tagSetting == TagPermission.NOBODY) {
                                                    "Mentions disabled"
                                                } else {
                                                    "Mentions: ${tagSetting.label}"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))
                                        ConnectionsPanelStrip(
                                            followersCount = followersCount,
                                            followingCount = followingCount,
                                            incomingRequestsCount = if (isOwnProfile) incomingRequestsCount else 0,
                                            showRequests = isOwnProfile,
                                            onOpenTab = { tabIdx ->
                                                haptics.tap()
                                                onOpenConnections(tabIdx)
                                            }
                                        )

                                        Spacer(modifier = Modifier.height(14.dp))
                                        if (isOwnProfile) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            haptics.tap()
                                                            showEditProfileDialog = true
                                                        },
                                                        shape = MaterialTheme.shapes.medium,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(48.dp)
                                                            .testTag("edit_bio_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Edit,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("Edit profile")
                                                    }
                                                    OutlinedButton(
                                                        onClick = {
                                                            haptics.tap()
                                                            onOpenActivityLog()
                                                        },
                                                        shape = MaterialTheme.shapes.medium,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(48.dp)
                                                            .testTag("open_activity_log_button")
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
                                                OutlinedButton(
                                                    onClick = {
                                                        haptics.tap()
                                                        onOpenStudio()
                                                    },
                                                    shape = MaterialTheme.shapes.medium,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(46.dp)
                                                        .testTag("profile_open_studio_button")
                                                ) {
                                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Creator & Business Studio")
                                                }
                                            }
                                        } else {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    if (!isBlockedUser) {
                                                        when (followRelationState) {
                                                            FollowRelationState.FOLLOWING -> {
                                                                OutlinedButton(
                                                                    onClick = {
                                                                        haptics.tick()
                                                                        onUnfollow()
                                                                    },
                                                                    shape = MaterialTheme.shapes.medium,
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .height(48.dp)
                                                                        .testTag("profile_following_button")
                                                                ) {
                                                                    Icon(
                                                                        imageVector = Icons.Rounded.Check,
                                                                        contentDescription = null,
                                                                        modifier = Modifier.size(16.dp)
                                                                    )
                                                                    Spacer(modifier = Modifier.width(6.dp))
                                                                    Text("Following")
                                                                }
                                                            }

                                                            FollowRelationState.REQUESTED -> {
                                                                OutlinedButton(
                                                                    onClick = {
                                                                        haptics.tick()
                                                                        onCancelFollowRequest()
                                                                    },
                                                                    shape = MaterialTheme.shapes.medium,
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .height(48.dp)
                                                                        .testTag("profile_requested_button")
                                                                ) {
                                                                    Icon(
                                                                        imageVector = Icons.Rounded.HourglassTop,
                                                                        contentDescription = null,
                                                                        modifier = Modifier.size(16.dp)
                                                                    )
                                                                    Spacer(modifier = Modifier.width(6.dp))
                                                                    Text("Requested")
                                                                }
                                                            }

                                                            FollowRelationState.NOT_FOLLOWING -> {
                                                                Button(
                                                                    onClick = {
                                                                        haptics.confirm()
                                                                        onFollowOrRequest()
                                                                    },
                                                                    shape = MaterialTheme.shapes.medium,
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .height(48.dp)
                                                                        .testTag("profile_follow_button")
                                                                ) {
                                                                    Icon(
                                                                        imageVector = if (profile.privateAccount) Icons.Rounded.Lock else Icons.Rounded.PersonAdd,
                                                                        contentDescription = null,
                                                                        modifier = Modifier.size(16.dp)
                                                                    )
                                                                    Spacer(modifier = Modifier.width(6.dp))
                                                                    Text(if (profile.privateAccount) "Request follow" else "Follow")
                                                                }
                                                            }
                                                        }
                                                    }
                                                    OutlinedButton(
                                                        onClick = {
                                                            haptics.warning()
                                                            if (isBlockedUser) {
                                                                onUnblockUser(profile.uid, profile.alias)
                                                            } else {
                                                                blockTarget = profile.uid to profile.alias
                                                            }
                                                        },
                                                        shape = MaterialTheme.shapes.medium,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(48.dp)
                                                            .testTag("block_profile_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Block,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(if (isBlockedUser) "Unblock" else "Block")
                                                    }
                                                }

                                                if (!isBlockedUser) {
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        OutlinedButton(
                                                            onClick = {
                                                                haptics.tap()
                                                                onOpenDirectChat()
                                                            },
                                                            shape = MaterialTheme.shapes.medium,
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .height(48.dp)
                                                                .testTag("profile_message_button")
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.MailOutline,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text("Message")
                                                        }
                                                        OutlinedButton(
                                                            onClick = {
                                                                haptics.tick()
                                                                onToggleCloseFriend()
                                                            },
                                                            shape = MaterialTheme.shapes.medium,
                                                            colors = if (isCloseFriend) {
                                                                ButtonDefaults.outlinedButtonColors(
                                                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                                                )
                                                            } else {
                                                                ButtonDefaults.outlinedButtonColors()
                                                            },
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .height(48.dp)
                                                                .testTag("profile_close_friend_button")
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Star,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(if (isCloseFriend) "Close friend ✓" else "Close friend")
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            val isLockedPrivate = !isOwnProfile &&
                                profile.privateAccount &&
                                followRelationState != FollowRelationState.FOLLOWING

                            if (!isOwnProfile && isBlockedUser) {
                                item(key = "blocked_user_notice") {
                                    EmptySanctuaryCard(
                                        title = "@${profile.alias} is blocked",
                                        subtitle = "Their posts and replies are hidden while blocked.",
                                        actionLabel = "Unblock @${profile.alias}",
                                        onActionClick = { onUnblockUser(profile.uid, profile.alias) }
                                    )
                                }
                            } else if (isLockedPrivate) {
                                item(key = "private_account_locked") {
                                    EmptySanctuaryCard(
                                        title = "This account is private",
                                        subtitle = if (followRelationState == FollowRelationState.REQUESTED) {
                                            "Your follow request is waiting for @${profile.alias}'s approval."
                                        } else {
                                            "Send a follow request to see @${profile.alias}'s moments once approved."
                                        },
                                        actionLabel = if (followRelationState == FollowRelationState.REQUESTED) {
                                            "Cancel request"
                                        } else {
                                            "Request to follow"
                                        },
                                        onActionClick = {
                                            haptics.confirm()
                                            if (followRelationState == FollowRelationState.REQUESTED) {
                                                onCancelFollowRequest()
                                            } else {
                                                onFollowOrRequest()
                                            }
                                        }
                                    )
                                }
                            } else {
                                if (!zenMode) {
                                    item(key = "profile_stats") {
                                        ProfileStatsCard(
                                            stats = stats,
                                            isOwnProfile = isOwnProfile
                                        )
                                    }
                                }

                                if (catalogItems.isNotEmpty()) {
                                    item(key = "profile_catalog_showcase") {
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
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                                    Text("Showcase catalog (${catalogItems.size})", style = MaterialTheme.typography.titleSmall)
                                                }
                                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    items(catalogItems, key = { it.id }) { item ->
                                                        val bmp = rememberDecodedBitmap(item.imageBase64)
                                                        Surface(
                                                            shape = MaterialTheme.shapes.medium,
                                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                            modifier = Modifier.width(170.dp)
                                                        ) {
                                                            Column(
                                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                                                modifier = Modifier.padding(10.dp)
                                                            ) {
                                                                if (bmp != null) {
                                                                    Image(
                                                                        bitmap = bmp.asImageBitmap(),
                                                                        contentDescription = item.title,
                                                                        contentScale = ContentScale.Crop,
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .height(90.dp)
                                                                            .clip(MaterialTheme.shapes.small)
                                                                    )
                                                                }
                                                                Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                                Text(
                                                                    text = listOfNotNull(
                                                                        item.priceLabel.takeIf { it.isNotBlank() },
                                                                        if (item.inStock) "Available" else "Sold out"
                                                                    ).joinToString(" · "),
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.secondary
                                                                )
                                                                if (!isOwnProfile) {
                                                                    TextButton(
                                                                        onClick = { onInquireCatalogItem(item) },
                                                                        modifier = Modifier.testTag("catalog_inquire_${item.id}")
                                                                    ) {
                                                                        Text("Inquire")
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

                                if (highlights.isNotEmpty()) {
                                    item(key = "profile_highlights_strip") {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Highlights",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            )
                                            LazyRow(
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("profile_highlights_strip")
                                            ) {
                                                items(highlights, key = { it.id }) { hl ->
                                                    val coverBmp = rememberDecodedBitmap(hl.coverImageBase64)
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                                        modifier = Modifier
                                                            .width(68.dp)
                                                            .clip(MaterialTheme.shapes.medium)
                                                            .clickable {
                                                                haptics.tap()
                                                                viewingHighlight = hl
                                                            }
                                                            .padding(vertical = 2.dp)
                                                            .testTag("highlight_chip_${hl.id}")
                                                    ) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier
                                                                .size(58.dp)
                                                                .border(
                                                                    width = 1.5.dp,
                                                                    color = MaterialTheme.colorScheme.outline,
                                                                    shape = CircleShape
                                                                )
                                                                .padding(3.dp)
                                                                .clip(CircleShape)
                                                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                                        ) {
                                                            if (coverBmp != null) {
                                                                Image(
                                                                    bitmap = coverBmp.asImageBitmap(),
                                                                    contentDescription = hl.title,
                                                                    contentScale = ContentScale.Crop,
                                                                    modifier = Modifier.fillMaxSize()
                                                                )
                                                            } else {
                                                                Icon(
                                                                    imageVector = if (!hl.musicLabel.isNullOrBlank()) Icons.Rounded.MusicNote else Icons.Rounded.AutoAwesome,
                                                                    contentDescription = hl.title,
                                                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                                    modifier = Modifier.size(22.dp)
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = hl.title,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (isOwnProfile && scheduledPosts.isNotEmpty()) {
                                    item(key = "scheduled_queue_card") {
                                        ScheduledQueueCard(
                                            scheduledPosts = scheduledPosts,
                                            onPublishNow = onPublishScheduledNow,
                                            onCancel = onCancelScheduledPost
                                        )
                                    }
                                }

                                item(key = "layout_toggle") {
                                    val segmentCount = if (isOwnProfile) 5 else 3
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        val countLabel = when {
                                            selectedTab == ProfileTab.TAGGED -> "${taggedPosts.size} tagged"
                                            selectedTab == ProfileTab.SAVED && isOwnProfile -> "${savedPosts.size} saved"
                                            selectedTab == ProfileTab.ARCHIVED && isOwnProfile -> "${archivedPosts.size} archived"
                                            else -> "${posts.size} ${if (posts.size == 1) "moment" else "moments"}"
                                        }
                                        Text(
                                            text = countLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        SingleChoiceSegmentedButtonRow {
                                            SegmentedButton(
                                                selected = selectedTab == ProfileTab.GRID,
                                                onClick = { selectedTab = ProfileTab.GRID },
                                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = segmentCount),
                                                modifier = Modifier.testTag("profile_grid_toggle")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.GridView,
                                                    contentDescription = "Grid view",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            SegmentedButton(
                                                selected = selectedTab == ProfileTab.LIST,
                                                onClick = { selectedTab = ProfileTab.LIST },
                                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = segmentCount),
                                                modifier = Modifier.testTag("profile_list_toggle")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ViewAgenda,
                                                    contentDescription = "List view",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            SegmentedButton(
                                                selected = selectedTab == ProfileTab.TAGGED,
                                                onClick = { selectedTab = ProfileTab.TAGGED },
                                                shape = SegmentedButtonDefaults.itemShape(index = 2, count = segmentCount),
                                                modifier = Modifier.testTag("profile_tagged_toggle")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.AlternateEmail,
                                                    contentDescription = "Tagged moments",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            if (isOwnProfile) {
                                                SegmentedButton(
                                                    selected = selectedTab == ProfileTab.SAVED,
                                                    onClick = { selectedTab = ProfileTab.SAVED },
                                                    shape = SegmentedButtonDefaults.itemShape(index = 3, count = segmentCount),
                                                    modifier = Modifier.testTag("profile_saved_toggle")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Bookmark,
                                                        contentDescription = "Saved bookmarks",
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                SegmentedButton(
                                                    selected = selectedTab == ProfileTab.ARCHIVED,
                                                    onClick = { selectedTab = ProfileTab.ARCHIVED },
                                                    shape = SegmentedButtonDefaults.itemShape(index = 4, count = segmentCount),
                                                    modifier = Modifier.testTag("profile_archived_toggle")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Archive,
                                                        contentDescription = "Archived moments",
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (selectedTab == ProfileTab.SAVED && isOwnProfile) {
                                    item(key = "saved_collections_strip") {
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            item {
                                                FilterChip(
                                                    selected = selectedCollectionId == null,
                                                    onClick = { selectedCollectionId = null },
                                                    label = { Text("All saved") }
                                                )
                                            }
                                            items(savedCollections, key = { it.id }) { folder ->
                                                FilterChip(
                                                    selected = selectedCollectionId == folder.id,
                                                    onClick = { selectedCollectionId = folder.id },
                                                    leadingIcon = {
                                                        Icon(Icons.Rounded.Folder, contentDescription = null, modifier = Modifier.size(15.dp))
                                                    },
                                                    label = { Text(folder.name) }
                                                )
                                            }
                                            item {
                                                FilterChip(
                                                    selected = false,
                                                    onClick = { showCreateFolderDialog = true },
                                                    leadingIcon = {
                                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                                                    },
                                                    label = { Text("Folder") },
                                                    modifier = Modifier.testTag("create_collection_chip")
                                                )
                                            }
                                        }
                                    }

                                    val filteredSaved = if (selectedCollectionId == null) {
                                        savedPosts
                                    } else {
                                        val matchingIds = savedPostMeta
                                            .filter { it.collectionId == selectedCollectionId }
                                            .map { it.postId }
                                            .toSet()
                                        savedPosts.filter { it.id in matchingIds }
                                    }

                                    if (filteredSaved.isEmpty()) {
                                        item(key = "saved_empty") {
                                            EmptySanctuaryCard(
                                                title = if (selectedCollectionId == null) "No saved moments yet" else "Folder is empty",
                                                subtitle = "Tap the bookmark icon on any moment or move saved posts into folders."
                                            )
                                        }
                                    } else {
                                        items(filteredSaved, key = { "saved_${it.id}" }) { post ->
                                            val isLiked = post.id in likedPostIds
                                            val isSaved = post.id in savedPostIds
                                            val meta = savedPostMeta.firstOrNull { it.postId == post.id }
                                            val selectedPollOpt by remember(post.id) {
                                                userPollVoteFlow(post.id)
                                            }.collectAsStateWithLifecycle(initialValue = null)
                                            var folderMenuOpen by remember(post.id) { mutableStateOf(false) }

                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                if (savedCollections.isNotEmpty() || !meta?.collectionName.isNullOrBlank()) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                                                    ) {
                                                        Text(
                                                            text = meta?.collectionName?.let { "Folder: $it" } ?: "Unfiled bookmark",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.secondary
                                                        )
                                                        Box {
                                                            TextButton(onClick = { folderMenuOpen = true }) {
                                                                Icon(Icons.Rounded.Folder, contentDescription = null, modifier = Modifier.size(14.dp))
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("Move")
                                                            }
                                                            DropdownMenu(
                                                                expanded = folderMenuOpen,
                                                                onDismissRequest = { folderMenuOpen = false }
                                                            ) {
                                                                DropdownMenuItem(
                                                                    text = { Text("All saved (no folder)") },
                                                                    onClick = {
                                                                        folderMenuOpen = false
                                                                        onAssignSavedToCollection(post.id, null)
                                                                    }
                                                                )
                                                                savedCollections.forEach { folder ->
                                                                    DropdownMenuItem(
                                                                        text = { Text(folder.name) },
                                                                        onClick = {
                                                                            folderMenuOpen = false
                                                                            onAssignSavedToCollection(post.id, folder)
                                                                        }
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                PostCard(
                                                    post = post,
                                                    isLiked = isLiked,
                                                    isSaved = isSaved,
                                                    isOwnPost = post.authorId == profile.uid,
                                                    isReported = post.id in reportedPostIds,
                                                    zenMode = zenMode,
                                                    selectedPollOption = selectedPollOpt,
                                                    onVotePoll = { optIdx -> onVotePoll(post, optIdx) },
                                                    onRepostClick = { repostTargetPost = post },
                                                    onToggleCommentsDisabled = if (post.authorId == profile.uid) {
                                                        { onToggleCommentsDisabled(post) }
                                                    } else null,
                                                    onPostClick = { onOpenThread(post.id) },
                                                    onAuthorClick = {},
                                                    onToggleReaction = { onToggleReaction(post, isLiked) },
                                                    onCommentClick = { onOpenThread(post.id) },
                                                    onToggleSave = { onToggleSave(post, isSaved) },
                                                    onShareClick = { onSharePost(post) },
                                                    onReportClick = { reportTargetPost = post },
                                                    onBlockClick = { blockTarget = post.authorId to post.authorAlias },
                                                    onDeleteClick = { onDeletePost(post.id) },
                                                    onEditCaption = if (post.authorId == profile.uid) {
                                                        { newCaption -> onEditPostCaption(post.id, newCaption) }
                                                    } else null,
                                                    onTogglePin = if (post.authorId == profile.uid) {
                                                        { onTogglePin(post) }
                                                    } else null,
                                                    onToggleArchive = if (post.authorId == profile.uid) {
                                                        { onToggleArchive(post) }
                                                    } else null,
                                                    onMentionClick = onMentionClick,
                                                    onHashtagClick = onHashtagClick,
                                                    nowMillis = nowMillis
                                                )
                                            }
                                        }
                                    }
                                } else if (selectedTab == ProfileTab.ARCHIVED && isOwnProfile) {
                                    if (archivedPosts.isEmpty()) {
                                        item(key = "archived_empty") {
                                            EmptySanctuaryCard(
                                                title = "No archived moments",
                                                subtitle = "Moments you archive manually or via Auto-archive stay privately tucked away here."
                                            )
                                        }
                                    } else {
                                        items(archivedPosts, key = { "archived_${it.id}" }) { post ->
                                            val isLiked = post.id in likedPostIds
                                            val isSaved = post.id in savedPostIds
                                            PostCard(
                                                post = post,
                                                isLiked = isLiked,
                                                isSaved = isSaved,
                                                isOwnPost = true,
                                                isReported = post.id in reportedPostIds,
                                                zenMode = zenMode,
                                                onPostClick = { onOpenThread(post.id) },
                                                onAuthorClick = {},
                                                onToggleReaction = { onToggleReaction(post, isLiked) },
                                                onCommentClick = { onOpenThread(post.id) },
                                                onToggleSave = { onToggleSave(post, isSaved) },
                                                onShareClick = { onSharePost(post) },
                                                onReportClick = { reportTargetPost = post },
                                                onBlockClick = {},
                                                onDeleteClick = { onDeletePost(post.id) },
                                                onEditCaption = { newCaption -> onEditPostCaption(post.id, newCaption) },
                                                onTogglePin = { onTogglePin(post) },
                                                onToggleArchive = { onToggleArchive(post) },
                                                onMentionClick = onMentionClick,
                                                onHashtagClick = onHashtagClick,
                                                nowMillis = nowMillis
                                            )
                                        }
                                    }
                                } else if (selectedTab == ProfileTab.TAGGED) {
                                    if (taggedPosts.isEmpty()) {
                                        item(key = "tagged_empty") {
                                            EmptySanctuaryCard(
                                                title = "No tagged moments",
                                                subtitle = "Collaborative moments and posts mentioning @${profile.alias} appear here."
                                            )
                                        }
                                    } else {
                                        items(taggedPosts, key = { "tagged_${it.id}" }) { post ->
                                            val isLiked = post.id in likedPostIds
                                            val isSaved = post.id in savedPostIds
                                            val selectedPollOpt by remember(post.id) {
                                                userPollVoteFlow(post.id)
                                            }.collectAsStateWithLifecycle(initialValue = null)
                                            PostCard(
                                                post = post,
                                                isLiked = isLiked,
                                                isSaved = isSaved,
                                                isOwnPost = post.authorId == profile.uid,
                                                isReported = post.id in reportedPostIds,
                                                zenMode = zenMode,
                                                selectedPollOption = selectedPollOpt,
                                                onVotePoll = { optIdx -> onVotePoll(post, optIdx) },
                                                onRepostClick = { repostTargetPost = post },
                                                onPostClick = { onOpenThread(post.id) },
                                                onAuthorClick = {},
                                                onToggleReaction = { onToggleReaction(post, isLiked) },
                                                onCommentClick = { onOpenThread(post.id) },
                                                onToggleSave = { onToggleSave(post, isSaved) },
                                                onShareClick = { onSharePost(post) },
                                                onReportClick = { reportTargetPost = post },
                                                onBlockClick = { blockTarget = post.authorId to post.authorAlias },
                                                onDeleteClick = { onDeletePost(post.id) },
                                                onMentionClick = onMentionClick,
                                                onHashtagClick = onHashtagClick,
                                                nowMillis = nowMillis
                                            )
                                        }
                                    }
                                } else if (postsState is UiState.Loading) {
                                    item(key = "posts_loading") {
                                        AlertsSkeletonList(count = 3)
                                    }
                                } else if (posts.isEmpty()) {
                                    item(key = "posts_empty") {
                                        EmptySanctuaryCard(
                                            title = "No moments shared yet",
                                            subtitle = if (isOwnProfile) {
                                                "Tap + to share your first photo or thought."
                                            } else {
                                                "@${profile.alias} hasn't shared publicly yet."
                                            }
                                        )
                                    }
                                } else if (selectedTab == ProfileTab.GRID) {
                                    val rows = posts.chunked(3)
                                    items(rows.size, key = { idx -> "grid_row_$idx" }) { rowIdx ->
                                        val rowItems = rows[rowIdx]
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            rowItems.forEach { post ->
                                                ProfileGridTile(
                                                    post = post,
                                                    nowMillis = nowMillis,
                                                    onClick = { onOpenThread(post.id) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            repeat(3 - rowItems.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                } else {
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
                                            isOwnPost = isOwnProfile,
                                            isReported = post.id in reportedPostIds,
                                            zenMode = zenMode,
                                            selectedPollOption = selectedPollOpt,
                                            onVotePoll = { optIdx -> onVotePoll(post, optIdx) },
                                            onRepostClick = { repostTargetPost = post },
                                            onToggleCommentsDisabled = if (isOwnProfile) {
                                                { onToggleCommentsDisabled(post) }
                                            } else null,
                                            onPostClick = { onOpenThread(post.id) },
                                            onAuthorClick = {},
                                            onToggleReaction = { onToggleReaction(post, isLiked) },
                                            onCommentClick = { onOpenThread(post.id) },
                                            onToggleSave = { onToggleSave(post, isSaved) },
                                            onShareClick = { onSharePost(post) },
                                            onReportClick = { reportTargetPost = post },
                                            onBlockClick = { blockTarget = post.authorId to post.authorAlias },
                                            onDeleteClick = { onDeletePost(post.id) },
                                            onEditCaption = if (isOwnProfile) {
                                                { newCaption -> onEditPostCaption(post.id, newCaption) }
                                            } else null,
                                            onTogglePin = if (isOwnProfile) {
                                                { onTogglePin(post) }
                                            } else null,
                                            onToggleArchive = if (isOwnProfile) {
                                                { onToggleArchive(post) }
                                            } else null,
                                            onMentionClick = onMentionClick,
                                            onHashtagClick = onHashtagClick,
                                            nowMillis = nowMillis
                                        )
                                    }
                                }
                            }
                        }

                        if (showEditProfileDialog) {
                            EditProfileDialog(
                                alias = profile.alias,
                                avatarBase64 = profile.avatarBase64,
                                initialBio = profile.bio,
                                onDismiss = { showEditProfileDialog = false },
                                onPickPhoto = {
                                    avatarPicker.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                },
                                onSave = { newBio ->
                                    onUpdateProfile(newBio, null)
                                    showEditProfileDialog = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateFolderDialog) {
        var folderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            title = { Text("Create bookmark folder") },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { if (it.length <= 30) folderName = it },
                    label = { Text("Folder name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = folderName.trim().length >= 2,
                    onClick = {
                        onCreateCollection(folderName.trim())
                        showCreateFolderDialog = false
                    }
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false }) { Text("Cancel") }
            }
        )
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

    viewingHighlight?.let { hl ->
        val coverBmp = rememberDecodedBitmap(hl.coverImageBase64)
        AlertDialog(
            onDismissRequest = { viewingHighlight = null },
            title = { Text(hl.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (coverBmp != null) {
                        Image(
                            bitmap = coverBmp.asImageBitmap(),
                            contentDescription = hl.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(MaterialTheme.shapes.medium)
                        )
                    }
                    if (hl.noteText.isNotBlank()) {
                        Text(hl.noteText, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (!hl.musicLabel.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(hl.musicLabel, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Text(
                        text = "Saved ${formatRelativeTime(hl.createdAt, nowMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewingHighlight = null }) { Text("Close") }
            },
            dismissButton = {
                if (isOwnProfile) {
                    TextButton(
                        onClick = {
                            onDeleteHighlight(hl.id)
                            viewingHighlight = null
                        },
                        modifier = Modifier.testTag("delete_highlight_${hl.id}")
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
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

    val loadedProfile = (profileState as? UiState.Success)?.data
    if (showIdentityCardDialog && loadedProfile != null) {
        ProfileIdentityCardDialog(
            profile = loadedProfile,
            followersCount = followersCount,
            onCopyAlias = {
                clipboard.setText(AnnotatedString("@${loadedProfile.alias}"))
            },
            onShareProfile = {
                ShareUtils.shareProfileCard(context, loadedProfile)
            },
            onDismiss = { showIdentityCardDialog = false }
        )
    }
}

@Composable
private fun ConnectionsPanelStrip(
    followersCount: Int,
    followingCount: Int,
    incomingRequestsCount: Int,
    showRequests: Boolean,
    onOpenTab: (Int) -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_connections_strip")
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            ConnectionsStatChip(
                count = followersCount,
                label = "Followers",
                highlight = false,
                onClick = { onOpenTab(0) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("profile_followers_chip")
            )
            ConnectionsStatChip(
                count = followingCount,
                label = "Following",
                highlight = false,
                onClick = { onOpenTab(1) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("profile_following_chip")
            )
            if (showRequests) {
                ConnectionsStatChip(
                    count = incomingRequestsCount,
                    label = "Requests",
                    highlight = incomingRequestsCount > 0,
                    onClick = { onOpenTab(2) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_requests_chip")
                )
            }
        }
    }
}

@Composable
private fun ConnectionsStatChip(
    count: Int,
    label: String,
    highlight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (highlight) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (highlight) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ProfileGridTile(
    post: Post,
    nowMillis: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bitmap = rememberDecodedBitmap(post.allImages().firstOrNull() ?: post.imageBase64)
    val circle = post.parsedCircle()
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .aspectRatio(1f)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("profile_grid_tile_${post.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = post.caption.ifBlank { "Moment thumbnail" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                        .padding(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = circle.icon(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = formatRelativeTime(post.createdAt, nowMillis),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = post.caption,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            val badgeIcon = when {
                post.pinned -> Icons.Rounded.PushPin
                post.isClip() -> Icons.Rounded.SlowMotionVideo
                post.allImages().size > 1 -> Icons.Rounded.PhotoLibrary
                else -> null
            }
            if (badgeIcon != null) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.65f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(22.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.inverseOnSurface,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditProfileDialog(
    alias: String,
    avatarBase64: String?,
    initialBio: String,
    onDismiss: () -> Unit,
    onPickPhoto: () -> Unit,
    onSave: (String) -> Unit
) {
    var bioText by remember(initialBio) { mutableStateOf(initialBio) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit profile") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarBadge(
                    alias = alias,
                    avatarBase64 = avatarBase64,
                    size = 64.dp
                )
                OutlinedButton(
                    onClick = onPickPhoto,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("edit_profile_photo_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Change profile photo")
                }
                OutlinedTextField(
                    value = bioText,
                    onValueChange = { if (it.length <= 120) bioText = it.replace("\n", " ") },
                    label = { Text("One-line bio") },
                    placeholder = { Text("Share a brief line about yourself…") },
                    singleLine = true,
                    trailingIcon = {
                        if (bioText.isNotEmpty()) {
                            IconButton(onClick = { bioText = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear bio",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    supportingText = { Text("${bioText.length}/120 characters") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_bio_input")
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(bioText.trim()) },
                modifier = Modifier.testTag("save_bio_button")
            ) {
                Text("Save")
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
private fun ScheduledQueueCard(
    scheduledPosts: List<ScheduledPost>,
    onPublishNow: (ScheduledPost) -> Unit,
    onCancel: (String) -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scheduled_queue_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Scheduled moments (${scheduledPosts.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            scheduledPosts.forEach { item ->
                val scheduledMs = item.scheduledFor?.toDate()?.time ?: System.currentTimeMillis()
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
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
                                text = item.parsedCircle().label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = formatScheduleTime(scheduledMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = item.caption.ifBlank { "Scheduled photo moment" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextButton(
                                onClick = { onCancel(item.id) },
                                modifier = Modifier.testTag("cancel_scheduled_${item.id}")
                            ) {
                                Text("Cancel")
                            }
                            TextButton(
                                onClick = { onPublishNow(item) },
                                modifier = Modifier.testTag("publish_scheduled_${item.id}")
                            ) {
                                Text("Publish now")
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
fun PrivacySettingsScreen(
    currentProfile: UserProfile,
    blockedUsers: List<BlockedUser>,
    submittedReportsCount: Int = 0,
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    isManualOffline: Boolean = false,
    isNetworkOnline: Boolean = true,
    hapticsEnabled: Boolean = true,
    zenMode: Boolean = false,
    dailyUsageState: DailyUsageState = DailyUsageState(),
    mutedKeywords: List<MutedKeyword> = emptyList(),
    closeFriendIds: Set<String> = emptySet(),
    discoverableProfiles: List<UserProfile> = emptyList(),
    isBusy: Boolean,
    onBack: () -> Unit,
    onSavePrivacy: (profileHidden: Boolean, privateAccount: Boolean, tagPermission: TagPermission, autoArchivePolicy: AutoArchivePolicy) -> Unit,
    onChangeTheme: (ThemePreference) -> Unit = {},
    onToggleManualOffline: (Boolean) -> Unit = {},
    onToggleHaptics: (Boolean) -> Unit = {},
    onToggleZenMode: (Boolean) -> Unit = {},
    onChangeDailyLimitMinutes: (Int) -> Unit = {},
    onAddMutedKeyword: (String) -> Unit = {},
    onRemoveMutedKeyword: (String, String) -> Unit = { _, _ -> },
    onToggleCloseFriend: (UserProfile) -> Unit = {},
    onOpenActivityLog: () -> Unit = {},
    onOpenStudio: () -> Unit = {},
    onExportDataJson: () -> Unit = {},
    onReplayOnboarding: () -> Unit = {},
    onOpenBlockedUsers: () -> Unit,
    onUnblockUser: (BlockedUser) -> Unit,
    onLoadDataSummary: (onLoaded: (PersonalDataSummary) -> Unit) -> Unit,
    onSignOut: () -> Unit = {},
    onDeleteAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val haptics = LocalHavenHaptics.current
    var profileHidden by remember(currentProfile.profileHidden) { mutableStateOf(currentProfile.profileHidden) }
    var privateAccount by remember(currentProfile.privateAccount) { mutableStateOf(currentProfile.privateAccount) }
    var tagPermission by remember(currentProfile.tagPermission) {
        mutableStateOf(TagPermission.fromRaw(currentProfile.tagPermission))
    }
    var autoArchivePolicy by remember(currentProfile.autoArchivePolicy) {
        mutableStateOf(AutoArchivePolicy.fromRaw(currentProfile.autoArchivePolicy))
    }
    var newKeyword by remember { mutableStateOf("") }
    var dataSummary by remember { mutableStateOf<PersonalDataSummary?>(null) }
    var showCloseFriendsDialog by remember { mutableStateOf(false) }
    var showTransparencyDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.privacy_title),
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
                            .testTag("privacy_back_button")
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
                    .padding(16.dp)
            ) {
                if (isBusy) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = if (profileHidden || privateAccount) Icons.Rounded.Lock else Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    profileHidden -> "Hidden · Excluded from feeds & search"
                                    privateAccount -> "Private account · Follow approval required"
                                    else -> "Visible in public circles"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Mentions: ${tagPermission.label} · ${blockedUsers.size} blocked · $submittedReportsCount reported",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DarkMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Appearance, Haptics & Offline",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ThemePreference.entries.forEachIndexed { idx, option ->
                                SegmentedButton(
                                    selected = themePreference == option,
                                    onClick = {
                                        haptics.tick()
                                        onChangeTheme(option)
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = idx,
                                        count = ThemePreference.entries.size
                                    ),
                                    modifier = Modifier.testTag("theme_option_${option.name}")
                                ) {
                                    Text(option.label)
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Vibration,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Haptic feedback",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Subtle tactile vibrations on likes, navigation, and confirmations",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = hapticsEnabled,
                                onCheckedChange = { enabled ->
                                    onToggleHaptics(enabled)
                                    if (enabled) haptics.confirm()
                                },
                                modifier = Modifier.testTag("haptics_toggle_switch")
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Offline reading mode",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isManualOffline) {
                                        "Network paused · Viewing cached moments"
                                    } else if (isNetworkOnline) {
                                        "Connected · Moments cached for offline reading"
                                    } else {
                                        "Device offline · Showing cached moments"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isManualOffline,
                                onCheckedChange = { enabled ->
                                    haptics.tick()
                                    onToggleManualOffline(enabled)
                                },
                                modifier = Modifier.testTag("offline_mode_switch")
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Spa,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Zen mode",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Hide reaction counts, reply counts, profile stats, and alert badges",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = zenMode,
                                onCheckedChange = { enabled ->
                                    haptics.toggle(enabled)
                                    onToggleZenMode(enabled)
                                },
                                modifier = Modifier.testTag("zen_mode_switch")
                            )
                        }
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(18.dp)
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
                                    imageVector = Icons.Rounded.HourglassBottom,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Screen time & break reminder",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "${ScreenTimeHelper.formatDuration(dailyUsageState.secondsToday)} today",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("screen_time_today_label")
                            )
                        }
                        if (dailyUsageState.reminderLimitMinutes > 0) {
                            val ratio = (dailyUsageState.secondsToday.toFloat() / (dailyUsageState.reminderLimitMinutes * 60f)).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                            Text(
                                text = "Gentle break alert set at ${dailyUsageState.reminderLimitMinutes}m per day.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "Set a daily mindful pause reminder so haven nudges you when it's time to step away.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ScreenTimeHelper.REMINDER_MINUTE_OPTIONS.forEachIndexed { idx, mins ->
                                SegmentedButton(
                                    selected = dailyUsageState.reminderLimitMinutes == mins,
                                    onClick = {
                                        haptics.tick()
                                        onChangeDailyLimitMinutes(mins)
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = idx,
                                        count = ScreenTimeHelper.REMINDER_MINUTE_OPTIONS.size
                                    ),
                                    modifier = Modifier.testTag("daily_limit_option_$mins")
                                ) {
                                    Text(if (mins == 0) "Off" else "${mins}m")
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Archive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Auto-archive older moments",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = if (autoArchivePolicy.days == null) {
                                "Keep unpinned moments visible on your profile indefinitely."
                            } else {
                                "Automatically move unpinned moments older than ${autoArchivePolicy.days} days to your private Archive."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            AutoArchivePolicy.entries.forEachIndexed { idx, option ->
                                SegmentedButton(
                                    selected = autoArchivePolicy == option,
                                    enabled = !isBusy,
                                    onClick = {
                                        haptics.tick()
                                        autoArchivePolicy = option
                                        onSavePrivacy(profileHidden, privateAccount, tagPermission, option)
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = idx,
                                        count = AutoArchivePolicy.entries.size
                                    ),
                                    modifier = Modifier.testTag("auto_archive_${option.name}")
                                ) {
                                    Text(option.label)
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Muted keywords (${mutedKeywords.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Hide posts, replies, stories, and alerts containing words or topics you want to quiet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = newKeyword,
                                onValueChange = { if (it.length <= 40) newKeyword = it },
                                placeholder = { Text("Add word or #topic…") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("muted_keyword_input")
                            )
                            Button(
                                enabled = newKeyword.trim().length >= 2 && !isBusy,
                                onClick = {
                                    haptics.confirm()
                                    val candidate = newKeyword.trim()
                                    newKeyword = ""
                                    onAddMutedKeyword(candidate)
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("add_muted_keyword_button")
                            ) {
                                Text("Mute")
                            }
                        }
                        if (mutedKeywords.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                mutedKeywords.forEach { item ->
                                    InputChip(
                                        selected = false,
                                        onClick = {
                                            haptics.tick()
                                            onRemoveMutedKeyword(item.id, item.keyword)
                                        },
                                        label = { Text(item.keyword) },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove muted keyword ${item.keyword}",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        modifier = Modifier.testTag("muted_keyword_chip_${item.id}")
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Private account (follow approval)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "When enabled, people must send a follow request and wait for your approval before viewing your moments.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = privateAccount,
                            enabled = !isBusy,
                            onCheckedChange = { next ->
                                haptics.toggle(next)
                                privateAccount = next
                                onSavePrivacy(profileHidden, next, tagPermission, autoArchivePolicy)
                            },
                            modifier = Modifier.testTag("private_account_switch")
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hide profile from public feed",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "When enabled, your profile and posts are hidden from other people's feeds and search.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profileHidden,
                            enabled = !isBusy,
                            onCheckedChange = { next ->
                                haptics.toggle(next)
                                profileHidden = next
                                onSavePrivacy(next, privateAccount, tagPermission, autoArchivePolicy)
                            },
                            modifier = Modifier.testTag("hide_profile_switch")
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = "Who can tag or mention you",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TagPermission.entries.forEach { option ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable(enabled = !isBusy) {
                                        haptics.tick()
                                        tagPermission = option
                                        onSavePrivacy(profileHidden, privateAccount, option, autoArchivePolicy)
                                    }
                                    .padding(vertical = 6.dp)
                                    .testTag("tag_permission_${option.name}")
                            ) {
                                RadioButton(
                                    selected = tagPermission == option,
                                    enabled = !isBusy,
                                    onClick = {
                                        haptics.tick()
                                        tagPermission = option
                                        onSavePrivacy(profileHidden, privateAccount, option, autoArchivePolicy)
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = option.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Blocked accounts (${blockedUsers.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TextButton(
                                onClick = onOpenBlockedUsers,
                                modifier = Modifier.testTag("privacy_manage_blocked_button")
                            ) {
                                Text("Manage")
                            }
                        }
                        if (blockedUsers.isEmpty()) {
                            Text(
                                text = "No blocked accounts. Open Manage to block an account by @alias anytime.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            blockedUsers.take(4).forEach { blocked ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "@${blocked.blockedAlias}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    TextButton(
                                        onClick = { onUnblockUser(blocked) },
                                        modifier = Modifier.testTag("privacy_unblock_${blocked.blockedUid}")
                                    ) {
                                        Text("Unblock")
                                    }
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = "Manage personal data",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Review what haven stores for your account or erase your posts, profile, and activity.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedButton(
                            onClick = {
                                haptics.tap()
                                showCloseFriendsDialog = true
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("privacy_close_friends_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Manage Close Friends (${closeFriendIds.size})")
                        }

                        OutlinedButton(
                            onClick = {
                                haptics.tap()
                                onOpenStudio()
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("privacy_studio_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Creator & Business Studio")
                        }

                        OutlinedButton(
                            onClick = {
                                haptics.tap()
                                onExportDataJson()
                            },
                            enabled = !isBusy,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("export_personal_data_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Download my information (.json)")
                        }

                        OutlinedButton(
                            onClick = {
                                haptics.tap()
                                showTransparencyDialog = true
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("transparency_center_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Gavel,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Transparency & Guidelines")
                        }

                        OutlinedButton(
                            onClick = {
                                haptics.tap()
                                onOpenActivityLog()
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("privacy_activity_log_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("View activity log")
                        }

                        OutlinedButton(
                            onClick = {
                                haptics.tap()
                                onReplayOnboarding()
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("replay_onboarding_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Replay onboarding tutorial")
                        }

                        OutlinedButton(
                            onClick = {
                                haptics.tap()
                                onLoadDataSummary { summary -> dataSummary = summary }
                            },
                            enabled = !isBusy,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("view_personal_data_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Description,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("View my data summary")
                        }

                        OutlinedButton(
                            onClick = {
                                haptics.tap()
                                onSignOut()
                            },
                            enabled = !isBusy,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("privacy_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sign out")
                        }

                        Button(
                            onClick = {
                                haptics.warning()
                                showDeleteConfirm = true
                            },
                            enabled = !isBusy,
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("delete_personal_data_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteForever,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Delete account data & sign out")
                        }
                    }
                }

                // Security & Active Session Center
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("privacy_security_center_card")
                ) {
                    val fbUser = remember { Firebase.auth.currentUser }
                    val lastSignInMs = fbUser?.metadata?.lastSignInTimestamp ?: 0L
                    val createdMs = fbUser?.metadata?.creationTimestamp ?: 0L
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Security & active session",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Google Credential Manager · ${fbUser?.email ?: "Authenticated"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (lastSignInMs > 0L) {
                            Text(
                                text = "Last sign-in: ${formatScheduleTime(lastSignInMs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (createdMs > 0L) {
                            Text(
                                text = "Account created: ${formatScheduleTime(createdMs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCloseFriendsDialog) {
        var cfQuery by remember { mutableStateOf("") }
        val filteredFriends = remember(discoverableProfiles, cfQuery, currentProfile.uid) {
            val clean = cfQuery.trim().removePrefix("@")
            discoverableProfiles
                .filter { it.uid != currentProfile.uid }
                .filter {
                    clean.isBlank() ||
                        it.alias.contains(clean, ignoreCase = true) ||
                        it.displayName.contains(clean, ignoreCase = true)
                }
                .take(20)
        }
        AlertDialog(
            onDismissRequest = { showCloseFriendsDialog = false },
            title = { Text("Close Friends circle (${closeFriendIds.size})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = cfQuery,
                        onValueChange = { cfQuery = it.take(40) },
                        placeholder = { Text("Search @alias…") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                    ) {
                        items(filteredFriends, key = { it.uid }) { person ->
                            val isClose = person.uid in closeFriendIds
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable {
                                        haptics.tick()
                                        onToggleCloseFriend(person)
                                    }
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    AvatarBadge(alias = person.alias, avatarBase64 = person.avatarBase64, size = 32.dp)
                                    Text(
                                        text = "@${person.alias}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                FilterChip(
                                    selected = isClose,
                                    onClick = {
                                        haptics.tick()
                                        onToggleCloseFriend(person)
                                    },
                                    label = { Text(if (isClose) "Added" else "Add") }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCloseFriendsDialog = false }) { Text("Done") }
            }
        )
    }

    if (showTransparencyDialog) {
        AlertDialog(
            onDismissRequest = { showTransparencyDialog = false },
            title = { Text("haven Transparency & Rules") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "• Chronological calm feed — no algorithmic amplification or hidden shadowbans.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Safety & moderation — reported moments are hidden immediately from your feed; blocked accounts cannot interact with your threads.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Data ownership — export your complete profile, posts, and collections as JSON or erase your account anytime.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showTransparencyDialog = false }) { Text("Done") }
            }
        )
    }

    dataSummary?.let { summary ->
        AlertDialog(
            onDismissRequest = { dataSummary = null },
            title = { Text("Your haven data") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Alias: @${summary.alias}", style = MaterialTheme.typography.bodyMedium)
                    Text("Email: ${summary.email.ifBlank { "Google account" }}", style = MaterialTheme.typography.bodyMedium)
                    Text("Bio: ${summary.bio.ifBlank { "(none)" }}", style = MaterialTheme.typography.bodyMedium)
                    Text("Published posts: ${summary.postCount}", style = MaterialTheme.typography.bodyMedium)
                    Text("Blocked accounts: ${summary.blockedCount}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Visibility: ${if (summary.profileHidden) "Hidden" else "Visible"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text("Tagging limit: ${summary.tagPermission.label}", style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = { dataSummary = null }) {
                    Text("Close")
                }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete all personal data?") },
            text = {
                Text(
                    "This permanently removes your @${currentProfile.alias} profile, posts, alerts, and block list from haven, then signs you out."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAllData()
                    },
                    modifier = Modifier.testTag("confirm_delete_data_button")
                ) {
                    Text("Delete & Sign Out", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockedUsersScreen(
    blockedUsers: List<BlockedUser>,
    blockableProfiles: List<UserProfile>,
    onBack: () -> Unit,
    onBlockUser: (uid: String, alias: String) -> Unit,
    onUnblockUser: (BlockedUser) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }
    var pendingBlockProfile by remember { mutableStateOf<UserProfile?>(null) }
    val nowMillis = rememberRelativeTimeTicker()

    val normalizedQuery = searchQuery.trim().removePrefix("@")
    val matchingPeople = remember(blockableProfiles, normalizedQuery) {
        if (normalizedQuery.isBlank()) {
            emptyList()
        } else {
            blockableProfiles.filter { profile ->
                profile.alias.contains(normalizedQuery, ignoreCase = true) ||
                    profile.displayName.contains(normalizedQuery, ignoreCase = true)
            }.take(6)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Blocked users (${blockedUsers.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("blocked_users_back_button")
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
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
            ) {
                item(key = "block_search_card") {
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
                            Text(
                                text = "Block an account",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Search by @alias to hide someone's posts, replies, and alerts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { if (it.length <= 40) searchQuery = it },
                                placeholder = { Text("Search @alias…") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Clear search",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("block_user_search_input")
                            )

                            if (normalizedQuery.isNotBlank()) {
                                if (matchingPeople.isEmpty()) {
                                    Text(
                                        text = "No matching discoverable accounts found for \"$normalizedQuery\".",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    matchingPeople.forEach { person ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                        ) {
                                            AvatarBadge(
                                                alias = person.alias,
                                                avatarBase64 = person.avatarBase64,
                                                size = 34.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "@${person.alias}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (person.bio.isNotBlank()) {
                                                    Text(
                                                        text = person.bio,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            OutlinedButton(
                                                onClick = { pendingBlockProfile = person },
                                                modifier = Modifier.testTag("block_candidate_${person.uid}")
                                            ) {
                                                Text("Block")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "blocked_list_heading") {
                    Text(
                        text = "Blocked list",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (blockedUsers.isEmpty()) {
                    item(key = "blocked_list_empty") {
                        EmptySanctuaryCard(
                            title = "No blocked accounts",
                            subtitle = "Accounts you block appear here, and you can unblock them anytime."
                        )
                    }
                } else {
                    items(blockedUsers, key = { it.blockedUid }) { blocked ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .testTag("blocked_user_card_${blocked.blockedUid}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(14.dp)
                            ) {
                                AvatarBadge(
                                    alias = blocked.blockedAlias,
                                    avatarBase64 = null,
                                    size = 38.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PersonOff,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "@${blocked.blockedAlias}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "Blocked ${formatRelativeTime(blocked.createdAt, nowMillis)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onUnblockUser(blocked) },
                                    modifier = Modifier.testTag("blocked_screen_unblock_${blocked.blockedUid}")
                                ) {
                                    Text("Unblock")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingBlockProfile?.let { person ->
        BlockUserConfirmDialog(
            targetAlias = person.alias,
            onDismiss = { pendingBlockProfile = null },
            onConfirm = {
                onBlockUser(person.uid, person.alias)
                pendingBlockProfile = null
                searchQuery = ""
            }
        )
    }
}
