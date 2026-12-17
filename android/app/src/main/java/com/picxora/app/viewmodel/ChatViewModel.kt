package com.picxora.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.picxora.app.PicxoraApp
import com.picxora.app.data.model.AuthorDto
import com.picxora.app.data.model.ConversationDto
import com.picxora.app.data.model.DirectMessageDto
import com.picxora.app.data.model.SendMessageRequest
import com.picxora.app.data.model.UserSummaryDto
import com.picxora.app.data.remote.readableError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatListUiState(
    val conversations: List<ConversationDto> = emptyList(),
    val searchQuery: String = "",
    val suggestedUsers: List<UserSummaryDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class ChatThreadUiState(
    val partner: AuthorDto? = null,
    val messages: List<DirectMessageDto> = emptyList(),
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val error: String? = null
)

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as PicxoraApp

    private val _listState = MutableStateFlow(ChatListUiState())
    val listState: StateFlow<ChatListUiState> = _listState.asStateFlow()

    private val _threadState = MutableStateFlow(ChatThreadUiState())
    val threadState: StateFlow<ChatThreadUiState> = _threadState.asStateFlow()

    fun loadInbox() {
        viewModelScope.launch {
            _listState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val api = app.retrofitClient.api()
                val convos = api.getConversations().conversations
                val users = api.searchUsers(_listState.value.searchQuery.trim()).users
                convos to users
            }.onSuccess { (convos, users) ->
                _listState.update {
                    it.copy(
                        conversations = convos,
                        suggestedUsers = users,
                        isLoading = false
                    )
                }
            }.onFailure { err ->
                _listState.update {
                    it.copy(isLoading = false, error = err.readableError("Failed to load chats"))
                }
            }
        }
    }

    fun updateSearch(query: String) {
        _listState.update { it.copy(searchQuery = query) }
        viewModelScope.launch {
            runCatching {
                app.retrofitClient.api().searchUsers(query.trim())
            }.onSuccess { res ->
                _listState.update { it.copy(suggestedUsers = res.users) }
            }
        }
    }

    fun loadThread(partnerId: Long, showSpinner: Boolean = true) {
        viewModelScope.launch {
            if (showSpinner) {
                _threadState.update { it.copy(isLoading = true, error = null) }
            }
            runCatching {
                app.retrofitClient.api().getMessagesThread(partnerId)
            }.onSuccess { res ->
                _threadState.update {
                    it.copy(
                        partner = res.partner,
                        messages = res.messages,
                        isLoading = false
                    )
                }
            }.onFailure { err ->
                _threadState.update {
                    it.copy(
                        isLoading = false,
                        error = err.readableError("Failed to load messages")
                    )
                }
            }
        }
    }

    fun sendMessage(partnerId: Long, body: String) {
        val text = body.trim()
        if (text.isEmpty()) return
        viewModelScope.launch {
            _threadState.update { it.copy(isSending = true) }
            runCatching {
                app.retrofitClient.api().sendMessage(partnerId, SendMessageRequest(text))
            }.onSuccess { res ->
                _threadState.update { state ->
                    state.copy(
                        messages = state.messages + res.message,
                        isSending = false
                    )
                }
            }.onFailure {
                _threadState.update { it.copy(isSending = false) }
            }
        }
    }
}
