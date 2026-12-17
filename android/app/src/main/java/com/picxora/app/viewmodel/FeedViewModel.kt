package com.picxora.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.picxora.app.PicxoraApp
import com.picxora.app.data.model.CreateCommentRequest
import com.picxora.app.data.model.PostDto
import com.picxora.app.data.remote.readableError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedUiState(
    val posts: List<PostDto> = emptyList(),
    val scope: String = "following",
    val isLoading: Boolean = false,
    val error: String? = null,
    val commentsState: CommentsModalState = CommentsModalState()
)

class FeedViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as PicxoraApp
    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    init {
        loadFeed()
    }

    fun setScope(newScope: String) {
        if (_uiState.value.scope == newScope && _uiState.value.posts.isNotEmpty()) return
        _uiState.update { it.copy(scope = newScope) }
        loadFeed()
    }

    fun loadFeed() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                app.retrofitClient.api().getFeed(scope = _uiState.value.scope)
            }.onSuccess { res ->
                _uiState.update { it.copy(posts = res.posts, isLoading = false) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, error = err.readableError("Failed to load feed"))
                }
            }
        }
    }

    fun toggleLike(post: PostDto) {
        viewModelScope.launch {
            runCatching {
                PostActionHelper.toggleLike(app.retrofitClient.api(), post)
            }.onSuccess { updated ->
                replacePost(updated)
            }
        }
    }

    fun toggleBookmark(post: PostDto) {
        viewModelScope.launch {
            runCatching {
                PostActionHelper.toggleBookmark(app.retrofitClient.api(), post)
            }.onSuccess { updated ->
                replacePost(updated)
            }
        }
    }

    fun deletePost(post: PostDto) {
        viewModelScope.launch {
            runCatching {
                app.retrofitClient.api().deletePost(post.id)
            }.onSuccess {
                _uiState.update { state ->
                    state.copy(posts = state.posts.filterNot { it.id == post.id })
                }
            }
        }
    }

    fun openComments(post: PostDto) {
        _uiState.update {
            it.copy(commentsState = CommentsModalState(post = post, isLoading = true))
        }
        viewModelScope.launch {
            runCatching {
                app.retrofitClient.api().getComments(post.id)
            }.onSuccess { res ->
                _uiState.update {
                    it.copy(
                        commentsState = it.commentsState.copy(
                            comments = res.comments,
                            isLoading = false
                        )
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(commentsState = it.commentsState.copy(isLoading = false))
                }
            }
        }
    }

    fun closeComments() {
        _uiState.update { it.copy(commentsState = CommentsModalState()) }
    }

    fun addComment(body: String) {
        val target = _uiState.value.commentsState.post ?: return
        viewModelScope.launch {
            runCatching {
                app.retrofitClient.api().addComment(target.id, CreateCommentRequest(body))
            }.onSuccess { res ->
                _uiState.update { state ->
                    val updatedComments = state.commentsState.comments + res.comment
                    val updatedPost = target.copy(commentsCount = target.commentsCount + 1)
                    state.copy(
                        posts = state.posts.map { if (it.id == target.id) updatedPost else it },
                        commentsState = state.commentsState.copy(
                            post = updatedPost,
                            comments = updatedComments
                        )
                    )
                }
            }
        }
    }

    fun deleteComment(commentId: Long) {
        val target = _uiState.value.commentsState.post ?: return
        viewModelScope.launch {
            runCatching {
                app.retrofitClient.api().deleteComment(commentId)
            }.onSuccess {
                _uiState.update { state ->
                    val updatedComments = state.commentsState.comments.filterNot { it.id == commentId }
                    val updatedPost = target.copy(
                        commentsCount = (target.commentsCount - 1).coerceAtLeast(0)
                    )
                    state.copy(
                        posts = state.posts.map { if (it.id == target.id) updatedPost else it },
                        commentsState = state.commentsState.copy(
                            post = updatedPost,
                            comments = updatedComments
                        )
                    )
                }
            }
        }
    }

    private fun replacePost(updated: PostDto) {
        _uiState.update { state ->
            state.copy(posts = state.posts.map { if (it.id == updated.id) updated else it })
        }
    }
}
