package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountType
import com.example.data.ActivityLogEntry
import com.example.data.AiCreatorRepository
import com.example.data.AiPostIdeaResult
import com.example.data.AutoArchivePolicy
import com.example.data.BlockedUser
import com.example.data.CatalogItem
import com.example.data.CloseFriend
import com.example.data.Community
import com.example.data.CommunityType
import com.example.data.CommunityUpdate
import com.example.data.Conversation
import com.example.data.DirectMessage
import com.example.data.FollowConnection
import com.example.data.FollowRelationState
import com.example.data.FollowRequest
import com.example.data.HavenCircle
import com.example.data.HavenRepository
import com.example.data.MutedKeyword
import com.example.data.PersonalDataSummary
import com.example.data.Post
import com.example.data.PostComment
import com.example.data.PostDraft
import com.example.data.PostMediaType
import com.example.data.PostReport
import com.example.data.ProfileStats
import com.example.data.SavedCollection
import com.example.data.SavedPost
import com.example.data.ScheduledPost
import com.example.data.StoryAudience
import com.example.data.StoryHighlight
import com.example.data.StoryItem
import com.example.data.TagPermission
import com.example.data.ThreadAiBrief
import com.example.data.UiState
import com.example.data.UserAlert
import com.example.data.UserProfile
import com.example.util.ImageUtils
import com.example.util.MentionUtils
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HavenViewModel(
    private val repository: HavenRepository,
    val currentUserId: String,
    private val aiRepository: AiCreatorRepository = AiCreatorRepository()
) : ViewModel() {

    private val _selectedCircle = MutableStateFlow<HavenCircle?>(null)
    val selectedCircle: StateFlow<HavenCircle?> = _selectedCircle.asStateFlow()

    private val _followingOnly = MutableStateFlow(false)
    val followingOnly: StateFlow<Boolean> = _followingOnly.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _refreshGeneration = MutableStateFlow(0L)
    private val _manualFeedSnapshot = MutableSharedFlow<List<Post>>(extraBufferCapacity = 1)

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _optimisticLikes = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    private val _optimisticCountDeltas = MutableStateFlow<Map<String, Int>>(emptyMap())
    private val pendingReactionPostIds = mutableSetOf<String>()

    private val _optimisticSaves = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    private val pendingSavePostIds = mutableSetOf<String>()

    private val _isOfflineSession = MutableStateFlow(false)
    private val autoArchivedInSession = mutableSetOf<String>()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    private val _aiCoachState = MutableStateFlow<UiState<AiPostIdeaResult?>>(UiState.Success(null))
    val aiCoachState: StateFlow<UiState<AiPostIdeaResult?>> = _aiCoachState.asStateFlow()

    private val _aiStrategyState = MutableStateFlow<UiState<String?>>(UiState.Success(null))
    val aiStrategyState: StateFlow<UiState<String?>> = _aiStrategyState.asStateFlow()

    private val _aiBusinessReplyState = MutableStateFlow<UiState<String?>>(UiState.Success(null))
    val aiBusinessReplyState: StateFlow<UiState<String?>> = _aiBusinessReplyState.asStateFlow()

    private val _aiSafetyState = MutableStateFlow<UiState<String?>>(UiState.Success(null))
    val aiSafetyState: StateFlow<UiState<String?>> = _aiSafetyState.asStateFlow()

    private val _aiAltTextState = MutableStateFlow<UiState<String?>>(UiState.Success(null))
    val aiAltTextState: StateFlow<UiState<String?>> = _aiAltTextState.asStateFlow()

    private val _aiThreadBriefState = MutableStateFlow<UiState<ThreadAiBrief?>>(UiState.Success(null))
    val aiThreadBriefState: StateFlow<UiState<ThreadAiBrief?>> = _aiThreadBriefState.asStateFlow()

    private val _aiDmRepliesState = MutableStateFlow<UiState<List<String>>>(UiState.Success(emptyList()))
    val aiDmRepliesState: StateFlow<UiState<List<String>>> = _aiDmRepliesState.asStateFlow()

    val currentProfileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .asUiState("Failed to load profile")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val blockedUsersState: StateFlow<List<BlockedUser>> = repository.observeBlockedUsers(currentUserId)
        .catch { error ->
            if (isPureCancellation(error)) throw error
            Log.w(TAG, "Failed observing blocks", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val reportedPostsState: StateFlow<List<PostReport>> = repository.observeUserReports(currentUserId)
        .catch { error ->
            if (isPureCancellation(error)) throw error
            Log.w(TAG, "Failed observing user reports", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val reportedPostIdsState: StateFlow<Set<String>> = reportedPostsState
        .map { reports -> reports.map { it.targetPostId }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptySet()
        )

    val likedPostIdsState: StateFlow<Set<String>> = combine(
        repository.observeLikedPostIds(currentUserId)
            .catch { error ->
                if (isPureCancellation(error)) throw error
                Log.w(TAG, "Failed observing liked posts", error)
                emit(emptySet())
            },
        _optimisticLikes
    ) { serverLiked, overrides ->
        if (overrides.isEmpty()) {
            serverLiked
        } else {
            val merged = serverLiked.toMutableSet()
            overrides.forEach { (postId, liked) ->
                if (liked) merged.add(postId) else merged.remove(postId)
            }
            merged
        }
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptySet()
        )

    val savedPostsState: StateFlow<List<SavedPost>> = repository.observeSavedPosts(currentUserId)
        .catch { error ->
            if (isPureCancellation(error)) throw error
            Log.w(TAG, "Failed observing saved posts", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val savedPostIdsState: StateFlow<Set<String>> = combine(
        savedPostsState.map { list -> list.map { it.postId }.toSet() },
        _optimisticSaves
    ) { serverSaved, overrides ->
        if (overrides.isEmpty()) serverSaved
        else {
            val merged = serverSaved.toMutableSet()
            overrides.forEach { (postId, saved) ->
                if (saved) merged.add(postId) else merged.remove(postId)
            }
            merged
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptySet()
    )

    val savedCollectionsState: StateFlow<List<SavedCollection>> = repository.observeSavedCollections(currentUserId)
        .catch { error ->
            if (isPureCancellation(error)) throw error
            Log.w(TAG, "Failed observing saved collections", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val communitiesState: StateFlow<List<Community>> = repository.observeCommunities()
        .catch { error ->
            if (isPureCancellation(error)) throw error
            Log.w(TAG, "Failed observing communities", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val scheduledPostsState: StateFlow<List<ScheduledPost>> = repository.observeScheduledPosts(currentUserId)
        .catch { error ->
            if (isPureCancellation(error)) throw error
            Log.w(TAG, "Failed observing scheduled posts", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val myFollowersState: StateFlow<List<FollowConnection>> = repository.observeFollowers(currentUserId)
        .catch { error ->
            if (isPureCancellation(error)) throw error
            Log.w(TAG, "Failed observing followers", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val myFollowingState: StateFlow<List<FollowConnection>> = repository.observeFollowing(currentUserId)
        .catch { error ->
            if (isPureCancellation(error)) throw error
            Log.w(TAG, "Failed observing following", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val myFollowingIdsState: StateFlow<Set<String>> = myFollowingState
        .map { list -> list.map { it.uid }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptySet()
        )

    val incomingFollowRequestsState: StateFlow<List<FollowRequest>> = repository.observeIncomingFollowRequests(currentUserId)
        .catch { error ->
            if (isPureCancellation(error)) throw error
            Log.w(TAG, "Failed observing incoming follow requests", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val outgoingFollowRequestsState: StateFlow<List<FollowRequest>> = repository.observeOutgoingFollowRequests(currentUserId)
        .catch { error ->
            if (isPureCancellation(error)) throw error
            Log.w(TAG, "Failed observing outgoing follow requests", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val outgoingFollowRequestIdsState: StateFlow<Set<String>> = outgoingFollowRequestsState
        .map { list -> list.map { it.uid }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptySet()
        )

    val activityLogState: StateFlow<UiState<List<ActivityLogEntry>>> = repository.observeActivityLog(currentUserId)
        .asUiState("Failed to load activity log")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val mutedKeywordsState: StateFlow<List<MutedKeyword>> = repository.observeMutedKeywords(currentUserId)
        .catch { error ->
            if (isPureCancellation(error)) throw error
            Log.w(TAG, "Failed observing muted keywords", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val closeFriendsState: StateFlow<List<CloseFriend>> = repository.observeCloseFriends(currentUserId)
        .catch { error ->
            if (isPureCancellation(error)) throw error
            Log.w(TAG, "Failed observing close friends", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val closeFriendIdsState: StateFlow<Set<String>> = closeFriendsState
        .map { list -> list.map { it.uid }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptySet()
        )

    val draftsState: StateFlow<List<PostDraft>> = repository.observeDrafts(currentUserId)
        .catch { error ->
            if (isPureCancellation(error)) throw error
            Log.w(TAG, "Failed observing drafts", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val storiesState: StateFlow<List<StoryItem>> = combine(
        repository.observeVisibleStories(currentUserId)
            .catch { error ->
                if (isPureCancellation(error)) throw error
                Log.w(TAG, "Failed observing stories", error)
                emit(emptyList())
            },
        blockedUsersState,
        mutedKeywordsState
    ) { stories, blocks, muted ->
        val blockedIds = blocks.map { it.blockedUid }.toSet()
        val keywords = muted.map { it.keyword.lowercase() }.filter { it.isNotBlank() }
        val now = System.currentTimeMillis()
        stories.filter { story ->
            story.authorId !in blockedIds &&
                !story.isExpired(now) &&
                !containsMutedKeyword(story.noteText, keywords)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    val conversationsState: StateFlow<List<Conversation>> = combine(
        repository.observeConversations(currentUserId)
            .catch { error ->
                if (isPureCancellation(error)) throw error
                Log.w(TAG, "Failed observing conversations", error)
                emit(emptyList())
            },
        blockedUsersState
    ) { conversations, blocks ->
        val blockedIds = blocks.map { it.blockedUid }.toSet()
        conversations.filterNot { conv ->
            !conv.isGroup && conv.peerUid(currentUserId) in blockedIds
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            while (isActive) {
                if (!_isOfflineSession.value) {
                    val now = System.currentTimeMillis()
                    val due = scheduledPostsState.value.filter { item ->
                        val ms = item.scheduledFor?.toDate()?.time
                        ms != null && ms <= now
                    }
                    due.forEach { item ->
                        val res = repository.publishScheduledPostNow(item)
                        if (res.isSuccess) {
                            _events.tryEmit("Scheduled moment published in ${item.parsedCircle().label}")
                        }
                    }
                }
                delay(15_000L)
            }
        }
    }

    val alertsState: StateFlow<UiState<List<UserAlert>>> = combine(
        repository.observeAlerts(currentUserId),
        blockedUsersState,
        mutedKeywordsState
    ) { alerts, blocks, muted ->
        val blockedIds = blocks.map { it.blockedUid }.toSet()
        val keywords = muted.map { it.keyword.lowercase() }.filter { it.isNotBlank() }
        alerts.filterNot { alert ->
            alert.actorUid in blockedIds ||
                containsMutedKeyword(alert.postPreview, keywords) ||
                containsMutedKeyword(alert.commentPreview.orEmpty(), keywords)
        }
    }
        .asUiState("Failed to load alerts")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val publicFeedStream: Flow<List<Post>> = _refreshGeneration.flatMapLatest {
        merge(
            repository.observePublicFeed(),
            _manualFeedSnapshot
        )
    }

    private val discoverableProfilesState: StateFlow<List<UserProfile>> = repository.observeDiscoverableProfiles()
        .catch { error ->
            if (isPureCancellation(error)) throw error
            Log.w(TAG, "Failed observing discoverable profiles", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val blockableProfilesState: StateFlow<List<UserProfile>> = combine(
        discoverableProfilesState,
        blockedUsersState
    ) { profiles, blocks ->
        val blockedIds = blocks.map { it.blockedUid }.toSet()
        profiles.filter { it.uid != currentUserId && it.uid !in blockedIds }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    val mentionableProfilesState: StateFlow<List<UserProfile>> = blockableProfilesState
        .map { profiles ->
            profiles.filter { TagPermission.fromRaw(it.tagPermission) != TagPermission.NOBODY }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val matchingFriendsState: StateFlow<List<UserProfile>> = combine(
        discoverableProfilesState,
        blockedUsersState,
        _searchQuery
    ) { profiles, blocks, rawQuery ->
        val normalized = rawQuery.trim().removePrefix("@")
        if (normalized.isBlank()) {
            emptyList()
        } else {
            val blockedIds = blocks.map { it.blockedUid }.toSet()
            profiles.filter { profile ->
                profile.uid != currentUserId &&
                    profile.uid !in blockedIds &&
                    (profile.alias.contains(normalized, ignoreCase = true) ||
                        profile.displayName.contains(normalized, ignoreCase = true))
            }.take(8)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    private val safetyFiltersFlow: Flow<Triple<Set<String>, Set<String>, List<String>>> = combine(
        blockedUsersState,
        reportedPostIdsState,
        mutedKeywordsState
    ) { blocks, reportedIds, muted ->
        Triple(
            blocks.map { it.blockedUid }.toSet(),
            reportedIds,
            muted.map { it.keyword.lowercase() }.filter { it.isNotBlank() }
        )
    }

    private data class FeedFilterCriteria(
        val circle: HavenCircle?,
        val followingOnly: Boolean,
        val followingIds: Set<String>,
        val privateAuthorIds: Set<String>,
        val query: String
    )

    private val feedCriteriaFlow: Flow<FeedFilterCriteria> = combine(
        _selectedCircle,
        _followingOnly,
        myFollowingIdsState,
        discoverableProfilesState,
        _searchQuery
    ) { circle, followingOnly, followingIds, profiles, query ->
        val privateAuthorIds = profiles.filter { it.privateAccount }.map { it.uid }.toSet()
        FeedFilterCriteria(
            circle = circle,
            followingOnly = followingOnly,
            followingIds = followingIds,
            privateAuthorIds = privateAuthorIds,
            query = query
        )
    }

    val explorePostsState: StateFlow<List<Post>> = combine(
        publicFeedStream.catch { error ->
            if (isPureCancellation(error)) throw error
            emit(emptyList())
        },
        safetyFiltersFlow,
        discoverableProfilesState,
        myFollowingIdsState
    ) { posts, (blockedIds, reportedIds, mutedKeywords), profiles, followingIds ->
        val privateAuthorIds = profiles.filter { it.privateAccount }.map { it.uid }.toSet()
        posts.filter { post ->
            val privateAllowed = post.authorId == currentUserId ||
                post.authorId !in privateAuthorIds ||
                post.authorId in followingIds
            !post.archived &&
                post.authorId !in blockedIds &&
                post.id !in reportedIds &&
                privateAllowed &&
                !containsMutedKeyword(post.caption, mutedKeywords)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    val reelsPostsState: StateFlow<List<Post>> = combine(
        explorePostsState,
        _optimisticCountDeltas
    ) { posts, countDeltas ->
        posts
            .filter { it.isClip() || it.allImages().isNotEmpty() || !it.audioBase64.isNullOrBlank() || !it.musicLabel.isNullOrBlank() }
            .sortedWith(compareByDescending<Post> { it.isClip() }.thenByDescending { it.createdAt ?: Timestamp(0, 0) })
            .map { post ->
                val delta = countDeltas[post.id] ?: 0
                if (delta == 0) post else post.copy(reactionCount = (post.reactionCount + delta).coerceAtLeast(0))
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    val myHighlightsState: StateFlow<List<StoryHighlight>> = repository.observeHighlights(currentUserId)
        .catch { error ->
            if (isPureCancellation(error)) throw error
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val trendingHashtagsState: StateFlow<List<Pair<String, Int>>> = explorePostsState
        .map { posts ->
            posts.flatMap { MentionUtils.extractHashtags(it.caption) }
                .groupingBy { it }
                .eachCount()
                .entries
                .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
                .take(12)
                .map { it.key to it.value }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val feedState: StateFlow<UiState<List<Post>>> = combine(
        publicFeedStream,
        safetyFiltersFlow,
        feedCriteriaFlow,
        _optimisticCountDeltas
    ) { posts, (blockedIds, reportedIds, mutedKeywords), criteria, countDeltas ->
        val query = criteria.query.trim()
        val aliasQuery = query.removePrefix("@")
        posts.filter { post ->
            val circleMatch = criteria.circle == null || post.circle == criteria.circle.name
            val followingMatch = !criteria.followingOnly ||
                post.authorId == currentUserId ||
                post.authorId in criteria.followingIds
            val privateAllowed = post.authorId == currentUserId ||
                post.authorId !in criteria.privateAuthorIds ||
                post.authorId in criteria.followingIds
            val searchMatch = if (query.isBlank()) {
                true
            } else {
                post.caption.contains(query, ignoreCase = true) ||
                    (aliasQuery.isNotBlank() && post.authorAlias.contains(aliasQuery, ignoreCase = true)) ||
                    post.parsedCircle().label.contains(query, ignoreCase = true) ||
                    (post.locationLabel?.contains(query, ignoreCase = true) == true) ||
                    (post.communityName?.contains(query, ignoreCase = true) == true) ||
                    (post.productTagTitle?.contains(query, ignoreCase = true) == true) ||
                    (post.collaboratorAlias?.contains(aliasQuery, ignoreCase = true) == true)
            }
            !post.archived &&
                post.authorId !in blockedIds &&
                post.id !in reportedIds &&
                !containsMutedKeyword(post.caption, mutedKeywords) &&
                circleMatch &&
                followingMatch &&
                privateAllowed &&
                searchMatch
        }.map { post ->
            val delta = countDeltas[post.id] ?: 0
            if (delta == 0) post else post.copy(reactionCount = (post.reactionCount + delta).coerceAtLeast(0))
        }
    }
        .asUiState("Failed to load feed")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val rawMyPostsState: StateFlow<UiState<List<Post>>> = combine(
        repository.observeUserPosts(currentUserId, includeHidden = true),
        _optimisticCountDeltas
    ) { posts, countDeltas ->
        if (countDeltas.isEmpty()) posts
        else posts.map { post ->
            val delta = countDeltas[post.id] ?: 0
            if (delta == 0) post else post.copy(reactionCount = (post.reactionCount + delta).coerceAtLeast(0))
        }
    }
        .asUiState("Failed to load your posts")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val myPostsState: StateFlow<UiState<List<Post>>> = rawMyPostsState
        .map { state ->
            when (state) {
                is UiState.Success -> UiState.Success(
                    state.data
                        .filterNot { it.archived }
                        .sortedWith(
                            compareByDescending<Post> { it.pinned }
                                .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                        )
                )
                else -> state
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val archivedPostsState: StateFlow<List<Post>> = rawMyPostsState
        .map { state ->
            (state as? UiState.Success)?.data
                ?.filter { it.archived }
                ?.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                ?: emptyList()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            combine(currentProfileState, rawMyPostsState, _isOfflineSession) { profileState, postsState, offline ->
                Triple(profileState, postsState, offline)
            }.collect { (profileState, postsState, offline) ->
                if (offline) return@collect
                val profile = (profileState as? UiState.Success)?.data ?: return@collect
                val days = AutoArchivePolicy.fromRaw(profile.autoArchivePolicy).days ?: return@collect
                val posts = (postsState as? UiState.Success)?.data ?: return@collect
                val cutoffMs = System.currentTimeMillis() - days * 86_400_000L
                val expiredIds = posts.filter { post ->
                    !post.archived &&
                        !post.pinned &&
                        post.id.isNotBlank() &&
                        post.id !in autoArchivedInSession &&
                        (post.createdAt?.toDate()?.time ?: Long.MAX_VALUE) < cutoffMs
                }.map { it.id }
                if (expiredIds.isNotEmpty()) {
                    autoArchivedInSession.addAll(expiredIds)
                    repository.autoArchiveExpiredPosts(expiredIds)
                }
            }
        }
    }

    val savedFeedPostsState: StateFlow<List<Post>> = combine(
        publicFeedStream.catch { error ->
            if (isPureCancellation(error)) throw error
            emit(emptyList())
        },
        rawMyPostsState,
        savedPostIdsState,
        blockedUsersState
    ) { publicPosts, myState, savedIds, blocks ->
        if (savedIds.isEmpty()) {
            emptyList()
        } else {
            val blockedIds = blocks.map { it.blockedUid }.toSet()
            val myPosts = (myState as? UiState.Success)?.data ?: emptyList()
            (publicPosts + myPosts)
                .distinctBy { it.id }
                .filter { it.id in savedIds && it.authorId !in blockedIds }
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    val myStatsState: StateFlow<ProfileStats> = combine(
        myPostsState,
        savedPostIdsState,
        scheduledPostsState
    ) { postsState, savedIds, scheduled ->
        val posts = (postsState as? UiState.Success)?.data ?: emptyList()
        buildStats(posts, savedIds.size, scheduled.size)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = ProfileStats()
    )

    fun buildStats(posts: List<Post>, savedCount: Int = 0, scheduledCount: Int = 0): ProfileStats {
        val breakdown = HavenCircle.entries
            .map { circle -> circle to posts.count { it.circle == circle.name } }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
        return ProfileStats(
            totalMoments = posts.size,
            totalReactions = posts.sumOf { it.reactionCount.toInt() },
            totalReplies = posts.sumOf { it.commentCount.toInt() },
            totalSaved = savedCount,
            scheduledCount = scheduledCount,
            circleBreakdown = breakdown
        )
    }

    fun selectCircle(circle: HavenCircle?) {
        _selectedCircle.value = circle
    }

    fun toggleFollowingFeedOnly() {
        _followingOnly.value = !_followingOnly.value
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query.take(60)
    }

    fun observeTargetFollowers(userId: String): Flow<List<FollowConnection>> =
        repository.observeFollowers(userId).catch { error ->
            if (isPureCancellation(error)) throw error
            emit(emptyList())
        }

    fun observeTargetFollowing(userId: String): Flow<List<FollowConnection>> =
        repository.observeFollowing(userId).catch { error ->
            if (isPureCancellation(error)) throw error
            emit(emptyList())
        }

    fun refreshFeed() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val hadError = feedState.value is UiState.Error
                val result = repository.fetchPublicFeedFromServer()
                result.onSuccess { freshPosts ->
                    if (hadError) {
                        _refreshGeneration.value += 1L
                    }
                    _manualFeedSnapshot.tryEmit(freshPosts)
                }.onFailure { err ->
                    _events.tryEmit(err.localizedMessage ?: "Could not refresh feed")
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    suspend fun checkAliasAvailability(alias: String): Result<Boolean> =
        repository.checkAliasAvailable(alias)

    fun observeTargetProfile(userId: String): Flow<UiState<UserProfile?>> =
        repository.observeProfile(userId).asUiState("Unable to load user profile")

    fun observeTargetUserPosts(userId: String): Flow<UiState<List<Post>>> =
        combine(
            repository.observeUserPosts(userId, includeHidden = userId == currentUserId),
            _optimisticCountDeltas
        ) { posts, countDeltas ->
            posts
                .filterNot { it.archived }
                .sortedWith(
                    compareByDescending<Post> { it.pinned }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
                .map { post ->
                    val delta = countDeltas[post.id] ?: 0
                    if (delta == 0) post else post.copy(reactionCount = (post.reactionCount + delta).coerceAtLeast(0))
                }
        }
            .asUiState("Unable to load user posts")

    fun observePostDetail(postId: String): Flow<UiState<Post?>> =
        combine(
            repository.observePost(postId),
            _optimisticCountDeltas
        ) { post, countDeltas ->
            val delta = countDeltas[postId] ?: 0
            if (post == null || delta == 0) post
            else post.copy(reactionCount = (post.reactionCount + delta).coerceAtLeast(0))
        }.asUiState("Unable to load post")

    fun observeThreadComments(postId: String): Flow<UiState<List<PostComment>>> =
        repository.observePost(postId)
            .flatMapLatest { post ->
                if (post == null) flowOf(emptyList())
                else repository.observeComments(post.id, post.authorId, post.authorHidden)
            }
            .combine(blockedUsersState) { comments, blocks ->
                val blockedIds = blocks.map { it.blockedUid }.toSet()
                comments.filterNot { it.authorId in blockedIds }
            }
            .combine(mutedKeywordsState) { comments, muted ->
                val keywords = muted.map { it.keyword.lowercase() }.filter { it.isNotBlank() }
                comments.filterNot { containsMutedKeyword(it.body, keywords) }
            }
            .asUiState("Unable to load replies")

    fun observeDirectMessages(peerUid: String): Flow<UiState<List<DirectMessage>>> {
        val convId = listOf(currentUserId, peerUid).sorted().joinToString("_")
        return repository.observeMessages(convId)
            .asUiState("Unable to load conversation")
    }

    fun observeConversationMessages(conversationId: String): Flow<UiState<List<DirectMessage>>> =
        repository.observeMessages(conversationId)
            .asUiState("Unable to load conversation")

    fun observeUserPollVote(postId: String): Flow<Int?> =
        repository.observeUserPollVote(postId, currentUserId)
            .catch { error ->
                if (isPureCancellation(error)) throw error
                emit(null)
            }

    fun observeCommunityUpdates(communityId: String): Flow<UiState<List<CommunityUpdate>>> =
        repository.observeCommunityUpdates(communityId)
            .combine(blockedUsersState) { updates, blocks ->
                val blockedIds = blocks.map { it.blockedUid }.toSet()
                updates.filterNot { it.authorId in blockedIds }
            }
            .asUiState("Unable to load community updates")

    fun observeCatalog(ownerUid: String): Flow<List<CatalogItem>> =
        repository.observeCatalog(ownerUid)
            .catch { error ->
                if (isPureCancellation(error)) throw error
                emit(emptyList())
            }

    fun observeTargetHighlights(userId: String): Flow<List<StoryHighlight>> =
        repository.observeHighlights(userId)
            .catch { error ->
                if (isPureCancellation(error)) throw error
                emit(emptyList())
            }

    fun completeAliasSetup(
        alias: String,
        displayName: String,
        email: String,
        bio: String = "",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createInitialProfile(
                rawAlias = alias,
                displayName = displayName,
                email = email,
                bio = bio
            )
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("Welcome to haven, @${alias.trim().lowercase()}")
                onSuccess()
            }.onFailure { err ->
                onError(err.localizedMessage ?: "Could not save your @alias")
            }
        }
    }

    fun updateProfile(bio: String, avatarBase64: String?, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateProfile(bio, avatarBase64)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("Profile updated")
                onDone()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Failed to update profile")
            }
        }
    }

    fun publishPost(
        profile: UserProfile,
        circle: HavenCircle,
        caption: String,
        imageBase64: String?,
        imagesBase64: List<String> = emptyList(),
        locationLabel: String? = null,
        pollQuestion: String? = null,
        pollOptions: List<String> = emptyList(),
        collaboratorUid: String? = null,
        collaboratorAlias: String? = null,
        sponsoredLabel: String? = null,
        commentsDisabled: Boolean = false,
        communityId: String? = null,
        communityName: String? = null,
        productTagTitle: String? = null,
        productTagPrice: String? = null,
        mediaType: PostMediaType = PostMediaType.PHOTO,
        musicLabel: String? = null,
        audioBase64: String? = null,
        audioDurationSec: Int = 0,
        onPublished: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createPost(
                authorProfile = profile,
                circle = circle,
                caption = caption,
                imageBase64 = imageBase64,
                imagesBase64 = imagesBase64,
                locationLabel = locationLabel,
                pollQuestion = pollQuestion,
                pollOptions = pollOptions,
                collaboratorUid = collaboratorUid,
                collaboratorAlias = collaboratorAlias,
                sponsoredLabel = sponsoredLabel,
                commentsDisabled = commentsDisabled,
                communityId = communityId,
                communityName = communityName,
                productTagTitle = productTagTitle,
                productTagPrice = productTagPrice,
                mediaType = mediaType,
                musicLabel = musicLabel,
                audioBase64 = audioBase64,
                audioDurationSec = audioDurationSec
            )
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit(
                    if (mediaType == PostMediaType.CLIP) "Reel shared in ${circle.label}"
                    else "Moment shared in ${circle.label}"
                )
                onPublished()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not publish post")
            }
        }
    }

    fun repostPost(actorProfile: UserProfile, original: Post, note: String = "", onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.repostPost(actorProfile, original, note)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("Reposted @${original.authorAlias}'s moment")
                onDone()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not repost moment")
            }
        }
    }

    fun toggleCommentsDisabled(post: Post) {
        viewModelScope.launch {
            val nextDisabled = !post.commentsDisabled
            val result = repository.setPostCommentsDisabled(post.id, nextDisabled)
            result.onSuccess {
                _events.tryEmit(if (nextDisabled) "Comments turned off" else "Comments enabled")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not update comment settings")
            }
        }
    }

    fun voteOnPoll(post: Post, optionIndex: Int) {
        viewModelScope.launch {
            val result = repository.voteOnPoll(post, optionIndex)
            result.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not record poll vote")
            }
        }
    }

    fun createSavedCollection(name: String, onCreated: (String) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.createSavedCollection(name)
            result.onSuccess { id ->
                _events.tryEmit("Created folder \"$name\"")
                onCreated(id)
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not create folder")
            }
        }
    }

    fun deleteSavedCollection(collectionId: String, name: String) {
        viewModelScope.launch {
            val result = repository.deleteSavedCollection(collectionId)
            result.onSuccess {
                _events.tryEmit("Removed folder \"$name\"")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not delete folder")
            }
        }
    }

    fun assignSavedPostToCollection(postId: String, collection: SavedCollection?) {
        viewModelScope.launch {
            val result = repository.assignSavedPostToCollection(
                postId = postId,
                collectionId = collection?.id,
                collectionName = collection?.name
            )
            result.onSuccess {
                _events.tryEmit(
                    if (collection == null) "Removed from folder"
                    else "Moved to \"${collection.name}\""
                )
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not move bookmark")
            }
        }
    }

    fun toggleReaction(post: Post, actorProfile: UserProfile, currentlyLiked: Boolean) {
        if (post.id.isBlank() || post.id in pendingReactionPostIds) return
        pendingReactionPostIds.add(post.id)
        val targetLiked = !currentlyLiked
        _optimisticLikes.value = _optimisticLikes.value + (post.id to targetLiked)
        _optimisticCountDeltas.value = _optimisticCountDeltas.value + (post.id to if (targetLiked) 1 else -1)

        viewModelScope.launch {
            try {
                val result = repository.toggleReaction(post, actorProfile, currentlyLiked)
                result.onFailure { err ->
                    _events.tryEmit(err.localizedMessage ?: "Unable to update reaction")
                }
            } finally {
                _optimisticLikes.value = _optimisticLikes.value - post.id
                _optimisticCountDeltas.value = _optimisticCountDeltas.value - post.id
                pendingReactionPostIds.remove(post.id)
            }
        }
    }

    fun toggleSavePost(post: Post, currentlySaved: Boolean) {
        if (post.id.isBlank() || post.id in pendingSavePostIds) return
        pendingSavePostIds.add(post.id)
        val targetSaved = !currentlySaved
        _optimisticSaves.value = _optimisticSaves.value + (post.id to targetSaved)
        viewModelScope.launch {
            try {
                val result = repository.toggleSavePost(post, currentlySaved)
                result.onSuccess {
                    _events.tryEmit(if (targetSaved) "Saved to bookmarks" else "Removed from bookmarks")
                }.onFailure { err ->
                    _events.tryEmit(err.localizedMessage ?: "Could not update bookmark")
                }
            } finally {
                _optimisticSaves.value = _optimisticSaves.value - post.id
                pendingSavePostIds.remove(post.id)
            }
        }
    }

    fun schedulePost(
        profile: UserProfile,
        circle: HavenCircle,
        caption: String,
        imageBase64: String?,
        scheduledForMillis: Long,
        onScheduled: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.schedulePost(profile, circle, caption, imageBase64, scheduledForMillis)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("Moment scheduled for ${com.example.util.formatScheduleTime(scheduledForMillis)}")
                onScheduled()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not schedule post")
            }
        }
    }

    fun publishScheduledNow(scheduled: ScheduledPost) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.publishScheduledPostNow(scheduled)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("Scheduled moment published")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not publish scheduled post")
            }
        }
    }

    fun cancelScheduledPost(scheduledId: String) {
        viewModelScope.launch {
            val result = repository.cancelScheduledPost(scheduledId)
            result.onSuccess {
                _events.tryEmit("Scheduled post cancelled")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not cancel scheduled post")
            }
        }
    }

    fun syncOfflineNetworkState(isEffectiveOffline: Boolean) {
        _isOfflineSession.value = isEffectiveOffline
        viewModelScope.launch {
            repository.setOfflineMode(isEffectiveOffline)
        }
    }

    fun submitComment(post: Post, actorProfile: UserProfile, body: String, onSent: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.addComment(post, actorProfile, body)
            _isBusy.value = false
            result.onSuccess {
                onSent()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not post reply")
            }
        }
    }

    fun deleteComment(post: Post, comment: PostComment) {
        viewModelScope.launch {
            val result = repository.deleteComment(post, comment)
            result.onSuccess {
                _events.tryEmit("Reply removed")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not remove reply")
            }
        }
    }

    fun updatePostCaption(postId: String, newCaption: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updatePostCaption(postId, newCaption)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("Caption updated")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not update caption")
            }
        }
    }

    fun deletePost(postId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deletePost(postId)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("Post deleted")
                onDeleted()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not delete post")
            }
        }
    }

    fun reportPost(
        post: Post,
        reason: String,
        alsoBlockAuthor: Boolean = false,
        onReported: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.reportPost(post, reason)
            if (result.isSuccess) {
                var blockedOk = false
                if (alsoBlockAuthor && post.authorId.isNotBlank() && post.authorId != currentUserId) {
                    blockedOk = repository.blockUser(post.authorId, post.authorAlias).isSuccess
                }
                _isBusy.value = false
                val msg = if (blockedOk) {
                    "Report submitted and @${post.authorAlias} blocked."
                } else {
                    "Report submitted. Hidden from your feed."
                }
                _events.tryEmit(msg)
                onReported()
            } else {
                _isBusy.value = false
                _events.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Could not submit report")
            }
        }
    }

    fun blockUser(targetUid: String, targetAlias: String, onBlocked: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.blockUser(targetUid, targetAlias)
            result.onSuccess {
                _events.tryEmit("Blocked @$targetAlias")
                onBlocked()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not block user")
            }
        }
    }

    fun unblockUser(targetUid: String, targetAlias: String) {
        viewModelScope.launch {
            val result = repository.unblockUser(targetUid)
            result.onSuccess {
                _events.tryEmit("Unblocked @$targetAlias")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not unblock user")
            }
        }
    }

    fun markAlertRead(alertId: String) {
        viewModelScope.launch {
            repository.markAlertRead(alertId)
        }
    }

    fun markAllAlertsRead(alerts: List<UserAlert>) {
        val unreadIds = alerts.filter { !it.read && it.id.isNotBlank() }.map { it.id }
        if (unreadIds.isEmpty()) return
        viewModelScope.launch {
            val res = repository.markAllAlertsRead(unreadIds)
            res.onSuccess {
                _events.tryEmit("All alerts marked read")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not mark alerts read")
            }
        }
    }

    fun updatePrivacySettings(
        profileHidden: Boolean,
        privateAccount: Boolean,
        tagPermission: TagPermission,
        autoArchivePolicy: AutoArchivePolicy = AutoArchivePolicy.OFF
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updatePrivacySettings(
                profileHidden = profileHidden,
                privateAccount = privateAccount,
                tagPermission = tagPermission,
                autoArchivePolicy = autoArchivePolicy
            )
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("Privacy settings saved")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Failed to update privacy settings")
            }
        }
    }

    fun togglePostArchived(post: Post) {
        viewModelScope.launch {
            val targetArchived = !post.archived
            val result = repository.setPostArchived(post.id, targetArchived)
            result.onSuccess {
                _events.tryEmit(if (targetArchived) "Moment moved to archive" else "Moment restored to profile")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not update archive status")
            }
        }
    }

    fun togglePostPinned(post: Post) {
        viewModelScope.launch {
            val targetPinned = !post.pinned
            val result = repository.setPostPinned(post.id, targetPinned)
            result.onSuccess {
                _events.tryEmit(if (targetPinned) "Pinned to top of profile" else "Unpinned from profile")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not update pin status")
            }
        }
    }

    fun addMutedKeyword(keyword: String) {
        viewModelScope.launch {
            val clean = keyword.trim().lowercase()
            if (mutedKeywordsState.value.any { it.keyword.equals(clean, ignoreCase = true) }) {
                _events.tryEmit("\"$clean\" is already muted")
                return@launch
            }
            val result = repository.addMutedKeyword(clean)
            result.onSuccess {
                _events.tryEmit("Muted \"$clean\"")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not mute keyword")
            }
        }
    }

    fun removeMutedKeyword(keywordId: String, keyword: String) {
        viewModelScope.launch {
            val result = repository.removeMutedKeyword(keywordId)
            result.onSuccess {
                _events.tryEmit("Unmuted \"$keyword\"")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not remove keyword")
            }
        }
    }

    fun toggleCloseFriend(targetProfile: UserProfile) {
        viewModelScope.launch {
            val currentlyClose = targetProfile.uid in closeFriendIdsState.value
            val result = repository.toggleCloseFriend(targetProfile, currentlyClose)
            result.onSuccess { added ->
                _events.tryEmit(
                    if (added) "Added @${targetProfile.alias} to Close Friends"
                    else "Removed @${targetProfile.alias} from Close Friends"
                )
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not update Close Friends")
            }
        }
    }

    fun saveDraft(
        existingDraftId: String?,
        circle: HavenCircle,
        caption: String,
        imageBase64: String?,
        onSaved: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveDraft(existingDraftId, circle, caption, imageBase64)
            _isBusy.value = false
            result.onSuccess { id ->
                _events.tryEmit("Draft saved")
                onSaved(id)
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not save draft")
            }
        }
    }

    fun deleteDraft(draftId: String) {
        viewModelScope.launch {
            val result = repository.deleteDraft(draftId)
            result.onSuccess {
                _events.tryEmit("Draft deleted")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not delete draft")
            }
        }
    }

    fun publishStory(
        profile: UserProfile,
        noteText: String,
        imageBase64: String?,
        audience: StoryAudience,
        musicLabel: String? = null,
        stickerText: String? = null,
        onPublished: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createStory(
                authorProfile = profile,
                noteText = noteText,
                imageBase64 = imageBase64,
                audience = audience,
                closeFriendIds = closeFriendIdsState.value,
                musicLabel = musicLabel,
                stickerText = stickerText
            )
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("24h story shared")
                onPublished()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not share story")
            }
        }
    }

    fun deleteStory(storyId: String) {
        viewModelScope.launch {
            val result = repository.deleteStory(storyId)
            result.onSuccess {
                _events.tryEmit("Story removed")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not remove story")
            }
        }
    }

    fun saveStoryHighlight(title: String, story: StoryItem) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveStoryHighlight(title, story)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("Saved to \"$title\" highlight")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not save highlight")
            }
        }
    }

    fun deleteStoryHighlight(highlightId: String) {
        viewModelScope.launch {
            val result = repository.deleteStoryHighlight(highlightId)
            result.onSuccess {
                _events.tryEmit("Highlight removed")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not remove highlight")
            }
        }
    }

    fun sendDirectMessage(
        actorProfile: UserProfile,
        peerProfile: UserProfile?,
        body: String,
        conversationIdOverride: String? = null,
        audioBase64: String? = null,
        audioDurationSec: Int = 0,
        imageBase64: String? = null,
        locationLabel: String? = null,
        sharedPostId: String? = null,
        sharedPostAuthorAlias: String? = null,
        sharedPostPreview: String? = null,
        replyToCaption: String? = null,
        onSent: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.sendDirectMessage(
                actorProfile = actorProfile,
                peerProfile = peerProfile,
                rawBody = body,
                conversationIdOverride = conversationIdOverride,
                audioBase64 = audioBase64,
                audioDurationSec = audioDurationSec,
                imageBase64 = imageBase64,
                locationLabel = locationLabel,
                sharedPostId = sharedPostId,
                sharedPostAuthorAlias = sharedPostAuthorAlias,
                sharedPostPreview = sharedPostPreview,
                replyToCaption = replyToCaption
            )
            _isBusy.value = false
            result.onSuccess {
                onSent()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not send message")
            }
        }
    }

    fun deleteDirectMessage(conversationId: String, messageId: String) {
        viewModelScope.launch {
            val result = repository.deleteDirectMessage(conversationId, messageId)
            result.onSuccess {
                _events.tryEmit("Message unsent")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not unsend message")
            }
        }
    }

    fun createGroupConversation(
        actorProfile: UserProfile,
        members: List<UserProfile>,
        groupName: String,
        initialMessage: String,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createGroupConversation(actorProfile, members, groupName, initialMessage)
            _isBusy.value = false
            result.onSuccess { convId ->
                _events.tryEmit("Group conversation created")
                onCreated(convId)
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not create group conversation")
            }
        }
    }

    fun updateDisappearingTimer(conversationId: String, hours: Int) {
        viewModelScope.launch {
            val result = repository.updateDisappearingMessagesTimer(conversationId, hours)
            result.onSuccess {
                val label = when (hours) {
                    24 -> "24 hours"
                    168 -> "7 days"
                    else -> "Off"
                }
                _events.tryEmit("Disappearing messages: $label")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not update timer")
            }
        }
    }

    fun toggleMessageReaction(conversationId: String, message: DirectMessage, emoji: String) {
        viewModelScope.launch {
            val result = repository.toggleMessageReaction(conversationId, message, emoji)
            result.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not add reaction")
            }
        }
    }

    fun createCommunity(
        actorProfile: UserProfile,
        name: String,
        description: String,
        type: CommunityType,
        circle: HavenCircle,
        onCreated: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createCommunity(actorProfile, name, description, type, circle)
            _isBusy.value = false
            result.onSuccess { id ->
                _events.tryEmit("Created \"$name\"")
                onCreated(id)
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not create community")
            }
        }
    }

    fun toggleJoinCommunity(community: Community) {
        viewModelScope.launch {
            val result = repository.toggleJoinCommunity(community)
            result.onSuccess { joined ->
                _events.tryEmit(if (joined) "Joined ${community.name}" else "Left ${community.name}")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not update membership")
            }
        }
    }

    fun postCommunityUpdate(
        actorProfile: UserProfile,
        communityId: String,
        title: String?,
        body: String,
        isQuestion: Boolean = false,
        onPosted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.postCommunityUpdate(actorProfile, communityId, title, body, isQuestion)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("Update shared")
                onPosted()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not post update")
            }
        }
    }

    fun updateAccountProfileDetails(
        accountType: AccountType,
        categoryLabel: String,
        contactEmail: String,
        websiteUrl: String,
        locationCity: String,
        portfolioBio: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateAccountProfileDetails(
                accountType = accountType,
                categoryLabel = categoryLabel,
                contactEmail = contactEmail,
                websiteUrl = websiteUrl,
                locationCity = locationCity,
                portfolioBio = portfolioBio
            )
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("${accountType.label} studio settings saved")
                onDone()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not save studio details")
            }
        }
    }

    fun addCatalogItem(
        title: String,
        description: String,
        priceLabel: String,
        category: String,
        inStock: Boolean,
        imageBase64: String?,
        onAdded: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.addCatalogItem(title, description, priceLabel, category, inStock, imageBase64)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("Added \"$title\" to showcase catalog")
                onAdded()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not add catalog item")
            }
        }
    }

    fun deleteCatalogItem(itemId: String) {
        viewModelScope.launch {
            val result = repository.deleteCatalogItem(itemId)
            result.onSuccess {
                _events.tryEmit("Catalog item removed")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not remove catalog item")
            }
        }
    }

    fun exportPersonalDataJson(profile: UserProfile, onReady: (String) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.buildPersonalDataExportJson(profile)
            _isBusy.value = false
            result.onSuccess(onReady).onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not build data export")
            }
        }
    }

    fun generateAiPostIdea(topic: String, circle: HavenCircle, accountType: AccountType) {
        val clean = topic.trim()
        if (clean.length < 3) {
            _aiCoachState.value = UiState.Error("Enter a brief topic or mood (at least 3 characters).")
            return
        }
        viewModelScope.launch {
            _aiCoachState.value = UiState.Loading
            val res = aiRepository.generatePostCoachIdea(clean, circle, accountType)
            res.onSuccess { idea ->
                _aiCoachState.value = UiState.Success(idea)
                repository.logAiStudioUsage("Generated caption & hashtag idea for ${circle.label}")
            }.onFailure { err ->
                _aiCoachState.value = UiState.Error(err.localizedMessage ?: "AI assistant unavailable")
            }
        }
    }

    fun analyzePhotoWithAi(imageBase64: String, circle: HavenCircle) {
        val bmp = ImageUtils.decodeBase64ToBitmap(imageBase64)
        if (bmp == null) {
            _aiCoachState.value = UiState.Error("Could not read photo for AI analysis.")
            return
        }
        viewModelScope.launch {
            _aiCoachState.value = UiState.Loading
            val res = aiRepository.analyzePhotoForPost(bmp, circle)
            res.onSuccess { idea ->
                _aiCoachState.value = UiState.Success(idea)
                repository.logAiStudioUsage("Analyzed photo with AI assistant")
            }.onFailure { err ->
                _aiCoachState.value = UiState.Error(err.localizedMessage ?: "AI photo analysis failed")
            }
        }
    }

    fun generateAiCreatorStrategy(profile: UserProfile) {
        viewModelScope.launch {
            _aiStrategyState.value = UiState.Loading
            val posts = (myPostsState.value as? UiState.Success)?.data ?: emptyList()
            val stats = myStatsState.value
            val followersCount = myFollowersState.value.size
            val res = aiRepository.analyzeCreatorStrategy(profile, posts, stats, followersCount)
            res.onSuccess { brief ->
                _aiStrategyState.value = UiState.Success(brief)
                repository.logAiStudioUsage("Generated AI creator & audience strategy")
            }.onFailure { err ->
                _aiStrategyState.value = UiState.Error(err.localizedMessage ?: "AI strategy unavailable")
            }
        }
    }

    fun draftAiBusinessReply(profile: UserProfile, customerInquiry: String) {
        val clean = customerInquiry.trim()
        if (clean.length < 4) {
            _aiBusinessReplyState.value = UiState.Error("Paste or type a customer inquiry first.")
            return
        }
        viewModelScope.launch {
            _aiBusinessReplyState.value = UiState.Loading
            val res = aiRepository.draftBusinessReply(profile, clean)
            res.onSuccess { reply ->
                _aiBusinessReplyState.value = UiState.Success(reply)
                repository.logAiStudioUsage("Drafted AI customer care reply")
            }.onFailure { err ->
                _aiBusinessReplyState.value = UiState.Error(err.localizedMessage ?: "Could not draft reply")
            }
        }
    }

    fun checkCaptionSafetyWithAi(caption: String) {
        val clean = caption.trim()
        if (clean.length < 3) {
            _aiSafetyState.value = UiState.Error("Write at least a few words to check tone and safety.")
            return
        }
        viewModelScope.launch {
            _aiSafetyState.value = UiState.Loading
            val res = aiRepository.checkCaptionSafety(clean)
            res.onSuccess { summary ->
                _aiSafetyState.value = UiState.Success(summary)
                repository.logAiStudioUsage("Checked post tone & safety with AI")
            }.onFailure { err ->
                _aiSafetyState.value = UiState.Error(err.localizedMessage ?: "Safety check failed")
            }
        }
    }

    fun generatePhotoAltTextWithAi(imageBase64: String) {
        val bmp = ImageUtils.decodeBase64ToBitmap(imageBase64)
        if (bmp == null) {
            _aiAltTextState.value = UiState.Error("Could not read photo for Alt-Text.")
            return
        }
        viewModelScope.launch {
            _aiAltTextState.value = UiState.Loading
            val res = aiRepository.generatePhotoAltText(bmp)
            res.onSuccess { altText ->
                _aiAltTextState.value = UiState.Success(altText)
                repository.logAiStudioUsage("Generated accessible Alt-Text for photo")
            }.onFailure { err ->
                _aiAltTextState.value = UiState.Error(err.localizedMessage ?: "Alt-Text generation failed")
            }
        }
    }

    fun summarizeThreadWithAi(post: Post, comments: List<PostComment>) {
        viewModelScope.launch {
            _aiThreadBriefState.value = UiState.Loading
            val res = aiRepository.summarizeThreadAndSuggestReplies(post, comments)
            res.onSuccess { brief ->
                _aiThreadBriefState.value = UiState.Success(brief)
                repository.logAiStudioUsage("Summarized thread & suggested replies")
            }.onFailure { err ->
                _aiThreadBriefState.value = UiState.Error(err.localizedMessage ?: "Thread summary unavailable")
            }
        }
    }

    fun suggestDmRepliesWithAi(peerAlias: String, recentMessages: List<DirectMessage>) {
        viewModelScope.launch {
            _aiDmRepliesState.value = UiState.Loading
            val res = aiRepository.suggestDmReplies(peerAlias, recentMessages, currentUserId)
            res.onSuccess { suggestions ->
                _aiDmRepliesState.value = UiState.Success(suggestions)
            }.onFailure { err ->
                _aiDmRepliesState.value = UiState.Error(err.localizedMessage ?: "Reply suggestions unavailable")
            }
        }
    }

    fun clearAltTextState() {
        _aiAltTextState.value = UiState.Success(null)
    }

    fun clearThreadAiState() {
        _aiThreadBriefState.value = UiState.Success(null)
    }

    fun clearDmAiState() {
        _aiDmRepliesState.value = UiState.Success(emptyList())
    }

    fun clearAiStates() {
        _aiCoachState.value = UiState.Success(null)
        _aiStrategyState.value = UiState.Success(null)
        _aiBusinessReplyState.value = UiState.Success(null)
        _aiSafetyState.value = UiState.Success(null)
        _aiAltTextState.value = UiState.Success(null)
    }

    fun followOrRequest(actorProfile: UserProfile, targetProfile: UserProfile) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.followOrRequestUser(actorProfile, targetProfile)
            _isBusy.value = false
            result.onSuccess { relation ->
                val msg = when (relation) {
                    FollowRelationState.REQUESTED -> "Follow request sent to @${targetProfile.alias}"
                    FollowRelationState.FOLLOWING -> "Following @${targetProfile.alias}"
                    FollowRelationState.NOT_FOLLOWING -> ""
                }
                if (msg.isNotEmpty()) _events.tryEmit(msg)
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not update follow status")
            }
        }
    }

    fun unfollowUser(targetUid: String, targetAlias: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.unfollowUser(targetUid)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("Unfollowed @$targetAlias")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not unfollow")
            }
        }
    }

    fun cancelFollowRequest(targetUid: String, targetAlias: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.cancelFollowRequest(targetUid)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("Cancelled request to @$targetAlias")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not cancel request")
            }
        }
    }

    fun acceptFollowRequest(actorProfile: UserProfile, requester: FollowRequest) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.acceptFollowRequest(actorProfile, requester)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("@${requester.alias} is now following you")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not accept request")
            }
        }
    }

    fun declineFollowRequest(requesterUid: String) {
        viewModelScope.launch {
            val result = repository.declineFollowRequest(requesterUid)
            result.onSuccess {
                _events.tryEmit("Follow request declined")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not decline request")
            }
        }
    }

    fun removeFollower(followerUid: String, followerAlias: String) {
        viewModelScope.launch {
            val result = repository.removeFollower(followerUid)
            result.onSuccess {
                _events.tryEmit("Removed @$followerAlias from followers")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not remove follower")
            }
        }
    }

    fun deleteActivityLogEntry(entryId: String) {
        viewModelScope.launch {
            val result = repository.deleteActivityLogEntry(entryId)
            result.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not delete entry")
            }
        }
    }

    fun clearActivityLog() {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.clearActivityLog()
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("Activity log cleared")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not clear activity log")
            }
        }
    }

    fun resolveAliasAndOpenProfile(rawAlias: String, onResolved: (String) -> Unit) {
        val clean = rawAlias.trim().lowercase().removePrefix("@")
        val cached = discoverableProfilesState.value.firstOrNull { it.alias.equals(clean, ignoreCase = true) }
        if (cached != null) {
            onResolved(cached.uid)
            return
        }
        viewModelScope.launch {
            val result = repository.resolveUserIdByAlias(clean)
            result.onSuccess { uid ->
                if (uid != null) {
                    onResolved(uid)
                } else {
                    _events.tryEmit("Couldn't find @$clean")
                }
            }.onFailure {
                _events.tryEmit("Couldn't open @$clean's profile")
            }
        }
    }

    fun loadPersonalDataSummary(profile: UserProfile, onLoaded: (PersonalDataSummary) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.fetchPersonalDataSummary(profile)
            _isBusy.value = false
            result.onSuccess(onLoaded).onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not load data summary")
            }
        }
    }

    fun deleteAllDataAndSignOut(alias: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deleteAllUserData(alias)
            _isBusy.value = false
            result.onSuccess {
                onDeleted()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Failed to delete account data")
            }
        }
    }

    private fun <T> Flow<T>.asUiState(fallbackError: String): Flow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackError, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: fallbackError))
            }

    private fun isPureCancellation(error: Throwable): Boolean {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        return firestoreError == null && error is CancellationException
    }

    private fun containsMutedKeyword(text: String, keywords: List<String>): Boolean {
        if (text.isBlank() || keywords.isEmpty()) return false
        val lowered = text.lowercase()
        return keywords.any { kw -> lowered.contains(kw) }
    }

    private companion object {
        const val TAG = "HavenViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
