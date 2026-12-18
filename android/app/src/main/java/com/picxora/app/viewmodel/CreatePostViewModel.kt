package com.picxora.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.picxora.app.PicxoraApp
import com.picxora.app.data.model.AudioTrackDto
import com.picxora.app.data.remote.readableError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreatePostUiState(
    val selectedUri: Uri? = null,
    val selectedUris: List<Uri> = emptyList(),
    val caption: String = "",
    val location: String = "",
    val audience: String = "everyone",
    val musicTitle: String = "",
    val musicArtist: String = "",
    val musicUrl: String = "",
    val audioTracks: List<AudioTrackDto> = emptyList(),
    val isUploading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

class CreatePostViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as PicxoraApp
    private val _uiState = MutableStateFlow(CreatePostUiState())
    val uiState: StateFlow<CreatePostUiState> = _uiState.asStateFlow()

    init {
        loadAudioTracks()
    }

    fun loadAudioTracks() {
        viewModelScope.launch {
            runCatching { app.repository().getAudioTracks() }
                .onSuccess { tracks -> _uiState.update { it.copy(audioTracks = tracks) } }
        }
    }

    fun setImage(uri: Uri?) {
        _uiState.update {
            it.copy(
                selectedUri = uri,
                selectedUris = if (uri != null) listOf(uri) else emptyList(),
                error = null,
                success = false
            )
        }
    }

    fun setImages(uris: List<Uri>) {
        val list = uris.take(8)
        _uiState.update {
            it.copy(
                selectedUri = list.firstOrNull(),
                selectedUris = list,
                error = null,
                success = false
            )
        }
    }

    fun setCaption(caption: String) {
        _uiState.update { it.copy(caption = caption) }
    }

    fun setLocation(location: String) {
        _uiState.update { it.copy(location = location) }
    }

    fun setAudience(audience: String) {
        _uiState.update { it.copy(audience = audience) }
    }

    fun setMusic(title: String, artist: String, url: String = "") {
        _uiState.update {
            it.copy(musicTitle = title, musicArtist = artist, musicUrl = url)
        }
    }

    fun uploadPost(isReel: Boolean = false, onDone: () -> Unit) {
        val uris = _uiState.value.selectedUris.ifEmpty {
            listOfNotNull(_uiState.value.selectedUri)
        }
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true, error = null) }
            runCatching {
                app.repository().createMultiPost(
                    imageUris = uris,
                    caption = _uiState.value.caption.trim(),
                    location = _uiState.value.location.trim(),
                    isReel = isReel,
                    audience = _uiState.value.audience,
                    musicTitle = _uiState.value.musicTitle.trim(),
                    musicArtist = _uiState.value.musicArtist.trim(),
                    musicUrl = _uiState.value.musicUrl.trim()
                )
            }.onSuccess {
                _uiState.value = CreatePostUiState(success = true, audioTracks = _uiState.value.audioTracks)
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
