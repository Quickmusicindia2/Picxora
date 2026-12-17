package com.picxora.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.picxora.app.data.local.AppLanguage
import com.picxora.app.data.local.ImageCompressor
import com.picxora.app.data.model.PostDto
import com.picxora.app.i18n.LocalStrings
import com.picxora.app.ui.components.LanguageSelectorChip
import com.picxora.app.ui.components.PicxoraGradientButton
import com.picxora.app.ui.components.UserAvatar
import com.picxora.app.viewmodel.ProfileUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    currentLanguage: AppLanguage,
    showBackButton: Boolean,
    resolveUrl: (String) -> String,
    onBackClick: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onEditProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onOpenChat: () -> Unit,
    onMessageUserClick: (String) -> Unit,
    onToggleFollow: () -> Unit,
    onOpenFollowers: () -> Unit,
    onOpenFollowing: () -> Unit,
    onCloseConnections: () -> Unit,
    onUserClick: (String) -> Unit,
    onDeletePost: (PostDto) -> Unit,
    onLogoutClick: () -> Unit,
    onRetry: () -> Unit,
    onCreatePostClick: () -> Unit = {}
) {
    val strings = LocalStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var previewPost by remember { mutableStateOf<PostDto?>(null) }

    val user = uiState.user

    previewPost?.let { post ->
        AlertDialog(
            onDismissRequest = { previewPost = null },
            confirmButton = {
                TextButton(onClick = { previewPost = null }) { Text(strings.cancel) }
            },
            dismissButton = if (user?.isOwnProfile == true) {
                {
                    TextButton(
                        onClick = {
                            onDeletePost(post)
                            previewPost = null
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(strings.deletePost)
                    }
                }
            } else null,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsyncImage(
                        model = ImageCompressor.toCoilModel(resolveUrl(post.imageUrl)),
                        contentDescription = post.caption,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                    )
                    if (post.caption.isNotBlank()) {
                        Text(post.caption, style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(
                        text = "${strings.likesCount(post.likesCount)} • ${post.commentsCount} ${strings.commentsTitle}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }

    uiState.connectionsModal?.let { modal ->
        AlertDialog(
            onDismissRequest = onCloseConnections,
            title = { Text(modal.title, fontWeight = FontWeight.Bold) },
            confirmButton = {
                TextButton(onClick = onCloseConnections) { Text(strings.cancel) }
            },
            text = {
                if (modal.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (modal.users.isEmpty()) {
                    Text(strings.noResults)
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(modal.users, key = { it.id }) { person ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onCloseConnections()
                                        onUserClick(person.username)
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UserAvatar(
                                    imageUrl = resolveUrl(person.avatarUrl),
                                    fallbackName = person.fullName,
                                    size = 38.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(person.username, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        person.fullName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            windowInsets = WindowInsets(0),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            ),
            title = {
                Text(
                    text = user?.username ?: strings.profileTab,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                if (showBackButton) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            },
            actions = {
                if (!showBackButton || user?.isOwnProfile == true) {
                    LanguageSelectorChip(
                        currentLanguage = currentLanguage,
                        onSelect = onLanguageChange
                    )
                    IconButton(onClick = onCreatePostClick) {
                        Icon(Icons.Outlined.AddBox, contentDescription = strings.createPostTitle)
                    }
                    IconButton(onClick = onOpenChat) {
                        Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = strings.messagesTitle)
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = strings.settingsTitle)
                    }
                }
            }
        )

        when {
            uiState.isLoading && user == null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            uiState.error != null && user == null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(uiState.error)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = onRetry) { Text(strings.retry) }
                    }
                }
            }
            user != null -> {
                val displayedPosts = if (selectedTab == 1 && user.isOwnProfile) {
                    uiState.savedPosts
                } else {
                    uiState.posts
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    item(span = { GridItemSpan(3) }) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UserAvatar(
                                    imageUrl = resolveUrl(user.avatarUrl),
                                    fallbackName = user.fullName,
                                    size = 78.dp,
                                    showRing = true
                                )
                                Spacer(Modifier.width(20.dp))
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    StatBlock(count = user.postsCount, label = strings.posts)
                                    StatBlock(
                                        count = user.followersCount,
                                        label = strings.followers,
                                        onClick = onOpenFollowers
                                    )
                                    StatBlock(
                                        count = user.followingCount,
                                        label = strings.following,
                                        onClick = onOpenFollowing
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = user.fullName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (user.bio.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = user.bio,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            Spacer(Modifier.height(14.dp))
                            if (user.isOwnProfile) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onEditProfileClick,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(strings.editProfile)
                                    }
                                    OutlinedButton(
                                        onClick = onSettingsClick,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Settings,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.settingsTitle)
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (user.isFollowing) {
                                        OutlinedButton(
                                            onClick = onToggleFollow,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(strings.following)
                                        }
                                    } else {
                                        PicxoraGradientButton(
                                            text = strings.follow,
                                            onClick = onToggleFollow,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { onMessageUserClick(user.id) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Text(strings.messageBtn)
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            if (user.isOwnProfile) {
                                TabRow(
                                    selectedTabIndex = selectedTab,
                                    containerColor = MaterialTheme.colorScheme.background
                                ) {
                                    Tab(
                                        selected = selectedTab == 0,
                                        onClick = { selectedTab = 0 },
                                        icon = {
                                            Icon(
                                                imageVector = Icons.Outlined.GridOn,
                                                contentDescription = strings.posts
                                            )
                                        },
                                        text = { Text(strings.posts) }
                                    )
                                    Tab(
                                        selected = selectedTab == 1,
                                        onClick = { selectedTab = 1 },
                                        icon = {
                                            Icon(
                                                imageVector = Icons.Outlined.BookmarkBorder,
                                                contentDescription = strings.savedTab
                                            )
                                        },
                                        text = { Text(strings.savedTab) }
                                    )
                                }
                            } else {
                                HorizontalDivider()
                            }
                        }
                    }

                    if (displayedPosts.isEmpty()) {
                        item(span = { GridItemSpan(3) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (selectedTab == 1) strings.noSavedYet else strings.noPostsYet,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(displayedPosts, key = { it.id }) { post ->
                            AsyncImage(
                                model = ImageCompressor.toCoilModel(resolveUrl(post.imageUrl)),
                                contentDescription = post.caption,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clickable { previewPost = post }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBlock(
    count: Int,
    label: String,
    onClick: (() -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = if (onClick != null) Modifier.clickable { onClick() } else Modifier
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
