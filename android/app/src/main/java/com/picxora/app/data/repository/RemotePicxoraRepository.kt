package com.picxora.app.data.repository

import android.content.Context
import android.net.Uri
import com.picxora.app.data.model.*
import com.picxora.app.data.remote.MultipartUtils
import com.picxora.app.data.remote.RetrofitClient

class RemotePicxoraRepository(
    private val context: Context,
    private val retrofitClient: RetrofitClient
) : PicxoraRepository {

    private fun api() = retrofitClient.api()

    override suspend fun login(identifier: String, password: String): AuthResponse =
        api().login(LoginRequest(identifier, password))

    override suspend fun register(
        username: String,
        fullName: String,
        email: String,
        password: String,
        preferredLang: String
    ): AuthResponse = api().register(
        RegisterRequest(username, fullName, email, password, preferredLang)
    )

    override suspend fun getFeed(scope: String): FeedResponse = api().getFeed(scope = scope)

    override suspend fun getExplore(query: String): FeedResponse = api().getExplore(query = query)

    override suspend fun getSavedPosts(): FeedResponse = api().getSavedPosts()

    override suspend fun createPost(
        imageUri: Uri,
        caption: String,
        location: String
    ): PostSingleResponse {
        val imagePart = MultipartUtils.uriToImagePart(context, imageUri, "image")
        return api().createPost(
            image = imagePart,
            caption = MultipartUtils.textPart(caption),
            location = MultipartUtils.textPart(location)
        )
    }

    override suspend fun deletePost(postId: String): DeleteResponse = api().deletePost(postId)

    override suspend fun toggleLike(postId: String): LikeResponse = api().toggleLike(postId)

    override suspend fun toggleBookmark(postId: String): BookmarkResponse =
        api().toggleBookmark(postId)

    override suspend fun getComments(postId: String): CommentsResponse = api().getComments(postId)

    override suspend fun addComment(postId: String, body: String): CommentSingleResponse =
        api().addComment(postId, CreateCommentRequest(body))

    override suspend fun deleteComment(commentId: String, postId: String): DeleteResponse =
        api().deleteComment(commentId)

    override suspend fun getStories(): StoriesResponse = api().getStories()

    override suspend fun createStory(imageUri: Uri, caption: String): StorySingleResponse {
        val imagePart = MultipartUtils.uriToImagePart(context, imageUri, "image")
        return api().createStory(imagePart, MultipartUtils.textPart(caption))
    }

    override suspend fun markStoryViewed(storyId: String): StoryViewResponse =
        api().markStoryViewed(storyId)

    override suspend fun deleteStory(storyId: String): DeleteResponse = api().deleteStory(storyId)

    override suspend fun searchUsers(query: String): UsersListResponse = api().searchUsers(query)

    override suspend fun getUserProfile(username: String): ProfileResponse =
        api().getUserProfile(username)

    override suspend fun updateProfile(
        fullName: String,
        bio: String,
        preferredLang: String,
        avatarUri: Uri?
    ): MeResponse {
        return if (avatarUri != null) {
            val avatarPart = MultipartUtils.uriToImagePart(context, avatarUri, "avatar")
            api().updateProfileMultipart(
                avatar = avatarPart,
                fullName = MultipartUtils.textPart(fullName),
                bio = MultipartUtils.textPart(bio),
                preferredLang = MultipartUtils.textPart(preferredLang)
            )
        } else {
            api().updateProfileJson(UpdateProfileRequest(fullName, bio, preferredLang))
        }
    }

    override suspend fun toggleFollow(userId: String): FollowResponse = api().toggleFollow(userId)

    override suspend fun getFollowers(userId: String): UsersListResponse = api().getFollowers(userId)

    override suspend fun getFollowing(userId: String): UsersListResponse = api().getFollowing(userId)

    override suspend fun getConversations(): ConversationsResponse = api().getConversations()

    override suspend fun getMessagesThread(partnerId: String): MessagesThreadResponse =
        api().getMessagesThread(partnerId)

    override suspend fun sendMessage(partnerId: String, body: String): MessageSingleResponse =
        api().sendMessage(partnerId, SendMessageRequest(body))
}
