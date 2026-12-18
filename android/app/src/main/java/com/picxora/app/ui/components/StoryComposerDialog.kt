package com.picxora.app.ui.components

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.picxora.app.data.local.ImageCompressor
import com.picxora.app.data.model.StoryStickerDto
import com.picxora.app.i18n.LocalStrings

@Composable
fun StoryComposerDialog(
    imageUri: Uri,
    isUploading: Boolean,
    onDismiss: () -> Unit,
    onShare: (
        caption: String,
        audience: String,
        musicTitle: String,
        mention: String,
        sticker: StoryStickerDto?
    ) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val isVideo = remember(imageUri) { ImageCompressor.isVideoUri(context, imageUri) }
    var caption by remember(imageUri) { mutableStateOf("") }
    var audience by remember(imageUri) { mutableStateOf("followers") }
    var musicTitle by remember(imageUri) { mutableStateOf("") }
    var mention by remember(imageUri) { mutableStateOf("") }
    var stickerType by remember(imageUri) { mutableStateOf("") }
    var stickerPrompt by remember(imageUri) { mutableStateOf("") }
    var pollOptA by remember(imageUri) { mutableStateOf("Yes") }
    var pollOptB by remember(imageUri) { mutableStateOf("No") }

    AlertDialog(
        onDismissRequest = { if (!isUploading) onDismiss() },
        title = { Text(strings.addStoryTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isVideo) {
                    PicxoraVideoPlayer(
                        videoSource = imageUri.toString(),
                        isPlaying = true,
                        muted = false,
                        cropFill = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.1f)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.1f)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                Text(
                    text = if (isVideo) {
                        "Story compression: Video 720p H.265 + WebP 360px thumb"
                    } else {
                        "Story compression: WebP 1080px Q80 + WebP 360px thumb"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    placeholder = { Text(strings.storyCaptionHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = audience == "followers",
                        onClick = { audience = "followers" },
                        label = { Text("Followers") }
                    )
                    FilterChip(
                        selected = audience == "close_friends",
                        onClick = { audience = "close_friends" },
                        label = { Text("Close Friends 💚") }
                    )
                }
                OutlinedTextField(
                    value = musicTitle,
                    onValueChange = { musicTitle = it },
                    label = { Text("Music sticker (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mention,
                    onValueChange = { mention = it },
                    label = { Text("@mention (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Interactive Sticker", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(
                        listOf(
                            "" to "None",
                            "poll" to "Poll",
                            "quiz" to "Quiz",
                            "question" to "Question",
                            "slider" to "Slider"
                        )
                    ) { (key, label) ->
                        FilterChip(
                            selected = stickerType == key,
                            onClick = { stickerType = key },
                            label = { Text(label) }
                        )
                    }
                }
                if (stickerType.isNotBlank()) {
                    OutlinedTextField(
                        value = stickerPrompt,
                        onValueChange = { stickerPrompt = it },
                        label = { Text("Question / Prompt") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (stickerType == "poll" || stickerType == "quiz") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = pollOptA,
                            onValueChange = { pollOptA = it },
                            label = { Text(if (stickerType == "quiz") "Correct Ans" else "Option 1") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = pollOptB,
                            onValueChange = { pollOptB = it },
                            label = { Text("Option 2") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sticker = if (stickerType.isNotBlank()) {
                        StoryStickerDto(
                            type = stickerType,
                            question = stickerPrompt.trim().ifBlank { "What do you think?" },
                            options = listOf(pollOptA.ifBlank { "Yes" }, pollOptB.ifBlank { "No" }),
                            correctIdx = 0,
                            emoji = "🔥"
                        )
                    } else null
                    onShare(caption, audience, musicTitle, mention, sticker)
                },
                enabled = !isUploading
            ) {
                Text(if (isUploading) strings.uploading else strings.shareStory)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isUploading
            ) { Text(strings.cancel) }
        }
    )
}
