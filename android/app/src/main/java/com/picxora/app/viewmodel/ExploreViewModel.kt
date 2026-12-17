package com.picxora.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.picxora.app.PicxoraApp
import com.picxora.app.data.model.PostDto
import com.picxora.app.data.model.UserSummaryDto
import com.picxora.app.data.remote.readableError
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExploreUiState(
    val query: String = "",
    val users: List<UserSummaryDto> = emptyList(),
    val posts: List<PostDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class ExploreViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as PicxoraApp
    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    init {
        search("")
    }

    fun updateQuery(q: String) {
        _uiState.update { it.copy(query = q) }
        search(q)
    }

    fun search(q: String = _uiState.value.query) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val api = app.retrofitClient.api()
                val postsDeferred = async { api.getExplore(query = q.trim()) }
                val usersDeferred = async { api.searchUsers(query = q.trim()) }
                postsDeferred.await() to usersDeferred.await()
            }.onSuccess { (postsRes, usersRes) ->
                _uiState.update {
                    it.copy(
                        posts = postsRes.posts,
                        users = usersRes.users,
                        isLoading = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, error = err.readableError("Explore failed"))
                }
            }
        }
    }

    fun toggleFollow(user: UserSummaryDto) {
        viewModelScope.launch {
            runCatching {
                app.retrofitClient.api().toggleFollow(user.id)
            }.onSuccess { res ->
                _uiState.update { state ->
                    state.copy(
                        users = state.users.map {
                            if (it.id == user.id) it.copy(isFollowing = res.following) else it
                        }
                    )
                }
            }
        }
    }
}
