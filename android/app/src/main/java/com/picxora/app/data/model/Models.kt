package com.picxora.app.data.model

data class UserDto(
    val id: String,
    val username: String,
    val fullName: String,
    val email: String = "",
    val bio: String = "",
    val avatarUrl: String = "",
    val preferredLang: String = "en",
    val createdAt: String = "",
    val postsCount: Int = 0,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val isFollowing: Boolean = false,
    val isOwnProfile: Boolean = false
)

data class AuthorDto(
    val id: String,
    val username: String,
    val fullName: String,
    val avatarUrl: String = ""
)

data class PostDto(
    val id: String,
    val imageUrl: String,
    val caption: String,
    val location: String,
    val createdAt: String,
    val likesCount: Int,
    val commentsCount: Int,
    val isLiked: Boolean,
    val isBookmarked: Boolean,
    val author: AuthorDto
)

data class CommentDto(
    val id: String,
    val postId: String,
    val body: String,
    val createdAt: String,
    val author: AuthorDto
)

data class UserSummaryDto(
    val id: String,
    val username: String,
    val fullName: String,
    val bio: String = "",
    val avatarUrl: String = "",
    val isFollowing: Boolean = false
)

data class AuthResponse(
    val token: String,
    val user: UserDto
)

data class MeResponse(
    val user: UserDto
)

data class FeedResponse(
    val posts: List<PostDto>,
    val hasMore: Boolean = false
)

data class PostSingleResponse(
    val post: PostDto
)

data class LikeResponse(
    val liked: Boolean,
    val likesCount: Int
)

data class BookmarkResponse(
    val bookmarked: Boolean
)

data class CommentsResponse(
    val comments: List<CommentDto>
)

data class CommentSingleResponse(
    val comment: CommentDto
)

data class ProfileResponse(
    val user: UserDto,
    val posts: List<PostDto>
)

data class UsersListResponse(
    val users: List<UserSummaryDto>
)

data class FollowResponse(
    val following: Boolean,
    val followersCount: Int
)

data class DeleteResponse(
    val deleted: Boolean
)

data class RegisterRequest(
    val username: String,
    val fullName: String,
    val email: String,
    val password: String,
    val preferredLang: String
)

data class LoginRequest(
    val identifier: String,
    val password: String
)

data class CreateCommentRequest(
    val body: String
)

data class UpdatePostRequest(
    val caption: String,
    val location: String
)

data class UpdateProfileRequest(
    val fullName: String,
    val bio: String,
    val preferredLang: String
)

data class StoryDto(
    val id: String,
    val imageUrl: String,
    val caption: String,
    val createdAt: String,
    val expiresAt: String,
    val isViewed: Boolean
)

data class StoryGroupDto(
    val author: AuthorDto,
    val isOwn: Boolean,
    val hasUnseen: Boolean,
    val stories: List<StoryDto>
)

data class StoriesResponse(
    val groups: List<StoryGroupDto>
)

data class StorySingleResponse(
    val story: StoryDto
)

data class StoryViewResponse(
    val viewed: Boolean
)

data class DirectMessageDto(
    val id: String,
    val senderId: String,
    val receiverId: String,
    val body: String,
    val readAt: String = "",
    val createdAt: String
)

data class ConversationDto(
    val partner: AuthorDto,
    val lastMessage: String,
    val lastMessageAt: String,
    val unreadCount: Int
)

data class ConversationsResponse(
    val conversations: List<ConversationDto>
)

data class MessagesThreadResponse(
    val partner: AuthorDto,
    val messages: List<DirectMessageDto>
)

data class MessageSingleResponse(
    val message: DirectMessageDto
)

data class SendMessageRequest(
    val body: String
)
