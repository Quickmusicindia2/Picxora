package com.picxora.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.picxora.app.data.local.ImageCompressor
import com.picxora.app.data.model.StoryGroupDto
import com.picxora.app.data.model.UserDto
import com.picxora.app.i18n.LocalStrings
import com.picxora.app.i18n.formatRelativeTime
import com.picxora.app.ui.theme.PicxoraBrandGradient

@Composable
fun StoryBar(
    currentUser: UserDto,
    storyGroups: List<StoryGroupDto>,
    resolveUrl: (String) -> String,
    onAddStoryClick: () -> Unit,
    onStoryGroupClick: (StoryGroupDto) -> Unit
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
                    val ringModifier = if (hasOwnStories) {
                        Modifier
                            .fillMaxSize()
                            .border(
                                width = 2.5.dp,
                                brush = if (ownGroup!!.hasUnseen) {
                                    PicxoraBrandGradient
                                } else {
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.outline,
                                            MaterialTheme.colorScheme.outline
                                        )
                                    )
                                },
                                shape = CircleShape
                            )
                            .padding(4.dp)
                            .clip(CircleShape)
                            .clickable { onStoryGroupClick(ownGroup) }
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

        items(otherGroups, key = { it.author.id }) { group ->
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
                            brush = if (group.hasUnseen) {
                                PicxoraBrandGradient
                            } else {
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.outline,
                                        MaterialTheme.colorScheme.outline
                                    )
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
    onDismiss: () -> Unit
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

    LaunchedEffect(currentStory.id) {
        onViewed(currentStory.id)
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
            AsyncImage(
                model = ImageCompressor.toCoilModel(resolveUrl(currentStory.imageUrl)),
                contentDescription = currentStory.caption,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )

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
                        Text(
                            text = group.author.username,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = formatRelativeTime(currentStory.createdAt, strings),
                            color = Color.White.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    if (currentUserId == group.author.id) {
                        IconButton(onClick = {
                            onDelete(currentStory.id)
                            if (stories.size <= 1) onDismiss()
                            else if (safeIndex >= stories.lastIndex) index = (safeIndex - 1).coerceAtLeast(0)
                        }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = strings.deletePost,
                                tint = Color.White
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.cancel,
                            tint = Color.White
                        )
                    }
                }
            }

            if (currentStory.caption.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = currentStory.caption,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
