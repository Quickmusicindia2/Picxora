package com.picxora.app.data.repository

import android.content.Context
import android.net.Uri
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.picxora.app.data.local.ImageCompressor
import com.picxora.app.data.local.SessionManager
import com.picxora.app.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class FirebasePicxoraRepository(
    private val context: Context,
    private val sessionManager: SessionManager
) : PicxoraRepository {

    private fun ensureInitialized() {
        if (FirebaseApp.getApps(context).isNotEmpty()) return
        val cfg = sessionManager.firebaseConfig.value
        if (!cfg.isComplete()) {
            throw IllegalStateException(
                "Firebase is not configured yet. Tap the Settings (⚙️) icon to enter your Firebase config or switch to Custom Server."
            )
        }
        val options = FirebaseOptions.Builder()
            .setApiKey(cfg.apiKey)
            .setApplicationId(cfg.appId)
            .setProjectId(cfg.projectId)
            .apply {
                if (cfg.storageBucket.isNotBlank()) setStorageBucket(cfg.storageBucket)
            }
            .build()
        FirebaseApp.initializeApp(context, options)
    }

    private fun auth(): FirebaseAuth {
        ensureInitialized()
        return FirebaseAuth.getInstance()
    }

    private fun db(): FirebaseFirestore {
        ensureInitialized()
        return FirebaseFirestore.getInstance()
    }

    private suspend fun <T> withFirebaseTimeout(action: String, block: suspend () -> T): T =
        withTimeoutOrNull(15_000L) { block() }
            ?: throw IllegalStateException(
                "$action timed out. Check internet and verify Cloud Firestore Database + Auth are enabled in Firebase Console."
            )

    private fun requireUid(): String =
        auth().currentUser?.uid
            ?: sessionManager.currentUser.value?.id?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Not logged in")

    private fun nowIso(millis: Long = System.currentTimeMillis()): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(Date(millis))
    }

    private suspend fun uploadImage(folder: String, uri: Uri): String = withContext(Dispatchers.IO) {
        val isAvatar = folder == "avatars"
        ImageCompressor.compressToDataUri(
            context = context,
            uri = uri,
            maxDimension = if (isAvatar) 320 else 720,
            maxBytes = if (isAvatar) 120_000 else 240_000
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun stringList(doc: DocumentSnapshot, field: String): List<String> =
        (doc.get(field) as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()

    private suspend fun ensureOwnUserDoc(
        uid: String,
        username: String,
        fullName: String,
        email: String,
        preferredLang: String = "en"
    ): DocumentSnapshot {
        val docRef = db().collection("users").document(uid)
        val existing = docRef.get().await()
        if (existing.exists()) return existing

        val cleanUsername = username.trim().lowercase()
            .replace(Regex("[^a-z0-9_.]"), "")
            .ifBlank { "user_${uid.take(6).lowercase()}" }
        val cleanName = fullName.trim().ifBlank { cleanUsername }
        val data = hashMapOf(
            "username" to cleanUsername,
            "fullName" to cleanName,
            "email" to email.trim().lowercase(),
            "bio" to "",
            "avatarUrl" to "",
            "preferredLang" to preferredLang,
            "createdAt" to nowIso(),
            "followers" to emptyList<String>(),
            "following" to emptyList<String>()
        )
        docRef.set(data).await()
        return docRef.get().await()
    }

    private fun docToUser(
        doc: DocumentSnapshot,
        myUid: String,
        postsCount: Int = 0
    ): UserDto {
        val followers = stringList(doc, "followers")
        val following = stringList(doc, "following")
        return UserDto(
            id = doc.id,
            username = doc.getString("username").orEmpty(),
            fullName = doc.getString("fullName").orEmpty(),
            email = doc.getString("email").orEmpty(),
            bio = doc.getString("bio").orEmpty(),
            avatarUrl = doc.getString("avatarUrl").orEmpty(),
            preferredLang = doc.getString("preferredLang") ?: "en",
            createdAt = doc.getString("createdAt").orEmpty(),
            postsCount = postsCount,
            followersCount = followers.size,
            followingCount = following.size,
            isFollowing = followers.contains(myUid),
            isOwnProfile = doc.id == myUid
        )
    }

    private fun docToPost(doc: DocumentSnapshot, myUid: String): PostDto {
        val likedBy = stringList(doc, "likedBy")
        val bookmarkedBy = stringList(doc, "bookmarkedBy")
        return PostDto(
            id = doc.id,
            imageUrl = doc.getString("imageUrl").orEmpty(),
            caption = doc.getString("caption").orEmpty(),
            location = doc.getString("location").orEmpty(),
            createdAt = doc.getString("createdAt").orEmpty(),
            likesCount = likedBy.size,
            commentsCount = (doc.getLong("commentsCount") ?: 0L).toInt(),
            isLiked = likedBy.contains(myUid),
            isBookmarked = bookmarkedBy.contains(myUid),
            author = AuthorDto(
                id = doc.getString("authorId").orEmpty(),
                username = doc.getString("authorUsername").orEmpty(),
                fullName = doc.getString("authorFullName").orEmpty(),
                avatarUrl = doc.getString("authorAvatarUrl").orEmpty()
            )
        )
    }

    override suspend fun login(identifier: String, password: String): AuthResponse =
        withFirebaseTimeout("Firebase Login") {
            val clean = identifier.trim().lowercase()
            val email = if (clean.contains("@")) {
                clean
            } else {
                val snap = db().collection("users")
                    .whereEqualTo("username", clean)
                    .limit(1)
                    .get()
                    .await()
                val userDoc = snap.documents.firstOrNull()
                    ?: throw IllegalStateException("Invalid credentials")
                userDoc.getString("email")
                    ?: throw IllegalStateException("Invalid credentials")
            }

            val result = auth().signInWithEmailAndPassword(email, password).await()
            val fbUser = result.user ?: throw IllegalStateException("Login failed")
            val doc = ensureOwnUserDoc(
                uid = fbUser.uid,
                username = email.substringBefore("@"),
                fullName = fbUser.displayName ?: email.substringBefore("@"),
                email = email,
                preferredLang = sessionManager.language.value.code
            )
            val user = docToUser(doc, fbUser.uid)
            AuthResponse(token = fbUser.uid, user = user)
        }

    override suspend fun register(
        username: String,
        fullName: String,
        email: String,
        password: String,
        preferredLang: String
    ): AuthResponse = withFirebaseTimeout("Firebase Register") {
        val cleanUsername = username.trim().lowercase()
        val cleanFullName = fullName.trim()
        val cleanEmail = email.trim().lowercase()

        if (!Regex("^[a-z0-9_.]{3,30}$").matches(cleanUsername)) {
            throw IllegalArgumentException("Username must be 3-30 characters (letters, numbers, _ or .)")
        }
        if (cleanFullName.length < 2) {
            throw IllegalArgumentException("Full name is required")
        }
        if (!cleanEmail.contains("@")) {
            throw IllegalArgumentException("Valid email is required")
        }
        if (password.length < 6) {
            throw IllegalArgumentException("Password must be at least 6 characters")
        }

        val existing = db().collection("users")
            .whereEqualTo("username", cleanUsername)
            .limit(1)
            .get()
            .await()
        if (!existing.isEmpty) {
            throw IllegalStateException("Username already exists")
        }

        val authResult = auth().createUserWithEmailAndPassword(cleanEmail, password).await()
        val fbUser = authResult.user ?: throw IllegalStateException("Registration failed")
        val createdAt = nowIso()

        val data = hashMapOf(
            "username" to cleanUsername,
            "fullName" to cleanFullName,
            "email" to cleanEmail,
            "bio" to "",
            "avatarUrl" to "",
            "preferredLang" to preferredLang,
            "createdAt" to createdAt,
            "followers" to emptyList<String>(),
            "following" to emptyList<String>()
        )
        db().collection("users").document(fbUser.uid).set(data).await()

        val user = UserDto(
            id = fbUser.uid,
            username = cleanUsername,
            fullName = cleanFullName,
            email = cleanEmail,
            preferredLang = preferredLang,
            createdAt = createdAt,
            isOwnProfile = true
        )
        AuthResponse(token = fbUser.uid, user = user)
    }

    override suspend fun getFeed(scope: String): FeedResponse {
        val myUid = requireUid()
        val allPosts = db().collection("posts").get().await()
            .documents
            .sortedByDescending { it.getLong("createdAtMillis") ?: 0L }

        val filtered = if (scope == "discover") {
            allPosts
        } else {
            val myDoc = db().collection("users").document(myUid).get().await()
            val allowed = stringList(myDoc, "following").toSet() + myUid
            allPosts.filter { allowed.contains(it.getString("authorId")) }
        }
        return FeedResponse(posts = filtered.take(30).map { docToPost(it, myUid) })
    }

    override suspend fun getExplore(query: String): FeedResponse {
        val myUid = requireUid()
        val q = query.trim().lowercase()
        val docs = db().collection("posts").get().await()
            .documents
            .sortedByDescending { it.getLong("createdAtMillis") ?: 0L }

        val filtered = if (q.isBlank()) {
            docs
        } else {
            docs.filter { d ->
                d.getString("caption").orEmpty().lowercase().contains(q) ||
                    d.getString("location").orEmpty().lowercase().contains(q) ||
                    d.getString("authorUsername").orEmpty().lowercase().contains(q) ||
                    d.getString("authorFullName").orEmpty().lowercase().contains(q)
            }
        }
        return FeedResponse(posts = filtered.take(45).map { docToPost(it, myUid) })
    }

    override suspend fun getSavedPosts(): FeedResponse {
        val myUid = requireUid()
        val docs = db().collection("posts")
            .whereArrayContains("bookmarkedBy", myUid)
            .get()
            .await()
            .documents
            .sortedByDescending { it.getLong("createdAtMillis") ?: 0L }
        return FeedResponse(posts = docs.map { docToPost(it, myUid) })
    }

    override suspend fun createPost(
        imageUri: Uri,
        caption: String,
        location: String
    ): PostSingleResponse {
        val myUid = requireUid()
        val userDoc = db().collection("users").document(myUid).get().await()
        val username = userDoc.getString("username") ?: sessionManager.currentUser.value?.username.orEmpty()
        val fullName = userDoc.getString("fullName") ?: sessionManager.currentUser.value?.fullName.orEmpty()
        val avatarUrl = userDoc.getString("avatarUrl") ?: sessionManager.currentUser.value?.avatarUrl.orEmpty()

        val imageUrl = uploadImage("posts", imageUri)
        val now = System.currentTimeMillis()
        val createdAt = nowIso(now)
        val docRef = db().collection("posts").document()

        val payload = hashMapOf(
            "authorId" to myUid,
            "authorUsername" to username,
            "authorFullName" to fullName,
            "authorAvatarUrl" to avatarUrl,
            "imageUrl" to imageUrl,
            "caption" to caption.trim(),
            "location" to location.trim(),
            "createdAt" to createdAt,
            "createdAtMillis" to now,
            "likedBy" to emptyList<String>(),
            "bookmarkedBy" to emptyList<String>(),
            "commentsCount" to 0
        )
        docRef.set(payload).await()

        val post = PostDto(
            id = docRef.id,
            imageUrl = imageUrl,
            caption = caption.trim(),
            location = location.trim(),
            createdAt = createdAt,
            likesCount = 0,
            commentsCount = 0,
            isLiked = false,
            isBookmarked = false,
            author = AuthorDto(myUid, username, fullName, avatarUrl)
        )
        return PostSingleResponse(post)
    }

    override suspend fun deletePost(postId: String): DeleteResponse {
        requireUid()
        db().collection("posts").document(postId).delete().await()
        return DeleteResponse(deleted = true)
    }

    override suspend fun toggleLike(postId: String): LikeResponse {
        val myUid = requireUid()
        val ref = db().collection("posts").document(postId)
        val snap = ref.get().await()
        val current = stringList(snap, "likedBy")
        val nowLiked = !current.contains(myUid)
        if (nowLiked) {
            ref.update("likedBy", FieldValue.arrayUnion(myUid)).await()
        } else {
            ref.update("likedBy", FieldValue.arrayRemove(myUid)).await()
        }
        val count = if (nowLiked) (current.size + 1) else (current.size - 1).coerceAtLeast(0)
        return LikeResponse(liked = nowLiked, likesCount = count)
    }

    override suspend fun toggleBookmark(postId: String): BookmarkResponse {
        val myUid = requireUid()
        val ref = db().collection("posts").document(postId)
        val snap = ref.get().await()
        val current = stringList(snap, "bookmarkedBy")
        val nowSaved = !current.contains(myUid)
        if (nowSaved) {
            ref.update("bookmarkedBy", FieldValue.arrayUnion(myUid)).await()
        } else {
            ref.update("bookmarkedBy", FieldValue.arrayRemove(myUid)).await()
        }
        return BookmarkResponse(bookmarked = nowSaved)
    }

    override suspend fun getComments(postId: String): CommentsResponse {
        requireUid()
        val docs = db().collection("posts").document(postId)
            .collection("comments")
            .get()
            .await()
            .documents
            .sortedBy { it.getLong("createdAtMillis") ?: 0L }

        val comments = docs.map { d ->
            CommentDto(
                id = d.id,
                postId = postId,
                body = d.getString("body").orEmpty(),
                createdAt = d.getString("createdAt").orEmpty(),
                author = AuthorDto(
                    id = d.getString("authorId").orEmpty(),
                    username = d.getString("authorUsername").orEmpty(),
                    fullName = d.getString("authorFullName").orEmpty(),
                    avatarUrl = d.getString("authorAvatarUrl").orEmpty()
                )
            )
        }
        return CommentsResponse(comments = comments)
    }

    override suspend fun addComment(postId: String, body: String): CommentSingleResponse {
        val myUid = requireUid()
        val userDoc = db().collection("users").document(myUid).get().await()
        val username = userDoc.getString("username") ?: sessionManager.currentUser.value?.username.orEmpty()
        val fullName = userDoc.getString("fullName") ?: sessionManager.currentUser.value?.fullName.orEmpty()
        val avatarUrl = userDoc.getString("avatarUrl") ?: sessionManager.currentUser.value?.avatarUrl.orEmpty()

        val now = System.currentTimeMillis()
        val createdAt = nowIso(now)
        val postRef = db().collection("posts").document(postId)
        val commentRef = postRef.collection("comments").document()

        val payload = hashMapOf(
            "authorId" to myUid,
            "authorUsername" to username,
            "authorFullName" to fullName,
            "authorAvatarUrl" to avatarUrl,
            "body" to body.trim(),
            "createdAt" to createdAt,
            "createdAtMillis" to now
        )
        commentRef.set(payload).await()
        postRef.update("commentsCount", FieldValue.increment(1)).await()

        return CommentSingleResponse(
            CommentDto(
                id = commentRef.id,
                postId = postId,
                body = body.trim(),
                createdAt = createdAt,
                author = AuthorDto(myUid, username, fullName, avatarUrl)
            )
        )
    }

    override suspend fun deleteComment(commentId: String, postId: String): DeleteResponse {
        requireUid()
        if (postId.isNotBlank()) {
            val postRef = db().collection("posts").document(postId)
            postRef.collection("comments").document(commentId).delete().await()
            postRef.update("commentsCount", FieldValue.increment(-1)).await()
        }
        return DeleteResponse(deleted = true)
    }

    override suspend fun getStories(): StoriesResponse {
        val myUid = requireUid()
        val now = System.currentTimeMillis()
        val docs = db().collection("stories")
            .whereGreaterThan("expiresAtMillis", now)
            .get()
            .await()
            .documents
            .sortedBy { it.getLong("createdAtMillis") ?: 0L }

        val grouped = linkedMapOf<String, MutableList<DocumentSnapshot>>()
        for (doc in docs) {
            val uid = doc.getString("authorId").orEmpty()
            grouped.getOrPut(uid) { mutableListOf() }.add(doc)
        }

        val groups = grouped.entries.sortedBy { if (it.key == myUid) 0 else 1 }.map { (uid, list) ->
            val first = list.first()
            val stories = list.map { d ->
                val viewedBy = stringList(d, "viewedBy")
                StoryDto(
                    id = d.id,
                    imageUrl = d.getString("imageUrl").orEmpty(),
                    caption = d.getString("caption").orEmpty(),
                    createdAt = d.getString("createdAt").orEmpty(),
                    expiresAt = d.getString("expiresAt").orEmpty(),
                    isViewed = viewedBy.contains(myUid)
                )
            }
            StoryGroupDto(
                author = AuthorDto(
                    id = uid,
                    username = first.getString("authorUsername").orEmpty(),
                    fullName = first.getString("authorFullName").orEmpty(),
                    avatarUrl = first.getString("authorAvatarUrl").orEmpty()
                ),
                isOwn = uid == myUid,
                hasUnseen = stories.any { !it.isViewed },
                stories = stories
            )
        }
        return StoriesResponse(groups = groups)
    }

    override suspend fun createStory(imageUri: Uri, caption: String): StorySingleResponse {
        val myUid = requireUid()
        val userDoc = db().collection("users").document(myUid).get().await()
        val username = userDoc.getString("username") ?: sessionManager.currentUser.value?.username.orEmpty()
        val fullName = userDoc.getString("fullName") ?: sessionManager.currentUser.value?.fullName.orEmpty()
        val avatarUrl = userDoc.getString("avatarUrl") ?: sessionManager.currentUser.value?.avatarUrl.orEmpty()

        val imageUrl = uploadImage("stories", imageUri)
        val now = System.currentTimeMillis()
        val expires = now + 86_400_000L
        val createdAt = nowIso(now)
        val expiresAt = nowIso(expires)

        val ref = db().collection("stories").document()
        ref.set(
            hashMapOf(
                "authorId" to myUid,
                "authorUsername" to username,
                "authorFullName" to fullName,
                "authorAvatarUrl" to avatarUrl,
                "imageUrl" to imageUrl,
                "caption" to caption.trim(),
                "createdAt" to createdAt,
                "createdAtMillis" to now,
                "expiresAt" to expiresAt,
                "expiresAtMillis" to expires,
                "viewedBy" to emptyList<String>()
            )
        ).await()

        return StorySingleResponse(
            StoryDto(
                id = ref.id,
                imageUrl = imageUrl,
                caption = caption.trim(),
                createdAt = createdAt,
                expiresAt = expiresAt,
                isViewed = false
            )
        )
    }

    override suspend fun markStoryViewed(storyId: String): StoryViewResponse {
        val myUid = requireUid()
        db().collection("stories").document(storyId)
            .update("viewedBy", FieldValue.arrayUnion(myUid))
            .await()
        return StoryViewResponse(viewed = true)
    }

    override suspend fun deleteStory(storyId: String): DeleteResponse {
        requireUid()
        db().collection("stories").document(storyId).delete().await()
        return DeleteResponse(deleted = true)
    }

    override suspend fun searchUsers(query: String): UsersListResponse {
        val myUid = requireUid()
        val q = query.trim().lowercase()
        val docs = db().collection("users").get().await().documents
        val filtered = if (q.isBlank()) {
            docs
        } else {
            docs.filter { d ->
                d.getString("username").orEmpty().lowercase().contains(q) ||
                    d.getString("fullName").orEmpty().lowercase().contains(q)
            }
        }
        val users = filtered.take(30).map { d ->
            val followers = stringList(d, "followers")
            UserSummaryDto(
                id = d.id,
                username = d.getString("username").orEmpty(),
                fullName = d.getString("fullName").orEmpty(),
                bio = d.getString("bio").orEmpty(),
                avatarUrl = d.getString("avatarUrl").orEmpty(),
                isFollowing = followers.contains(myUid)
            )
        }
        return UsersListResponse(users = users)
    }

    override suspend fun getUserProfile(username: String): ProfileResponse {
        val myUid = requireUid()
        val clean = username.trim().lowercase()
        val snap = db().collection("users")
            .whereEqualTo("username", clean)
            .limit(1)
            .get()
            .await()

        val userDoc = snap.documents.firstOrNull() ?: run {
            val sessionUser = sessionManager.currentUser.value
            val fbUser = auth().currentUser
            if (sessionUser != null && sessionUser.username.lowercase() == clean) {
                ensureOwnUserDoc(
                    uid = myUid,
                    username = sessionUser.username,
                    fullName = sessionUser.fullName,
                    email = fbUser?.email ?: sessionUser.email,
                    preferredLang = sessionManager.language.value.code
                )
            } else {
                throw IllegalStateException("User not found")
            }
        }

        val postDocs = db().collection("posts")
            .whereEqualTo("authorId", userDoc.id)
            .get()
            .await()
            .documents
            .sortedByDescending { it.getLong("createdAtMillis") ?: 0L }

        return ProfileResponse(
            user = docToUser(userDoc, myUid, postsCount = postDocs.size),
            posts = postDocs.map { docToPost(it, myUid) }
        )
    }

    override suspend fun updateProfile(
        fullName: String,
        bio: String,
        preferredLang: String,
        avatarUri: Uri?
    ): MeResponse {
        val myUid = requireUid()
        val userRef = db().collection("users").document(myUid)
        val existing = userRef.get().await()
        val newAvatarUrl = if (avatarUri != null) {
            uploadImage("avatars", avatarUri)
        } else {
            existing.getString("avatarUrl").orEmpty()
        }

        val updates = mapOf(
            "fullName" to fullName.trim(),
            "bio" to bio.trim(),
            "preferredLang" to preferredLang,
            "avatarUrl" to newAvatarUrl
        )
        userRef.update(updates).await()
        val updatedDoc = userRef.get().await()
        return MeResponse(user = docToUser(updatedDoc, myUid))
    }

    override suspend fun toggleFollow(userId: String): FollowResponse {
        val myUid = requireUid()
        if (userId == myUid) throw IllegalArgumentException("Cannot follow yourself")

        val targetRef = db().collection("users").document(userId)
        val myRef = db().collection("users").document(myUid)
        val targetDoc = targetRef.get().await()
        val currentFollowers = stringList(targetDoc, "followers")
        val nowFollowing = !currentFollowers.contains(myUid)

        val batch = db().batch()
        if (nowFollowing) {
            batch.update(targetRef, "followers", FieldValue.arrayUnion(myUid))
            batch.update(myRef, "following", FieldValue.arrayUnion(userId))
        } else {
            batch.update(targetRef, "followers", FieldValue.arrayRemove(myUid))
            batch.update(myRef, "following", FieldValue.arrayRemove(userId))
        }
        batch.commit().await()

        val count = if (nowFollowing) (currentFollowers.size + 1) else (currentFollowers.size - 1).coerceAtLeast(0)
        return FollowResponse(following = nowFollowing, followersCount = count)
    }

    override suspend fun getFollowers(userId: String): UsersListResponse =
        loadConnectionUsers(userId, "followers")

    override suspend fun getFollowing(userId: String): UsersListResponse =
        loadConnectionUsers(userId, "following")

    private suspend fun loadConnectionUsers(userId: String, field: String): UsersListResponse {
        val myUid = requireUid()
        val doc = db().collection("users").document(userId).get().await()
        val ids = stringList(doc, field)
        val users = ids.mapNotNull { id ->
            val uDoc = db().collection("users").document(id).get().await()
            if (!uDoc.exists()) null
            else UserSummaryDto(
                id = uDoc.id,
                username = uDoc.getString("username").orEmpty(),
                fullName = uDoc.getString("fullName").orEmpty(),
                bio = uDoc.getString("bio").orEmpty(),
                avatarUrl = uDoc.getString("avatarUrl").orEmpty(),
                isFollowing = stringList(uDoc, "followers").contains(myUid)
            )
        }
        return UsersListResponse(users = users)
    }

    override suspend fun getConversations(): ConversationsResponse {
        val myUid = requireUid()
        val chatDocs = db().collection("chats")
            .whereArrayContains("participants", myUid)
            .get()
            .await()
            .documents
            .sortedByDescending { it.getLong("lastMessageMillis") ?: 0L }

        val convos = chatDocs.mapNotNull { doc ->
            val participants = stringList(doc, "participants")
            val partnerId = participants.firstOrNull { it != myUid } ?: return@mapNotNull null
            val pDoc = db().collection("users").document(partnerId).get().await()
            if (!pDoc.exists()) return@mapNotNull null
            val unreadFor = stringList(doc, "unreadFor")
            ConversationDto(
                partner = AuthorDto(
                    id = pDoc.id,
                    username = pDoc.getString("username").orEmpty(),
                    fullName = pDoc.getString("fullName").orEmpty(),
                    avatarUrl = pDoc.getString("avatarUrl").orEmpty()
                ),
                lastMessage = doc.getString("lastMessage").orEmpty(),
                lastMessageAt = doc.getString("lastMessageAt").orEmpty(),
                unreadCount = if (unreadFor.contains(myUid)) 1 else 0
            )
        }
        return ConversationsResponse(conversations = convos)
    }

    override suspend fun getMessagesThread(partnerId: String): MessagesThreadResponse {
        val myUid = requireUid()
        val pDoc = db().collection("users").document(partnerId).get().await()
        val partner = AuthorDto(
            id = pDoc.id,
            username = pDoc.getString("username").orEmpty(),
            fullName = pDoc.getString("fullName").orEmpty(),
            avatarUrl = pDoc.getString("avatarUrl").orEmpty()
        )

        val chatId = listOf(myUid, partnerId).sorted().joinToString("_")
        val chatRef = db().collection("chats").document(chatId)
        runCatching {
            chatRef.update("unreadFor", FieldValue.arrayRemove(myUid)).await()
        }

        val msgs = chatRef.collection("messages")
            .get()
            .await()
            .documents
            .sortedBy { it.getLong("createdAtMillis") ?: 0L }
            .map { m ->
                DirectMessageDto(
                    id = m.id,
                    senderId = m.getString("senderId").orEmpty(),
                    receiverId = m.getString("receiverId").orEmpty(),
                    body = m.getString("body").orEmpty(),
                    createdAt = m.getString("createdAt").orEmpty()
                )
            }

        return MessagesThreadResponse(partner = partner, messages = msgs)
    }

    override suspend fun sendMessage(partnerId: String, body: String): MessageSingleResponse {
        val myUid = requireUid()
        val text = body.trim()
        val now = System.currentTimeMillis()
        val createdAt = nowIso(now)
        val chatId = listOf(myUid, partnerId).sorted().joinToString("_")
        val chatRef = db().collection("chats").document(chatId)
        val msgRef = chatRef.collection("messages").document()

        chatRef.set(
            hashMapOf(
                "participants" to listOf(myUid, partnerId).sorted(),
                "lastMessage" to text,
                "lastMessageAt" to createdAt,
                "lastMessageMillis" to now,
                "unreadFor" to listOf(partnerId)
            )
        ).await()

        msgRef.set(
            hashMapOf(
                "senderId" to myUid,
                "receiverId" to partnerId,
                "body" to text,
                "createdAt" to createdAt,
                "createdAtMillis" to now
            )
        ).await()

        return MessageSingleResponse(
            DirectMessageDto(
                id = msgRef.id,
                senderId = myUid,
                receiverId = partnerId,
                body = text,
                createdAt = createdAt
            )
        )
    }
}
