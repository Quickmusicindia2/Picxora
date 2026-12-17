package com.picxora.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.picxora.app.PicxoraApp
import com.picxora.app.data.model.LoginRequest
import com.picxora.app.data.model.RegisterRequest
import com.picxora.app.data.remote.readableError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as PicxoraApp
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(identifier: String, password: String) {
        if (identifier.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(error = "Please enter username/email and password")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            runCatching {
                app.retrofitClient.api().login(LoginRequest(identifier.trim(), password))
            }.onSuccess { res ->
                app.sessionManager.saveSession(res.token, res.user)
                _uiState.value = AuthUiState()
            }.onFailure { err ->
                _uiState.value = AuthUiState(error = err.readableError("Login failed"))
            }
        }
    }

    fun register(username: String, fullName: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            runCatching {
                app.retrofitClient.api().register(
                    RegisterRequest(
                        username = username.trim(),
                        fullName = fullName.trim(),
                        email = email.trim(),
                        password = password,
                        preferredLang = app.sessionManager.language.value.code
                    )
                )
            }.onSuccess { res ->
                app.sessionManager.saveSession(res.token, res.user)
                _uiState.value = AuthUiState()
            }.onFailure { err ->
                _uiState.value = AuthUiState(error = err.readableError("Registration failed"))
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
