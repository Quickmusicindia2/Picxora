package com.picxora.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.picxora.app.PicxoraApp
import com.picxora.app.data.local.AppLanguage
import com.picxora.app.data.model.PostDto
import com.picxora.app.data.model.UserDto
import com.picxora.app.data.model.UserSummaryDto
import com.picxora.app.data.remote.readableError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ConnectionsModalState(
    val title: String = "",
    val users: List<UserSummaryDto> = emptyList(),
    val isLoading: Boolean = false
)

data class ProfileUiState(
    val user: UserDto? = null,
    val posts: List<PostDto> = emptyList(),
    val savedPosts: List<PostDto> = emptyList(),
    val isLoading: Boolean = false,
    val isSavingProfile: Boolean = false,
    val error: String? = null,
    val connectionsModal: ConnectionsModalState? = null
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as PicxoraApp
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun loadProfile(username: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                app.repository().getUserProfile(username)
            }.onSuccess { res ->
                _uiState.update {
                    it.copy(user = res.user, posts = res.posts, isLoading = false)
                }
                if (res.user.isOwnProfile) {
                    app.sessionManager.updateUser(res.user)
                    loadSavedPosts()
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, error = err.readableError("Failed to load profile"))
                }
            }
        }
    }

    fun loadSavedPosts() {
        viewModelScope.launch {
            runCatching {
                app.repository().getSavedPosts()
            }.onSuccess { res ->
                _uiState.update { it.copy(savedPosts = res.posts) }
            }
        }
    }

    fun toggleFollow() {
        val target = _uiState.value.user ?: return
        viewModelScope.launch {
            runCatching {
                app.repository().toggleFollow(target.id)
            }.onSuccess { res ->
                _uiState.update { state ->
                    state.copy(
                        user = state.user?.copy(
                            isFollowing = res.following,
                            followersCount = res.followersCount
                        )
                    )
                }
            }
        }
    }

    fun openConnections(title: String, followers: Boolean) {
        val target = _uiState.value.user ?: return
        _uiState.update {
            it.copy(connectionsModal = ConnectionsModalState(title = title, isLoading = true))
        }
        viewModelScope.launch {
            runCatching {
                val repo = app.repository()
                if (followers) repo.getFollowers(target.id) else repo.getFollowing(target.id)
            }.onSuccess { res ->
                _uiState.update {
                    it.copy(
                        connectionsModal = ConnectionsModalState(
                            title = title,
                            users = res.users,
                            isLoading = false
                        )
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(connectionsModal = null) }
            }
        }
    }

    fun closeConnections() {
        _uiState.update { it.copy(connectionsModal = null) }
    }

    fun deletePost(post: PostDto) {
        viewModelScope.launch {
            runCatching {
                app.repository().deletePost(post.id)
            }.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        posts = state.posts.filterNot { it.id == post.id },
                        user = state.user?.copy(
                            postsCount = (state.user.postsCount - 1).coerceAtLeast(0)
                        )
                    )
                }
            }
        }
    }

    fun saveProfile(
        fullName: String,
        bio: String,
        language: AppLanguage,
        avatarUri: Uri?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingProfile = true, error = null) }
            runCatching {
                app.repository().updateProfile(
                    fullName = fullName.trim(),
                    bio = bio.trim(),
                    preferredLang = language.code,
                    avatarUri = avatarUri
                )
            }.onSuccess { res ->
                app.sessionManager.setLanguage(language)
                app.sessionManager.updateUser(res.user)
                _uiState.update { state ->
                    state.copy(
                        user = state.user?.copy(
                            fullName = res.user.fullName,
                            bio = res.user.bio,
                            avatarUrl = res.user.avatarUrl,
                            preferredLang = res.user.preferredLang
                        ) ?: res.user,
                        isSavingProfile = false
                    )
                }
                onSuccess()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSavingProfile = false,
                        error = err.readableError("Failed to update profile")
                    )
                }
            }
        }
    }
}
