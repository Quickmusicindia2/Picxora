package com.picxora.app.viewmodel

import com.picxora.app.data.model.CommentDto
import com.picxora.app.data.model.CreateCommentRequest
import com.picxora.app.data.model.PostDto
import com.picxora.app.data.remote.ApiService

/**
 * Shared state and API helpers for post interactions (like, bookmark, comments, delete).
 */
data class CommentsModalState(
    val post: PostDto? = null,
    val comments: List<CommentDto> = emptyList(),
    val isLoading: Boolean = false
)

object PostActionHelper {
    suspend fun toggleLike(api: ApiService, post: PostDto): PostDto {
        val res = api.toggleLike(post.id)
        return post.copy(isLiked = res.liked, likesCount = res.likesCount)
    }

    suspend fun toggleBookmark(api: ApiService, post: PostDto): PostDto {
        val res = api.toggleBookmark(post.id)
        return post.copy(isBookmarked = res.bookmarked)
    }
}
