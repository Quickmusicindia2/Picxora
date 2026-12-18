package com.picxora.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picxora.app.data.model.LiveCommentDto
import com.picxora.app.data.model.LiveStreamDto
import com.picxora.app.data.model.UserDto
import com.picxora.app.i18n.LocalStrings
import com.picxora.app.ui.components.PicxoraGradientButton
import com.picxora.app.ui.components.UserAvatar
import com.picxora.app.ui.theme.InstaPink
import com.picxora.app.ui.theme.InstaPurple
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LiveScreen(
    currentUser: UserDto,
    resolveUrl: (String) -> String,
    onCloseClick: () -> Unit,
    watchingStream: LiveStreamDto? = null,
    onStartFirestoreLive: suspend (title: String, audience: String) -> LiveStreamDto? = { _, _ -> null },
    onEndFirestoreLive: suspend (streamId: String) -> Unit = {},
    onFetchComments: suspend (streamId: String) -> List<LiveCommentDto> = { emptyList() },
    onSendComment: suspend (streamId: String, text: String) -> Unit = { _, _ -> },
    onSendHeart: suspend (streamId: String) -> Unit = {}
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    var liveTitle by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf("everyone") }
    var activeStream by remember(watchingStream?.id) { mutableStateOf(watchingStream) }
    var isStarting by remember { mutableStateOf(false) }
    var endedSummary by remember { mutableStateOf<String?>(null) }
    var heartsCount by remember(watchingStream?.id) { mutableIntStateOf(watchingStream?.heartCount ?: 0) }
    var chatDraft by remember { mutableStateOf("") }
    var comments by remember { mutableStateOf<List<LiveCommentDto>>(emptyList()) }

    val isHost = activeStream == null || activeStream?.hostId == currentUser.id

    LaunchedEffect(activeStream?.id) {
        val streamId = activeStream?.id ?: return@LaunchedEffect
        while (true) {
            runCatching { onFetchComments(streamId) }
                .onSuccess { comments = it }
            delay(3000)
        }
    }

    DisposableEffect(activeStream?.id) {
        onDispose {
            val s = activeStream
            if (s != null && s.hostId == currentUser.id) {
                kotlinx.coroutines.MainScope().launch {
                    runCatching { onEndFirestoreLive(s.id) }
                }
            }
        }
    }

    if (endedSummary != null) {
        AlertDialog(
            onDismissRequest = { onCloseClick() },
            title = { Text("Live Ended", fontWeight = FontWeight.Bold) },
            text = { Text(endedSummary.orEmpty()) },
            confirmButton = {
                Button(onClick = onCloseClick) { Text(strings.closeBtn) }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF190C24), Color(0xFF08070E), Color(0xFF0D0B16))
                )
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (activeStream != null) Color(0xFFEF4444) else InstaPurple
                ) {
                    Text(
                        text = if (activeStream != null) "LIVE" else strings.createLiveOption.uppercase(),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                if (activeStream != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = (activeStream?.viewersCount ?: 1).toString(),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onCloseClick,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f))
            ) {
                Icon(imageVector = Icons.Default.Close, contentDescription = strings.closeBtn, tint = Color.White)
            }
        }

        val current = activeStream
        if (current == null) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Sensors,
                            contentDescription = null,
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Text(strings.createLiveOption, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = liveTitle,
                        onValueChange = { liveTitle = it },
                        label = { Text(strings.liveTitleHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("everyone" to "Everyone", "close_friends" to "Close Friends", "practice" to "Practice").forEach { (k, lbl) ->
                            FilterChip(
                                selected = audience == k,
                                onClick = { audience = k },
                                label = { Text(lbl) }
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.liveModeNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    PicxoraGradientButton(
                        text = strings.startLiveBtn,
                        isLoading = isStarting,
                        onClick = {
                            scope.launch {
                                isStarting = true
                                val created = runCatching { onStartFirestoreLive(liveTitle, audience) }.getOrNull()
                                activeStream = created ?: LiveStreamDto(
                                    id = "local_${System.currentTimeMillis()}",
                                    hostId = currentUser.id,
                                    hostName = currentUser.fullName,
                                    hostUsername = currentUser.username,
                                    hostPhoto = currentUser.avatarUrl,
                                    title = liveTitle.ifBlank { "Live" },
                                    audience = audience,
                                    startedAtMillis = System.currentTimeMillis()
                                )
                                isStarting = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UserAvatar(
                    imageUrl = resolveUrl(current.hostPhoto),
                    fallbackName = current.hostName.ifBlank { current.hostUsername },
                    size = 96.dp,
                    showRing = true
                )
                Text(
                    text = "@${current.hostUsername.ifBlank { currentUser.username }}",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (current.title.isNotBlank()) {
                    Text(
                        text = current.title,
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = "❤️ $heartsCount",
                    color = InstaPink,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (comments.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(comments, key = { it.id }) { item ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.Black.copy(alpha = 0.45f)
                            ) {
                                Text(
                                    text = "@${item.senderName}: ${item.text}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = chatDraft,
                        onValueChange = { chatDraft = it },
                        placeholder = { Text(strings.addCommentHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Black.copy(alpha = 0.45f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.35f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = InstaPink,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            val trimmed = chatDraft.trim()
                            if (trimmed.isNotEmpty()) {
                                chatDraft = ""
                                scope.launch {
                                    if (!current.id.startsWith("local_")) {
                                        runCatching { onSendComment(current.id, trimmed) }
                                    }
                                    comments = comments + LiveCommentDto(
                                        id = System.currentTimeMillis().toString(),
                                        senderId = currentUser.id,
                                        senderName = currentUser.username,
                                        text = trimmed
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.postBtn, tint = Color.White)
                    }
                    IconButton(
                        onClick = {
                            heartsCount += 1
                            if (!current.id.startsWith("local_")) {
                                scope.launch { runCatching { onSendHeart(current.id) } }
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(InstaPink.copy(alpha = 0.24f))
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = heartsCount.toString(), tint = InstaPink)
                    }
                }

                if (isHost) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                if (!current.id.startsWith("local_")) {
                                    runCatching { onEndFirestoreLive(current.id) }
                                }
                                endedSummary = "Stream: ${current.title}\nComments: ${comments.size}\nHearts: $heartsCount"
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text(strings.endLiveBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
