package com.picxora.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.picxora.app.PicxoraApp
import com.picxora.app.data.model.PostDto
import com.picxora.app.data.model.StoryGroupDto
import com.picxora.app.data.remote.readableError
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedUiState(
    val posts: List<PostDto> = emptyList(),
    val reelsPosts: List<PostDto> = emptyList(),
    val storyGroups: List<StoryGroupDto> = emptyList(),
    val scope: String = "following",
    val isLoading: Boolean = false,
    val isLoadingReels: Boolean = false,
    val isUploadingStory: Boolean = false,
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
                val repo = app.repository()
                val feedDeferred = async { repo.getFeed(scope = _uiState.value.scope) }
                val storiesDeferred = async { runCatching { repo.getStories() }.getOrNull() }
                feedDeferred.await() to storiesDeferred.await()
            }.onSuccess { (feedRes, storiesRes) ->
                _uiState.update {
                    it.copy(
                        posts = feedRes.posts,
                        reelsPosts = if (it.scope == "discover" || it.reelsPosts.isEmpty()) {
                            feedRes.posts.ifEmpty { it.reelsPosts }
                        } else {
                            it.reelsPosts
                        },
                        storyGroups = storiesRes?.groups ?: it.storyGroups,
                        isLoading = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, error = err.readableError("Failed to load feed"))
                }
            }
        }
    }

    fun loadReels() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingReels = true) }
            runCatching {
                app.repository().getFeed(scope = "discover")
            }.onSuccess { res ->
                _uiState.update { it.copy(reelsPosts = res.posts, isLoadingReels = false) }
            }.onFailure {
                _uiState.update { it.copy(isLoadingReels = false) }
            }
        }
    }

    fun uploadStory(uri: Uri, caption: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingStory = true) }
            runCatching {
                app.repository().createStory(uri, caption.trim())
            }.onSuccess {
                _uiState.update { it.copy(isUploadingStory = false) }
                loadStoriesOnly()
                onDone()
            }.onFailure {
                _uiState.update { it.copy(isUploadingStory = false) }
            }
        }
    }

    fun markStoryViewed(storyId: String) {
        viewModelScope.launch {
            runCatching {
                app.repository().markStoryViewed(storyId)
            }.onSuccess {
                _uiState.update { state ->
                    val updatedGroups = state.storyGroups.map { group ->
                        val updatedStories = group.stories.map { s ->
                            if (s.id == storyId) s.copy(isViewed = true) else s
                        }
                        group.copy(
                            stories = updatedStories,
                            hasUnseen = updatedStories.any { !it.isViewed }
                        )
                    }
                    state.copy(storyGroups = updatedGroups)
                }
            }
        }
    }

    fun deleteStory(storyId: String) {
        viewModelScope.launch {
            runCatching {
                app.repository().deleteStory(storyId)
            }.onSuccess {
                loadStoriesOnly()
            }
        }
    }

    private fun loadStoriesOnly() {
        viewModelScope.launch {
            runCatching { app.repository().getStories() }.onSuccess { res ->
                _uiState.update { it.copy(storyGroups = res.groups) }
            }
        }
    }

    fun toggleLike(post: PostDto) {
        viewModelScope.launch {
            runCatching {
                PostActionHelper.toggleLike(app.repository(), post)
            }.onSuccess { updated ->
                replacePost(updated)
            }
        }
    }

    fun toggleBookmark(post: PostDto) {
        viewModelScope.launch {
            runCatching {
                PostActionHelper.toggleBookmark(app.repository(), post)
            }.onSuccess { updated ->
                replacePost(updated)
            }
        }
    }

    fun deletePost(post: PostDto) {
        viewModelScope.launch {
            runCatching {
                app.repository().deletePost(post.id)
            }.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        posts = state.posts.filterNot { it.id == post.id },
                        reelsPosts = state.reelsPosts.filterNot { it.id == post.id }
                    )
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
                app.repository().getComments(post.id)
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
                app.repository().addComment(target.id, body)
            }.onSuccess { res ->
                _uiState.update { state ->
                    val updatedComments = state.commentsState.comments + res.comment
                    val updatedPost = target.copy(commentsCount = target.commentsCount + 1)
                    state.copy(
                        posts = state.posts.map { if (it.id == target.id) updatedPost else it },
                        reelsPosts = state.reelsPosts.map { if (it.id == target.id) updatedPost else it },
                        commentsState = state.commentsState.copy(
                            post = updatedPost,
                            comments = updatedComments
                        )
                    )
                }
            }
        }
    }

    fun deleteComment(commentId: String) {
        val target = _uiState.value.commentsState.post ?: return
        viewModelScope.launch {
            runCatching {
                app.repository().deleteComment(commentId, target.id)
            }.onSuccess {
                _uiState.update { state ->
                    val updatedComments = state.commentsState.comments.filterNot { it.id == commentId }
                    val updatedPost = target.copy(
                        commentsCount = (target.commentsCount - 1).coerceAtLeast(0)
                    )
                    state.copy(
                        posts = state.posts.map { if (it.id == target.id) updatedPost else it },
                        reelsPosts = state.reelsPosts.map { if (it.id == target.id) updatedPost else it },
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
            state.copy(
                posts = state.posts.map { if (it.id == updated.id) updated else it },
                reelsPosts = state.reelsPosts.map { if (it.id == updated.id) updated else it }
            )
        }
    }
}
