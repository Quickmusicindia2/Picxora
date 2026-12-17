package com.picxora.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.picxora.app.PicxoraApp
import com.picxora.app.data.remote.MultipartUtils
import com.picxora.app.data.remote.readableError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreatePostUiState(
    val selectedUri: Uri? = null,
    val caption: String = "",
    val location: String = "",
    val isUploading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

class CreatePostViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as PicxoraApp
    private val _uiState = MutableStateFlow(CreatePostUiState())
    val uiState: StateFlow<CreatePostUiState> = _uiState.asStateFlow()

    fun setImage(uri: Uri?) {
        _uiState.update { it.copy(selectedUri = uri, error = null, success = false) }
    }

    fun setCaption(caption: String) {
        _uiState.update { it.copy(caption = caption) }
    }

    fun setLocation(location: String) {
        _uiState.update { it.copy(location = location) }
    }

    fun uploadPost(onDone: () -> Unit) {
        val uri = _uiState.value.selectedUri ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true, error = null) }
            runCatching {
                val imagePart = MultipartUtils.uriToImagePart(app, uri, "image")
                val captionBody = MultipartUtils.textPart(_uiState.value.caption.trim())
                val locationBody = MultipartUtils.textPart(_uiState.value.location.trim())
                app.retrofitClient.api().createPost(imagePart, captionBody, locationBody)
            }.onSuccess {
                _uiState.value = CreatePostUiState(success = true)
                onDone()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isUploading = false, error = err.readableError("Upload failed"))
                }
            }
        }
    }

    fun resetSuccess() {
        _uiState.update { it.copy(success = false) }
    }
}
