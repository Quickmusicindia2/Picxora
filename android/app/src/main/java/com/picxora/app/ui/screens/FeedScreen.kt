package com.picxora.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import com.picxora.app.R
import com.picxora.app.data.local.AppLanguage
import com.picxora.app.data.model.PostDto
import com.picxora.app.i18n.LocalStrings
import com.picxora.app.ui.components.CommentsBottomSheet
import com.picxora.app.ui.components.LanguageSelectorChip
import com.picxora.app.ui.components.PostCard
import com.picxora.app.ui.theme.PicxoraBrandGradient
import com.picxora.app.viewmodel.FeedUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    uiState: FeedUiState,
    currentUserId: Long?,
    currentLanguage: AppLanguage,
    resolveUrl: (String) -> String,
    onLanguageChange: (AppLanguage) -> Unit,
    onScopeChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onAuthorClick: (String) -> Unit,
    onLikeToggle: (PostDto) -> Unit,
    onBookmarkToggle: (PostDto) -> Unit,
    onDeletePost: (PostDto) -> Unit,
    onOpenComments: (PostDto) -> Unit,
    onCloseComments: () -> Unit,
    onAddComment: (String) -> Unit,
    onDeleteComment: (Long) -> Unit
) {
    val strings = LocalStrings.current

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
                        painter = painterResource(id = R.drawable.picxora_logo),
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
            }
        )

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
