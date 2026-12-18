package com.picxora.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.picxora.app.data.local.ImageCompressor
import com.picxora.app.data.model.LiveStreamDto
import com.picxora.app.data.model.StoryDto
import com.picxora.app.data.model.StoryGroupDto
import com.picxora.app.data.model.StoryViewerDto
import com.picxora.app.data.model.UserDto
import com.picxora.app.i18n.LocalStrings
import com.picxora.app.i18n.formatRelativeTime
import com.picxora.app.ui.theme.InstaPink
import com.picxora.app.ui.theme.PicxoraBrandGradient

private val CloseFriendsBrush = Brush.linearGradient(
    colors = listOf(Color(0xFF10B981), Color(0xFF22C55E))
)

private val LiveRingBrush = Brush.linearGradient(
    colors = listOf(Color(0xFFEF4444), InstaPink)
)

@Composable
fun StoryBar(
    currentUser: UserDto,
    storyGroups: List<StoryGroupDto>,
    resolveUrl: (String) -> String,
    onAddStoryClick: () -> Unit,
    onStoryGroupClick: (StoryGroupDto) -> Unit,
    liveStreams: List<LiveStreamDto> = emptyList(),
    onLiveStreamClick: (LiveStreamDto) -> Unit = {}
) {
    val strings = LocalStrings.current
    val ownGroup = storyGroups.firstOrNull { it.isOwn }
    val otherGroups = storyGroups.filterNot { it.isOwn }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "your_story") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(72.dp)
            ) {
                Box(
                    modifier = Modifier.size(66.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    val hasOwnStories = ownGroup != null && ownGroup.stories.isNotEmpty()
                    val hasCloseFriends = ownGroup?.stories?.any { it.audience == "close_friends" } == true
                    val ringModifier = if (hasOwnStories) {
                        Modifier
                            .fillMaxSize()
                            .border(
                                width = 2.5.dp,
                                brush = when {
                                    hasCloseFriends -> CloseFriendsBrush
                                    ownGroup!!.hasUnseen -> PicxoraBrandGradient
                                    else -> Brush.linearGradient(
                                        listOf(MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.outline)
                                    )
                                },
                                shape = CircleShape
                            )
                            .padding(4.dp)
                            .clip(CircleShape)
                            .clickable { onStoryGroupClick(ownGroup!!) }
                    } else {
                        Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .clip(CircleShape)
                            .clickable { onAddStoryClick() }
                    }

                    Box(modifier = ringModifier) {
                        UserAvatar(
                            imageUrl = resolveUrl(currentUser.avatarUrl),
                            fallbackName = currentUser.fullName,
                            size = 58.dp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                            .clickable { onAddStoryClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = strings.addStoryTitle,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = strings.yourStory,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        items(liveStreams, key = { "live_${it.id}" }) { stream ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .clickable { onLiveStreamClick(stream) }
            ) {
                Box(
                    modifier = Modifier.size(66.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(width = 2.5.dp, brush = LiveRingBrush, shape = CircleShape)
                            .padding(4.dp)
                            .clip(CircleShape)
                    ) {
                        UserAvatar(
                            imageUrl = resolveUrl(stream.hostPhoto),
                            fallbackName = stream.hostName.ifBlank { stream.hostUsername },
                            size = 58.dp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFEF4444)
                    ) {
                        Text(
                            text = "LIVE",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = stream.hostUsername.ifBlank { stream.hostName },
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        items(otherGroups, key = { it.author.id }) { group ->
            val hasCfStory = group.stories.any { it.audience == "close_friends" }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .clickable { onStoryGroupClick(group) }
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .border(
                            width = 2.5.dp,
                            brush = when {
                                group.hasUnseen && hasCfStory -> CloseFriendsBrush
                                group.hasUnseen -> PicxoraBrandGradient
                                else -> Brush.linearGradient(
                                    listOf(MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.outline)
                                )
                            },
                            shape = CircleShape
                        )
                        .padding(4.dp)
                        .clip(CircleShape)
                ) {
                    UserAvatar(
                        imageUrl = resolveUrl(group.author.avatarUrl),
                        fallbackName = group.author.fullName,
                        size = 58.dp
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = group.author.username,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun StoryViewerDialog(
    group: StoryGroupDto,
    currentUserId: String?,
    resolveUrl: (String) -> String,
    onViewed: (String) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit,
    storyViewers: List<StoryViewerDto> = emptyList(),
    isLoadingViewers: Boolean = false,
    onLoadViewers: (String) -> Unit = {},
    onInteract: (storyId: String, reaction: String, voteIdx: Int?, questionReply: String, sliderValue: Int?) -> Unit = { _, _, _, _, _ -> },
    onReplyDm: (partnerId: String, replyText: String) -> Unit = { _, _ -> },
    onAddToHighlight: (title: String, story: StoryDto) -> Unit = { _, _ -> }
) {
    val strings = LocalStrings.current
    var index by remember(group.author.id) { mutableIntStateOf(0) }
    val stories = group.stories
    if (stories.isEmpty()) {
        LaunchedEffect(Unit) { onDismiss() }
        return
    }
    val safeIndex = index.coerceIn(0, stories.lastIndex)
    val currentStory = stories[safeIndex]
    val isOwner = currentUserId == group.author.id

    var showViewersDialog by remember { mutableStateOf(false) }
    var showHighlightDialog by remember { mutableStateOf(false) }
    var replyDraft by remember(currentStory.id) { mutableStateOf("") }
    var votedIdx by remember(currentStory.id) { mutableStateOf<Int?>(null) }
    var questionAnswer by remember(currentStory.id) { mutableStateOf("") }
    var sliderVal by remember(currentStory.id) { mutableFloatStateOf(0.5f) }

    LaunchedEffect(currentStory.id) {
        onViewed(currentStory.id)
    }

    if (showViewersDialog) {
        AlertDialog(
            onDismissRequest = { showViewersDialog = false },
            title = { Text("Viewers & Responses", fontWeight = FontWeight.Bold) },
            text = {
                if (isLoadingViewers) {
                    CircularProgressIndicator()
                } else if (storyViewers.isEmpty()) {
                    Text("No viewers yet.")
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(storyViewers, key = { it.uid }) { viewer ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UserAvatar(
                                    imageUrl = resolveUrl(viewer.avatarUrl),
                                    fallbackName = viewer.displayName.ifBlank { viewer.username },
                                    size = 36.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(viewer.username.ifBlank { viewer.displayName }, fontWeight = FontWeight.SemiBold)
                                    val meta = buildString {
                                        if (viewer.reaction.isNotBlank()) append("Reacted ${viewer.reaction}  ")
                                        if (viewer.voteIdx != null) append("Voted option #${viewer.voteIdx + 1}  ")
                                        if (viewer.sliderValue != null) append("Slider ${viewer.sliderValue}%  ")
                                        if (viewer.questionReply.isNotBlank()) append("“${viewer.questionReply}”")
                                    }.trim()
                                    if (meta.isNotBlank()) {
                                        Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showViewersDialog = false }) { Text(strings.closeBtn) }
            }
        )
    }

    if (showHighlightDialog) {
        var hlTitle by remember { mutableStateOf("Highlights") }
        AlertDialog(
            onDismissRequest = { showHighlightDialog = false },
            title = { Text("Add to Highlight", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = hlTitle,
                    onValueChange = { hlTitle = it },
                    label = { Text("Highlight Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onAddToHighlight(hlTitle, currentStory)
                    showHighlightDialog = false
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showHighlightDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .pointerInput(safeIndex, stories.size) {
                    detectTapGestures { offset ->
                        if (offset.x < size.width * 0.35f) {
                            if (safeIndex > 0) index = safeIndex - 1
                        } else {
                            if (safeIndex < stories.lastIndex) index = safeIndex + 1
                            else onDismiss()
                        }
                    }
                }
        ) {
            if (currentStory.isVideo) {
                PicxoraVideoPlayer(
                    videoSource = resolveUrl(currentStory.videoUrl),
                    posterSource = resolveUrl(currentStory.thumbnailUrl.ifBlank { currentStory.imageUrl }),
                    isPlaying = true,
                    muted = false,
                    cropFill = false,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AsyncImage(
                    model = ImageCompressor.toCoilModel(resolveUrl(currentStory.imageUrl)),
                    contentDescription = currentStory.caption,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    stories.forEachIndexed { idx, _ ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (idx <= safeIndex) Color.White else Color.White.copy(alpha = 0.35f)
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UserAvatar(
                        imageUrl = resolveUrl(group.author.avatarUrl),
                        fallbackName = group.author.fullName,
                        size = 34.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = group.author.username,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            if (currentStory.audience == "close_friends") {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF10B981)
                                ) {
                                    Text(
                                        text = "Close Friends",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = formatRelativeTime(currentStory.createdAt, strings),
                            color = Color.White.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    if (isOwner) {
                        IconButton(onClick = { showHighlightDialog = true }) {
                            Icon(Icons.Outlined.BookmarkAdd, contentDescription = "Highlight", tint = Color.White)
                        }
                        IconButton(onClick = {
                            onDelete(currentStory.id)
                            if (stories.size <= 1) onDismiss()
                            else if (safeIndex >= stories.lastIndex) index = (safeIndex - 1).coerceAtLeast(0)
                        }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = strings.deletePost, tint = Color.White)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = strings.cancel, tint = Color.White)
                    }
                }

                if (currentStory.musicTitle.isNotBlank() || currentStory.mention.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (currentStory.musicTitle.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.Black.copy(alpha = 0.5f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Text(currentStory.musicTitle, color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }
                        if (currentStory.mention.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = InstaPink.copy(alpha = 0.85f)
                            ) {
                                Text(
                                    text = "@${currentStory.mention.removePrefix("@")}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Sticker Card (Poll / Quiz / Question / Slider)
            currentStory.sticker?.let { sticker ->
                if (sticker.type.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xEE181625),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 28.dp)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = sticker.question.ifBlank { "What do you think?" },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            when (sticker.type) {
                                "poll", "quiz" -> {
                                    val opts = sticker.options.ifEmpty { listOf("Yes", "No") }
                                    opts.forEachIndexed { optIdx, label ->
                                        val selected = votedIdx == optIdx
                                        val isQuizCorrect = sticker.type == "quiz" && votedIdx != null && optIdx == sticker.correctIdx
                                        Button(
                                            onClick = {
                                                votedIdx = optIdx
                                                onInteract(currentStory.id, "", optIdx, "", null)
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = when {
                                                    isQuizCorrect -> Color(0xFF10B981)
                                                    selected -> InstaPink
                                                    else -> Color.White.copy(alpha = 0.14f)
                                                }
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(label, color = Color.White)
                                        }
                                    }
                                }
                                "question" -> {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(
                                            value = questionAnswer,
                                            onValueChange = { questionAnswer = it },
                                            placeholder = { Text("Type your answer...") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = {
                                            if (questionAnswer.isNotBlank()) {
                                                onInteract(currentStory.id, "", null, questionAnswer.trim(), null)
                                                questionAnswer = ""
                                            }
                                        }) {
                                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = InstaPink)
                                        }
                                    }
                                }
                                "slider" -> {
                                    Column {
                                        Text("${sticker.emoji}  ${(sliderVal * 100).toInt()}%", color = Color.White, fontWeight = FontWeight.Bold)
                                        Slider(
                                            value = sliderVal,
                                            onValueChange = { sliderVal = it },
                                            onValueChangeFinished = {
                                                onInteract(currentStory.id, sticker.emoji, null, "", (sliderVal * 100).toInt())
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Caption + Owner Viewers OR Viewer Reactions & Reply Bar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (currentStory.caption.isNotBlank()) {
                    Text(
                        text = currentStory.caption,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                if (isOwner) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onLoadViewers(currentStory.id)
                                showViewersDialog = true
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Seen by ${currentStory.viewersCount} · Tap for responses",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("❤️", "😂", "🔥", "😍", "👏", "😢").forEach { emoji ->
                            Text(
                                text = emoji,
                                fontSize = 22.sp,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        onInteract(currentStory.id, emoji, null, "", null)
                                        onReplyDm(group.author.id, "Reacted $emoji to your story")
                                    }
                                    .padding(4.dp)
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = replyDraft,
                            onValueChange = { replyDraft = it },
                            placeholder = { Text("Reply to story...") },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = InstaPink,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                val t = replyDraft.trim()
                                if (t.isNotEmpty()) {
                                    onInteract(currentStory.id, "", null, t, null)
                                    onReplyDm(group.author.id, "Story reply: $t")
                                    replyDraft = ""
                                }
                            },
                            enabled = replyDraft.isNotBlank()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}
