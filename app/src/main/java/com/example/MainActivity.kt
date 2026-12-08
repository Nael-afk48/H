package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.authStateFlow
import com.example.auth.signOutWithCleanup
import com.example.data.AlertType
import com.example.data.DailyUsageState
import com.example.data.FollowRelationState
import com.example.data.HavenPreferences
import com.example.data.HavenRepository
import com.example.data.Post
import com.example.data.ScreenTimeHelper
import com.example.data.StoryItem
import com.example.data.ThemePreference
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.HavenViewModel
import com.example.ui.components.EmptySanctuaryCard
import com.example.ui.components.FeedSkeletonList
import com.example.ui.components.SharePostSheetDialog
import com.example.ui.components.WellbeingBreakDialog
import com.example.ui.screens.ActivityLogScreen
import com.example.ui.screens.AlertsAndSafetyScreen
import com.example.ui.screens.AliasSetupScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BlockedUsersScreen
import com.example.ui.screens.CommunitiesScreen
import com.example.ui.screens.ConnectionsScreen
import com.example.ui.screens.ConversationsScreen
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.CreateStoryDialog
import com.example.ui.screens.CreatorBusinessStudioScreen
import com.example.ui.screens.DirectChatScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.OnboardingTutorialScreen
import com.example.ui.screens.PrivacySettingsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.StoryViewerDialog
import com.example.ui.screens.ThreadScreen
import com.example.ui.screens.UserSearchScreen
import com.example.ui.theme.HavenTheme
import com.example.util.LocalHavenHaptics
import com.example.util.NetworkMonitor
import com.example.util.ShareUtils
import com.example.util.configureAppCheck
import com.example.util.rememberHavenHaptics
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object HavenRoutes {
    const val FEED = "feed"
    const val REELS = "reels"
    const val CREATE = "create"
    const val ALERTS = "alerts"
    const val MY_PROFILE = "my_profile"
    const val PRIVACY = "privacy"
    const val BLOCKED_USERS = "blocked_users"
    const val USER_SEARCH = "user_search?tag={tag}"
    const val ACTIVITY_LOG = "activity_log"
    const val MESSAGES = "messages"
    const val COMMUNITIES = "communities"
    const val STUDIO = "studio"
    const val THREAD = "thread/{postId}"
    const val USER_PROFILE = "user_profile/{userId}"
    const val CONNECTIONS = "connections/{userId}/{tabIndex}"
    const val CHAT = "chat/{peerUid}/{peerAlias}?prefill={prefill}"
    const val GROUP_CHAT = "group_chat/{conversationId}/{title}"

    fun explore(tag: String = "") = if (tag.isBlank()) "user_search" else "user_search?tag=${Uri.encode(tag)}"
    fun thread(postId: String) = "thread/$postId"
    fun userProfile(userId: String) = "user_profile/$userId"
    fun connections(userId: String, tabIndex: Int = 0) = "connections/$userId/$tabIndex"
    fun chat(peerUid: String, peerAlias: String, prefill: String = "") =
        if (prefill.isBlank()) {
            "chat/${Uri.encode(peerUid)}/${Uri.encode(peerAlias)}"
        } else {
            "chat/${Uri.encode(peerUid)}/${Uri.encode(peerAlias)}?prefill=${Uri.encode(prefill)}"
        }
    fun groupChat(conversationId: String, title: String) =
        "group_chat/${Uri.encode(conversationId)}/${Uri.encode(title)}"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val appContext = applicationContext
            val scope = rememberCoroutineScope()
            val preferences = remember(appContext) { HavenPreferences(appContext) }
            val themePreference by preferences.themePreferenceFlow.collectAsStateWithLifecycle(
                initialValue = ThemePreference.SYSTEM
            )
            val isManualOffline by preferences.manualOfflineModeFlow.collectAsStateWithLifecycle(
                initialValue = false
            )
            val hapticsEnabled by preferences.hapticsEnabledFlow.collectAsStateWithLifecycle(
                initialValue = true
            )
            val zenMode by preferences.zenModeFlow.collectAsStateWithLifecycle(
                initialValue = false
            )
            val dailyUsageState by preferences.dailyUsageFlow.collectAsStateWithLifecycle(
                initialValue = DailyUsageState()
            )
            val recentSearches by preferences.recentSearchesFlow.collectAsStateWithLifecycle(
                initialValue = emptyList()
            )
            val onboardingCompleted by preferences.onboardingCompletedFlow.collectAsStateWithLifecycle(
                initialValue = null as Boolean?
            )
            var replayOnboarding by remember { mutableStateOf(false) }
            val isNetworkOnline by remember(appContext) {
                NetworkMonitor.observeConnectivity(appContext)
            }.collectAsStateWithLifecycle(
                initialValue = NetworkMonitor.isCurrentlyOnline(appContext)
            )

            val lifecycleOwner = LocalLifecycleOwner.current
            var isAppForeground by remember(lifecycleOwner) {
                mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
            }
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> isAppForeground = true
                        Lifecycle.Event.ON_PAUSE -> isAppForeground = false
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }
            LaunchedEffect(isAppForeground) {
                while (isAppForeground) {
                    delay(10_000L)
                    preferences.recordForegroundUsageSeconds(10L)
                }
            }

            val systemDark = isSystemInDarkTheme()
            val isDarkMode = when (themePreference) {
                ThemePreference.SYSTEM -> systemDark
                ThemePreference.LIGHT -> false
                ThemePreference.DARK -> true
            }
            val haptics = rememberHavenHaptics(hapticsEnabled)

            CompositionLocalProvider(LocalHavenHaptics provides haptics) {
                HavenTheme(darkTheme = isDarkMode) {
                    HavenRootNavigation(
                        themePreference = themePreference,
                        isDarkMode = isDarkMode,
                        isManualOffline = isManualOffline,
                        isNetworkOnline = isNetworkOnline,
                        hapticsEnabled = hapticsEnabled,
                        zenMode = zenMode,
                        dailyUsageState = dailyUsageState,
                        recentSearches = recentSearches,
                        isOnboardingPending = onboardingCompleted == null,
                        showOnboarding = (onboardingCompleted == false) || replayOnboarding,
                        onChangeTheme = { next ->
                            scope.launch { preferences.setThemePreference(next) }
                        },
                        onToggleQuickTheme = {
                            val next = if (isDarkMode) ThemePreference.LIGHT else ThemePreference.DARK
                            scope.launch { preferences.setThemePreference(next) }
                        },
                        onToggleManualOffline = { enabled ->
                            scope.launch { preferences.setManualOfflineMode(enabled) }
                        },
                        onToggleHaptics = { enabled ->
                            scope.launch { preferences.setHapticsEnabled(enabled) }
                        },
                        onToggleZenMode = { enabled ->
                            scope.launch { preferences.setZenMode(enabled) }
                        },
                        onToggleQuickZen = {
                            scope.launch { preferences.setZenMode(!zenMode) }
                        },
                        onChangeDailyLimitMinutes = { mins ->
                            scope.launch { preferences.setDailyReminderLimitMinutes(mins) }
                        },
                        onDismissBreakForToday = {
                            scope.launch { preferences.dismissBreakReminderForToday() }
                        },
                        onRecordRecentSearch = { q ->
                            scope.launch { preferences.addRecentSearch(q) }
                        },
                        onRemoveRecentSearch = { q ->
                            scope.launch { preferences.removeRecentSearch(q) }
                        },
                        onClearRecentSearches = {
                            scope.launch { preferences.clearRecentSearches() }
                        },
                        onFinishOnboarding = {
                            replayOnboarding = false
                            scope.launch { preferences.setOnboardingCompleted(true) }
                        },
                        onReplayOnboarding = {
                            replayOnboarding = true
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun HavenRootNavigation(
    auth: FirebaseAuth = Firebase.auth,
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    isDarkMode: Boolean = false,
    isManualOffline: Boolean = false,
    isNetworkOnline: Boolean = true,
    hapticsEnabled: Boolean = true,
    zenMode: Boolean = false,
    dailyUsageState: DailyUsageState = DailyUsageState(),
    recentSearches: List<String> = emptyList(),
    isOnboardingPending: Boolean = false,
    showOnboarding: Boolean = false,
    onChangeTheme: (ThemePreference) -> Unit = {},
    onToggleQuickTheme: () -> Unit = {},
    onToggleManualOffline: (Boolean) -> Unit = {},
    onToggleHaptics: (Boolean) -> Unit = {},
    onToggleZenMode: (Boolean) -> Unit = {},
    onToggleQuickZen: () -> Unit = {},
    onChangeDailyLimitMinutes: (Int) -> Unit = {},
    onDismissBreakForToday: () -> Unit = {},
    onRecordRecentSearch: (String) -> Unit = {},
    onRemoveRecentSearch: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    onFinishOnboarding: () -> Unit = {},
    onReplayOnboarding: () -> Unit = {}
) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = { /* AuthStateFlow updates automatically */ })
    } else {
        key(user.uid) {
            HavenAuthenticatedShell(
                user = user,
                themePreference = themePreference,
                isDarkMode = isDarkMode,
                isManualOffline = isManualOffline,
                isNetworkOnline = isNetworkOnline,
                hapticsEnabled = hapticsEnabled,
                zenMode = zenMode,
                dailyUsageState = dailyUsageState,
                recentSearches = recentSearches,
                isOnboardingPending = isOnboardingPending,
                showOnboarding = showOnboarding,
                onChangeTheme = onChangeTheme,
                onToggleQuickTheme = onToggleQuickTheme,
                onToggleManualOffline = onToggleManualOffline,
                onToggleHaptics = onToggleHaptics,
                onToggleZenMode = onToggleZenMode,
                onToggleQuickZen = onToggleQuickZen,
                onChangeDailyLimitMinutes = onChangeDailyLimitMinutes,
                onDismissBreakForToday = onDismissBreakForToday,
                onRecordRecentSearch = onRecordRecentSearch,
                onRemoveRecentSearch = onRemoveRecentSearch,
                onClearRecentSearches = onClearRecentSearches,
                onFinishOnboarding = onFinishOnboarding,
                onReplayOnboarding = onReplayOnboarding
            )
        }
    }
}

@Composable
private fun HavenAuthenticatedShell(
    user: FirebaseUser,
    themePreference: ThemePreference,
    isDarkMode: Boolean,
    isManualOffline: Boolean,
    isNetworkOnline: Boolean,
    hapticsEnabled: Boolean,
    zenMode: Boolean,
    dailyUsageState: DailyUsageState,
    recentSearches: List<String>,
    isOnboardingPending: Boolean,
    showOnboarding: Boolean,
    onChangeTheme: (ThemePreference) -> Unit,
    onToggleQuickTheme: () -> Unit,
    onToggleManualOffline: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleZenMode: (Boolean) -> Unit,
    onToggleQuickZen: () -> Unit,
    onChangeDailyLimitMinutes: (Int) -> Unit,
    onDismissBreakForToday: () -> Unit,
    onRecordRecentSearch: (String) -> Unit,
    onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onFinishOnboarding: () -> Unit,
    onReplayOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: HavenViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                try {
                    db.firestoreSettings = FirebaseFirestoreSettings.Builder()
                        .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                        .build()
                } catch (_: IllegalStateException) {
                    // Settings already locked by earlier initialization in this process
                }
                HavenViewModel(HavenRepository(db), user.uid)
            }
        }
    )

    val isEffectiveOffline = isManualOffline || !isNetworkOnline
    LaunchedEffect(isEffectiveOffline) {
        viewModel.syncOfflineNetworkState(isEffectiveOffline)
    }

    val profileState by viewModel.currentProfileState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedSharePost by remember { mutableStateOf<Post?>(null) }

    val performSignOut: () -> Unit = {
        signOutWithCleanup(credentialManager, scope)
    }

    val sharePost: (Post) -> Unit = { post ->
        selectedSharePost = post
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    when (val state = profileState) {
        is UiState.Loading -> {
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                        .padding(top = 24.dp)
                ) {
                    FeedSkeletonList()
                }
            }
        }

        is UiState.Error -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                EmptySanctuaryCard(
                    title = "Unable to load haven",
                    subtitle = state.message,
                    actionLabel = "Sign Out",
                    onActionClick = performSignOut
                )
            }
        }

        is UiState.Success -> {
            val profile = state.data
            if (profile == null) {
                AliasSetupScreen(
                    suggestedName = user.displayName ?: "",
                    email = user.email ?: "",
                    isBusy = isBusy,
                    onCheckAvailability = viewModel::checkAliasAvailability,
                    onSubmitAlias = { alias, bio, onError ->
                        viewModel.completeAliasSetup(
                            alias = alias,
                            displayName = user.displayName ?: alias,
                            email = user.email ?: "",
                            bio = bio,
                            onSuccess = {},
                            onError = onError
                        )
                    },
                    onSwitchAccount = performSignOut
                )
            } else if (isOnboardingPending) {
                Box(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxSize()
                            .padding(top = 24.dp)
                    ) {
                        FeedSkeletonList()
                    }
                }
            } else if (showOnboarding) {
                OnboardingTutorialScreen(
                    alias = profile.alias,
                    onFinish = onFinishOnboarding
                )
            } else {
                val haptics = LocalHavenHaptics.current
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                val feedListState = rememberLazyListState()

                val feedState by viewModel.feedState.collectAsStateWithLifecycle()
                val selectedCircle by viewModel.selectedCircle.collectAsStateWithLifecycle()
                val followingOnly by viewModel.followingOnly.collectAsStateWithLifecycle()
                val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                val matchingFriends by viewModel.matchingFriendsState.collectAsStateWithLifecycle()
                val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
                val likedPostIds by viewModel.likedPostIdsState.collectAsStateWithLifecycle()
                val savedPostIds by viewModel.savedPostIdsState.collectAsStateWithLifecycle()
                val savedPosts by viewModel.savedFeedPostsState.collectAsStateWithLifecycle()
                val savedPostRecords by viewModel.savedPostsState.collectAsStateWithLifecycle()
                val savedCollections by viewModel.savedCollectionsState.collectAsStateWithLifecycle()
                val scheduledPosts by viewModel.scheduledPostsState.collectAsStateWithLifecycle()
                val reportedPosts by viewModel.reportedPostsState.collectAsStateWithLifecycle()
                val reportedPostIds by viewModel.reportedPostIdsState.collectAsStateWithLifecycle()
                val alertsState by viewModel.alertsState.collectAsStateWithLifecycle()
                val blockedUsers by viewModel.blockedUsersState.collectAsStateWithLifecycle()
                val blockableProfiles by viewModel.blockableProfilesState.collectAsStateWithLifecycle()
                val mentionableProfiles by viewModel.mentionableProfilesState.collectAsStateWithLifecycle()
                val myFollowers by viewModel.myFollowersState.collectAsStateWithLifecycle()
                val myFollowing by viewModel.myFollowingState.collectAsStateWithLifecycle()
                val myFollowingIds by viewModel.myFollowingIdsState.collectAsStateWithLifecycle()
                val incomingFollowRequests by viewModel.incomingFollowRequestsState.collectAsStateWithLifecycle()
                val outgoingFollowRequestIds by viewModel.outgoingFollowRequestIdsState.collectAsStateWithLifecycle()
                val activityLogState by viewModel.activityLogState.collectAsStateWithLifecycle()
                val myPostsState by viewModel.myPostsState.collectAsStateWithLifecycle()
                val archivedPosts by viewModel.archivedPostsState.collectAsStateWithLifecycle()
                val myStats by viewModel.myStatsState.collectAsStateWithLifecycle()
                val stories by viewModel.storiesState.collectAsStateWithLifecycle()
                val drafts by viewModel.draftsState.collectAsStateWithLifecycle()
                val mutedKeywords by viewModel.mutedKeywordsState.collectAsStateWithLifecycle()
                val closeFriendIds by viewModel.closeFriendIdsState.collectAsStateWithLifecycle()
                val conversations by viewModel.conversationsState.collectAsStateWithLifecycle()
                val explorePosts by viewModel.explorePostsState.collectAsStateWithLifecycle()
                val reelsPosts by viewModel.reelsPostsState.collectAsStateWithLifecycle()
                val myHighlights by viewModel.myHighlightsState.collectAsStateWithLifecycle()
                val trendingHashtags by viewModel.trendingHashtagsState.collectAsStateWithLifecycle()
                val communities by viewModel.communitiesState.collectAsStateWithLifecycle()
                val aiCoachState by viewModel.aiCoachState.collectAsStateWithLifecycle()
                val aiStrategyState by viewModel.aiStrategyState.collectAsStateWithLifecycle()
                val aiBusinessReplyState by viewModel.aiBusinessReplyState.collectAsStateWithLifecycle()
                val aiSafetyState by viewModel.aiSafetyState.collectAsStateWithLifecycle()
                val aiAltTextState by viewModel.aiAltTextState.collectAsStateWithLifecycle()
                val aiThreadBriefState by viewModel.aiThreadBriefState.collectAsStateWithLifecycle()
                val aiDmRepliesState by viewModel.aiDmRepliesState.collectAsStateWithLifecycle()
                val myCatalog by remember(profile.uid) {
                    viewModel.observeCatalog(profile.uid)
                }.collectAsStateWithLifecycle(initialValue = emptyList())

                var showCreateStoryDialog by remember { mutableStateOf(false) }
                var viewingStory by remember { mutableStateOf<StoryItem?>(null) }
                var breakSnoozedUntilMillis by remember { mutableLongStateOf(0L) }

                val unreadAlertsCount = remember(alertsState) {
                    (alertsState as? UiState.Success)?.data?.count { !it.read } ?: 0
                }
                val alertsBadgeCount = unreadAlertsCount + incomingFollowRequests.size

                val showChrome = currentRoute in setOf(
                    HavenRoutes.FEED,
                    HavenRoutes.REELS,
                    HavenRoutes.ALERTS,
                    HavenRoutes.MY_PROFILE
                )

                val navigateToTab: (String) -> Unit = { route ->
                    if (currentRoute == route && route == HavenRoutes.FEED) {
                        scope.launch { feedListState.animateScrollToItem(0) }
                    } else {
                        navController.navigate(route) {
                            popUpTo(HavenRoutes.FEED) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }

                val openMentionProfile: (String) -> Unit = { rawAlias ->
                    viewModel.resolveAliasAndOpenProfile(rawAlias) { uid ->
                        if (uid == profile.uid) {
                            navigateToTab(HavenRoutes.MY_PROFILE)
                        } else {
                            navController.navigate(HavenRoutes.userProfile(uid)) {
                                launchSingleTop = true
                            }
                        }
                    }
                }

                val openHashtagExplore: (String) -> Unit = { rawTag ->
                    val clean = rawTag.trim().removePrefix("#")
                    navController.navigate(HavenRoutes.explore(if (clean.isBlank()) "" else "#$clean")) {
                        launchSingleTop = true
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (showChrome && useRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Spacer(modifier = Modifier.weight(1f))
                                NavigationRailItem(
                                    selected = currentRoute == HavenRoutes.FEED,
                                    onClick = {
                                        haptics.tap()
                                        navigateToTab(HavenRoutes.FEED)
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentRoute == HavenRoutes.FEED) Icons.Rounded.Home else Icons.Outlined.Home,
                                            contentDescription = "Feed"
                                        )
                                    },
                                    label = { Text("Feed") }
                                )
                                NavigationRailItem(
                                    selected = currentRoute == HavenRoutes.REELS,
                                    onClick = {
                                        haptics.tap()
                                        navigateToTab(HavenRoutes.REELS)
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentRoute == HavenRoutes.REELS) Icons.Rounded.SlowMotionVideo else Icons.Outlined.SlowMotionVideo,
                                            contentDescription = "Reels"
                                        )
                                    },
                                    label = { Text("Reels") }
                                )
                                NavigationRailItem(
                                    selected = false,
                                    onClick = {
                                        haptics.tap()
                                        navController.navigate(HavenRoutes.CREATE) {
                                            launchSingleTop = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Rounded.AddCircle,
                                            contentDescription = "Create"
                                        )
                                    },
                                    label = { Text("Create") }
                                )
                                NavigationRailItem(
                                    selected = currentRoute == HavenRoutes.ALERTS,
                                    onClick = {
                                        haptics.tap()
                                        navigateToTab(HavenRoutes.ALERTS)
                                    },
                                    icon = {
                                        BadgedBox(
                                            badge = {
                                                if (!zenMode && alertsBadgeCount > 0) {
                                                    Badge { Text("$alertsBadgeCount") }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (currentRoute == HavenRoutes.ALERTS) Icons.Rounded.Notifications else Icons.Outlined.Notifications,
                                                contentDescription = "Alerts"
                                            )
                                        }
                                    },
                                    label = { Text("Alerts") }
                                )
                                NavigationRailItem(
                                    selected = currentRoute == HavenRoutes.MY_PROFILE,
                                    onClick = {
                                        haptics.tap()
                                        navigateToTab(HavenRoutes.MY_PROFILE)
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentRoute == HavenRoutes.MY_PROFILE) Icons.Rounded.Person else Icons.Outlined.Person,
                                            contentDescription = "Profile"
                                        )
                                    },
                                    label = { Text("Profile") }
                                )
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }

                        Scaffold(
                            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                            bottomBar = {
                                if (showChrome && !useRail) {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                        windowInsets = WindowInsets.navigationBars
                                    ) {
                                        NavigationBarItem(
                                            selected = currentRoute == HavenRoutes.FEED,
                                            onClick = {
                                                haptics.tap()
                                                navigateToTab(HavenRoutes.FEED)
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = if (currentRoute == HavenRoutes.FEED) Icons.Rounded.Home else Icons.Outlined.Home,
                                                    contentDescription = "Feed"
                                                )
                                            },
                                            label = { Text("Feed") },
                                            modifier = Modifier.testTag("nav_feed")
                                        )
                                        NavigationBarItem(
                                            selected = currentRoute == HavenRoutes.REELS,
                                            onClick = {
                                                haptics.tap()
                                                navigateToTab(HavenRoutes.REELS)
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = if (currentRoute == HavenRoutes.REELS) Icons.Rounded.SlowMotionVideo else Icons.Outlined.SlowMotionVideo,
                                                    contentDescription = "Reels"
                                                )
                                            },
                                            label = { Text("Reels") },
                                            modifier = Modifier.testTag("nav_reels")
                                        )
                                        NavigationBarItem(
                                            selected = false,
                                            onClick = {
                                                haptics.tap()
                                                navController.navigate(HavenRoutes.CREATE) {
                                                    launchSingleTop = true
                                                }
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = Icons.Rounded.AddCircle,
                                                    contentDescription = "Create"
                                                )
                                            },
                                            label = { Text("Create") },
                                            modifier = Modifier.testTag("nav_create")
                                        )
                                        NavigationBarItem(
                                            selected = currentRoute == HavenRoutes.ALERTS,
                                            onClick = {
                                                haptics.tap()
                                                navigateToTab(HavenRoutes.ALERTS)
                                            },
                                            icon = {
                                                BadgedBox(
                                                    badge = {
                                                        if (!zenMode && alertsBadgeCount > 0) {
                                                            Badge { Text("$alertsBadgeCount") }
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = if (currentRoute == HavenRoutes.ALERTS) Icons.Rounded.Notifications else Icons.Outlined.Notifications,
                                                        contentDescription = "Alerts"
                                                    )
                                                }
                                            },
                                            label = { Text("Alerts") },
                                            modifier = Modifier.testTag("nav_alerts")
                                        )
                                        NavigationBarItem(
                                            selected = currentRoute == HavenRoutes.MY_PROFILE,
                                            onClick = {
                                                haptics.tap()
                                                navigateToTab(HavenRoutes.MY_PROFILE)
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = if (currentRoute == HavenRoutes.MY_PROFILE) Icons.Rounded.Person else Icons.Outlined.Person,
                                                    contentDescription = "Profile"
                                                )
                                            },
                                            label = { Text("Profile") },
                                            modifier = Modifier.testTag("nav_profile")
                                        )
                                    }
                                }
                            },
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            modifier = Modifier.weight(1f)
                        ) { innerPadding ->
                            NavHost(
                                navController = navController,
                                startDestination = HavenRoutes.FEED,
                                enterTransition = { fadeIn(animationSpec = tween(200)) },
                                exitTransition = { fadeOut(animationSpec = tween(160)) },
                                popEnterTransition = { fadeIn(animationSpec = tween(200)) },
                                popExitTransition = { fadeOut(animationSpec = tween(160)) },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                composable(HavenRoutes.FEED) {
                                    FeedScreen(
                                        currentProfile = profile,
                                        feedState = feedState,
                                        stories = stories,
                                        selectedCircle = selectedCircle,
                                        followingOnly = followingOnly,
                                        hasFollowing = myFollowing.isNotEmpty(),
                                        searchQuery = searchQuery,
                                        matchingFriends = matchingFriends,
                                        likedPostIds = likedPostIds,
                                        savedPostIds = savedPostIds,
                                        reportedPostIds = reportedPostIds,
                                        isRefreshing = isRefreshing,
                                        isOffline = isEffectiveOffline,
                                        isManualOffline = isManualOffline,
                                        isDarkMode = isDarkMode,
                                        zenMode = zenMode,
                                        listState = feedListState,
                                        onRefresh = viewModel::refreshFeed,
                                        onSelectCircle = viewModel::selectCircle,
                                        onToggleFollowingOnly = viewModel::toggleFollowingFeedOnly,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onToggleTheme = onToggleQuickTheme,
                                        onToggleZenMode = onToggleQuickZen,
                                        onOpenMessages = {
                                            navController.navigate(HavenRoutes.MESSAGES) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onCreateStory = { showCreateStoryDialog = true },
                                        onViewStory = { story -> viewingStory = story },
                                        onDisableManualOffline = { onToggleManualOffline(false) },
                                        onOpenUserSearch = {
                                            navController.navigate(HavenRoutes.explore()) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onCreateClick = {
                                            navController.navigate(HavenRoutes.CREATE) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenThread = { postId ->
                                            navController.navigate(HavenRoutes.thread(postId)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenProfile = { uid ->
                                            if (uid == profile.uid) {
                                                navigateToTab(HavenRoutes.MY_PROFILE)
                                            } else {
                                                navController.navigate(HavenRoutes.userProfile(uid)) {
                                                    launchSingleTop = true
                                                }
                                            }
                                        },
                                        onMentionClick = openMentionProfile,
                                        onHashtagClick = openHashtagExplore,
                                        onToggleReaction = { post, liked ->
                                            viewModel.toggleReaction(post, profile, liked)
                                        },
                                        onToggleSave = viewModel::toggleSavePost,
                                        onSharePost = sharePost,
                                        onTogglePin = viewModel::togglePostPinned,
                                        onToggleArchive = viewModel::togglePostArchived,
                                        onOpenCommunities = {
                                            navController.navigate(HavenRoutes.COMMUNITIES) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenStudio = {
                                            navController.navigate(HavenRoutes.STUDIO) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onRepostPost = { post, note ->
                                            viewModel.repostPost(profile, post, note)
                                        },
                                        onVotePoll = viewModel::voteOnPoll,
                                        onToggleCommentsDisabled = viewModel::toggleCommentsDisabled,
                                        userPollVoteFlow = viewModel::observeUserPollVote,
                                        onReportPost = { post, reason, alsoBlockAuthor ->
                                            viewModel.reportPost(post, reason, alsoBlockAuthor)
                                        },
                                        onBlockUser = { uid, alias -> viewModel.blockUser(uid, alias) },
                                        onEditPostCaption = viewModel::updatePostCaption,
                                        onDeletePost = { postId -> viewModel.deletePost(postId) }
                                    )
                                }

                                composable(HavenRoutes.REELS) {
                                    ReelsScreen(
                                        reelsState = UiState.Success(reelsPosts),
                                        likedPostIds = likedPostIds,
                                        savedPostIds = savedPostIds,
                                        reportedPostIds = reportedPostIds,
                                        zenMode = zenMode,
                                        onOpenThread = { postId ->
                                            navController.navigate(HavenRoutes.thread(postId)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenProfile = { uid ->
                                            if (uid == profile.uid) {
                                                navigateToTab(HavenRoutes.MY_PROFILE)
                                            } else {
                                                navController.navigate(HavenRoutes.userProfile(uid)) {
                                                    launchSingleTop = true
                                                }
                                            }
                                        },
                                        onMentionClick = openMentionProfile,
                                        onHashtagClick = openHashtagExplore,
                                        onToggleReaction = { post, liked ->
                                            viewModel.toggleReaction(post, profile, liked)
                                        },
                                        onToggleSave = viewModel::toggleSavePost,
                                        onSharePost = sharePost,
                                        onCreateReelClick = {
                                            navController.navigate(HavenRoutes.CREATE) {
                                                launchSingleTop = true
                                            }
                                        }
                                    )
                                }

                                composable(
                                    route = HavenRoutes.USER_SEARCH,
                                    arguments = listOf(
                                        navArgument("tag") {
                                            type = NavType.StringType
                                            defaultValue = ""
                                        }
                                    )
                                ) { entry ->
                                    val initialTag = entry.arguments?.getString("tag").orEmpty()
                                    UserSearchScreen(
                                        discoverableProfiles = blockableProfiles,
                                        initialQuery = initialTag,
                                        explorePosts = explorePosts,
                                        communities = communities,
                                        trendingHashtags = trendingHashtags,
                                        recentSearches = recentSearches,
                                        likedPostIds = likedPostIds,
                                        savedPostIds = savedPostIds,
                                        reportedPostIds = reportedPostIds,
                                        currentUserId = profile.uid,
                                        zenMode = zenMode,
                                        onBack = { navController.popBackStack() },
                                        onRecordSearch = onRecordRecentSearch,
                                        onRemoveRecentSearch = onRemoveRecentSearch,
                                        onClearRecentSearches = onClearRecentSearches,
                                        onSelectUser = { uid ->
                                            if (uid == profile.uid) {
                                                navigateToTab(HavenRoutes.MY_PROFILE)
                                            } else {
                                                navController.navigate(HavenRoutes.userProfile(uid)) {
                                                    launchSingleTop = true
                                                }
                                            }
                                        },
                                        onOpenThread = { postId ->
                                            navController.navigate(HavenRoutes.thread(postId)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenCommunities = {
                                            navController.navigate(HavenRoutes.COMMUNITIES) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onJoinCommunity = viewModel::toggleJoinCommunity,
                                        onMentionClick = openMentionProfile,
                                        onToggleReaction = { post, liked ->
                                            viewModel.toggleReaction(post, profile, liked)
                                        },
                                        onToggleSave = viewModel::toggleSavePost,
                                        onSharePost = sharePost,
                                        onVotePoll = viewModel::voteOnPoll,
                                        onRepostPost = { post, note ->
                                            viewModel.repostPost(profile, post, note)
                                        },
                                        userPollVoteFlow = viewModel::observeUserPollVote,
                                        onReportPost = { post, reason, alsoBlockAuthor ->
                                            viewModel.reportPost(post, reason, alsoBlockAuthor)
                                        },
                                        onBlockUser = { uid, alias -> viewModel.blockUser(uid, alias) },
                                        onEditPostCaption = viewModel::updatePostCaption,
                                        onDeletePost = { postId -> viewModel.deletePost(postId) }
                                    )
                                }

                                composable(
                                    route = HavenRoutes.CREATE,
                                    enterTransition = {
                                        slideInVertically(animationSpec = tween(240)) { it / 4 } + fadeIn(tween(200))
                                    },
                                    popExitTransition = {
                                        slideOutVertically(animationSpec = tween(200)) { it / 4 } + fadeOut(tween(180))
                                    }
                                ) {
                                    CreatePostScreen(
                                        currentProfile = profile,
                                        mentionCandidates = mentionableProfiles,
                                        drafts = drafts,
                                        communities = communities,
                                        aiCoachState = aiCoachState,
                                        aiSafetyState = aiSafetyState,
                                        aiAltTextState = aiAltTextState,
                                        isBusy = isBusy,
                                        onBack = { navController.popBackStack() },
                                        onSaveDraft = viewModel::saveDraft,
                                        onDeleteDraft = viewModel::deleteDraft,
                                        onGenerateAiIdea = { topic, circle ->
                                            viewModel.generateAiPostIdea(topic, circle, profile.parsedAccountType())
                                        },
                                        onAnalyzePhotoWithAi = viewModel::analyzePhotoWithAi,
                                        onCheckCaptionSafety = viewModel::checkCaptionSafetyWithAi,
                                        onGenerateAltTextWithAi = viewModel::generatePhotoAltTextWithAi,
                                        onClearAltText = viewModel::clearAltTextState,
                                        onClearAiIdea = viewModel::clearAiStates,
                                        onPublish = { circle, caption, imageBase64, loadedDraftId ->
                                            viewModel.publishPost(profile, circle, caption, imageBase64) {
                                                if (loadedDraftId != null) {
                                                    viewModel.deleteDraft(loadedDraftId)
                                                }
                                                navController.popBackStack()
                                            }
                                        },
                                        onPublishDetailed = { circle, caption, leadImage, images, mediaType, musicLabel, audioBase64, audioDurationSec, location, pollQ, pollOpts, collabUid, collabAlias, sponsored, commentsOff, commId, commName, prodTitle, prodPrice, loadedDraftId ->
                                            viewModel.publishPost(
                                                profile = profile,
                                                circle = circle,
                                                caption = caption,
                                                imageBase64 = leadImage,
                                                imagesBase64 = images,
                                                locationLabel = location,
                                                pollQuestion = pollQ,
                                                pollOptions = pollOpts,
                                                collaboratorUid = collabUid,
                                                collaboratorAlias = collabAlias,
                                                sponsoredLabel = sponsored,
                                                commentsDisabled = commentsOff,
                                                communityId = commId,
                                                communityName = commName,
                                                productTagTitle = prodTitle,
                                                productTagPrice = prodPrice,
                                                mediaType = mediaType,
                                                musicLabel = musicLabel,
                                                audioBase64 = audioBase64,
                                                audioDurationSec = audioDurationSec ?: 0
                                            ) {
                                                if (loadedDraftId != null) {
                                                    viewModel.deleteDraft(loadedDraftId)
                                                }
                                                navController.popBackStack()
                                            }
                                        },
                                        onSchedule = { circle, caption, imageBase64, scheduledForMillis ->
                                            viewModel.schedulePost(
                                                profile = profile,
                                                circle = circle,
                                                caption = caption,
                                                imageBase64 = imageBase64,
                                                scheduledForMillis = scheduledForMillis
                                            ) {
                                                navController.popBackStack()
                                            }
                                        }
                                    )
                                }

                                composable(
                                    route = HavenRoutes.THREAD,
                                    arguments = listOf(navArgument("postId") { type = NavType.StringType })
                                ) { entry ->
                                    val postId = entry.arguments?.getString("postId") ?: ""
                                    val postDetailState by remember(postId) {
                                        viewModel.observePostDetail(postId)
                                    }.collectAsStateWithLifecycle(initialValue = UiState.Loading)
                                    val commentsState by remember(postId) {
                                        viewModel.observeThreadComments(postId)
                                    }.collectAsStateWithLifecycle(initialValue = UiState.Loading)
                                    val selectedPollOption by remember(postId) {
                                        viewModel.observeUserPollVote(postId)
                                    }.collectAsStateWithLifecycle(initialValue = null)

                                    ThreadScreen(
                                        currentProfile = profile,
                                        mentionCandidates = mentionableProfiles,
                                        postState = postDetailState,
                                        commentsState = commentsState,
                                        likedPostIds = likedPostIds,
                                        savedPostIds = savedPostIds,
                                        reportedPostIds = reportedPostIds,
                                        zenMode = zenMode,
                                        aiThreadBriefState = aiThreadBriefState,
                                        isBusy = isBusy,
                                        onBack = { navController.popBackStack() },
                                        onOpenProfile = { uid ->
                                            if (uid == profile.uid) {
                                                navigateToTab(HavenRoutes.MY_PROFILE)
                                            } else {
                                                navController.navigate(HavenRoutes.userProfile(uid)) {
                                                    launchSingleTop = true
                                                }
                                            }
                                        },
                                        onMentionClick = openMentionProfile,
                                        onHashtagClick = openHashtagExplore,
                                        onToggleReaction = { post, liked ->
                                            viewModel.toggleReaction(post, profile, liked)
                                        },
                                        onToggleSave = viewModel::toggleSavePost,
                                        onSharePost = sharePost,
                                        selectedPollOption = selectedPollOption,
                                        onVotePoll = viewModel::voteOnPoll,
                                        onRepostPost = { post, note ->
                                            viewModel.repostPost(profile, post, note)
                                        },
                                        onToggleCommentsDisabled = viewModel::toggleCommentsDisabled,
                                        onSummarizeThreadWithAi = viewModel::summarizeThreadWithAi,
                                        onClearThreadAi = viewModel::clearThreadAiState,
                                        onSendReply = { post, body, onSent ->
                                            viewModel.submitComment(post, profile, body, onSent)
                                        },
                                        onDeleteComment = viewModel::deleteComment,
                                        onReportPost = { post, reason, alsoBlockAuthor ->
                                            viewModel.reportPost(post, reason, alsoBlockAuthor) {
                                                navController.popBackStack()
                                            }
                                        },
                                        onBlockUser = { uid, alias ->
                                            viewModel.blockUser(uid, alias) {
                                                navController.popBackStack()
                                            }
                                        },
                                        onEditPostCaption = viewModel::updatePostCaption,
                                        onDeletePost = { id ->
                                            viewModel.deletePost(id) {
                                                navController.popBackStack()
                                            }
                                        }
                                    )
                                }

                                composable(HavenRoutes.ALERTS) {
                                    AlertsAndSafetyScreen(
                                        alertsState = alertsState,
                                        blockedUsers = blockedUsers,
                                        reportedPosts = reportedPosts,
                                        incomingRequestsCount = incomingFollowRequests.size,
                                        onAlertClick = { alert ->
                                            if (!alert.read) viewModel.markAlertRead(alert.id)
                                            when (AlertType.fromRaw(alert.type)) {
                                                AlertType.FOLLOW_REQUEST -> {
                                                    navController.navigate(HavenRoutes.connections(profile.uid, 2)) {
                                                        launchSingleTop = true
                                                    }
                                                }

                                                AlertType.FOLLOW,
                                                AlertType.FOLLOW_ACCEPTED -> {
                                                    if (alert.actorUid.isNotBlank()) {
                                                        navController.navigate(HavenRoutes.userProfile(alert.actorUid)) {
                                                            launchSingleTop = true
                                                        }
                                                    }
                                                }

                                                AlertType.REACTION,
                                                AlertType.COMMENT,
                                                AlertType.MENTION,
                                                AlertType.REPOST,
                                                AlertType.COLLAB -> {
                                                    if (alert.postId.isNotBlank()) {
                                                        navController.navigate(HavenRoutes.thread(alert.postId)) {
                                                            launchSingleTop = true
                                                        }
                                                    }
                                                }

                                                AlertType.COMMUNITY -> {
                                                    navController.navigate(HavenRoutes.COMMUNITIES) {
                                                        launchSingleTop = true
                                                    }
                                                }
                                            }
                                        },
                                        onMarkAllRead = {
                                            val currentAlerts = (alertsState as? UiState.Success)?.data ?: emptyList()
                                            viewModel.markAllAlertsRead(currentAlerts)
                                        },
                                        onOpenFollowRequests = {
                                            navController.navigate(HavenRoutes.connections(profile.uid, 2)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenActivityLog = {
                                            navController.navigate(HavenRoutes.ACTIVITY_LOG) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenBlockedUsers = {
                                            navController.navigate(HavenRoutes.BLOCKED_USERS) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onUnblockUser = { blocked ->
                                            viewModel.unblockUser(blocked.blockedUid, blocked.blockedAlias)
                                        },
                                        onSignOut = performSignOut
                                    )
                                }

                                composable(HavenRoutes.MY_PROFILE) {
                                    val myTaggedPosts = remember(explorePosts, profile.uid, profile.alias) {
                                        explorePosts.filter {
                                            it.collaboratorUid == profile.uid ||
                                                it.caption.contains("@${profile.alias}", ignoreCase = true)
                                        }
                                    }
                                    ProfileScreen(
                                        isOwnProfile = true,
                                        profileState = UiState.Success(profile),
                                        postsState = myPostsState,
                                        stats = myStats,
                                        followersCount = myFollowers.size,
                                        followingCount = myFollowing.size,
                                        incomingRequestsCount = incomingFollowRequests.size,
                                        zenMode = zenMode,
                                        likedPostIds = likedPostIds,
                                        savedPosts = savedPosts,
                                        savedPostMeta = savedPostRecords,
                                        savedCollections = savedCollections,
                                        catalogItems = myCatalog,
                                        archivedPosts = archivedPosts,
                                        highlights = myHighlights,
                                        taggedPosts = myTaggedPosts,
                                        savedPostIds = savedPostIds,
                                        scheduledPosts = scheduledPosts,
                                        reportedPostIds = reportedPostIds,
                                        isBlockedUser = false,
                                        onBack = null,
                                        onOpenPrivacySettings = {
                                            navController.navigate(HavenRoutes.PRIVACY) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onDeleteHighlight = viewModel::deleteStoryHighlight,
                                        onOpenStudio = {
                                            navController.navigate(HavenRoutes.STUDIO) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenConnections = { tabIdx ->
                                            navController.navigate(HavenRoutes.connections(profile.uid, tabIdx)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenActivityLog = {
                                            navController.navigate(HavenRoutes.ACTIVITY_LOG) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onCreateCollection = { name ->
                                            viewModel.createSavedCollection(name)
                                        },
                                        onDeleteCollection = viewModel::deleteSavedCollection,
                                        onAssignSavedToCollection = viewModel::assignSavedPostToCollection,
                                        onMentionClick = openMentionProfile,
                                        onHashtagClick = openHashtagExplore,
                                        onUpdateProfile = { bio, avatar ->
                                            viewModel.updateProfile(bio, avatar)
                                        },
                                        onOpenThread = { postId ->
                                            navController.navigate(HavenRoutes.thread(postId)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onToggleReaction = { post, liked ->
                                            viewModel.toggleReaction(post, profile, liked)
                                        },
                                        onToggleSave = viewModel::toggleSavePost,
                                        onSharePost = sharePost,
                                        onVotePoll = viewModel::voteOnPoll,
                                        onRepostPost = { post, note ->
                                            viewModel.repostPost(profile, post, note)
                                        },
                                        onToggleCommentsDisabled = viewModel::toggleCommentsDisabled,
                                        userPollVoteFlow = viewModel::observeUserPollVote,
                                        onTogglePin = viewModel::togglePostPinned,
                                        onToggleArchive = viewModel::togglePostArchived,
                                        onPublishScheduledNow = viewModel::publishScheduledNow,
                                        onCancelScheduledPost = viewModel::cancelScheduledPost,
                                        onReportPost = { post, reason, alsoBlockAuthor ->
                                            viewModel.reportPost(post, reason, alsoBlockAuthor)
                                        },
                                        onBlockUser = { _, _ -> },
                                        onUnblockUser = { _, _ -> },
                                        onEditPostCaption = viewModel::updatePostCaption,
                                        onDeletePost = { postId -> viewModel.deletePost(postId) }
                                    )
                                }

                                composable(
                                    route = HavenRoutes.USER_PROFILE,
                                    arguments = listOf(navArgument("userId") { type = NavType.StringType })
                                ) { entry ->
                                    val targetUid = entry.arguments?.getString("userId") ?: ""
                                    val targetProfileState by remember(targetUid) {
                                        viewModel.observeTargetProfile(targetUid)
                                    }.collectAsStateWithLifecycle(initialValue = UiState.Loading)
                                    val targetPostsState by remember(targetUid) {
                                        viewModel.observeTargetUserPosts(targetUid)
                                    }.collectAsStateWithLifecycle(initialValue = UiState.Loading)
                                    val targetFollowers by remember(targetUid) {
                                        viewModel.observeTargetFollowers(targetUid)
                                    }.collectAsStateWithLifecycle(initialValue = emptyList())
                                    val targetFollowing by remember(targetUid) {
                                        viewModel.observeTargetFollowing(targetUid)
                                    }.collectAsStateWithLifecycle(initialValue = emptyList())
                                    val targetCatalog by remember(targetUid) {
                                        viewModel.observeCatalog(targetUid)
                                    }.collectAsStateWithLifecycle(initialValue = emptyList())
                                    val targetHighlights by remember(targetUid) {
                                        viewModel.observeTargetHighlights(targetUid)
                                    }.collectAsStateWithLifecycle(initialValue = emptyList())
                                    val isBlocked = blockedUsers.any { it.blockedUid == targetUid }
                                    val targetStats = remember(targetPostsState) {
                                        val posts = (targetPostsState as? UiState.Success)?.data ?: emptyList()
                                        viewModel.buildStats(posts)
                                    }
                                    val followRelationState = when {
                                        targetUid in myFollowingIds -> FollowRelationState.FOLLOWING
                                        targetUid in outgoingFollowRequestIds -> FollowRelationState.REQUESTED
                                        else -> FollowRelationState.NOT_FOLLOWING
                                    }
                                    val loadedTargetProfile = (targetProfileState as? UiState.Success)?.data
                                    val targetTaggedPosts = remember(explorePosts, targetUid, loadedTargetProfile?.alias) {
                                        val targetAlias = loadedTargetProfile?.alias.orEmpty()
                                        explorePosts.filter {
                                            it.collaboratorUid == targetUid ||
                                                (targetAlias.isNotBlank() && it.caption.contains("@$targetAlias", ignoreCase = true))
                                        }
                                    }

                                    ProfileScreen(
                                        isOwnProfile = false,
                                        profileState = targetProfileState,
                                        postsState = targetPostsState,
                                        stats = targetStats,
                                        followersCount = targetFollowers.size,
                                        followingCount = targetFollowing.size,
                                        followRelationState = followRelationState,
                                        zenMode = zenMode,
                                        isCloseFriend = targetUid in closeFriendIds,
                                        likedPostIds = likedPostIds,
                                        catalogItems = targetCatalog,
                                        highlights = targetHighlights,
                                        taggedPosts = targetTaggedPosts,
                                        savedPostIds = savedPostIds,
                                        reportedPostIds = reportedPostIds,
                                        isBlockedUser = isBlocked,
                                        onBack = { navController.popBackStack() },
                                        onOpenPrivacySettings = {},
                                        onOpenConnections = { tabIdx ->
                                            navController.navigate(HavenRoutes.connections(targetUid, tabIdx)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onFollowOrRequest = {
                                            if (loadedTargetProfile != null) {
                                                viewModel.followOrRequest(profile, loadedTargetProfile)
                                            }
                                        },
                                        onUnfollow = {
                                            viewModel.unfollowUser(
                                                targetUid = targetUid,
                                                targetAlias = loadedTargetProfile?.alias ?: ""
                                            )
                                        },
                                        onCancelFollowRequest = {
                                            viewModel.cancelFollowRequest(
                                                targetUid = targetUid,
                                                targetAlias = loadedTargetProfile?.alias ?: ""
                                            )
                                        },
                                        onToggleCloseFriend = {
                                            if (loadedTargetProfile != null) {
                                                viewModel.toggleCloseFriend(loadedTargetProfile)
                                            }
                                        },
                                        onOpenDirectChat = {
                                            val peerAlias = loadedTargetProfile?.alias ?: "member"
                                            navController.navigate(HavenRoutes.chat(targetUid, peerAlias)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onInquireCatalogItem = { item ->
                                            val peerAlias = loadedTargetProfile?.alias ?: "member"
                                            val draft = ShareUtils.formatCatalogInquiryDraft(item)
                                            navController.navigate(HavenRoutes.chat(targetUid, peerAlias, draft)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onMentionClick = openMentionProfile,
                                        onHashtagClick = openHashtagExplore,
                                        onUpdateProfile = { _, _ -> },
                                        onOpenThread = { postId ->
                                            navController.navigate(HavenRoutes.thread(postId)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onToggleReaction = { post, liked ->
                                            viewModel.toggleReaction(post, profile, liked)
                                        },
                                        onToggleSave = viewModel::toggleSavePost,
                                        onSharePost = sharePost,
                                        onVotePoll = viewModel::voteOnPoll,
                                        onRepostPost = { post, note ->
                                            viewModel.repostPost(profile, post, note)
                                        },
                                        userPollVoteFlow = viewModel::observeUserPollVote,
                                        onReportPost = { post, reason, alsoBlockAuthor ->
                                            viewModel.reportPost(post, reason, alsoBlockAuthor)
                                        },
                                        onBlockUser = { uid, alias ->
                                            viewModel.blockUser(uid, alias) {
                                                navController.popBackStack()
                                            }
                                        },
                                        onUnblockUser = { uid, alias ->
                                            viewModel.unblockUser(uid, alias)
                                        },
                                        onEditPostCaption = { _, _ -> },
                                        onDeletePost = {}
                                    )
                                }

                                composable(HavenRoutes.PRIVACY) {
                                    PrivacySettingsScreen(
                                        currentProfile = profile,
                                        blockedUsers = blockedUsers,
                                        submittedReportsCount = reportedPosts.size,
                                        themePreference = themePreference,
                                        isManualOffline = isManualOffline,
                                        isNetworkOnline = isNetworkOnline,
                                        hapticsEnabled = hapticsEnabled,
                                        zenMode = zenMode,
                                        dailyUsageState = dailyUsageState,
                                        mutedKeywords = mutedKeywords,
                                        closeFriendIds = closeFriendIds,
                                        discoverableProfiles = blockableProfiles,
                                        isBusy = isBusy,
                                        onBack = { navController.popBackStack() },
                                        onSavePrivacy = viewModel::updatePrivacySettings,
                                        onChangeTheme = onChangeTheme,
                                        onToggleManualOffline = onToggleManualOffline,
                                        onToggleHaptics = onToggleHaptics,
                                        onToggleZenMode = onToggleZenMode,
                                        onChangeDailyLimitMinutes = onChangeDailyLimitMinutes,
                                        onAddMutedKeyword = viewModel::addMutedKeyword,
                                        onRemoveMutedKeyword = viewModel::removeMutedKeyword,
                                        onToggleCloseFriend = viewModel::toggleCloseFriend,
                                        onOpenActivityLog = {
                                            navController.navigate(HavenRoutes.ACTIVITY_LOG) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenStudio = {
                                            navController.navigate(HavenRoutes.STUDIO) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onExportDataJson = {
                                            viewModel.exportPersonalDataJson(profile) { json ->
                                                if (!ShareUtils.exportPersonalDataJson(context, json, profile.alias)) {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("Unable to share data export")
                                                    }
                                                }
                                            }
                                        },
                                        onReplayOnboarding = onReplayOnboarding,
                                        onOpenBlockedUsers = {
                                            navController.navigate(HavenRoutes.BLOCKED_USERS) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onUnblockUser = { blocked ->
                                            viewModel.unblockUser(blocked.blockedUid, blocked.blockedAlias)
                                        },
                                        onLoadDataSummary = { onLoaded ->
                                            viewModel.loadPersonalDataSummary(profile, onLoaded)
                                        },
                                        onSignOut = performSignOut,
                                        onDeleteAllData = {
                                            viewModel.deleteAllDataAndSignOut(profile.alias) {
                                                performSignOut()
                                            }
                                        }
                                    )
                                }

                                composable(HavenRoutes.BLOCKED_USERS) {
                                    BlockedUsersScreen(
                                        blockedUsers = blockedUsers,
                                        blockableProfiles = blockableProfiles,
                                        onBack = { navController.popBackStack() },
                                        onBlockUser = { uid, alias -> viewModel.blockUser(uid, alias) },
                                        onUnblockUser = { blocked ->
                                            viewModel.unblockUser(blocked.blockedUid, blocked.blockedAlias)
                                        }
                                    )
                                }

                                composable(HavenRoutes.ACTIVITY_LOG) {
                                    ActivityLogScreen(
                                        activityLogState = activityLogState,
                                        onBack = { navController.popBackStack() },
                                        onOpenPost = { postId ->
                                            navController.navigate(HavenRoutes.thread(postId)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenUser = { uid ->
                                            if (uid == profile.uid) {
                                                navigateToTab(HavenRoutes.MY_PROFILE)
                                            } else {
                                                navController.navigate(HavenRoutes.userProfile(uid)) {
                                                    launchSingleTop = true
                                                }
                                            }
                                        },
                                        onDeleteEntry = viewModel::deleteActivityLogEntry,
                                        onClearAll = viewModel::clearActivityLog
                                    )
                                }

                                composable(HavenRoutes.MESSAGES) {
                                    ConversationsScreen(
                                        currentUserId = profile.uid,
                                        conversations = conversations,
                                        availableContacts = blockableProfiles,
                                        followingIds = myFollowingIds,
                                        onBack = { navController.popBackStack() },
                                        onOpenChat = { peerUid, peerAlias ->
                                            navController.navigate(HavenRoutes.chat(peerUid, peerAlias)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenGroupChat = { convId, title ->
                                            navController.navigate(HavenRoutes.groupChat(convId, title)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onCreateGroupChat = { members, groupName, initialMsg ->
                                            viewModel.createGroupConversation(profile, members, groupName, initialMsg) { convId ->
                                                navController.navigate(HavenRoutes.groupChat(convId, groupName)) {
                                                    launchSingleTop = true
                                                }
                                            }
                                        }
                                    )
                                }

                                composable(
                                    route = HavenRoutes.CHAT,
                                    arguments = listOf(
                                        navArgument("peerUid") { type = NavType.StringType },
                                        navArgument("peerAlias") { type = NavType.StringType },
                                        navArgument("prefill") {
                                            type = NavType.StringType
                                            defaultValue = ""
                                        }
                                    )
                                ) { entry ->
                                    val peerUid = entry.arguments?.getString("peerUid").orEmpty()
                                    val peerAlias = entry.arguments?.getString("peerAlias").orEmpty().ifBlank { "member" }
                                    val prefillDraft = entry.arguments?.getString("prefill").orEmpty()
                                    val convId = remember(profile.uid, peerUid) {
                                        listOf(profile.uid, peerUid).sorted().joinToString("_")
                                    }
                                    val conversation = remember(conversations, convId) {
                                        conversations.firstOrNull { it.id == convId }
                                    }
                                    val matchedPeer = remember(blockableProfiles, conversations, peerUid, peerAlias) {
                                        blockableProfiles.firstOrNull { it.uid == peerUid } ?: run {
                                            val conv = conversations.firstOrNull { it.peerUid(profile.uid) == peerUid }
                                            UserProfile(
                                                uid = peerUid,
                                                alias = conv?.peerAlias(profile.uid)?.ifBlank { peerAlias } ?: peerAlias,
                                                avatarBase64 = conv?.peerAvatar(profile.uid)
                                            )
                                        }
                                    }
                                    val messagesState by remember(peerUid) {
                                        viewModel.observeDirectMessages(peerUid)
                                    }.collectAsStateWithLifecycle(initialValue = UiState.Loading)

                                    DirectChatScreen(
                                        currentProfile = profile,
                                        peerProfile = matchedPeer,
                                        conversation = conversation,
                                        initialDraft = prefillDraft,
                                        messagesState = messagesState,
                                        aiDmRepliesState = aiDmRepliesState,
                                        isBusy = isBusy,
                                        onBack = { navController.popBackStack() },
                                        onOpenPeerProfile = {
                                            navController.navigate(HavenRoutes.userProfile(peerUid)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onUpdateDisappearingTimer = { hours ->
                                            viewModel.updateDisappearingTimer(convId, hours)
                                        },
                                        onToggleReaction = { msg, emoji ->
                                            viewModel.toggleMessageReaction(convId, msg, emoji)
                                        },
                                        onSuggestDmReplies = viewModel::suggestDmRepliesWithAi,
                                        onClearDmSuggestions = viewModel::clearDmAiState,
                                        onSendVoiceNote = { audioBase64, sec, onSent ->
                                            viewModel.sendDirectMessage(
                                                actorProfile = profile,
                                                peerProfile = matchedPeer,
                                                body = "[Voice note]",
                                                audioBase64 = audioBase64,
                                                audioDurationSec = sec,
                                                onSent = onSent
                                            )
                                        },
                                        onSendMessage = { text, onSent ->
                                            viewModel.sendDirectMessage(
                                                actorProfile = profile,
                                                peerProfile = matchedPeer,
                                                body = text,
                                                onSent = onSent
                                            )
                                        },
                                        onSendRichMessage = { body, img, loc, replyTo, onSent ->
                                            viewModel.sendDirectMessage(
                                                actorProfile = profile,
                                                peerProfile = matchedPeer,
                                                body = body,
                                                imageBase64 = img,
                                                locationLabel = loc,
                                                replyToCaption = replyTo,
                                                onSent = onSent
                                            )
                                        },
                                        onDeleteMessage = { msg ->
                                            viewModel.deleteDirectMessage(convId, msg.id)
                                        },
                                        onOpenSharedPost = { postId ->
                                            navController.navigate(HavenRoutes.thread(postId)) {
                                                launchSingleTop = true
                                            }
                                        }
                                    )
                                }

                                composable(
                                    route = HavenRoutes.GROUP_CHAT,
                                    arguments = listOf(
                                        navArgument("conversationId") { type = NavType.StringType },
                                        navArgument("title") { type = NavType.StringType }
                                    )
                                ) { entry ->
                                    val convId = entry.arguments?.getString("conversationId").orEmpty()
                                    val title = entry.arguments?.getString("title").orEmpty().ifBlank { "Group chat" }
                                    val conversation = remember(conversations, convId) {
                                        conversations.firstOrNull { it.id == convId }
                                    }
                                    val messagesState by remember(convId) {
                                        viewModel.observeConversationMessages(convId)
                                    }.collectAsStateWithLifecycle(initialValue = UiState.Loading)

                                    DirectChatScreen(
                                        currentProfile = profile,
                                        peerProfile = null,
                                        conversation = conversation,
                                        groupTitle = title,
                                        messagesState = messagesState,
                                        aiDmRepliesState = aiDmRepliesState,
                                        isBusy = isBusy,
                                        onBack = { navController.popBackStack() },
                                        onOpenPeerProfile = {},
                                        onUpdateDisappearingTimer = { hours ->
                                            viewModel.updateDisappearingTimer(convId, hours)
                                        },
                                        onToggleReaction = { msg, emoji ->
                                            viewModel.toggleMessageReaction(convId, msg, emoji)
                                        },
                                        onSuggestDmReplies = viewModel::suggestDmRepliesWithAi,
                                        onClearDmSuggestions = viewModel::clearDmAiState,
                                        onSendVoiceNote = { audioBase64, sec, onSent ->
                                            viewModel.sendDirectMessage(
                                                actorProfile = profile,
                                                peerProfile = null,
                                                body = "[Voice note]",
                                                conversationIdOverride = convId,
                                                audioBase64 = audioBase64,
                                                audioDurationSec = sec,
                                                onSent = onSent
                                            )
                                        },
                                        onSendMessage = { text, onSent ->
                                            viewModel.sendDirectMessage(
                                                actorProfile = profile,
                                                peerProfile = null,
                                                body = text,
                                                conversationIdOverride = convId,
                                                onSent = onSent
                                            )
                                        },
                                        onSendRichMessage = { body, img, loc, replyTo, onSent ->
                                            viewModel.sendDirectMessage(
                                                actorProfile = profile,
                                                peerProfile = null,
                                                body = body,
                                                conversationIdOverride = convId,
                                                imageBase64 = img,
                                                locationLabel = loc,
                                                replyToCaption = replyTo,
                                                onSent = onSent
                                            )
                                        },
                                        onDeleteMessage = { msg ->
                                            viewModel.deleteDirectMessage(convId, msg.id)
                                        },
                                        onOpenSharedPost = { postId ->
                                            navController.navigate(HavenRoutes.thread(postId)) {
                                                launchSingleTop = true
                                            }
                                        }
                                    )
                                }

                                composable(HavenRoutes.COMMUNITIES) {
                                    CommunitiesScreen(
                                        currentProfile = profile,
                                        communities = communities,
                                        isBusy = isBusy,
                                        observeUpdates = viewModel::observeCommunityUpdates,
                                        onBack = { navController.popBackStack() },
                                        onCreateCommunity = { name, description, type, circle ->
                                            viewModel.createCommunity(profile, name, description, type, circle)
                                        },
                                        onToggleJoin = viewModel::toggleJoinCommunity,
                                        onPostUpdate = { communityId, title, body, isQuestion, onDone ->
                                            viewModel.postCommunityUpdate(profile, communityId, title, body, isQuestion, onDone)
                                        }
                                    )
                                }

                                composable(HavenRoutes.STUDIO) {
                                    CreatorBusinessStudioScreen(
                                        currentProfile = profile,
                                        stats = myStats,
                                        followersCount = myFollowers.size,
                                        catalogItems = myCatalog,
                                        aiStrategyState = aiStrategyState,
                                        aiCoachState = aiCoachState,
                                        aiBusinessReplyState = aiBusinessReplyState,
                                        aiSafetyState = aiSafetyState,
                                        isBusy = isBusy,
                                        onBack = { navController.popBackStack() },
                                        onSaveAccountDetails = { type, category, email, website, city, bio ->
                                            viewModel.updateAccountProfileDetails(type, category, email, website, city, bio)
                                        },
                                        onAddCatalogItem = { title, desc, price, cat, inStock, img ->
                                            viewModel.addCatalogItem(title, desc, price, cat, inStock, img)
                                        },
                                        onDeleteCatalogItem = viewModel::deleteCatalogItem,
                                        onGenerateAiStrategy = {
                                            viewModel.generateAiCreatorStrategy(profile)
                                        },
                                        onGenerateAiIdea = { topic, circle ->
                                            viewModel.generateAiPostIdea(topic, circle, profile.parsedAccountType())
                                        },
                                        onDraftBusinessReply = { inquiry ->
                                            viewModel.draftAiBusinessReply(profile, inquiry)
                                        },
                                        onCheckCaptionSafety = viewModel::checkCaptionSafetyWithAi
                                    )
                                }

                                composable(
                                    route = HavenRoutes.CONNECTIONS,
                                    arguments = listOf(
                                        navArgument("userId") { type = NavType.StringType },
                                        navArgument("tabIndex") { type = NavType.IntType }
                                    )
                                ) { entry ->
                                    val targetUid = entry.arguments?.getString("userId") ?: profile.uid
                                    val initialTab = entry.arguments?.getInt("tabIndex") ?: 0
                                    val isOwn = targetUid == profile.uid

                                    val targetProfileState by remember(targetUid, isOwn) {
                                        if (isOwn) kotlinx.coroutines.flow.flowOf(UiState.Success(profile))
                                        else viewModel.observeTargetProfile(targetUid)
                                    }.collectAsStateWithLifecycle(initialValue = UiState.Loading)
                                    val targetFollowers by remember(targetUid, isOwn) {
                                        if (isOwn) viewModel.myFollowersState
                                        else viewModel.observeTargetFollowers(targetUid)
                                    }.collectAsStateWithLifecycle(initialValue = emptyList())
                                    val targetFollowing by remember(targetUid, isOwn) {
                                        if (isOwn) viewModel.myFollowingState
                                        else viewModel.observeTargetFollowing(targetUid)
                                    }.collectAsStateWithLifecycle(initialValue = emptyList())

                                    val displayAlias = if (isOwn) {
                                        profile.alias
                                    } else {
                                        (targetProfileState as? UiState.Success)?.data?.alias ?: "user"
                                    }

                                    ConnectionsScreen(
                                        profileAlias = displayAlias,
                                        isOwnProfile = isOwn,
                                        initialTab = initialTab,
                                        followers = if (isOwn) myFollowers else targetFollowers,
                                        following = if (isOwn) myFollowing else targetFollowing,
                                        incomingRequests = if (isOwn) incomingFollowRequests else emptyList(),
                                        currentUserId = profile.uid,
                                        onBack = { navController.popBackStack() },
                                        onSelectUser = { uid ->
                                            if (uid == profile.uid) {
                                                navigateToTab(HavenRoutes.MY_PROFILE)
                                            } else {
                                                navController.navigate(HavenRoutes.userProfile(uid)) {
                                                    launchSingleTop = true
                                                }
                                            }
                                        },
                                        onAcceptRequest = { req ->
                                            viewModel.acceptFollowRequest(profile, req)
                                        },
                                        onDeclineRequest = { requesterUid ->
                                            viewModel.declineFollowRequest(requesterUid)
                                        },
                                        onRemoveFollower = { follower ->
                                            viewModel.removeFollower(follower.uid, follower.alias)
                                        },
                                        onUnfollowUser = { target ->
                                            viewModel.unfollowUser(target.uid, target.alias)
                                        }
                                    )
                                }
                            }
                        }

                        if (showCreateStoryDialog) {
                            CreateStoryDialog(
                                closeFriendsCount = closeFriendIds.size,
                                isBusy = isBusy,
                                onDismiss = { showCreateStoryDialog = false },
                                onPublish = { noteText, imageBase64, audience, musicLabel, stickerText ->
                                    viewModel.publishStory(
                                        profile = profile,
                                        noteText = noteText,
                                        imageBase64 = imageBase64,
                                        audience = audience,
                                        musicLabel = musicLabel,
                                        stickerText = stickerText
                                    ) {
                                        showCreateStoryDialog = false
                                    }
                                }
                            )
                        }

                        viewingStory?.let { story ->
                            StoryViewerDialog(
                                stories = stories,
                                initialStoryId = story.id,
                                currentUserId = profile.uid,
                                onDismiss = { viewingStory = null },
                                onOpenAuthor = { uid ->
                                    if (uid == profile.uid) {
                                        navigateToTab(HavenRoutes.MY_PROFILE)
                                    } else {
                                        navController.navigate(HavenRoutes.userProfile(uid)) {
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                onDeleteStory = viewModel::deleteStory,
                                onSaveHighlight = viewModel::saveStoryHighlight,
                                onReplyStory = { s, msg ->
                                    val peer = blockableProfiles.firstOrNull { it.uid == s.authorId }
                                        ?: UserProfile(
                                            uid = s.authorId,
                                            alias = s.authorAlias,
                                            avatarBase64 = s.authorAvatarBase64
                                        )
                                    viewModel.sendDirectMessage(
                                        actorProfile = profile,
                                        peerProfile = peer,
                                        body = msg,
                                        replyToCaption = "Story: ${s.noteText.ifBlank { "24h moment" }}"
                                    ) {}
                                }
                            )
                        }

                        selectedSharePost?.let { postToShare ->
                            SharePostSheetDialog(
                                post = postToShare,
                                currentUserId = profile.uid,
                                conversations = conversations,
                                contacts = blockableProfiles,
                                onDismiss = { selectedSharePost = null },
                                onSendToPeer = { peer, note ->
                                    val bodyText = note.ifBlank { "Shared a moment by @${postToShare.authorAlias}" }
                                    viewModel.sendDirectMessage(
                                        actorProfile = profile,
                                        peerProfile = peer,
                                        body = bodyText,
                                        sharedPostId = postToShare.id,
                                        sharedPostAuthorAlias = postToShare.authorAlias,
                                        sharedPostPreview = postToShare.previewText()
                                    ) {
                                        selectedSharePost = null
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Sent to @${peer.alias}")
                                        }
                                    }
                                },
                                onSendToConversation = { conv, note ->
                                    val bodyText = note.ifBlank { "Shared a moment by @${postToShare.authorAlias}" }
                                    viewModel.sendDirectMessage(
                                        actorProfile = profile,
                                        peerProfile = null,
                                        body = bodyText,
                                        conversationIdOverride = conv.id,
                                        sharedPostId = postToShare.id,
                                        sharedPostAuthorAlias = postToShare.authorAlias,
                                        sharedPostPreview = postToShare.previewText()
                                    ) {
                                        selectedSharePost = null
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Sent to ${conv.peerAlias(profile.uid)}")
                                        }
                                    }
                                },
                                onShareExternal = {
                                    val launched = ShareUtils.sharePost(context, postToShare)
                                    if (!launched) {
                                        scope.launch { snackbarHostState.showSnackbar("Unable to open share sheet") }
                                    }
                                }
                            )
                        }

                        if (dailyUsageState.isLimitReachedToday &&
                            System.currentTimeMillis() >= breakSnoozedUntilMillis &&
                            currentRoute != HavenRoutes.PRIVACY
                        ) {
                            WellbeingBreakDialog(
                                usedDurationText = ScreenTimeHelper.formatDuration(dailyUsageState.secondsToday),
                                limitMinutes = dailyUsageState.reminderLimitMinutes,
                                onSnooze15Min = {
                                    breakSnoozedUntilMillis = System.currentTimeMillis() + 15 * 60_000L
                                },
                                onDismissForToday = {
                                    onDismissBreakForToday()
                                },
                                onOpenTimeSettings = {
                                    breakSnoozedUntilMillis = System.currentTimeMillis() + 15 * 60_000L
                                    navController.navigate(HavenRoutes.PRIVACY) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
