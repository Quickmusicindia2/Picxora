package com.picxora.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.picxora.app.data.local.ImageCompressor
import com.picxora.app.data.model.PostDto
import com.picxora.app.data.model.UserSummaryDto
import com.picxora.app.i18n.LocalStrings
import com.picxora.app.ui.components.UserAvatar
import com.picxora.app.viewmodel.ExploreUiState

@Composable
fun ExploreScreen(
    uiState: ExploreUiState,
    currentUserId: String?,
    resolveUrl: (String) -> String,
    onQueryChange: (String) -> Unit,
    onUserClick: (String) -> Unit,
    onToggleFollow: (UserSummaryDto) -> Unit
) {
    val strings = LocalStrings.current
    var previewPost by remember { mutableStateOf<PostDto?>(null) }

    previewPost?.let { post ->
        AlertDialog(
            onDismissRequest = { previewPost = null },
            confirmButton = {
                TextButton(onClick = {
                    val username = post.author.username
                    previewPost = null
                    onUserClick(username)
                }) { Text("@${post.author.username}") }
            },
            dismissButton = {
                TextButton(onClick = { previewPost = null }) { Text(strings.cancel) }
            },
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
                        text = strings.likesCount(post.likesCount),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = uiState.query,
            onValueChange = onQueryChange,
            placeholder = { Text(strings.searchPlaceholder) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (uiState.query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = null)
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        )

        if (uiState.isLoading && uiState.posts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (uiState.users.isNotEmpty()) {
                    item(span = { GridItemSpan(3) }) {
                        Column(modifier = Modifier.padding(vertical = 8.dp)) {
                            Text(
                                text = strings.peopleTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(uiState.users, key = { it.id }) { person ->
                                    ElevatedCard(
                                        modifier = Modifier
                                            .width(142.dp)
                                            .clickable { onUserClick(person.username) }
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            UserAvatar(
                                                imageUrl = resolveUrl(person.avatarUrl),
                                                fallbackName = person.fullName,
                                                size = 52.dp,
                                                showRing = true
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = person.username,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = person.fullName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (person.id != currentUserId) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Button(
                                                    onClick = { onToggleFollow(person) },
                                                    contentPadding = PaddingValues(
                                                        horizontal = 12.dp,
                                                        vertical = 4.dp
                                                    ),
                                                    colors = if (person.isFollowing) {
                                                        ButtonDefaults.outlinedButtonColors()
                                                    } else {
                                                        ButtonDefaults.buttonColors()
                                                    },
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = if (person.isFollowing) strings.following else strings.follow,
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(span = { GridItemSpan(3) }) {
                    Text(
                        text = strings.explorePostsTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                if (uiState.posts.isEmpty()) {
                    item(span = { GridItemSpan(3) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.noResults,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(uiState.posts, key = { it.id }) { post ->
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
