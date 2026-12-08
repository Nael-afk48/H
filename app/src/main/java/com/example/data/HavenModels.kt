package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

enum class HavenCircle(val label: String) {
    DAILY_CALM("Daily Calm"),
    PHOTOGRAPHY("Photography"),
    BOOKS_MUSIC("Books & Music"),
    MAKERS("Makers"),
    OUTDOORS("Outdoors");

    companion object {
        fun fromRaw(raw: String): HavenCircle =
            entries.firstOrNull { it.name == raw } ?: DAILY_CALM
    }
}

enum class AccountType(val label: String, val subtitle: String) {
    PERSONAL("Personal", "Quiet chronological profile for daily moments"),
    CREATOR("Creator", "Portfolio, AI studio, analytics & broadcast channel"),
    BUSINESS("Business", "Product showcase catalog, contact links & customer assistant"),
    ORGANIZATION("Organization", "Community hub, broadcast updates & inquiry desk");

    companion object {
        fun fromRaw(raw: String?): AccountType =
            entries.firstOrNull { it.name == raw } ?: PERSONAL
    }
}

enum class CommunityType(val label: String) {
    GROUP("Community Group"),
    BROADCAST_CHANNEL("Broadcast Channel");

    companion object {
        fun fromRaw(raw: String?): CommunityType =
            entries.firstOrNull { it.name == raw } ?: GROUP
    }
}

enum class TagPermission(val label: String, val subtitle: String) {
    EVERYONE("Everyone", "Anyone on haven can mention your @alias"),
    CIRCLES("My Circles", "Only people sharing active circle threads"),
    NOBODY("No One", "Disable @alias tagging across posts and replies");

    companion object {
        fun fromRaw(raw: String): TagPermission =
            entries.firstOrNull { it.name == raw } ?: EVERYONE
    }
}

enum class AlertType {
    REACTION,
    COMMENT,
    MENTION,
    FOLLOW,
    FOLLOW_REQUEST,
    FOLLOW_ACCEPTED,
    REPOST,
    COLLAB,
    COMMUNITY;

    companion object {
        fun fromRaw(raw: String): AlertType =
            entries.firstOrNull { it.name == raw } ?: REACTION
    }
}

enum class AutoArchivePolicy(val label: String, val days: Int?) {
    OFF("Off", null),
    DAYS_7("7 days", 7),
    DAYS_30("30 days", 30),
    DAYS_90("90 days", 90);

    companion object {
        fun fromRaw(raw: String?): AutoArchivePolicy =
            entries.firstOrNull { it.name == raw } ?: OFF
    }
}

enum class StoryAudience(val label: String) {
    PUBLIC("All Circles"),
    CLOSE_FRIENDS("Close Friends");

    companion object {
        fun fromRaw(raw: String?): StoryAudience =
            entries.firstOrNull { it.name == raw } ?: PUBLIC
    }
}

enum class PostMediaType(val label: String) {
    PHOTO("Photo"),
    CAROUSEL("Carousel"),
    CLIP("Reel");

    companion object {
        fun fromRaw(raw: String?): PostMediaType =
            entries.firstOrNull { it.name == raw } ?: PHOTO
    }
}

enum class ActivityActionType(val label: String) {
    POST_CREATED("Moment shared"),
    POST_SCHEDULED("Moment scheduled"),
    POST_LIKED("Reaction"),
    POST_SAVED("Bookmark"),
    POST_ARCHIVED("Archive"),
    POST_PINNED("Pinned"),
    POST_REPOSTED("Repost"),
    POLL_VOTED("Poll vote"),
    COLLECTION_CREATED("Collection"),
    COMMUNITY_JOINED("Community"),
    AI_STUDIO_USED("AI Studio"),
    DATA_EXPORTED("Data export"),
    CATALOG_UPDATED("Catalog"),
    VOICE_NOTE_SENT("Voice note"),
    COMMENT_ADDED("Reply"),
    MENTION_SENT("Mention"),
    FOLLOWED_USER("Following"),
    FOLLOW_REQUEST_SENT("Follow request"),
    FOLLOW_REQUEST_ACCEPTED("Request accepted"),
    USER_BLOCKED("Safety block"),
    USER_REPORTED("Report filed"),
    PRIVACY_UPDATED("Privacy updated"),
    KEYWORD_MUTED("Keyword muted"),
    STORY_SHARED("Story shared"),
    HIGHLIGHT_SAVED("Highlight"),
    REEL_CREATED("Reel"),
    MESSAGE_SENT("Direct message");

    companion object {
        fun fromRaw(raw: String): ActivityActionType =
            entries.firstOrNull { it.name == raw } ?: POST_CREATED
    }
}

enum class FollowRelationState {
    NOT_FOLLOWING,
    FOLLOWING,
    REQUESTED
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val uid: String = "",
    val alias: String = "",
    val displayName: String = "",
    val bio: String = "",
    val avatarBase64: String? = null,
    val profileHidden: Boolean = false,
    val privateAccount: Boolean = false,
    val autoArchivePolicy: String = AutoArchivePolicy.OFF.name,
    val tagPermission: String = TagPermission.EVERYONE.name,
    val accountType: String = AccountType.PERSONAL.name,
    val categoryLabel: String = "",
    val contactEmail: String = "",
    val websiteUrl: String = "",
    val locationCity: String = "",
    val portfolioBio: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedAccountType(): AccountType = AccountType.fromRaw(accountType)
}

@Keep
@IgnoreExtraProperties
data class CatalogItem(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val title: String = "",
    val description: String = "",
    val priceLabel: String = "",
    val category: String = "",
    val inStock: Boolean = true,
    val imageBase64: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Post(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorAlias: String = "",
    val authorAvatarBase64: String? = null,
    val authorHidden: Boolean = false,
    val circle: String = HavenCircle.DAILY_CALM.name,
    val caption: String = "",
    val imageBase64: String? = null,
    val imagesBase64: List<String> = emptyList(),
    val locationLabel: String? = null,
    val pollQuestion: String? = null,
    val pollOptions: List<String> = emptyList(),
    val pollVotes: Map<String, Long> = emptyMap(),
    val repostedPostId: String? = null,
    val repostedAuthorAlias: String? = null,
    val repostedCaption: String? = null,
    val collaboratorUid: String? = null,
    val collaboratorAlias: String? = null,
    val sponsoredLabel: String? = null,
    val commentsDisabled: Boolean = false,
    val communityId: String? = null,
    val communityName: String? = null,
    val productTagTitle: String? = null,
    val productTagPrice: String? = null,
    val mediaType: String = PostMediaType.PHOTO.name,
    val musicLabel: String? = null,
    val audioBase64: String? = null,
    val audioDurationSec: Int = 0,
    val archived: Boolean = false,
    val pinned: Boolean = false,
    val reactionCount: Long = 0L,
    val commentCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedCircle(): HavenCircle = HavenCircle.fromRaw(circle)

    fun parsedMediaType(): PostMediaType = PostMediaType.fromRaw(mediaType)

    fun isClip(): Boolean = parsedMediaType() == PostMediaType.CLIP

    fun allImages(): List<String> =
        imagesBase64.filter { it.isNotBlank() }.ifEmpty {
            listOfNotNull(imageBase64?.takeIf { it.isNotBlank() })
        }

    fun hasPoll(): Boolean = pollOptions.size >= 2 && !pollQuestion.isNullOrBlank()

    fun totalPollVotes(): Long = pollOptions.indices.sumOf { idx -> pollVotes[idx.toString()] ?: 0L }

    fun previewText(): String =
        caption.trim().take(80).ifBlank {
            repostedCaption?.trim()?.take(80)?.ifBlank { "Shared a moment" }
                ?: if (isClip()) "Shared a calm Reel" else "Shared a photo"
        }

    @Suppress("UNCHECKED_CAST")
    fun toCreateMap(): Map<String, Any> = buildMap<String, Any?> {
        put("authorId", authorId)
        put("authorAlias", authorAlias)
        put("authorAvatarBase64", authorAvatarBase64)
        put("authorHidden", authorHidden)
        put("circle", circle)
        put("caption", caption)
        put("imageBase64", imageBase64)
        if (imagesBase64.isNotEmpty()) put("imagesBase64", imagesBase64.take(4))
        put("locationLabel", locationLabel?.takeIf { it.isNotBlank() })
        if (pollOptions.size >= 2 && !pollQuestion.isNullOrBlank()) {
            put("pollQuestion", pollQuestion.take(140))
            put("pollOptions", pollOptions.take(4))
            put("pollVotes", pollOptions.indices.associate { it.toString() to 0L })
        }
        put("repostedPostId", repostedPostId?.takeIf { it.isNotBlank() })
        put("repostedAuthorAlias", repostedAuthorAlias?.takeIf { it.isNotBlank() })
        put("repostedCaption", repostedCaption?.takeIf { it.isNotBlank() })
        put("collaboratorUid", collaboratorUid?.takeIf { it.isNotBlank() })
        put("collaboratorAlias", collaboratorAlias?.takeIf { it.isNotBlank() })
        put("sponsoredLabel", sponsoredLabel?.takeIf { it.isNotBlank() })
        if (commentsDisabled) put("commentsDisabled", true)
        put("communityId", communityId?.takeIf { it.isNotBlank() })
        put("communityName", communityName?.takeIf { it.isNotBlank() })
        put("productTagTitle", productTagTitle?.takeIf { it.isNotBlank() })
        put("productTagPrice", productTagPrice?.takeIf { it.isNotBlank() })
        put("mediaType", mediaType)
        put("musicLabel", musicLabel?.trim()?.take(80)?.takeIf { it.isNotEmpty() })
        put("audioBase64", audioBase64?.takeIf { it.isNotBlank() && it.length <= 220_000 })
        if (!audioBase64.isNullOrBlank() && audioDurationSec in 1..60) {
            put("audioDurationSec", audioDurationSec)
        }
        put("archived", archived)
        put("pinned", pinned)
        put("reactionCount", 0L)
        put("commentCount", 0L)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class PollVote(
    @DocumentId val id: String = "",
    val uid: String = "",
    val optionIndex: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val postAuthorId: String = "",
    val postHidden: Boolean = false,
    val authorId: String = "",
    val authorAlias: String = "",
    val authorAvatarBase64: String? = null,
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserAlert(
    @DocumentId val id: String = "",
    val recipientUid: String = "",
    val actorUid: String = "",
    val actorAlias: String = "",
    val type: String = AlertType.REACTION.name,
    val postId: String = "",
    val postPreview: String = "",
    val commentPreview: String? = null,
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BlockedUser(
    @DocumentId val id: String = "",
    val blockedUid: String = "",
    val blockedAlias: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MutedKeyword(
    @DocumentId val id: String = "",
    val keyword: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloseFriend(
    @DocumentId val id: String = "",
    val uid: String = "",
    val alias: String = "",
    val displayName: String = "",
    val avatarBase64: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostDraft(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val circle: String = HavenCircle.DAILY_CALM.name,
    val caption: String = "",
    val imageBase64: String? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedCircle(): HavenCircle = HavenCircle.fromRaw(circle)
}

@Keep
@IgnoreExtraProperties
data class StoryItem(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorAlias: String = "",
    val authorAvatarBase64: String? = null,
    val authorHidden: Boolean = false,
    val noteText: String = "",
    val imageBase64: String? = null,
    val musicLabel: String? = null,
    val stickerText: String? = null,
    val audience: String = StoryAudience.PUBLIC.name,
    val allowedViewerIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    val expiresAt: Timestamp? = null
) {
    fun parsedAudience(): StoryAudience = StoryAudience.fromRaw(audience)
    fun isExpired(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val exp = expiresAt?.toDate()?.time ?: return false
        return exp <= nowMillis
    }
}

@Keep
@IgnoreExtraProperties
data class StoryHighlight(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val title: String = "",
    val noteText: String = "",
    val coverImageBase64: String? = null,
    val musicLabel: String? = null,
    val stickerText: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Community(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val type: String = CommunityType.GROUP.name,
    val circle: String = HavenCircle.DAILY_CALM.name,
    val ownerId: String = "",
    val ownerAlias: String = "",
    val memberIds: List<String> = emptyList(),
    val memberCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedType(): CommunityType = CommunityType.fromRaw(type)
    fun parsedCircle(): HavenCircle = HavenCircle.fromRaw(circle)
}

@Keep
@IgnoreExtraProperties
data class CommunityUpdate(
    @DocumentId val id: String = "",
    val communityId: String = "",
    val authorId: String = "",
    val authorAlias: String = "",
    val title: String? = null,
    val body: String = "",
    @get:PropertyName("isQuestion")
    @field:PropertyName("isQuestion")
    val isQuestion: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Conversation(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val participantAliases: Map<String, String> = emptyMap(),
    val participantAvatars: Map<String, String> = emptyMap(),
    @get:PropertyName("isGroup")
    @field:PropertyName("isGroup")
    val isGroup: Boolean = false,
    val groupName: String = "",
    val disappearingHours: Int = 0,
    val lastMessageText: String = "",
    val lastMessageSenderId: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun peerUid(currentUid: String): String =
        participantIds.firstOrNull { it != currentUid } ?: currentUid

    fun peerAlias(currentUid: String): String =
        if (isGroup) {
            groupName.ifBlank {
                participantAliases.filterKeys { it != currentUid }.values.take(3).joinToString(", ").ifBlank { "Group chat" }
            }
        } else {
            participantAliases[peerUid(currentUid)] ?: "member"
        }

    fun peerAvatar(currentUid: String): String? =
        if (isGroup) null else participantAvatars[peerUid(currentUid)]
}

@Keep
@IgnoreExtraProperties
data class DirectMessage(
    @DocumentId val id: String = "",
    val conversationId: String = "",
    val participantIds: List<String> = emptyList(),
    val senderId: String = "",
    val senderAlias: String = "",
    val body: String = "",
    val audioBase64: String? = null,
    val audioDurationSec: Int = 0,
    val imageBase64: String? = null,
    val locationLabel: String? = null,
    val sharedPostId: String? = null,
    val sharedPostAuthorAlias: String? = null,
    val sharedPostPreview: String? = null,
    val replyToCaption: String? = null,
    val reactions: Map<String, String> = emptyMap(),
    val expiresAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun isExpired(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val exp = expiresAt?.toDate()?.time ?: return false
        return exp <= nowMillis
    }
}

@Keep
@IgnoreExtraProperties
data class FollowConnection(
    @DocumentId val id: String = "",
    val uid: String = "",
    val alias: String = "",
    val displayName: String = "",
    val avatarBase64: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FollowRequest(
    @DocumentId val id: String = "",
    val uid: String = "",
    val alias: String = "",
    val displayName: String = "",
    val avatarBase64: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ActivityLogEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val actionType: String = ActivityActionType.POST_CREATED.name,
    val summary: String = "",
    val targetId: String = "",
    val targetAlias: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun parsedType(): ActivityActionType = ActivityActionType.fromRaw(actionType)
}

@Keep
@IgnoreExtraProperties
data class PostReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetPostId: String = "",
    val targetAuthorId: String = "",
    val reason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedCollection(
    @DocumentId val id: String = "",
    val name: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedPost(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorAlias: String = "",
    val circle: String = HavenCircle.DAILY_CALM.name,
    val captionPreview: String = "",
    val collectionId: String? = null,
    val collectionName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ScheduledPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorAlias: String = "",
    val authorAvatarBase64: String? = null,
    val authorHidden: Boolean = false,
    val circle: String = HavenCircle.DAILY_CALM.name,
    val caption: String = "",
    val imageBase64: String? = null,
    val scheduledFor: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun parsedCircle(): HavenCircle = HavenCircle.fromRaw(circle)
}

data class ProfileStats(
    val totalMoments: Int = 0,
    val totalReactions: Int = 0,
    val totalReplies: Int = 0,
    val totalSaved: Int = 0,
    val scheduledCount: Int = 0,
    val circleBreakdown: List<Pair<HavenCircle, Int>> = emptyList()
)

data class PersonalDataSummary(
    val alias: String,
    val email: String,
    val bio: String,
    val postCount: Int,
    val blockedCount: Int,
    val profileHidden: Boolean,
    val tagPermission: TagPermission
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
