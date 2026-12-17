package com.picxora.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import com.picxora.app.ui.components.PicxoraGradientButton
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
    onCreatePostClick: () -> Unit,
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
    var showNotificationsSheet by remember { mutableStateOf(false) }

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

    if (showNotificationsSheet) {
        ModalBottomSheet(onDismissRequest = { showNotificationsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.notificationsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_notifications_bell),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Text(
                    text = strings.noNotificationsYet,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                OutlinedButton(
                    onClick = {
                        showNotificationsSheet = false
                        onRefresh()
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.retry)
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            windowInsets = WindowInsets(0),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            ),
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
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Text(
                        text = strings.appName,
                        maxLines = 1,
                        softWrap = false,
                        style = TextStyle(
                            brush = PicxoraBrandGradient,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            },
            actions = {
                IconButton(onClick = onCreatePostClick) {
                    Icon(
                        imageVector = Icons.Outlined.AddBox,
                        contentDescription = strings.createPostTitle,
                        modifier = Modifier.size(25.dp)
                    )
                }
                IconButton(onClick = { showNotificationsSheet = true }) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_notifications_bell),
                        contentDescription = strings.notificationsTitle,
                        modifier = Modifier.size(24.dp)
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                "following" to strings.followingFeed,
                "discover" to strings.discoverFeed
            ).forEach { (scopeKey, label) ->
                val selected = uiState.scope == scopeKey
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { onScopeChange(scopeKey) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

        PullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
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
                        PicxoraGradientButton(
                            text = strings.retry,
                            onClick = onRefresh,
                            modifier = Modifier.width(160.dp)
                        )
                    }
                }
                uiState.posts.isEmpty() -> {
                    ElevatedCard(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoCamera,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = strings.emptyFeedTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.emptyFeedSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            if (uiState.scope != "discover") {
                                PicxoraGradientButton(
                                    text = strings.switchToDiscover,
                                    onClick = { onScopeChange("discover") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                            OutlinedButton(
                                onClick = onCreatePostClick,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Text(strings.createPostTitle, fontWeight = FontWeight.SemiBold)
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
