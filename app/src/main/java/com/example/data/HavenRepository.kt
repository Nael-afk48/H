package com.example.data

import android.content.Context
import com.example.R
import com.example.util.MentionUtils
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date

class HavenRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing haven.")

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "profiles/$userId"
        emitAll(
            db.collection("profiles").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeDiscoverableProfiles(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "profiles"
        emitAll(
            db.collection("profiles")
                .whereEqualTo("profileHidden", false)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.alias }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePublicFeed(): Flow<List<Post>> = flow {
        val uid = requireUserId()
        val path = "posts"
        emitAll(
            db.collection("posts")
                .whereEqualTo("authorHidden", false)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<Post> { it.createdAt ?: Timestamp(0, 0) }
                                .thenByDescending { it.id }
                        )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun fetchPublicFeedFromServer(): Result<List<Post>> {
        val path = "posts"
        return try {
            requireUserId()
            val snapshot = db.collection("posts")
                .whereEqualTo("authorHidden", false)
                .limit(100)
                .get(Source.SERVER)
                .await()
            val posts = snapshot.toObjects(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedWith(
                    compareByDescending<Post> { it.createdAt ?: Timestamp(0, 0) }
                        .thenByDescending { it.id }
                )
            Result.success(posts)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    fun observeUserPosts(targetUserId: String, includeHidden: Boolean): Flow<List<Post>> = flow {
        val uid = requireUserId()
        require(targetUserId.isNotBlank()) { "Target user ID must not be blank" }
        val path = "posts"
        val query = if (includeHidden && targetUserId == uid) {
            db.collection("posts").whereEqualTo("authorId", targetUserId)
        } else {
            db.collection("posts")
                .whereEqualTo("authorId", targetUserId)
                .whereEqualTo("authorHidden", false)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<Post> { it.createdAt ?: Timestamp(0, 0) }
                                .thenByDescending { it.id }
                        )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePost(postId: String): Flow<Post?> = flow {
        val uid = requireUserId()
        require(postId.isNotBlank()) { "Post ID must not be blank" }
        val path = "posts/$postId"
        emitAll(
            db.collection("posts").document(postId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeComments(postId: String, postAuthorId: String, isPostHidden: Boolean): Flow<List<PostComment>> = flow {
        val uid = requireUserId()
        require(postId.isNotBlank()) { "Post ID must not be blank" }
        val path = "posts/$postId/comments"
        val query = if (isPostHidden && postAuthorId == uid) {
            db.collection("posts").document(postId).collection("comments")
                .whereEqualTo("postAuthorId", uid)
        } else {
            db.collection("posts").document(postId).collection("comments")
                .whereEqualTo("postHidden", false)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PostComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLikedPostIds(userId: String): Flow<Set<String>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user likedPosts listener" }
        val path = "users/$uid/likedPosts"
        emitAll(
            db.collection("users").document(uid).collection("likedPosts")
                .snapshots()
                .map { snapshot -> snapshot.documents.map { it.id }.toSet() }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBlockedUsers(userId: String): Flow<List<BlockedUser>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user blocks listener" }
        val path = "users/$uid/blocks"
        emitAll(
            db.collection("users").document(uid).collection("blocks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BlockedUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSavedCollections(userId: String): Flow<List<SavedCollection>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user savedCollections listener" }
        val path = "users/$uid/savedCollections"
        emitAll(
            db.collection("users").document(uid).collection("savedCollections")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavedCollection::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSavedPosts(userId: String): Flow<List<SavedPost>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user savedPosts listener" }
        val path = "users/$uid/savedPosts"
        emitAll(
            db.collection("users").document(uid).collection("savedPosts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavedPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCommunities(): Flow<List<Community>> = flow {
        val uid = requireUserId()
        val path = "communities"
        emitAll(
            db.collection("communities")
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Community::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.memberCount }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCommunityUpdates(communityId: String): Flow<List<CommunityUpdate>> = flow {
        val uid = requireUserId()
        require(communityId.isNotBlank()) { "Community ID required" }
        val path = "communities/$communityId/updates"
        emitAll(
            db.collection("communities").document(communityId).collection("updates")
                .limit(150)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CommunityUpdate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCatalog(ownerUid: String): Flow<List<CatalogItem>> = flow {
        val uid = requireUserId()
        require(ownerUid.isNotBlank()) { "Owner UID required" }
        val path = "profiles/$ownerUid/catalog"
        emitAll(
            db.collection("profiles").document(ownerUid).collection("catalog")
                .limit(60)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CatalogItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserPollVote(postId: String, userId: String): Flow<Int?> = flow {
        val uid = requireUserId()
        require(postId.isNotBlank()) { "Post ID required" }
        val path = "posts/$postId/pollVotes/$userId"
        emitAll(
            db.collection("posts").document(postId).collection("pollVotes").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else (snapshot.getLong("optionIndex"))?.toInt()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeScheduledPosts(userId: String): Flow<List<ScheduledPost>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user scheduledPosts listener" }
        val path = "users/$uid/scheduledPosts"
        emitAll(
            db.collection("users").document(uid).collection("scheduledPosts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ScheduledPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.scheduledFor ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserReports(userId: String): Flow<List<PostReport>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user reports listener" }
        val path = "reports"
        emitAll(
            db.collection("reports")
                .whereEqualTo("reporterId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PostReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAlerts(userId: String): Flow<List<UserAlert>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user alerts listener" }
        val path = "users/$uid/alerts"
        emitAll(
            db.collection("users").document(uid).collection("alerts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserAlert::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeFollowers(userId: String): Flow<List<FollowConnection>> = flow {
        val uid = requireUserId()
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/followers"
        emitAll(
            db.collection("users").document(userId).collection("followers")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FollowConnection::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeFollowing(userId: String): Flow<List<FollowConnection>> = flow {
        val uid = requireUserId()
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/following"
        emitAll(
            db.collection("users").document(userId).collection("following")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FollowConnection::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeIncomingFollowRequests(userId: String): Flow<List<FollowRequest>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user followRequests listener" }
        val path = "users/$uid/followRequests"
        emitAll(
            db.collection("users").document(uid).collection("followRequests")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FollowRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeOutgoingFollowRequests(userId: String): Flow<List<FollowRequest>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user outgoingFollowRequests listener" }
        val path = "users/$uid/outgoingFollowRequests"
        emitAll(
            db.collection("users").document(uid).collection("outgoingFollowRequests")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FollowRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeActivityLog(userId: String): Flow<List<ActivityLogEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user activityLog listener" }
        val path = "users/$uid/activityLog"
        emitAll(
            db.collection("users").document(uid).collection("activityLog")
                .limit(150)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ActivityLogEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMutedKeywords(userId: String): Flow<List<MutedKeyword>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user mutedKeywords listener" }
        val path = "users/$uid/mutedKeywords"
        emitAll(
            db.collection("users").document(uid).collection("mutedKeywords")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MutedKeyword::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCloseFriends(userId: String): Flow<List<CloseFriend>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user closeFriends listener" }
        val path = "users/$uid/closeFriends"
        emitAll(
            db.collection("users").document(uid).collection("closeFriends")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloseFriend::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.alias }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeHighlights(targetUserId: String): Flow<List<StoryHighlight>> = flow {
        val uid = requireUserId()
        require(targetUserId.isNotBlank()) { "User ID required" }
        val path = "profiles/$targetUserId/highlights"
        emitAll(
            db.collection("profiles").document(targetUserId).collection("highlights")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(StoryHighlight::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeDrafts(userId: String): Flow<List<PostDraft>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user drafts listener" }
        val path = "users/$uid/drafts"
        emitAll(
            db.collection("users").document(uid).collection("drafts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PostDraft::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeVisibleStories(userId: String): Flow<List<StoryItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user stories listener" }
        val path = "stories"
        val publicFlow = db.collection("stories")
            .whereEqualTo("authorHidden", false)
            .whereEqualTo("audience", StoryAudience.PUBLIC.name)
            .limit(80)
            .snapshots()
            .map { it.toObjects(StoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        val closeFriendsFlow = db.collection("stories")
            .whereEqualTo("authorHidden", false)
            .whereArrayContains("allowedViewerIds", uid)
            .limit(80)
            .snapshots()
            .map { it.toObjects(StoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        val ownFlow = db.collection("stories")
            .whereEqualTo("authorId", uid)
            .limit(40)
            .snapshots()
            .map { it.toObjects(StoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

        emitAll(
            combine(publicFlow, closeFriendsFlow, ownFlow) { pub, cf, own ->
                val now = System.currentTimeMillis()
                (own + cf + pub)
                    .distinctBy { it.id }
                    .filter { !it.isExpired(now) }
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }.catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val toLog = firestoreError ?: (error as? Exception)
                if (toLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(toLog, OperationType.LIST, path)
                }
                throw error
            }
        )
    }

    fun observeConversations(userId: String): Flow<List<Conversation>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user conversations listener" }
        val path = "conversations"
        emitAll(
            db.collection("conversations")
                .whereArrayContains("participantIds", uid)
                .limit(80)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Conversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMessages(conversationId: String): Flow<List<DirectMessage>> = flow {
        val uid = requireUserId()
        require(conversationId.isNotBlank()) { "Conversation ID required" }
        val path = "conversations/$conversationId/messages"
        emitAll(
            db.collection("conversations")
                .document(conversationId)
                .collection("messages")
                .whereArrayContains("participantIds", uid)
                .limit(200)
                .snapshots()
                .map { snapshot ->
                    val now = System.currentTimeMillis()
                    snapshot.toObjects(DirectMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { !it.isExpired(now) }
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun checkAliasAvailable(rawAlias: String): Result<Boolean> {
        val alias = rawAlias.trim().lowercase()
        val path = "aliases/$alias"
        return try {
            requireUserId()
            require(isValidAliasFormat(alias)) { "Alias must be 3–20 lowercase letters, numbers, or underscores." }
            val doc = db.collection("aliases").document(alias).get().await()
            Result.success(!doc.exists())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun createInitialProfile(
        rawAlias: String,
        displayName: String,
        email: String,
        bio: String = ""
    ): Result<Unit> {
        val alias = rawAlias.trim().lowercase()
        var path = "profiles"
        return try {
            val uid = requireUserId()
            require(isValidAliasFormat(alias)) { "Alias must be 3–20 lowercase letters, numbers, or underscores." }
            val cleanBio = bio.trim().take(120)
            val cleanDisplayName = displayName.trim().ifBlank { alias }.take(60)
            val cleanEmail = email.trim().take(200)

            val aliasDoc = db.collection("aliases").document(alias).get().await()
            if (aliasDoc.exists() && aliasDoc.getString("uid") != uid) {
                return Result.failure(IllegalStateException("That @alias is already taken. Try another one."))
            }

            path = "profiles/$uid"
            val batch = db.batch()
            if (!aliasDoc.exists()) {
                batch.set(
                    db.collection("aliases").document(alias),
                    mapOf(
                        "uid" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.set(
                db.collection("users").document(uid),
                mapOf(
                    "uid" to uid,
                    "email" to cleanEmail,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("profiles").document(uid),
                mapOf(
                    "uid" to uid,
                    "alias" to alias,
                    "displayName" to cleanDisplayName,
                    "bio" to cleanBio,
                    "profileHidden" to false,
                    "privateAccount" to false,
                    "autoArchivePolicy" to AutoArchivePolicy.OFF.name,
                    "tagPermission" to TagPermission.EVERYONE.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(bio: String, avatarBase64: String?): Result<Unit> {
        var path = "profiles"
        return try {
            val uid = requireUserId()
            path = "profiles/$uid"
            val cleanBio = bio.trim().take(120)
            val updates = mutableMapOf<String, Any>(
                "bio" to cleanBio,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (avatarBase64 != null) {
                require(avatarBase64.length <= 120_000) { "Avatar image is too large." }
                updates["avatarBase64"] = avatarBase64
            }
            db.collection("profiles").document(uid).update(updates).await()

            if (avatarBase64 != null) {
                val ownPosts = db.collection("posts").whereEqualTo("authorId", uid).get().await()
                if (!ownPosts.isEmpty) {
                    val batch = db.batch()
                    ownPosts.documents.forEach { doc ->
                        batch.update(
                            doc.reference,
                            mapOf(
                                "authorAvatarBase64" to avatarBase64,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    batch.commit().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun schedulePost(
        authorProfile: UserProfile,
        circle: HavenCircle,
        caption: String,
        imageBase64: String?,
        scheduledForMillis: Long
    ): Result<String> {
        var path = "users/scheduledPosts"
        return try {
            val uid = requireUserId()
            check(authorProfile.uid == uid) { "Profile mismatch" }
            val cleanCaption = caption.trim().take(280)
            require(cleanCaption.isNotEmpty() || !imageBase64.isNullOrBlank()) {
                "Add a photo or a brief note before scheduling."
            }
            if (imageBase64 != null) {
                require(imageBase64.length <= 400_000) { "Photo is too large to schedule." }
            }
            val scheduledRef = db.collection("users").document(uid).collection("scheduledPosts").document()
            path = scheduledRef.path
            val payload = mapOf(
                "authorId" to uid,
                "authorAlias" to authorProfile.alias,
                "authorAvatarBase64" to authorProfile.avatarBase64,
                "authorHidden" to authorProfile.profileHidden,
                "circle" to circle.name,
                "caption" to cleanCaption,
                "imageBase64" to imageBase64,
                "scheduledFor" to Timestamp(java.util.Date(scheduledForMillis)),
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            scheduledRef.set(payload).await()
            appendActivityLog(
                actionType = ActivityActionType.POST_SCHEDULED,
                summary = "Scheduled moment in ${circle.label}: ${cleanCaption.ifBlank { "Photo moment" }}",
                targetId = scheduledRef.id
            )
            Result.success(scheduledRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun publishScheduledPostNow(scheduled: ScheduledPost): Result<String> {
        var path = "posts"
        return try {
            val uid = requireUserId()
            check(scheduled.authorId == uid) { "Cannot publish another user's scheduled post." }
            val postRef = db.collection("posts").document()
            val schedRef = db.collection("users").document(uid)
                .collection("scheduledPosts").document(scheduled.id)
            path = postRef.path

            val newPost = Post(
                authorId = uid,
                authorAlias = scheduled.authorAlias,
                authorAvatarBase64 = scheduled.authorAvatarBase64,
                authorHidden = scheduled.authorHidden,
                circle = scheduled.circle,
                caption = scheduled.caption,
                imageBase64 = scheduled.imageBase64
            )
            val batch = db.batch()
            batch.set(postRef, newPost.toCreateMap())
            if (scheduled.id.isNotBlank()) {
                batch.delete(schedRef)
            }
            batch.commit().await()
            sendMentionAlerts(
                postId = postRef.id,
                actorProfile = UserProfile(
                    uid = uid,
                    alias = scheduled.authorAlias,
                    avatarBase64 = scheduled.authorAvatarBase64
                ),
                bodyText = scheduled.caption
            )
            appendActivityLog(
                actionType = ActivityActionType.POST_CREATED,
                summary = "Published scheduled moment in ${HavenCircle.fromRaw(scheduled.circle).label}",
                targetId = postRef.id
            )
            Result.success(postRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelScheduledPost(scheduledId: String): Result<Unit> {
        var path = "users/scheduledPosts"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("scheduledPosts").document(scheduledId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSavePost(post: Post, currentlySaved: Boolean): Result<Unit> {
        var path = "users/savedPosts"
        return try {
            val uid = requireUserId()
            require(post.id.isNotBlank()) { "Post ID required" }
            val savedRef = db.collection("users").document(uid).collection("savedPosts").document(post.id)
            path = savedRef.path
            if (currentlySaved) {
                savedRef.delete().await()
            } else {
                savedRef.set(
                    mapOf(
                        "postId" to post.id,
                        "authorId" to post.authorId,
                        "authorAlias" to post.authorAlias,
                        "circle" to post.parsedCircle().name,
                        "captionPreview" to post.previewText().take(120),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                appendActivityLog(
                    actionType = ActivityActionType.POST_SAVED,
                    summary = "Saved @${post.authorAlias}'s moment",
                    targetId = post.id,
                    targetAlias = post.authorAlias
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setOfflineMode(offline: Boolean): Result<Unit> =
        try {
            if (offline) {
                db.disableNetwork().await()
            } else {
                db.enableNetwork().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    suspend fun createPost(
        authorProfile: UserProfile,
        circle: HavenCircle,
        caption: String,
        imageBase64: String? = null,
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
        audioDurationSec: Int = 0
    ): Result<String> {
        var path = "posts"
        return try {
            val uid = requireUserId()
            check(authorProfile.uid == uid) { "Profile mismatch" }
            val cleanCaption = caption.trim().take(280)
            val cleanImages = imagesBase64.filter { it.isNotBlank() }.take(4)
            val leadSingle = imageBase64?.takeIf { it.isNotBlank() } ?: cleanImages.firstOrNull()
            val cleanAudio = audioBase64?.takeIf { it.isNotBlank() && it.length <= 220_000 }
            require(cleanCaption.isNotEmpty() || leadSingle != null || cleanAudio != null) {
                "Add a photo, audio clip, or a brief note before sharing."
            }
            if (leadSingle != null && cleanImages.isEmpty()) {
                require(leadSingle.length <= 400_000) { "Photo is too large to share." }
            }
            val cleanPollOptions = pollOptions.map { it.trim().take(60) }.filter { it.isNotEmpty() }.take(4)
            val cleanPollQuestion = pollQuestion?.trim()?.take(140)?.takeIf { it.isNotEmpty() && cleanPollOptions.size >= 2 }
            val resolvedType = when {
                mediaType == PostMediaType.CLIP -> PostMediaType.CLIP
                cleanImages.size > 1 -> PostMediaType.CAROUSEL
                else -> PostMediaType.PHOTO
            }

            val docRef = db.collection("posts").document()
            path = docRef.path

            val newPost = Post(
                authorId = uid,
                authorAlias = authorProfile.alias,
                authorAvatarBase64 = authorProfile.avatarBase64,
                authorHidden = authorProfile.profileHidden,
                circle = circle.name,
                caption = cleanCaption,
                imageBase64 = leadSingle,
                imagesBase64 = cleanImages,
                locationLabel = locationLabel?.trim()?.take(80)?.takeIf { it.isNotEmpty() },
                pollQuestion = cleanPollQuestion,
                pollOptions = if (cleanPollQuestion != null) cleanPollOptions else emptyList(),
                collaboratorUid = collaboratorUid?.takeIf { it.isNotBlank() && it != uid },
                collaboratorAlias = collaboratorAlias?.trim()?.take(30)?.takeIf { it.isNotEmpty() },
                sponsoredLabel = sponsoredLabel?.trim()?.take(60)?.takeIf { it.isNotEmpty() },
                commentsDisabled = commentsDisabled,
                communityId = communityId?.takeIf { it.isNotBlank() },
                communityName = communityName?.trim()?.take(60)?.takeIf { it.isNotEmpty() },
                productTagTitle = productTagTitle?.trim()?.take(80)?.takeIf { it.isNotEmpty() },
                productTagPrice = productTagPrice?.trim()?.take(40)?.takeIf { it.isNotEmpty() },
                mediaType = resolvedType.name,
                musicLabel = musicLabel?.trim()?.take(80)?.takeIf { it.isNotEmpty() },
                audioBase64 = cleanAudio,
                audioDurationSec = if (cleanAudio != null) audioDurationSec.coerceIn(1, 60) else 0
            )

            docRef.set(newPost.toCreateMap()).await()
            sendMentionAlerts(
                postId = docRef.id,
                actorProfile = authorProfile,
                bodyText = cleanCaption
            )
            if (!newPost.collaboratorUid.isNullOrBlank()) {
                runCatching {
                    db.collection("users").document(newPost.collaboratorUid).collection("alerts").document()
                        .set(
                            mapOf(
                                "recipientUid" to newPost.collaboratorUid,
                                "actorUid" to uid,
                                "actorAlias" to authorProfile.alias,
                                "type" to AlertType.COLLAB.name,
                                "postId" to docRef.id,
                                "postPreview" to newPost.previewText().take(80),
                                "read" to false,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                }
            }
            appendActivityLog(
                actionType = if (resolvedType == PostMediaType.CLIP) ActivityActionType.REEL_CREATED else ActivityActionType.POST_CREATED,
                summary = if (resolvedType == PostMediaType.CLIP) {
                    "Shared Reel in ${circle.label}: ${cleanCaption.ifBlank { "Visual clip" }}"
                } else {
                    "Shared in ${circle.label}: ${cleanCaption.ifBlank { "Photo moment" }}"
                },
                targetId = docRef.id
            )
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun repostPost(
        actorProfile: UserProfile,
        original: Post,
        note: String = ""
    ): Result<String> {
        var path = "posts"
        return try {
            val uid = requireUserId()
            check(actorProfile.uid == uid) { "Profile mismatch" }
            require(original.id.isNotBlank()) { "Post ID required" }
            val cleanNote = note.trim().take(280)
            val docRef = db.collection("posts").document()
            path = docRef.path

            val repost = Post(
                authorId = uid,
                authorAlias = actorProfile.alias,
                authorAvatarBase64 = actorProfile.avatarBase64,
                authorHidden = actorProfile.profileHidden,
                circle = original.circle,
                caption = cleanNote,
                repostedPostId = original.id,
                repostedAuthorAlias = original.authorAlias.take(30),
                repostedCaption = original.previewText().take(280)
            )
            docRef.set(repost.toCreateMap()).await()
            if (original.authorId.isNotBlank() && original.authorId != uid) {
                runCatching {
                    db.collection("users").document(original.authorId).collection("alerts").document()
                        .set(
                            mapOf(
                                "recipientUid" to original.authorId,
                                "actorUid" to uid,
                                "actorAlias" to actorProfile.alias,
                                "type" to AlertType.REPOST.name,
                                "postId" to docRef.id,
                                "postPreview" to original.previewText().take(80),
                                "read" to false,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                }
            }
            appendActivityLog(
                actionType = ActivityActionType.POST_REPOSTED,
                summary = "Reposted @${original.authorAlias}'s moment",
                targetId = docRef.id,
                targetAlias = original.authorAlias
            )
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun setPostCommentsDisabled(postId: String, disabled: Boolean): Result<Unit> {
        val path = "posts/$postId"
        return try {
            requireUserId()
            db.collection("posts").document(postId).update(
                mapOf(
                    "commentsDisabled" to disabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun voteOnPoll(post: Post, optionIndex: Int): Result<Unit> {
        var path = "posts/${post.id}"
        return try {
            val uid = requireUserId()
            require(post.id.isNotBlank() && optionIndex in post.pollOptions.indices) {
                "Invalid poll selection"
            }
            val postRef = db.collection("posts").document(post.id)
            val voteRef = postRef.collection("pollVotes").document(uid)
            path = voteRef.path

            db.runTransaction { tx ->
                val postSnap = tx.get(postRef)
                if (!postSnap.exists()) throw IllegalStateException("Post no longer exists")
                val voteSnap = tx.get(voteRef)
                val previousIdx = if (voteSnap.exists()) voteSnap.getLong("optionIndex")?.toInt() else null
                if (previousIdx == optionIndex) return@runTransaction null

                val rawVotes = postSnap.get("pollVotes") as? Map<*, *>
                val nextVotes = mutableMapOf<String, Long>()
                post.pollOptions.indices.forEach { idx ->
                    val key = idx.toString()
                    nextVotes[key] = (rawVotes?.get(key) as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
                }
                if (previousIdx != null && previousIdx in post.pollOptions.indices) {
                    val prevKey = previousIdx.toString()
                    nextVotes[prevKey] = ((nextVotes[prevKey] ?: 0L) - 1L).coerceAtLeast(0L)
                }
                val nextKey = optionIndex.toString()
                nextVotes[nextKey] = (nextVotes[nextKey] ?: 0L) + 1L

                tx.set(
                    voteRef,
                    mapOf(
                        "uid" to uid,
                        "optionIndex" to optionIndex,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    postRef,
                    mapOf(
                        "pollVotes" to nextVotes,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()

            appendActivityLog(
                actionType = ActivityActionType.POLL_VOTED,
                summary = "Voted on @${post.authorAlias}'s poll",
                targetId = post.id,
                targetAlias = post.authorAlias
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createSavedCollection(rawName: String): Result<String> {
        var path = "users/savedCollections"
        return try {
            val uid = requireUserId()
            val cleanName = rawName.trim().take(40)
            require(cleanName.isNotEmpty()) { "Collection name cannot be empty." }
            val ref = db.collection("users").document(uid).collection("savedCollections").document()
            path = ref.path
            ref.set(
                mapOf(
                    "name" to cleanName,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendActivityLog(
                actionType = ActivityActionType.COLLECTION_CREATED,
                summary = "Created saved collection \"$cleanName\"",
                targetId = ref.id
            )
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedCollection(collectionId: String): Result<Unit> {
        var path = "users/savedCollections"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("savedCollections").document(collectionId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun assignSavedPostToCollection(
        postId: String,
        collectionId: String?,
        collectionName: String?
    ): Result<Unit> {
        var path = "users/savedPosts"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("savedPosts").document(postId)
            path = ref.path
            ref.update(
                mapOf(
                    "collectionId" to (collectionId ?: ""),
                    "collectionName" to (collectionName?.take(40) ?: "")
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePostCaption(postId: String, rawCaption: String): Result<Unit> {
        val path = "posts/$postId"
        return try {
            requireUserId()
            require(postId.isNotBlank()) { "Post ID required" }
            val cleanCaption = rawCaption.trim().take(280)
            require(cleanCaption.isNotEmpty()) { "Caption cannot be empty." }
            db.collection("posts").document(postId).update(
                mapOf(
                    "caption" to cleanCaption,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleReaction(
        post: Post,
        actorProfile: UserProfile,
        currentlyLiked: Boolean
    ): Result<Unit> {
        var path = "posts/${post.id}"
        return try {
            val uid = requireUserId()
            require(post.id.isNotBlank()) { "Post ID required" }
            val postRef = db.collection("posts").document(post.id)
            val reactionRef = postRef.collection("reactions").document(uid)
            val likedRef = db.collection("users").document(uid).collection("likedPosts").document(post.id)
            path = reactionRef.path

            val targetLiked = !currentlyLiked
            db.runTransaction { transaction ->
                val reactionSnap = transaction.get(reactionRef)
                val postSnap = transaction.get(postRef)
                if (!postSnap.exists()) {
                    throw IllegalStateException("This post is no longer available.")
                }

                val alreadyLiked = reactionSnap.exists()
                if (alreadyLiked == targetLiked) {
                    return@runTransaction null
                }

                val currentCount = (postSnap.getLong("reactionCount") ?: 0L).coerceAtLeast(0L)
                if (alreadyLiked) {
                    transaction.delete(reactionRef)
                    transaction.delete(likedRef)
                    val nextCount = (currentCount - 1L).coerceAtLeast(0L)
                    if (nextCount != currentCount) {
                        transaction.update(
                            postRef,
                            mapOf(
                                "reactionCount" to nextCount,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                } else {
                    transaction.set(
                        reactionRef,
                        mapOf(
                            "uid" to uid,
                            "alias" to actorProfile.alias,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    transaction.set(
                        likedRef,
                        mapOf(
                            "postId" to post.id,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    transaction.update(
                        postRef,
                        mapOf(
                            "reactionCount" to (currentCount + 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    if (post.authorId != uid) {
                        val alertRef = db.collection("users").document(post.authorId).collection("alerts").document()
                        transaction.set(
                            alertRef,
                            mapOf(
                                "recipientUid" to post.authorId,
                                "actorUid" to uid,
                                "actorAlias" to actorProfile.alias,
                                "type" to AlertType.REACTION.name,
                                "postId" to post.id,
                                "postPreview" to post.caption.take(80).ifBlank { "Shared a photo" },
                                "read" to false,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                null
            }.await()
            if (targetLiked) {
                appendActivityLog(
                    actionType = ActivityActionType.POST_LIKED,
                    summary = "Liked @${post.authorAlias}'s moment",
                    targetId = post.id,
                    targetAlias = post.authorAlias
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addComment(
        post: Post,
        actorProfile: UserProfile,
        rawBody: String
    ): Result<Unit> {
        var path = "posts/${post.id}/comments"
        return try {
            val uid = requireUserId()
            val body = rawBody.trim()
            require(body.isNotEmpty() && body.length <= 280) { "Reply must be 1–280 characters." }

            val postRef = db.collection("posts").document(post.id)
            val commentRef = postRef.collection("comments").document()
            path = commentRef.path

            val commentPayload = mapOf(
                "postId" to post.id,
                "postAuthorId" to post.authorId,
                "postHidden" to post.authorHidden,
                "authorId" to uid,
                "authorAlias" to actorProfile.alias,
                "authorAvatarBase64" to actorProfile.avatarBase64,
                "body" to body,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            val batch = db.batch()
            batch.set(commentRef, commentPayload)
            batch.update(
                postRef,
                mapOf(
                    "commentCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (post.authorId != uid) {
                val alertRef = db.collection("users").document(post.authorId).collection("alerts").document()
                batch.set(
                    alertRef,
                    mapOf(
                        "recipientUid" to post.authorId,
                        "actorUid" to uid,
                        "actorAlias" to actorProfile.alias,
                        "type" to AlertType.COMMENT.name,
                        "postId" to post.id,
                        "postPreview" to post.caption.take(80).ifBlank { "Shared a photo" },
                        "commentPreview" to body.take(100),
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            sendMentionAlerts(
                postId = post.id,
                actorProfile = actorProfile,
                bodyText = body
            )
            appendActivityLog(
                actionType = ActivityActionType.COMMENT_ADDED,
                summary = "Replied to @${post.authorAlias}: $body",
                targetId = post.id,
                targetAlias = post.authorAlias
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteComment(post: Post, comment: PostComment): Result<Unit> {
        var path = "posts/${post.id}/comments/${comment.id}"
        return try {
            val uid = requireUserId()
            require(post.id.isNotBlank() && comment.id.isNotBlank()) { "Post and comment IDs required" }
            check(comment.authorId == uid || post.authorId == uid) {
                "You can only delete your own comments or comments on your posts."
            }
            val postRef = db.collection("posts").document(post.id)
            val commentRef = postRef.collection("comments").document(comment.id)
            path = commentRef.path

            db.runTransaction { transaction ->
                val commentSnap = transaction.get(commentRef)
                if (!commentSnap.exists()) return@runTransaction null
                val postSnap = transaction.get(postRef)
                transaction.delete(commentRef)
                if (postSnap.exists()) {
                    val currentCount = (postSnap.getLong("commentCount") ?: 0L).coerceAtLeast(0L)
                    val nextCount = (currentCount - 1L).coerceAtLeast(0L)
                    if (nextCount != currentCount) {
                        transaction.update(
                            postRef,
                            mapOf(
                                "commentCount" to nextCount,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        val path = "posts/$postId"
        return try {
            requireUserId()
            db.collection("posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun setPostArchived(postId: String, archived: Boolean): Result<Unit> {
        val path = "posts/$postId"
        return try {
            requireUserId()
            require(postId.isNotBlank()) { "Post ID required" }
            val updates = mutableMapOf<String, Any>(
                "archived" to archived,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (archived) {
                updates["pinned"] = false
            }
            db.collection("posts").document(postId).update(updates).await()
            appendActivityLog(
                actionType = ActivityActionType.POST_ARCHIVED,
                summary = if (archived) "Archived a moment" else "Restored moment from archive",
                targetId = postId
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setPostPinned(postId: String, pinned: Boolean): Result<Unit> {
        val path = "posts/$postId"
        return try {
            requireUserId()
            require(postId.isNotBlank()) { "Post ID required" }
            db.collection("posts").document(postId).update(
                mapOf(
                    "pinned" to pinned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendActivityLog(
                actionType = ActivityActionType.POST_PINNED,
                summary = if (pinned) "Pinned a moment to profile" else "Unpinned moment from profile",
                targetId = postId
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun autoArchiveExpiredPosts(postIds: List<String>): Result<Int> {
        if (postIds.isEmpty()) return Result.success(0)
        val path = "posts"
        return try {
            requireUserId()
            var count = 0
            postIds.chunked(200).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { postId ->
                    batch.update(
                        db.collection("posts").document(postId),
                        mapOf(
                            "archived" to true,
                            "pinned" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    count++
                }
                batch.commit().await()
            }
            if (count > 0) {
                appendActivityLog(
                    actionType = ActivityActionType.POST_ARCHIVED,
                    summary = "Auto-archived $count older ${if (count == 1) "moment" else "moments"}"
                )
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addMutedKeyword(rawKeyword: String): Result<String> {
        var path = "users/mutedKeywords"
        return try {
            val uid = requireUserId()
            val clean = rawKeyword.trim().lowercase().take(40)
            require(clean.isNotEmpty()) { "Enter a word or phrase to mute." }
            val ref = db.collection("users").document(uid).collection("mutedKeywords").document()
            path = ref.path
            ref.set(
                mapOf(
                    "keyword" to clean,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendActivityLog(
                actionType = ActivityActionType.KEYWORD_MUTED,
                summary = "Muted keyword \"$clean\"",
                targetId = ref.id
            )
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeMutedKeyword(keywordId: String): Result<Unit> {
        var path = "users/mutedKeywords"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("mutedKeywords").document(keywordId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleCloseFriend(targetProfile: UserProfile, currentlyCloseFriend: Boolean): Result<Boolean> {
        var path = "users/closeFriends"
        return try {
            val uid = requireUserId()
            require(targetProfile.uid.isNotBlank() && targetProfile.uid != uid) { "Invalid friend target." }
            val ref = db.collection("users").document(uid).collection("closeFriends").document(targetProfile.uid)
            path = ref.path
            if (currentlyCloseFriend) {
                ref.delete().await()
                Result.success(false)
            } else {
                ref.set(
                    buildFollowRecordMap(
                        uid = targetProfile.uid,
                        alias = targetProfile.alias,
                        displayName = targetProfile.displayName,
                        avatarBase64 = targetProfile.avatarBase64
                    )
                ).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun saveDraft(
        existingDraftId: String?,
        circle: HavenCircle,
        caption: String,
        imageBase64: String?
    ): Result<String> {
        var path = "users/drafts"
        return try {
            val uid = requireUserId()
            val cleanCaption = caption.trim().take(280)
            require(cleanCaption.isNotEmpty() || !imageBase64.isNullOrBlank()) {
                "Add a photo or caption before saving a draft."
            }
            if (imageBase64 != null) {
                require(imageBase64.length <= 400_000) { "Draft photo is too large." }
            }
            val collection = db.collection("users").document(uid).collection("drafts")
            val ref = if (existingDraftId.isNullOrBlank()) collection.document() else collection.document(existingDraftId)
            path = ref.path
            val payload = mapOf(
                "authorId" to uid,
                "circle" to circle.name,
                "caption" to cleanCaption,
                "imageBase64" to imageBase64,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDraft(draftId: String): Result<Unit> {
        var path = "users/drafts"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("drafts").document(draftId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun createStory(
        authorProfile: UserProfile,
        noteText: String,
        imageBase64: String?,
        audience: StoryAudience,
        closeFriendIds: Set<String>,
        musicLabel: String? = null,
        stickerText: String? = null
    ): Result<String> {
        var path = "stories"
        return try {
            val uid = requireUserId()
            check(authorProfile.uid == uid) { "Profile mismatch" }
            val cleanNote = noteText.trim().take(180)
            require(cleanNote.isNotEmpty() || !imageBase64.isNullOrBlank()) {
                "Add a note or photo for your 24h story."
            }
            if (imageBase64 != null) {
                require(imageBase64.length <= 400_000) { "Story photo is too large." }
            }
            val allowedIds = if (audience == StoryAudience.CLOSE_FRIENDS) {
                (closeFriendIds + uid).take(100)
            } else {
                listOf(uid)
            }
            val ref = db.collection("stories").document()
            path = ref.path
            val expiresAt = Timestamp(Date(System.currentTimeMillis() + 86_400_000L))
            val payload = mapOf(
                "authorId" to uid,
                "authorAlias" to authorProfile.alias,
                "authorAvatarBase64" to authorProfile.avatarBase64,
                "authorHidden" to authorProfile.profileHidden,
                "noteText" to cleanNote,
                "imageBase64" to imageBase64,
                "musicLabel" to musicLabel?.trim()?.take(80)?.takeIf { it.isNotEmpty() },
                "stickerText" to stickerText?.trim()?.take(60)?.takeIf { it.isNotEmpty() },
                "audience" to audience.name,
                "allowedViewerIds" to allowedIds,
                "createdAt" to FieldValue.serverTimestamp(),
                "expiresAt" to expiresAt
            ).filterValues { it != null } as Map<String, Any>
            ref.set(payload).await()
            appendActivityLog(
                actionType = ActivityActionType.STORY_SHARED,
                summary = "Shared 24h ${if (audience == StoryAudience.CLOSE_FRIENDS) "Close Friends " else ""}story",
                targetId = ref.id
            )
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStory(storyId: String): Result<Unit> {
        val path = "stories/$storyId"
        return try {
            requireUserId()
            db.collection("stories").document(storyId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun saveStoryHighlight(
        title: String,
        story: StoryItem
    ): Result<String> {
        var path = "profiles/highlights"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(30)
            require(cleanTitle.isNotEmpty()) { "Enter a highlight title." }
            val cover = story.imageBase64?.takeIf { it.length <= 220_000 }
            val cleanNote = story.noteText.trim().take(180)
            require(cleanNote.isNotEmpty() || !cover.isNullOrBlank()) {
                "Story highlight needs text or a cover image."
            }
            val ref = db.collection("profiles").document(uid).collection("highlights").document()
            path = ref.path
            val payload = mapOf(
                "ownerId" to uid,
                "title" to cleanTitle,
                "noteText" to cleanNote,
                "coverImageBase64" to cover,
                "musicLabel" to story.musicLabel?.trim()?.take(80)?.takeIf { it.isNotEmpty() },
                "stickerText" to story.stickerText?.trim()?.take(60)?.takeIf { it.isNotEmpty() },
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            ref.set(payload).await()
            appendActivityLog(
                actionType = ActivityActionType.HIGHLIGHT_SAVED,
                summary = "Saved highlight \"$cleanTitle\"",
                targetId = ref.id
            )
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStoryHighlight(highlightId: String): Result<Unit> {
        var path = "profiles/highlights"
        return try {
            val uid = requireUserId()
            val ref = db.collection("profiles").document(uid).collection("highlights").document(highlightId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun sendDirectMessage(
        actorProfile: UserProfile,
        peerProfile: UserProfile?,
        rawBody: String,
        conversationIdOverride: String? = null,
        audioBase64: String? = null,
        audioDurationSec: Int = 0,
        imageBase64: String? = null,
        locationLabel: String? = null,
        sharedPostId: String? = null,
        sharedPostAuthorAlias: String? = null,
        sharedPostPreview: String? = null,
        replyToCaption: String? = null
    ): Result<String> {
        var path = "conversations"
        return try {
            val uid = requireUserId()
            check(actorProfile.uid == uid) { "Profile mismatch" }
            val cleanAudio = audioBase64?.takeIf { it.isNotBlank() && it.length <= 220_000 }
            val cleanImage = imageBase64?.takeIf { it.isNotBlank() && it.length <= 260_000 }
            val cleanLoc = locationLabel?.trim()?.take(80)?.takeIf { it.isNotEmpty() }
            val cleanSharedId = sharedPostId?.trim()?.take(128)?.takeIf { it.isNotEmpty() }
            val cleanSharedAlias = sharedPostAuthorAlias?.trim()?.take(30)?.takeIf { it.isNotEmpty() }
            val cleanSharedPreview = sharedPostPreview?.trim()?.take(120)?.takeIf { it.isNotEmpty() }
            val cleanBody = rawBody.trim().take(500).ifBlank {
                when {
                    cleanAudio != null -> "Voice note (0:${audioDurationSec.coerceIn(1, 60).toString().padStart(2, '0')})"
                    cleanImage != null -> "Shared a photo"
                    cleanSharedId != null -> "Shared @${cleanSharedAlias ?: "member"}'s moment"
                    cleanLoc != null -> "Location: $cleanLoc"
                    else -> ""
                }
            }
            require(cleanBody.isNotEmpty()) { "Message cannot be empty." }

            val convId: String
            val participants: List<String>
            val aliases: Map<String, String>
            val avatars: Map<String, String>

            if (!conversationIdOverride.isNullOrBlank()) {
                convId = conversationIdOverride
                val convSnap = db.collection("conversations").document(convId).get().await()
                if (!convSnap.exists()) throw IllegalStateException("Conversation not found")
                val existingParticipants = (convSnap.get("participantIds") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?.takeIf { it.size >= 2 }
                    ?: throw IllegalStateException("Invalid group participants")
                participants = existingParticipants
                aliases = (convSnap.get("participantAliases") as? Map<*, *>)
                    ?.entries
                    ?.mapNotNull { (k, v) -> (k as? String)?.let { ks -> (v as? String)?.let { vs -> ks to vs } } }
                    ?.toMap()
                    ?: mapOf(uid to actorProfile.alias)
                avatars = (convSnap.get("participantAvatars") as? Map<*, *>)
                    ?.entries
                    ?.mapNotNull { (k, v) -> (k as? String)?.let { ks -> (v as? String)?.let { vs -> ks to vs } } }
                    ?.toMap()
                    ?: emptyMap()
            } else {
                val targetPeer = peerProfile ?: throw IllegalArgumentException("Select another member to message.")
                require(targetPeer.uid.isNotBlank() && targetPeer.uid != uid) { "Select another member to message." }
                participants = listOf(uid, targetPeer.uid).sorted()
                convId = participants.joinToString("_")
                aliases = mapOf(
                    uid to actorProfile.alias,
                    targetPeer.uid to targetPeer.alias
                )
                avatars = buildMap {
                    actorProfile.avatarBase64?.takeIf { it.isNotBlank() && it.length <= 120_000 }?.let {
                        put(uid, it)
                    }
                    targetPeer.avatarBase64?.takeIf { it.isNotBlank() && it.length <= 120_000 }?.let {
                        put(targetPeer.uid, it)
                    }
                }
            }

            val convRef = db.collection("conversations").document(convId)
            val msgRef = convRef.collection("messages").document()
            path = msgRef.path

            val existingConv = convRef.get().await()
            val disappearingHours = existingConv.getLong("disappearingHours")?.toInt() ?: 0
            val expiresAt = if (disappearingHours > 0) {
                Timestamp(Date(System.currentTimeMillis() + disappearingHours * 3_600_000L))
            } else null

            val batch = db.batch()
            if (existingConv.exists()) {
                batch.update(
                    convRef,
                    mapOf(
                        "participantAliases" to aliases,
                        "participantAvatars" to avatars,
                        "lastMessageText" to cleanBody.take(280),
                        "lastMessageSenderId" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    convRef,
                    mapOf(
                        "participantIds" to participants,
                        "participantAliases" to aliases,
                        "participantAvatars" to avatars,
                        "isGroup" to false,
                        "lastMessageText" to cleanBody.take(280),
                        "lastMessageSenderId" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val msgPayload = buildMap<String, Any?> {
                put("conversationId", convId)
                put("participantIds", participants)
                put("senderId", uid)
                put("senderAlias", actorProfile.alias)
                put("body", cleanBody)
                put("audioBase64", cleanAudio)
                if (cleanAudio != null) put("audioDurationSec", audioDurationSec.coerceIn(1, 60))
                put("imageBase64", cleanImage)
                put("locationLabel", cleanLoc)
                put("sharedPostId", cleanSharedId)
                put("sharedPostAuthorAlias", cleanSharedAlias)
                put("sharedPostPreview", cleanSharedPreview)
                put("replyToCaption", replyToCaption?.trim()?.take(140)?.takeIf { it.isNotEmpty() })
                put("expiresAt", expiresAt)
                put("createdAt", FieldValue.serverTimestamp())
            }.filterValues { it != null } as Map<String, Any>

            batch.set(msgRef, msgPayload)
            batch.commit().await()
            appendActivityLog(
                actionType = if (cleanAudio != null) ActivityActionType.VOICE_NOTE_SENT else ActivityActionType.MESSAGE_SENT,
                summary = if (cleanAudio != null) "Sent voice note" else "Sent message",
                targetId = convId
            )
            Result.success(convId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDirectMessage(conversationId: String, messageId: String): Result<Unit> {
        val path = "conversations/$conversationId/messages/$messageId"
        return try {
            requireUserId()
            db.collection("conversations").document(conversationId)
                .collection("messages").document(messageId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createGroupConversation(
        actorProfile: UserProfile,
        members: List<UserProfile>,
        rawGroupName: String,
        initialMessage: String
    ): Result<String> {
        var path = "conversations"
        return try {
            val uid = requireUserId()
            check(actorProfile.uid == uid) { "Profile mismatch" }
            val distinctMembers = members.filter { it.uid.isNotBlank() && it.uid != uid }.distinctBy { it.uid }.take(19)
            require(distinctMembers.isNotEmpty()) { "Select at least one member for the group." }
            val cleanGroupName = rawGroupName.trim().take(60).ifBlank {
                (listOf(actorProfile.alias) + distinctMembers.take(2).map { it.alias }).joinToString(", ").take(60)
            }
            val cleanMsg = initialMessage.trim().take(500).ifBlank { "Created \"$cleanGroupName\"" }
            val allParticipants = (listOf(uid) + distinctMembers.map { it.uid }).distinct()
            val aliases = buildMap {
                put(uid, actorProfile.alias)
                distinctMembers.forEach { put(it.uid, it.alias) }
            }
            val avatars = buildMap {
                actorProfile.avatarBase64?.takeIf { it.length <= 120_000 }?.let { put(uid, it) }
                distinctMembers.forEach { m -> m.avatarBase64?.takeIf { it.length <= 120_000 }?.let { put(m.uid, it) } }
            }

            val convRef = db.collection("conversations").document()
            val msgRef = convRef.collection("messages").document()
            path = convRef.path

            val batch = db.batch()
            batch.set(
                convRef,
                mapOf(
                    "participantIds" to allParticipants,
                    "participantAliases" to aliases,
                    "participantAvatars" to avatars,
                    "isGroup" to true,
                    "groupName" to cleanGroupName,
                    "disappearingHours" to 0,
                    "lastMessageText" to cleanMsg.take(280),
                    "lastMessageSenderId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                msgRef,
                mapOf(
                    "conversationId" to convRef.id,
                    "participantIds" to allParticipants,
                    "senderId" to uid,
                    "senderAlias" to actorProfile.alias,
                    "body" to cleanMsg,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            appendActivityLog(
                actionType = ActivityActionType.MESSAGE_SENT,
                summary = "Created group \"$cleanGroupName\"",
                targetId = convRef.id
            )
            Result.success(convRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDisappearingMessagesTimer(conversationId: String, hours: Int): Result<Unit> {
        val path = "conversations/$conversationId"
        return try {
            requireUserId()
            require(hours in listOf(0, 24, 168)) { "Unsupported disappearing timer" }
            db.collection("conversations").document(conversationId).update(
                mapOf(
                    "disappearingHours" to hours,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleMessageReaction(
        conversationId: String,
        message: DirectMessage,
        emoji: String
    ): Result<Unit> {
        val path = "conversations/$conversationId/messages/${message.id}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("conversations").document(conversationId)
                .collection("messages").document(message.id)
            val next = message.reactions.toMutableMap()
            if (next[uid] == emoji) {
                next.remove(uid)
            } else {
                next[uid] = emoji
            }
            ref.update(mapOf("reactions" to next)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createCommunity(
        actorProfile: UserProfile,
        name: String,
        description: String,
        type: CommunityType,
        circle: HavenCircle
    ): Result<String> {
        var path = "communities"
        return try {
            val uid = requireUserId()
            check(actorProfile.uid == uid) { "Profile mismatch" }
            val cleanName = name.trim().take(60)
            require(cleanName.length >= 2) { "Name must be at least 2 characters." }
            val cleanDesc = description.trim().take(200)
            val ref = db.collection("communities").document()
            path = ref.path
            ref.set(
                mapOf(
                    "name" to cleanName,
                    "description" to cleanDesc,
                    "type" to type.name,
                    "circle" to circle.name,
                    "ownerId" to uid,
                    "ownerAlias" to actorProfile.alias,
                    "memberIds" to listOf(uid),
                    "memberCount" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendActivityLog(
                actionType = ActivityActionType.COMMUNITY_JOINED,
                summary = "Created ${type.label.lowercase()}: $cleanName",
                targetId = ref.id
            )
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleJoinCommunity(community: Community): Result<Boolean> {
        val path = "communities/${community.id}"
        return try {
            val uid = requireUserId()
            require(community.ownerId != uid) { "Owners stay in their communities." }
            val ref = db.collection("communities").document(community.id)
            var joined = false
            db.runTransaction { tx ->
                val snap = tx.get(ref)
                if (!snap.exists()) throw IllegalStateException("Community no longer exists")
                val members = (snap.get("memberIds") as? List<*>)?.filterIsInstance<String>()?.toMutableList()
                    ?: mutableListOf(community.ownerId)
                if (uid in members) {
                    members.remove(uid)
                    joined = false
                } else {
                    if (members.size >= 100) throw IllegalStateException("Community capacity reached")
                    members.add(uid)
                    joined = true
                }
                tx.update(
                    ref,
                    mapOf(
                        "memberIds" to members,
                        "memberCount" to members.size.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()
            if (joined) {
                appendActivityLog(
                    actionType = ActivityActionType.COMMUNITY_JOINED,
                    summary = "Joined ${community.name}",
                    targetId = community.id
                )
            }
            Result.success(joined)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun postCommunityUpdate(
        actorProfile: UserProfile,
        communityId: String,
        title: String?,
        body: String,
        isQuestion: Boolean = false
    ): Result<String> {
        var path = "communities/$communityId/updates"
        return try {
            val uid = requireUserId()
            check(actorProfile.uid == uid) { "Profile mismatch" }
            val cleanBody = body.trim().take(400)
            require(cleanBody.isNotEmpty()) { "Update message cannot be empty." }
            val ref = db.collection("communities").document(communityId).collection("updates").document()
            path = ref.path
            val payload = mapOf(
                "communityId" to communityId,
                "authorId" to uid,
                "authorAlias" to actorProfile.alias,
                "title" to title?.trim()?.take(80)?.takeIf { it.isNotEmpty() },
                "body" to cleanBody,
                "isQuestion" to isQuestion,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAccountProfileDetails(
        accountType: AccountType,
        categoryLabel: String,
        contactEmail: String,
        websiteUrl: String,
        locationCity: String,
        portfolioBio: String
    ): Result<Unit> {
        var path = "profiles"
        return try {
            val uid = requireUserId()
            path = "profiles/$uid"
            db.collection("profiles").document(uid).update(
                mapOf(
                    "accountType" to accountType.name,
                    "categoryLabel" to categoryLabel.trim().take(40),
                    "contactEmail" to contactEmail.trim().take(120),
                    "websiteUrl" to websiteUrl.trim().take(200),
                    "locationCity" to locationCity.trim().take(60),
                    "portfolioBio" to portfolioBio.trim().take(240),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendActivityLog(
                actionType = ActivityActionType.PRIVACY_UPDATED,
                summary = "Switched account mode to ${accountType.label}",
                targetId = uid
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun addCatalogItem(
        title: String,
        description: String,
        priceLabel: String,
        category: String,
        inStock: Boolean,
        imageBase64: String?
    ): Result<String> {
        var path = "profiles/catalog"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.length >= 2) { "Title must be at least 2 characters." }
            val ref = db.collection("profiles").document(uid).collection("catalog").document()
            path = ref.path
            val payload = mapOf(
                "ownerId" to uid,
                "title" to cleanTitle,
                "description" to description.trim().take(240),
                "priceLabel" to priceLabel.trim().take(40).ifBlank { "Contact for price" },
                "category" to category.trim().take(40).ifBlank { "Featured" },
                "inStock" to inStock,
                "imageBase64" to imageBase64?.takeIf { it.length <= 220_000 },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            ref.set(payload).await()
            appendActivityLog(
                actionType = ActivityActionType.CATALOG_UPDATED,
                summary = "Added \"$cleanTitle\" to showcase catalog",
                targetId = ref.id
            )
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCatalogItem(itemId: String): Result<Unit> {
        var path = "profiles/catalog"
        return try {
            val uid = requireUserId()
            val ref = db.collection("profiles").document(uid).collection("catalog").document(itemId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun logAiStudioUsage(summary: String) {
        appendActivityLog(
            actionType = ActivityActionType.AI_STUDIO_USED,
            summary = summary.take(200)
        )
    }

    suspend fun reportPost(post: Post, reason: String): Result<Unit> {
        var path = "reports"
        return try {
            val uid = requireUserId()
            require(post.id.isNotBlank()) { "Post ID required" }
            val cleanReason = reason.trim().take(200)
            require(cleanReason.length >= 3) { "Please provide a brief reason for reporting." }

            val existing = db.collection("reports")
                .whereEqualTo("reporterId", uid)
                .whereEqualTo("targetPostId", post.id)
                .limit(1)
                .get()
                .await()
            if (!existing.isEmpty) {
                return Result.failure(IllegalStateException("You have already reported this post."))
            }

            val reportRef = db.collection("reports").document()
            path = reportRef.path
            reportRef.set(
                mapOf(
                    "reporterId" to uid,
                    "targetPostId" to post.id,
                    "targetAuthorId" to post.authorId,
                    "reason" to cleanReason,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendActivityLog(
                actionType = ActivityActionType.USER_REPORTED,
                summary = "Reported @${post.authorAlias}'s post ($cleanReason)",
                targetId = post.id,
                targetAlias = post.authorAlias
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun blockUser(targetUid: String, targetAlias: String): Result<Unit> {
        var path = "users/blocks"
        return try {
            val uid = requireUserId()
            require(targetUid.isNotBlank() && targetUid != uid) { "Cannot block yourself." }
            val cleanAlias = targetAlias.trim().take(30).ifBlank { "user" }
            val blockRef = db.collection("users").document(uid).collection("blocks").document(targetUid)
            path = blockRef.path
            blockRef.set(
                mapOf(
                    "blockedUid" to targetUid,
                    "blockedAlias" to cleanAlias,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendActivityLog(
                actionType = ActivityActionType.USER_BLOCKED,
                summary = "Blocked @$cleanAlias",
                targetId = targetUid,
                targetAlias = cleanAlias
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun unblockUser(targetUid: String): Result<Unit> {
        var path = "users/blocks"
        return try {
            val uid = requireUserId()
            val blockRef = db.collection("users").document(uid).collection("blocks").document(targetUid)
            path = blockRef.path
            blockRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun markAlertRead(alertId: String): Result<Unit> {
        var path = "users/alerts"
        return try {
            val uid = requireUserId()
            val alertRef = db.collection("users").document(uid).collection("alerts").document(alertId)
            path = alertRef.path
            alertRef.update(mapOf("read" to true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markAllAlertsRead(alertIds: List<String>): Result<Unit> {
        if (alertIds.isEmpty()) return Result.success(Unit)
        var path = "users/alerts"
        return try {
            val uid = requireUserId()
            path = "users/$uid/alerts"
            alertIds.distinct().chunked(200).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { id ->
                    batch.update(
                        db.collection("users").document(uid).collection("alerts").document(id),
                        mapOf("read" to true)
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePrivacySettings(
        profileHidden: Boolean,
        privateAccount: Boolean,
        tagPermission: TagPermission,
        autoArchivePolicy: AutoArchivePolicy = AutoArchivePolicy.OFF
    ): Result<Unit> {
        var path = "profiles"
        return try {
            val uid = requireUserId()
            path = "profiles/$uid"
            db.collection("profiles").document(uid).update(
                mapOf(
                    "profileHidden" to profileHidden,
                    "privateAccount" to privateAccount,
                    "autoArchivePolicy" to autoArchivePolicy.name,
                    "tagPermission" to tagPermission.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val ownPosts = db.collection("posts").whereEqualTo("authorId", uid).get().await()
            if (!ownPosts.isEmpty) {
                val batch = db.batch()
                ownPosts.documents.forEach { doc ->
                    batch.update(
                        doc.reference,
                        mapOf(
                            "authorHidden" to profileHidden,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            appendActivityLog(
                actionType = ActivityActionType.PRIVACY_UPDATED,
                summary = buildString {
                    append(if (privateAccount) "Private account on" else "Public account")
                    append(" · ")
                    append(if (profileHidden) "Hidden" else "Discoverable")
                    append(" · Mentions: ${tagPermission.label}")
                    append(" · Auto-archive: ${autoArchivePolicy.label}")
                },
                targetId = uid
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun buildFollowRecordMap(
        uid: String,
        alias: String,
        displayName: String,
        avatarBase64: String?
    ): Map<String, Any> = mapOf(
        "uid" to uid,
        "alias" to alias.trim().lowercase().take(20),
        "displayName" to displayName.trim().ifBlank { alias }.take(60),
        "avatarBase64" to avatarBase64?.takeIf { it.length <= 120_000 },
        "createdAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null } as Map<String, Any>

    suspend fun followOrRequestUser(
        actorProfile: UserProfile,
        targetProfile: UserProfile
    ): Result<FollowRelationState> {
        var path = "users/${targetProfile.uid}/followers"
        return try {
            val uid = requireUserId()
            require(targetProfile.uid.isNotBlank() && targetProfile.uid != uid) {
                "Cannot follow yourself."
            }
            val latestTargetSnap = db.collection("profiles").document(targetProfile.uid).get().await()
            val isPrivate = if (latestTargetSnap.exists()) {
                latestTargetSnap.getBoolean("privateAccount") ?: targetProfile.privateAccount
            } else {
                targetProfile.privateAccount
            }
            val actorRecord = buildFollowRecordMap(
                uid = uid,
                alias = actorProfile.alias,
                displayName = actorProfile.displayName,
                avatarBase64 = actorProfile.avatarBase64
            )
            val targetRecord = buildFollowRecordMap(
                uid = targetProfile.uid,
                alias = targetProfile.alias,
                displayName = targetProfile.displayName,
                avatarBase64 = targetProfile.avatarBase64
            )
            val batch = db.batch()
            val alertRef = db.collection("users").document(targetProfile.uid).collection("alerts").document()
            if (isPrivate) {
                val incomingReqRef = db.collection("users").document(targetProfile.uid)
                    .collection("followRequests").document(uid)
                val outgoingReqRef = db.collection("users").document(uid)
                    .collection("outgoingFollowRequests").document(targetProfile.uid)
                path = incomingReqRef.path
                batch.set(incomingReqRef, actorRecord)
                batch.set(outgoingReqRef, targetRecord)
                batch.set(
                    alertRef,
                    mapOf(
                        "recipientUid" to targetProfile.uid,
                        "actorUid" to uid,
                        "actorAlias" to actorProfile.alias,
                        "type" to AlertType.FOLLOW_REQUEST.name,
                        "postId" to "",
                        "postPreview" to "Requested to follow you",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
                appendActivityLog(
                    actionType = ActivityActionType.FOLLOW_REQUEST_SENT,
                    summary = "Sent follow request to @${targetProfile.alias}",
                    targetId = targetProfile.uid,
                    targetAlias = targetProfile.alias
                )
                Result.success(FollowRelationState.REQUESTED)
            } else {
                val followerRef = db.collection("users").document(targetProfile.uid)
                    .collection("followers").document(uid)
                val followingRef = db.collection("users").document(uid)
                    .collection("following").document(targetProfile.uid)
                path = followerRef.path
                batch.set(followerRef, actorRecord)
                batch.set(followingRef, targetRecord)
                batch.set(
                    alertRef,
                    mapOf(
                        "recipientUid" to targetProfile.uid,
                        "actorUid" to uid,
                        "actorAlias" to actorProfile.alias,
                        "type" to AlertType.FOLLOW.name,
                        "postId" to "",
                        "postPreview" to "Started following you",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
                appendActivityLog(
                    actionType = ActivityActionType.FOLLOWED_USER,
                    summary = "Started following @${targetProfile.alias}",
                    targetId = targetProfile.uid,
                    targetAlias = targetProfile.alias
                )
                Result.success(FollowRelationState.FOLLOWING)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun unfollowUser(targetUid: String): Result<Unit> {
        var path = "users/$targetUid/followers"
        return try {
            val uid = requireUserId()
            val followerRef = db.collection("users").document(targetUid).collection("followers").document(uid)
            val followingRef = db.collection("users").document(uid).collection("following").document(targetUid)
            path = followingRef.path
            val batch = db.batch()
            batch.delete(followerRef)
            batch.delete(followingRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelFollowRequest(targetUid: String): Result<Unit> {
        var path = "users/$targetUid/followRequests"
        return try {
            val uid = requireUserId()
            val incomingRef = db.collection("users").document(targetUid).collection("followRequests").document(uid)
            val outgoingRef = db.collection("users").document(uid).collection("outgoingFollowRequests").document(targetUid)
            path = incomingRef.path
            val batch = db.batch()
            batch.delete(incomingRef)
            batch.delete(outgoingRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun acceptFollowRequest(
        actorProfile: UserProfile,
        requester: FollowRequest
    ): Result<Unit> {
        var path = "users/${actorProfile.uid}/followRequests/${requester.uid}"
        return try {
            val uid = requireUserId()
            check(actorProfile.uid == uid) { "Profile mismatch" }
            val followerRef = db.collection("users").document(uid).collection("followers").document(requester.uid)
            val followingRef = db.collection("users").document(requester.uid).collection("following").document(uid)
            val incomingRef = db.collection("users").document(uid).collection("followRequests").document(requester.uid)
            val outgoingRef = db.collection("users").document(requester.uid).collection("outgoingFollowRequests").document(uid)
            val alertRef = db.collection("users").document(requester.uid).collection("alerts").document()
            path = followerRef.path

            val batch = db.batch()
            batch.set(
                followerRef,
                buildFollowRecordMap(
                    uid = requester.uid,
                    alias = requester.alias,
                    displayName = requester.displayName,
                    avatarBase64 = requester.avatarBase64
                )
            )
            batch.set(
                followingRef,
                buildFollowRecordMap(
                    uid = uid,
                    alias = actorProfile.alias,
                    displayName = actorProfile.displayName,
                    avatarBase64 = actorProfile.avatarBase64
                )
            )
            batch.set(
                alertRef,
                mapOf(
                    "recipientUid" to requester.uid,
                    "actorUid" to uid,
                    "actorAlias" to actorProfile.alias,
                    "type" to AlertType.FOLLOW_ACCEPTED.name,
                    "postId" to "",
                    "postPreview" to "Accepted your follow request",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.delete(incomingRef)
            batch.delete(outgoingRef)
            batch.commit().await()
            appendActivityLog(
                actionType = ActivityActionType.FOLLOW_REQUEST_ACCEPTED,
                summary = "Accepted @${requester.alias}'s follow request",
                targetId = requester.uid,
                targetAlias = requester.alias
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun declineFollowRequest(requesterUid: String): Result<Unit> {
        var path = "users/followRequests"
        return try {
            val uid = requireUserId()
            val incomingRef = db.collection("users").document(uid).collection("followRequests").document(requesterUid)
            val outgoingRef = db.collection("users").document(requesterUid).collection("outgoingFollowRequests").document(uid)
            path = incomingRef.path
            val batch = db.batch()
            batch.delete(incomingRef)
            batch.delete(outgoingRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFollower(followerUid: String): Result<Unit> {
        var path = "users/followers"
        return try {
            val uid = requireUserId()
            val followerRef = db.collection("users").document(uid).collection("followers").document(followerUid)
            val followingRef = db.collection("users").document(followerUid).collection("following").document(uid)
            path = followerRef.path
            val batch = db.batch()
            batch.delete(followerRef)
            batch.delete(followingRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun resolveUserIdByAlias(rawAlias: String): Result<String?> {
        val cleanAlias = rawAlias.trim().lowercase().removePrefix("@")
        val path = "aliases/$cleanAlias"
        return try {
            requireUserId()
            if (!isValidAliasFormat(cleanAlias)) return Result.success(null)
            val doc = db.collection("aliases").document(cleanAlias).get().await()
            Result.success(if (doc.exists()) doc.getString("uid") else null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    private suspend fun sendMentionAlerts(
        postId: String,
        actorProfile: UserProfile,
        bodyText: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        if (postId.isBlank() || bodyText.isBlank()) return
        val aliases = MentionUtils.extractMentionedAliases(bodyText)
            .filterNot { it.equals(actorProfile.alias, ignoreCase = true) }
        if (aliases.isEmpty()) return

        for (alias in aliases) {
            try {
                val aliasSnap = db.collection("aliases").document(alias).get().await()
                val targetUid = aliasSnap.getString("uid") ?: continue
                if (targetUid == uid) continue
                val profileSnap = db.collection("profiles").document(targetUid).get().await()
                val tagSetting = TagPermission.fromRaw(profileSnap.getString("tagPermission") ?: TagPermission.EVERYONE.name)
                if (tagSetting == TagPermission.NOBODY) continue

                val alertRef = db.collection("users").document(targetUid).collection("alerts").document()
                alertRef.set(
                    mapOf(
                        "recipientUid" to targetUid,
                        "actorUid" to uid,
                        "actorAlias" to actorProfile.alias,
                        "type" to AlertType.MENTION.name,
                        "postId" to postId,
                        "postPreview" to bodyText.trim().take(80),
                        "commentPreview" to bodyText.trim().take(100),
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                appendActivityLog(
                    actionType = ActivityActionType.MENTION_SENT,
                    summary = "Mentioned @$alias",
                    targetId = postId,
                    targetAlias = alias
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Best-effort mention alert delivery
            }
        }
    }

    private suspend fun appendActivityLog(
        actionType: ActivityActionType,
        summary: String,
        targetId: String = "",
        targetAlias: String = ""
    ) {
        val uid = auth.currentUser?.uid ?: return
        val cleanSummary = summary.trim().take(200).ifBlank { actionType.label }
        try {
            val entryRef = db.collection("users").document(uid).collection("activityLog").document()
            entryRef.set(
                mapOf(
                    "userId" to uid,
                    "actionType" to actionType.name,
                    "summary" to cleanSummary,
                    "targetId" to targetId.trim().take(128),
                    "targetAlias" to targetAlias.trim().take(30),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best-effort activity audit entry
        }
    }

    suspend fun deleteActivityLogEntry(entryId: String): Result<Unit> {
        var path = "users/activityLog"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("activityLog").document(entryId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearActivityLog(): Result<Unit> {
        var path = "users/activityLog"
        return try {
            val uid = requireUserId()
            path = "users/$uid/activityLog"
            val snap = db.collection("users").document(uid).collection("activityLog").get().await()
            snap.documents.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchPersonalDataSummary(profile: UserProfile): Result<PersonalDataSummary> {
        val path = "users"
        return try {
            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid).get().await()
            val postsSnap = db.collection("posts").whereEqualTo("authorId", uid).get().await()
            val blocksSnap = db.collection("users").document(uid).collection("blocks").get().await()
            Result.success(
                PersonalDataSummary(
                    alias = profile.alias,
                    email = userDoc.getString("email") ?: (auth.currentUser?.email ?: ""),
                    bio = profile.bio,
                    postCount = postsSnap.size(),
                    blockedCount = blocksSnap.size(),
                    profileHidden = profile.profileHidden,
                    tagPermission = TagPermission.fromRaw(profile.tagPermission)
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun buildPersonalDataExportJson(profile: UserProfile): Result<String> {
        val path = "users"
        return try {
            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid).get().await()
            val postsSnap = db.collection("posts").whereEqualTo("authorId", uid).get().await()
            val savedSnap = db.collection("users").document(uid).collection("savedPosts").get().await()
            val collectionsSnap = db.collection("users").document(uid).collection("savedCollections").get().await()
            val blocksSnap = db.collection("users").document(uid).collection("blocks").get().await()
            val mutedSnap = db.collection("users").document(uid).collection("mutedKeywords").get().await()
            val logSnap = db.collection("users").document(uid).collection("activityLog").limit(100).get().await()

            val root = org.json.JSONObject().apply {
                put("exportedAtIso", java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).format(Date()))
                put("account", org.json.JSONObject().apply {
                    put("uid", uid)
                    put("alias", profile.alias)
                    put("displayName", profile.displayName)
                    put("email", userDoc.getString("email") ?: (auth.currentUser?.email ?: ""))
                    put("bio", profile.bio)
                    put("accountType", profile.accountType)
                    put("privateAccount", profile.privateAccount)
                    put("profileHidden", profile.profileHidden)
                    put("tagPermission", profile.tagPermission)
                    put("autoArchivePolicy", profile.autoArchivePolicy)
                })
                put("posts", org.json.JSONArray().apply {
                    postsSnap.documents.forEach { d ->
                        put(org.json.JSONObject().apply {
                            put("id", d.id)
                            put("circle", d.getString("circle") ?: "")
                            put("caption", d.getString("caption") ?: "")
                            put("locationLabel", d.getString("locationLabel") ?: "")
                            put("archived", d.getBoolean("archived") ?: false)
                            put("pinned", d.getBoolean("pinned") ?: false)
                            put("reactionCount", d.getLong("reactionCount") ?: 0L)
                            put("commentCount", d.getLong("commentCount") ?: 0L)
                        })
                    }
                })
                put("savedCollections", org.json.JSONArray().apply {
                    collectionsSnap.documents.forEach { d -> put(d.getString("name") ?: "") }
                })
                put("savedPostIds", org.json.JSONArray().apply {
                    savedSnap.documents.forEach { d -> put(d.id) }
                })
                put("blockedAliases", org.json.JSONArray().apply {
                    blocksSnap.documents.forEach { d -> put(d.getString("blockedAlias") ?: "") }
                })
                put("mutedKeywords", org.json.JSONArray().apply {
                    mutedSnap.documents.forEach { d -> put(d.getString("keyword") ?: "") }
                })
                put("recentActivityLog", org.json.JSONArray().apply {
                    logSnap.documents.forEach { d ->
                        put(org.json.JSONObject().apply {
                            put("type", d.getString("actionType") ?: "")
                            put("summary", d.getString("summary") ?: "")
                        })
                    }
                })
            }
            appendActivityLog(
                actionType = ActivityActionType.DATA_EXPORTED,
                summary = "Exported personal haven archive (.json)",
                targetId = uid
            )
            Result.success(root.toString(2))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(alias: String): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val ownPosts = db.collection("posts").whereEqualTo("authorId", uid).get().await()
            val ownStories = db.collection("stories").whereEqualTo("authorId", uid).get().await()
            val blocks = db.collection("users").document(uid).collection("blocks").get().await()
            val mutedKeywords = db.collection("users").document(uid).collection("mutedKeywords").get().await()
            val closeFriends = db.collection("users").document(uid).collection("closeFriends").get().await()
            val drafts = db.collection("users").document(uid).collection("drafts").get().await()
            val liked = db.collection("users").document(uid).collection("likedPosts").get().await()
            val savedCollections = db.collection("users").document(uid).collection("savedCollections").get().await()
            val saved = db.collection("users").document(uid).collection("savedPosts").get().await()
            val scheduled = db.collection("users").document(uid).collection("scheduledPosts").get().await()
            val alerts = db.collection("users").document(uid).collection("alerts").get().await()
            val followers = db.collection("users").document(uid).collection("followers").get().await()
            val following = db.collection("users").document(uid).collection("following").get().await()
            val incomingReqs = db.collection("users").document(uid).collection("followRequests").get().await()
            val outgoingReqs = db.collection("users").document(uid).collection("outgoingFollowRequests").get().await()
            val activityLog = db.collection("users").document(uid).collection("activityLog").get().await()
            val catalog = db.collection("profiles").document(uid).collection("catalog").get().await()
            val highlights = db.collection("profiles").document(uid).collection("highlights").get().await()

            val refs = buildList {
                ownPosts.documents.forEach { add(it.reference) }
                ownStories.documents.forEach { add(it.reference) }
                blocks.documents.forEach { add(it.reference) }
                mutedKeywords.documents.forEach { add(it.reference) }
                closeFriends.documents.forEach { add(it.reference) }
                drafts.documents.forEach { add(it.reference) }
                liked.documents.forEach { add(it.reference) }
                savedCollections.documents.forEach { add(it.reference) }
                saved.documents.forEach { add(it.reference) }
                scheduled.documents.forEach { add(it.reference) }
                alerts.documents.forEach { add(it.reference) }
                followers.documents.forEach { add(it.reference) }
                following.documents.forEach { add(it.reference) }
                incomingReqs.documents.forEach { add(it.reference) }
                outgoingReqs.documents.forEach { add(it.reference) }
                activityLog.documents.forEach { add(it.reference) }
                catalog.documents.forEach { add(it.reference) }
                highlights.documents.forEach { add(it.reference) }
                if (alias.isNotBlank()) add(db.collection("aliases").document(alias))
                add(db.collection("profiles").document(uid))
                add(db.collection("users").document(uid))
            }

            refs.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    companion object {
        private val ALIAS_REGEX = Regex("^[a-z0-9_]{3,20}$")
        fun isValidAliasFormat(alias: String): Boolean = ALIAS_REGEX.matches(alias.trim().lowercase())
    }
}
