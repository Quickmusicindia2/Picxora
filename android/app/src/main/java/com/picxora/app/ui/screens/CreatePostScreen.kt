package com.picxora.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.picxora.app.data.local.ImageCompressor
import com.picxora.app.i18n.LocalStrings
import com.picxora.app.ui.components.PicxoraGradientButton
import com.picxora.app.ui.components.PicxoraVideoPlayer
import com.picxora.app.viewmodel.CreatePostUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CreatePostScreen(
    uiState: CreatePostUiState,
    onImageSelected: (android.net.Uri?) -> Unit,
    onCaptionChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onShareClick: () -> Unit,
    onBackClick: () -> Unit = {},
    isReelMode: Boolean = false,
    onImagesSelected: (List<android.net.Uri>) -> Unit = { list -> onImageSelected(list.firstOrNull()) },
    onAudienceChange: (String) -> Unit = {},
    onMusicChange: (String, String, String) -> Unit = { _, _, _ -> }
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var showMusicDialog by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImageSelected(uri)
    }

    val multiPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(8)
    ) { uris ->
        if (uris.isNotEmpty()) onImagesSelected(uris)
    }

    if (showMusicDialog) {
        var customTitle by remember { mutableStateOf(uiState.musicTitle) }
        var customArtist by remember { mutableStateOf(uiState.musicArtist) }
        AlertDialog(
            onDismissRequest = { showMusicDialog = false },
            title = { Text("Add Music Track", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (uiState.audioTracks.isNotEmpty()) {
                        Text("Trending Audio", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        uiState.audioTracks.take(4).forEach { track ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onMusicChange(track.title, track.artist, track.audioUrl)
                                        showMusicDialog = false
                                    }
                            ) {
                                Text(
                                    text = "🎵 ${track.title} · ${track.artist}",
                                    modifier = Modifier.padding(10.dp),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = customTitle,
                        onValueChange = { customTitle = it },
                        label = { Text("Song Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customArtist,
                        onValueChange = { customArtist = it },
                        label = { Text("Artist Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onMusicChange(customTitle, customArtist, "")
                    showMusicDialog = false
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = {
                    onMusicChange("", "", "")
                    showMusicDialog = false
                }) { Text("Clear") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = if (isReelMode) strings.createReelTitle else strings.createPostTitle,
                    fontWeight = FontWeight.Bold
                )
            },
            windowInsets = WindowInsets(0),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            ),
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.cancel)
                }
            }
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val previewUris = uiState.selectedUris.ifEmpty { listOfNotNull(uiState.selectedUri) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable {
                        if (isReelMode) {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        } else {
                            multiPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (previewUris.isNotEmpty()) {
                    if (previewUris.size == 1) {
                        val firstUri = previewUris.first()
                        val isVideo = remember(firstUri) { ImageCompressor.isVideoUri(context, firstUri) }
                        if (isVideo) {
                            PicxoraVideoPlayer(
                                videoSource = firstUri.toString(),
                                isPlaying = true,
                                muted = true,
                                cropFill = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            AsyncImage(
                                model = firstUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        val pagerState = rememberPagerState(pageCount = { previewUris.size })
                        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                            AsyncImage(
                                model = previewUris[page],
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.6f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "${pagerState.currentPage + 1}/${previewUris.size}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (isReelMode) Icons.Outlined.AddPhotoAlternate else Icons.Outlined.Collections,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isReelMode) "Pick Reel Video or Photo" else "${strings.pickPhoto} (1–8 Carousel)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isReelMode) {
                                "MP4 · H.265 · 720×1280 · 30fps + WebP 360px Thumb"
                            } else {
                                "WebP 1080px Q80 + WebP 360px Thumb (20–40KB)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (previewUris.isNotEmpty()) {
                val firstIsVideo = remember(previewUris) {
                    previewUris.firstOrNull()?.let { ImageCompressor.isVideoUri(context, it) } == true
                }
                Text(
                    text = if (firstIsVideo) {
                        "On-device compression: MP4 H.265 · 720×1280 · 30fps + WebP 360px thumb"
                    } else {
                        "On-device compression: WebP 1080px Q80 + WebP 360px thumb (20–40KB)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (isReelMode) {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                            } else {
                                multiPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.changeSelectedPhoto)
                    }
                    OutlinedButton(
                        onClick = { showMusicDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = uiState.musicTitle.ifBlank { "Add Music" },
                            maxLines = 1
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.audience == "everyone",
                    onClick = { onAudienceChange("everyone") },
                    label = { Text("Everyone") }
                )
                FilterChip(
                    selected = uiState.audience == "followers",
                    onClick = { onAudienceChange("followers") },
                    label = { Text("Followers Only") }
                )
            }

            OutlinedTextField(
                value = uiState.caption,
                onValueChange = onCaptionChange,
                label = { Text(strings.captionHint) },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.location,
                onValueChange = onLocationChange,
                label = { Text(strings.locationHint) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.error != null) {
                Surface(
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            PicxoraGradientButton(
                text = when {
                    uiState.isUploading -> strings.uploading
                    isReelMode -> strings.shareReel
                    else -> strings.sharePost
                },
                onClick = onShareClick,
                enabled = uiState.selectedUri != null && !uiState.isUploading,
                isLoading = uiState.isUploading,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
