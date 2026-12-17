package com.picxora.app.data.remote

import com.picxora.app.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface ApiService {
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @GET("api/auth/me")
    suspend fun getMe(): MeResponse

    @GET("api/posts/feed")
    suspend fun getFeed(
        @Query("scope") scope: String = "following",
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): FeedResponse

    @GET("api/posts/explore")
    suspend fun getExplore(
        @Query("q") query: String = "",
        @Query("limit") limit: Int = 30,
        @Query("offset") offset: Int = 0
    ): FeedResponse

    @GET("api/posts/saved")
    suspend fun getSavedPosts(): FeedResponse

    @GET("api/posts/{id}")
    suspend fun getPost(@Path("id") postId: Long): PostSingleResponse

    @Multipart
    @POST("api/posts")
    suspend fun createPost(
        @Part image: MultipartBody.Part,
        @Part("caption") caption: RequestBody,
        @Part("location") location: RequestBody
    ): PostSingleResponse

    @PATCH("api/posts/{id}")
    suspend fun updatePost(
        @Path("id") postId: Long,
        @Body request: UpdatePostRequest
    ): PostSingleResponse

    @DELETE("api/posts/{id}")
    suspend fun deletePost(@Path("id") postId: Long): DeleteResponse

    @POST("api/posts/{id}/like")
    suspend fun toggleLike(@Path("id") postId: Long): LikeResponse

    @POST("api/posts/{id}/bookmark")
    suspend fun toggleBookmark(@Path("id") postId: Long): BookmarkResponse

    @GET("api/posts/{id}/comments")
    suspend fun getComments(@Path("id") postId: Long): CommentsResponse

    @POST("api/posts/{id}/comments")
    suspend fun addComment(
        @Path("id") postId: Long,
        @Body request: CreateCommentRequest
    ): CommentSingleResponse

    @DELETE("api/comments/{commentId}")
    suspend fun deleteComment(@Path("commentId") commentId: Long): DeleteResponse

    @GET("api/users/search")
    suspend fun searchUsers(@Query("q") query: String): UsersListResponse

    @GET("api/users/{username}")
    suspend fun getUserProfile(@Path("username") username: String): ProfileResponse

    @PATCH("api/users/me")
    suspend fun updateProfileJson(@Body request: UpdateProfileRequest): MeResponse

    @Multipart
    @PATCH("api/users/me")
    suspend fun updateProfileMultipart(
        @Part avatar: MultipartBody.Part,
        @Part("fullName") fullName: RequestBody,
        @Part("bio") bio: RequestBody,
        @Part("preferredLang") preferredLang: RequestBody
    ): MeResponse

    @POST("api/users/{id}/follow")
    suspend fun toggleFollow(@Path("id") userId: Long): FollowResponse

    @GET("api/users/{id}/followers")
    suspend fun getFollowers(@Path("id") userId: Long): UsersListResponse

    @GET("api/users/{id}/following")
    suspend fun getFollowing(@Path("id") userId: Long): UsersListResponse

    @GET("api/stories")
    suspend fun getStories(): StoriesResponse

    @Multipart
    @POST("api/stories")
    suspend fun createStory(
        @Part image: MultipartBody.Part,
        @Part("caption") caption: RequestBody
    ): StorySingleResponse

    @POST("api/stories/{id}/view")
    suspend fun markStoryViewed(@Path("id") storyId: Long): StoryViewResponse

    @DELETE("api/stories/{id}")
    suspend fun deleteStory(@Path("id") storyId: Long): DeleteResponse

    @GET("api/messages/conversations")
    suspend fun getConversations(): ConversationsResponse

    @GET("api/messages/{userId}")
    suspend fun getMessagesThread(@Path("userId") userId: Long): MessagesThreadResponse

    @POST("api/messages/{userId}")
    suspend fun sendMessage(
        @Path("userId") userId: Long,
        @Body request: SendMessageRequest
    ): MessageSingleResponse
}
