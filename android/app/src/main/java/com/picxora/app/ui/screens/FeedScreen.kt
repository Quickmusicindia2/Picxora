package com.picxora.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.picxora.app.R
import com.picxora.app.data.local.AppLanguage
import com.picxora.app.data.model.PostDto
import com.picxora.app.data.model.StoryGroupDto
import com.picxora.app.data.model.UserDto
import com.picxora.app.i18n.LocalStrings
import com.picxora.app.ui.components.CommentsBottomSheet
import com.picxora.app.ui.components.LanguageSelectorChip
import com.picxora.app.ui.components.PostCard
import com.picxora.app.ui.components.StoryBar
import com.picxora.app.ui.components.StoryViewerDialog
import com.picxora.app.ui.theme.PicxoraBrandGradient
import com.picxora.app.viewmodel.FeedUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    uiState: FeedUiState,
    currentUser: UserDto,
    currentLanguage: AppLanguage,
    resolveUrl: (String) -> String,
    onLanguageChange: (AppLanguage) -> Unit,
    onScopeChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenChat: () -> Unit,
    onUploadStory: (Uri, String, () -> Unit) -> Unit,
    onMarkStoryViewed: (String) -> Unit,
    onDeleteStory: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
    onLikeToggle: (PostDto) -> Unit,
    onBookmarkToggle: (PostDto) -> Unit,
    onDeletePost: (PostDto) -> Unit,
    onOpenComments: (PostDto) -> Unit,
    onCloseComments: () -> Unit,
    onAddComment: (String) -> Unit,
    onDeleteComment: (String) -> Unit
) {
    val strings = LocalStrings.current
    val currentUserId = currentUser.id
    var activeStoryGroup by remember { mutableStateOf<StoryGroupDto?>(null) }
    var pendingStoryUri by remember { mutableStateOf<Uri?>(null) }
    var storyCaption by remember { mutableStateOf("") }

    val storyPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingStoryUri = uri
            storyCaption = ""
        }
    }

    // Keep open story group synced when stories list refreshes (e.g. after delete)
    val syncedActiveGroup = activeStoryGroup?.let { open ->
        uiState.storyGroups.firstOrNull { it.author.id == open.author.id }
    }
    if (syncedActiveGroup != null) {
        StoryViewerDialog(
            group = syncedActiveGroup,
            currentUserId = currentUserId,
            resolveUrl = resolveUrl,
            onViewed = onMarkStoryViewed,
            onDelete = onDeleteStory,
            onDismiss = { activeStoryGroup = null }
        )
    }

    pendingStoryUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { if (!uiState.isUploadingStory) pendingStoryUri = null },
            title = { Text(strings.addStoryTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AsyncImage(
                        model = uri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    OutlinedTextField(
                        value = storyCaption,
                        onValueChange = { storyCaption = it },
                        placeholder = { Text(strings.storyCaptionHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUploadStory(uri, storyCaption) {
                            pendingStoryUri = null
                        }
                    },
                    enabled = !uiState.isUploadingStory
                ) {
                    Text(if (uiState.isUploadingStory) strings.uploading else strings.shareStory)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingStoryUri = null },
                    enabled = !uiState.isUploadingStory
                ) { Text(strings.cancel) }
            }
        )
    }

    if (uiState.commentsState.post != null) {
        CommentsBottomSheet(
            comments = uiState.commentsState.comments,
            isLoading = uiState.commentsState.isLoading,
            currentUserId = currentUserId,
            postAuthorId = uiState.commentsState.post.author.id,
            resolveUrl = resolveUrl,
            onDismiss = onCloseComments,
            onAddComment = onAddComment,
            onDeleteComment = onDeleteComment,
            onAuthorClick = { username ->
                onCloseComments()
                onAuthorClick(username)
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_picxora_logo),
                        contentDescription = strings.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                    )
                    Text(
                        text = strings.appName,
                        style = TextStyle(
                            brush = PicxoraBrandGradient,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            },
            actions = {
                LanguageSelectorChip(
                    currentLanguage = currentLanguage,
                    onSelect = onLanguageChange
                )
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, contentDescription = strings.retry)
                }
                IconButton(onClick = onOpenChat) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = strings.messagesTitle
                    )
                }
            }
        )

        StoryBar(
            currentUser = currentUser,
            storyGroups = uiState.storyGroups,
            resolveUrl = resolveUrl,
            onAddStoryClick = {
                storyPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onStoryGroupClick = { group -> activeStoryGroup = group }
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = uiState.scope == "following",
                onClick = { onScopeChange("following") },
                label = { Text(strings.followingFeed) }
            )
            FilterChip(
                selected = uiState.scope == "discover",
                onClick = { onScopeChange("discover") },
                label = { Text(strings.discoverFeed) }
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading && uiState.posts.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.error != null && uiState.posts.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(uiState.error, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = onRefresh) { Text(strings.retry) }
                    }
                }
                uiState.posts.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = strings.emptyFeedTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = strings.emptyFeedSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (uiState.scope != "discover") {
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(onClick = { onScopeChange("discover") }) {
                                Text(strings.switchToDiscover)
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(uiState.posts, key = { it.id }) { post ->
                            PostCard(
                                post = post,
                                resolveUrl = resolveUrl,
                                currentUserId = currentUserId,
                                onAuthorClick = onAuthorClick,
                                onLikeToggle = onLikeToggle,
                                onBookmarkToggle = onBookmarkToggle,
                                onCommentClick = onOpenComments,
                                onDeleteClick = onDeletePost
                            )
                        }
                    }
                }
            }
        }
    }
}
