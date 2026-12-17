package com.picxora.app.viewmodel

import com.picxora.app.data.model.CommentDto
import com.picxora.app.data.model.PostDto
import com.picxora.app.data.repository.PicxoraRepository

data class CommentsModalState(
    val post: PostDto? = null,
    val comments: List<CommentDto> = emptyList(),
    val isLoading: Boolean = false
)

object PostActionHelper {
    suspend fun toggleLike(repo: PicxoraRepository, post: PostDto): PostDto {
        val res = repo.toggleLike(post.id)
        return post.copy(isLiked = res.liked, likesCount = res.likesCount)
    }

    suspend fun toggleBookmark(repo: PicxoraRepository, post: PostDto): PostDto {
        val res = repo.toggleBookmark(post.id)
        return post.copy(isBookmarked = res.bookmarked)
    }
}
