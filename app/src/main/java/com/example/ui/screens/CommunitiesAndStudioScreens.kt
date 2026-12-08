package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AccountType
import com.example.data.AiPostIdeaResult
import com.example.data.CatalogItem
import com.example.data.Community
import com.example.data.CommunityType
import com.example.data.CommunityUpdate
import com.example.data.HavenCircle
import com.example.data.ProfileStats
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.EmptySanctuaryCard
import com.example.ui.components.ProfileStatsCard
import com.example.ui.components.rememberDecodedBitmap
import com.example.ui.components.rememberRelativeTimeTicker
import com.example.util.ImageUtils
import com.example.util.LocalHavenHaptics
import com.example.util.formatRelativeTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

private enum class CommunityFilterTab(val label: String) {
    ALL("All"),
    GROUPS("Groups"),
    CHANNELS("Broadcasts"),
    JOINED("Joined")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CommunitiesScreen(
    currentProfile: UserProfile,
    communities: List<Community>,
    isBusy: Boolean,
    observeUpdates: (String) -> Flow<UiState<List<CommunityUpdate>>>,
    onBack: () -> Unit,
    onCreateCommunity: (name: String, description: String, type: CommunityType, circle: HavenCircle) -> Unit,
    onToggleJoin: (Community) -> Unit,
    onPostUpdate: (communityId: String, title: String?, body: String, isQuestion: Boolean, onDone: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCommunityId by remember { mutableStateOf<String?>(null) }
    var filterTab by remember { mutableStateOf(CommunityFilterTab.ALL) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val selectedCommunity = remember(communities, selectedCommunityId) {
        communities.firstOrNull { it.id == selectedCommunityId }
    }

    BackHandler(onBack = {
        if (selectedCommunity != null) {
            selectedCommunityId = null
        } else {
            onBack()
        }
    })

    val haptics = LocalHavenHaptics.current
    val nowMillis = rememberRelativeTimeTicker()

    if (selectedCommunity != null) {
        val updatesState by remember(selectedCommunity.id) {
            observeUpdates(selectedCommunity.id)
        }.collectAsStateWithLifecycle(initialValue = UiState.Loading)

        val isMember = currentProfile.uid in selectedCommunity.memberIds
        val isOwner = selectedCommunity.ownerId == currentProfile.uid
        val canPostUpdate = if (selectedCommunity.parsedType() == CommunityType.BROADCAST_CHANNEL) {
            isOwner
        } else {
            isMember
        }

        var updateTitle by remember { mutableStateOf("") }
        var updateBody by remember { mutableStateOf("") }
        var isQuestion by remember { mutableStateOf(false) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = selectedCommunity.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${selectedCommunity.parsedType().label} · ${selectedCommunity.memberCount} members",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { selectedCommunityId = null },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("community_detail_back")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        if (!isOwner) {
                            TextButton(
                                onClick = {
                                    haptics.toggle(!isMember)
                                    onToggleJoin(selectedCommunity)
                                },
                                modifier = Modifier.testTag("community_join_button")
                            ) {
                                Text(if (isMember) "Joined ✓" else "Join")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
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
                    item(key = "community_header_card") {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = selectedCommunity.description.ifBlank { "Calm discussion & updates." },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Hosted by @${selectedCommunity.ownerAlias} · ${selectedCommunity.parsedCircle().label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (canPostUpdate) {
                        item(key = "community_composer") {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    OutlinedTextField(
                                        value = updateTitle,
                                        onValueChange = { if (it.length <= 60) updateTitle = it },
                                        label = { Text("Headline (optional)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = updateBody,
                                        onValueChange = { if (it.length <= 360) updateBody = it },
                                        label = {
                                            Text(
                                                if (selectedCommunity.parsedType() == CommunityType.BROADCAST_CHANNEL) {
                                                    "Broadcast message to followers"
                                                } else {
                                                    "Share a note or Q&A prompt"
                                                }
                                            )
                                        },
                                        minLines = 2,
                                        maxLines = 4,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("community_update_input")
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.clickable { isQuestion = !isQuestion }
                                        ) {
                                            Checkbox(checked = isQuestion, onCheckedChange = { isQuestion = it })
                                            Text("Mark as Q&A", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Button(
                                            enabled = updateBody.isNotBlank() && !isBusy,
                                            onClick = {
                                                haptics.confirm()
                                                onPostUpdate(
                                                    selectedCommunity.id,
                                                    updateTitle.trim().ifBlank { null },
                                                    updateBody.trim(),
                                                    isQuestion
                                                ) {
                                                    updateTitle = ""
                                                    updateBody = ""
                                                    isQuestion = false
                                                }
                                            },
                                            modifier = Modifier.testTag("community_post_button")
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Post")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    when (val state = updatesState) {
                        is UiState.Loading -> {
                            item {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                        is UiState.Error -> {
                            item {
                                EmptySanctuaryCard(title = "Unable to load updates", subtitle = state.message)
                            }
                        }
                        is UiState.Success -> {
                            if (state.data.isEmpty()) {
                                item {
                                    EmptySanctuaryCard(
                                        title = "No updates yet",
                                        subtitle = if (canPostUpdate) {
                                            "Start the conversation with an announcement or Q&A prompt."
                                        } else {
                                            "Updates shared by @${selectedCommunity.ownerAlias} and members will appear here."
                                        }
                                    )
                                }
                            } else {
                                items(state.data, key = { it.id }) { item ->
                                    Surface(
                                        shape = MaterialTheme.shapes.large,
                                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(14.dp)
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
                                                    Text(
                                                        text = "@${item.authorAlias}",
                                                        style = MaterialTheme.typography.titleSmall
                                                    )
                                                    if (item.isQuestion) {
                                                        Surface(
                                                            shape = MaterialTheme.shapes.extraSmall,
                                                            color = MaterialTheme.colorScheme.secondaryContainer
                                                        ) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.HelpOutline,
                                                                    contentDescription = null,
                                                                    modifier = Modifier.size(11.dp)
                                                                )
                                                                Text("Q&A", style = MaterialTheme.typography.labelSmall)
                                                            }
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = formatRelativeTime(item.createdAt, nowMillis),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (!item.title.isNullOrBlank()) {
                                                Text(
                                                    text = item.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Text(
                                                text = item.body,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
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
        return
    }

    val filtered = remember(communities, filterTab, currentProfile.uid) {
        when (filterTab) {
            CommunityFilterTab.ALL -> communities
            CommunityFilterTab.GROUPS -> communities.filter { it.parsedType() == CommunityType.GROUP }
            CommunityFilterTab.CHANNELS -> communities.filter { it.parsedType() == CommunityType.BROADCAST_CHANNEL }
            CommunityFilterTab.JOINED -> communities.filter { currentProfile.uid in it.memberIds }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Communities & channels", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("communities_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier.testTag("create_community_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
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
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    CommunityFilterTab.entries.forEach { tab ->
                        FilterChip(
                            selected = filterTab == tab,
                            onClick = {
                                haptics.tick()
                                filterTab = tab
                            },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("community_filter_${tab.name}")
                        )
                    }
                }

                if (filtered.isEmpty()) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        EmptySanctuaryCard(
                            title = "No communities here yet",
                            subtitle = "Start a calm community group or creator broadcast channel around your favorite circle.",
                            actionLabel = "Create One",
                            onActionClick = { showCreateDialog = true }
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered, key = { it.id }) { community ->
                            val isMember = currentProfile.uid in community.memberIds
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.large)
                                    .clickable { selectedCommunityId = community.id }
                                    .testTag("community_card_${community.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (community.parsedType() == CommunityType.BROADCAST_CHANNEL) {
                                                    Icons.Rounded.Campaign
                                                } else {
                                                    Icons.Rounded.Group
                                                },
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = community.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${community.parsedType().label} · ${community.parsedCircle().label} · ${community.memberCount} members",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        if (community.description.isNotBlank()) {
                                            Text(
                                                text = community.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (community.ownerId != currentProfile.uid) {
                                        OutlinedButton(onClick = { onToggleJoin(community) }) {
                                            Text(if (isMember) "Joined" else "Join")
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

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var type by remember { mutableStateOf(CommunityType.GROUP) }
        var circle by remember { mutableStateOf(HavenCircle.DAILY_CALM) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create community or channel") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        CommunityType.entries.forEachIndexed { idx, opt ->
                            SegmentedButton(
                                selected = type == opt,
                                onClick = { type = opt },
                                shape = SegmentedButtonDefaults.itemShape(idx, CommunityType.entries.size)
                            ) {
                                Text(if (opt == CommunityType.GROUP) "Group" else "Channel")
                            }
                        }
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 45) name = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_community_name_input")
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { if (it.length <= 160) description = it },
                        label = { Text("Description") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HavenCircle.entries.forEach { c ->
                            FilterChip(
                                selected = circle == c,
                                onClick = { circle = c },
                                label = { Text(c.label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = name.trim().length >= 3 && !isBusy,
                    onClick = {
                        showCreateDialog = false
                        onCreateCommunity(name.trim(), description.trim(), type, circle)
                    },
                    modifier = Modifier.testTag("confirm_create_community")
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreatorBusinessStudioScreen(
    currentProfile: UserProfile,
    stats: ProfileStats,
    followersCount: Int,
    catalogItems: List<CatalogItem>,
    aiStrategyState: UiState<String?>,
    aiCoachState: UiState<AiPostIdeaResult?>,
    aiBusinessReplyState: UiState<String?>,
    aiSafetyState: UiState<String?> = UiState.Success(null),
    isBusy: Boolean,
    onBack: () -> Unit,
    onSaveAccountDetails: (
        accountType: AccountType,
        categoryLabel: String,
        contactEmail: String,
        websiteUrl: String,
        locationCity: String,
        portfolioBio: String
    ) -> Unit,
    onAddCatalogItem: (
        title: String,
        description: String,
        priceLabel: String,
        category: String,
        inStock: Boolean,
        imageBase64: String?
    ) -> Unit,
    onDeleteCatalogItem: (String) -> Unit,
    onGenerateAiStrategy: () -> Unit,
    onGenerateAiIdea: (topic: String, circle: HavenCircle) -> Unit,
    onDraftBusinessReply: (inquiry: String) -> Unit,
    onCheckCaptionSafety: (caption: String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHavenHaptics.current

    var selectedType by remember(currentProfile.accountType) {
        mutableStateOf(currentProfile.parsedAccountType())
    }
    var categoryLabel by remember(currentProfile.categoryLabel) { mutableStateOf(currentProfile.categoryLabel) }
    var contactEmail by remember(currentProfile.contactEmail) { mutableStateOf(currentProfile.contactEmail) }
    var websiteUrl by remember(currentProfile.websiteUrl) { mutableStateOf(currentProfile.websiteUrl) }
    var locationCity by remember(currentProfile.locationCity) { mutableStateOf(currentProfile.locationCity) }
    var portfolioBio by remember(currentProfile.portfolioBio) { mutableStateOf(currentProfile.portfolioBio) }

    var aiIdeaTopic by remember { mutableStateOf("") }
    var aiIdeaCircle by remember { mutableStateOf(HavenCircle.DAILY_CALM) }
    var customerInquiry by remember { mutableStateOf("") }
    var safetyDraft by remember { mutableStateOf("") }

    var showAddProductDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Creator & Business Studio", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("studio_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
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
                ProfileStatsCard(stats = stats, isOwnProfile = true)

                // Audience & Engagement Insights
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val avgLikes = if (stats.totalMoments > 0) String.format(java.util.Locale.US, "%.1f", stats.totalReactions.toFloat() / stats.totalMoments) else "0.0"
                    val avgReplies = if (stats.totalMoments > 0) String.format(java.util.Locale.US, "%.1f", stats.totalReplies.toFloat() / stats.totalMoments) else "0.0"
                    val engagementRate = if (followersCount > 0 && stats.totalMoments > 0) {
                        val totalEngagements = (stats.totalReactions + stats.totalReplies).toFloat()
                        String.format(java.util.Locale.US, "%.1f%%", (totalEngagements / (followersCount * stats.totalMoments)) * 100f)
                    } else {
                        "—"
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("Audience & engagement insights", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Followers: $followersCount · Avg likes/post: $avgLikes · Avg replies/post: $avgReplies · Engagement rate: $engagementRate",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val topCircle = stats.circleBreakdown.firstOrNull()
                        if (topCircle != null) {
                            Text(
                                text = "Top performing circle: ${topCircle.first.label} (${topCircle.second} moments)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Account Mode & Contact Info
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Account mode & portfolio details",
                            style = MaterialTheme.typography.titleMedium
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            AccountType.entries.forEachIndexed { idx, opt ->
                                SegmentedButton(
                                    selected = selectedType == opt,
                                    onClick = { selectedType = opt },
                                    shape = SegmentedButtonDefaults.itemShape(idx, AccountType.entries.size),
                                    modifier = Modifier.testTag("studio_account_type_${opt.name}")
                                ) {
                                    Text(opt.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        Text(
                            text = selectedType.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = categoryLabel,
                            onValueChange = { if (it.length <= 40) categoryLabel = it },
                            label = { Text("Category / Specialty") },
                            placeholder = { Text("e.g. Film Photography, Ceramics Studio") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = contactEmail,
                            onValueChange = { if (it.length <= 80) contactEmail = it },
                            label = { Text("Contact email") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = websiteUrl,
                            onValueChange = { if (it.length <= 100) websiteUrl = it },
                            label = { Text("Website or store link") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = locationCity,
                            onValueChange = { if (it.length <= 50) locationCity = it },
                            label = { Text("City / Studio location") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = portfolioBio,
                            onValueChange = { if (it.length <= 240) portfolioBio = it },
                            label = { Text("Portfolio / Brand overview") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            enabled = !isBusy,
                            onClick = {
                                haptics.confirm()
                                onSaveAccountDetails(
                                    selectedType,
                                    categoryLabel.trim(),
                                    contactEmail.trim(),
                                    websiteUrl.trim(),
                                    locationCity.trim(),
                                    portfolioBio.trim()
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("studio_save_account_button")
                        ) {
                            Text("Save studio profile")
                        }
                    }
                }

                // AI Strategy & Content Studio
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text("AI Creator & Analytics Studio", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "$followersCount followers · ${stats.totalMoments} moments · ${stats.totalReactions} likes",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            enabled = aiStrategyState !is UiState.Loading,
                            onClick = {
                                haptics.tap()
                                onGenerateAiStrategy()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("studio_ai_strategy_button")
                        ) {
                            Text("Generate audience & trend brief")
                        }
                        when (aiStrategyState) {
                            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(22.dp))
                            is UiState.Error -> Text(aiStrategyState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            is UiState.Success -> aiStrategyState.data?.let { brief ->
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = brief,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = aiIdeaTopic,
                            onValueChange = { if (it.length <= 100) aiIdeaTopic = it },
                            label = { Text("Content & #hashtag generator prompt") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            HavenCircle.entries.forEach { c ->
                                FilterChip(
                                    selected = aiIdeaCircle == c,
                                    onClick = { aiIdeaCircle = c },
                                    label = { Text(c.label) }
                                )
                            }
                        }
                        OutlinedButton(
                            enabled = aiIdeaTopic.trim().length >= 3 && aiCoachState !is UiState.Loading,
                            onClick = { onGenerateAiIdea(aiIdeaTopic, aiIdeaCircle) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Generate post idea & timing")
                        }
                        when (aiCoachState) {
                            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(20.dp))
                            is UiState.Error -> Text(aiCoachState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            is UiState.Success -> aiCoachState.data?.let { idea ->
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(12.dp)) {
                                        Text(idea.caption, style = MaterialTheme.typography.bodyMedium)
                                        Text(idea.hashtags.joinToString(" "), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                        if (idea.bestTimeWindow.isNotBlank()) {
                                            Text("Best time: ${idea.bestTimeWindow}", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Business Customer Assistant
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text("AI Business Reply Assistant", style = MaterialTheme.typography.titleMedium)
                        }
                        OutlinedTextField(
                            value = customerInquiry,
                            onValueChange = { if (it.length <= 240) customerInquiry = it },
                            label = { Text("Paste customer inquiry or DM") },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            enabled = customerInquiry.trim().length >= 4 && aiBusinessReplyState !is UiState.Loading,
                            onClick = { onDraftBusinessReply(customerInquiry) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Draft customer reply")
                        }
                        when (aiBusinessReplyState) {
                            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(20.dp))
                            is UiState.Error -> Text(aiBusinessReplyState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            is UiState.Success -> aiBusinessReplyState.data?.let { reply ->
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(reply, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }

                        OutlinedTextField(
                            value = safetyDraft,
                            onValueChange = { if (it.length <= 320) safetyDraft = it },
                            label = { Text("Check post caption tone & moderation risk") },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            enabled = safetyDraft.trim().length >= 3 && aiSafetyState !is UiState.Loading,
                            onClick = { onCheckCaptionSafety(safetyDraft) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("studio_safety_check_button")
                        ) {
                            Text("Check caption safety with AI")
                        }
                        when (aiSafetyState) {
                            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(20.dp))
                            is UiState.Error -> Text(aiSafetyState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            is UiState.Success -> aiSafetyState.data?.let { safetyNote ->
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(safetyNote, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }
                    }
                }

                // Product Showcase Catalog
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Text("Showcase catalog (${catalogItems.size})", style = MaterialTheme.typography.titleMedium)
                            }
                            TextButton(
                                onClick = { showAddProductDialog = true },
                                modifier = Modifier.testTag("studio_add_catalog_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add item")
                            }
                        }
                        if (catalogItems.isEmpty()) {
                            Text(
                                text = "Add products, commissions, or services to display on your public profile.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            catalogItems.forEach { item ->
                                val bmp = rememberDecodedBitmap(item.imageBase64)
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.padding(10.dp)
                                    ) {
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = item.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(52.dp)
                                                    .clip(MaterialTheme.shapes.small)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                text = listOfNotNull(
                                                    item.priceLabel.takeIf { it.isNotBlank() },
                                                    if (item.inStock) "Available" else "Out of stock"
                                                ).joinToString(" · "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        IconButton(onClick = { onDeleteCatalogItem(item.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete catalog item")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showAddProductDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var price by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("") }
        var inStock by remember { mutableStateOf(true) }
        var photoBase64 by remember { mutableStateOf<String?>(null) }

        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                scope.launch {
                    photoBase64 = ImageUtils.compressUriToBase64(context, uri, maxDimension = 480, maxBase64Length = 120_000)
                }
            }
        }

        AlertDialog(
            onDismissRequest = { showAddProductDialog = false },
            title = { Text("Add catalog item") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 50) title = it },
                        label = { Text("Item title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = price,
                        onValueChange = { if (it.length <= 20) price = it },
                        label = { Text("Price (e.g. $65)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { if (it.length <= 30) category = it },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { if (it.length <= 160) desc = it },
                        label = { Text("Description") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (photoBase64 == null) "Attach photo (optional)" else "Photo attached ✓")
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("In stock / available", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = inStock, onCheckedChange = { inStock = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.trim().length >= 2 && !isBusy,
                    onClick = {
                        showAddProductDialog = false
                        onAddCatalogItem(title.trim(), desc.trim(), price.trim(), category.trim(), inStock, photoBase64)
                    }
                ) {
                    Text("Save item")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProductDialog = false }) { Text("Cancel") }
            }
        )
    }
}
