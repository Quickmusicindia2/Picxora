package com.picxora.app.data.repository

import android.net.Uri
import com.picxora.app.data.model.*

interface PicxoraRepository {
    suspend fun login(identifier: String, password: String): AuthResponse
    suspend fun register(
        username: String,
        fullName: String,
        email: String,
        password: String,
        preferredLang: String
    ): AuthResponse

    suspend fun getFeed(scope: String): FeedResponse
    suspend fun getExplore(query: String): FeedResponse
    suspend fun getSavedPosts(): FeedResponse
    suspend fun createPost(imageUri: Uri, caption: String, location: String): PostSingleResponse
    suspend fun deletePost(postId: String): DeleteResponse
    suspend fun toggleLike(postId: String): LikeResponse
    suspend fun toggleBookmark(postId: String): BookmarkResponse

    suspend fun getComments(postId: String): CommentsResponse
    suspend fun addComment(postId: String, body: String): CommentSingleResponse
    suspend fun deleteComment(commentId: String, postId: String = ""): DeleteResponse

    suspend fun getStories(): StoriesResponse
    suspend fun createStory(imageUri: Uri, caption: String): StorySingleResponse
    suspend fun markStoryViewed(storyId: String): StoryViewResponse
    suspend fun deleteStory(storyId: String): DeleteResponse

    suspend fun searchUsers(query: String): UsersListResponse
    suspend fun getUserProfile(username: String): ProfileResponse
    suspend fun updateProfile(
        fullName: String,
        bio: String,
        preferredLang: String,
        avatarUri: Uri?
    ): MeResponse

    suspend fun toggleFollow(userId: String): FollowResponse
    suspend fun getFollowers(userId: String): UsersListResponse
    suspend fun getFollowing(userId: String): UsersListResponse

    suspend fun getConversations(): ConversationsResponse
    suspend fun getMessagesThread(partnerId: String): MessagesThreadResponse
    suspend fun sendMessage(partnerId: String, body: String): MessageSingleResponse
}
