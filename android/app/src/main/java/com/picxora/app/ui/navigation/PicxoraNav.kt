package com.picxora.app.ui.navigation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.picxora.app.data.local.AppLanguage
import com.picxora.app.data.local.BackendMode
import com.picxora.app.data.local.FirebaseConfig
import com.picxora.app.data.model.UserDto
import com.picxora.app.i18n.LocalStrings
import com.picxora.app.ui.components.CreateMenuBottomSheet
import com.picxora.app.ui.components.UserAvatar
import com.picxora.app.ui.screens.*
import com.picxora.app.viewmodel.*

object Routes {
    const val FEED = "feed"
    const val REELS = "reels"
    const val EXPLORE = "explore"
    const val CREATE = "create"
    const val CREATE_WITH_TYPE = "create/{type}"
    const val LIVE = "live"
    const val MY_PROFILE = "my_profile"
    const val USER_PROFILE = "user_profile/{username}"
    const val EDIT_PROFILE = "edit_profile"
    const val SETTINGS = "settings"
    const val CHAT_LIST = "chat_list"
    const val CHAT_THREAD = "chat_thread/{partnerId}"

    fun create(isReel: Boolean = false) = "create/${if (isReel) "reel" else "post"}"
    fun userProfile(username: String) = "user_profile/$username"
    fun chatThread(partnerId: String) = "chat_thread/$partnerId"
}

@Composable
fun PicxoraMainShell(
    currentUser: UserDto,
    currentLanguage: AppLanguage,
    backendMode: BackendMode,
    currentBaseUrl: String,
    firebaseConfig: FirebaseConfig,
    isFirebaseBundled: Boolean,
    resolveUrl: (String) -> String,
    onLanguageChange: (AppLanguage) -> Unit,
    onBackendSave: (BackendMode, String, FirebaseConfig) -> Unit,
    onLogout: () -> Unit
) {
    val strings = LocalStrings.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val feedViewModel: FeedViewModel = viewModel()
    val exploreViewModel: ExploreViewModel = viewModel()
    val createPostViewModel: CreatePostViewModel = viewModel()
    val chatViewModel: ChatViewModel = viewModel()

    val feedState by feedViewModel.uiState.collectAsState()
    var showCreateMenu by remember { mutableStateOf(false) }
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

    if (showCreateMenu) {
        CreateMenuBottomSheet(
            onDismiss = { showCreateMenu = false },
            onSelectPost = { navController.navigate(Routes.create(isReel = false)) },
            onSelectReels = { navController.navigate(Routes.create(isReel = true)) },
            onSelectStory = {
                storyPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onSelectLive = { navController.navigate(Routes.LIVE) }
        )
    }

    pendingStoryUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { if (!feedState.isUploadingStory) pendingStoryUri = null },
            title = { Text(strings.addStoryTitle) },
            text = {
                OutlinedTextField(
                    value = storyCaption,
                    onValueChange = { storyCaption = it },
                    placeholder = { Text(strings.storyCaptionHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        feedViewModel.uploadStory(uri, storyCaption) {
                            pendingStoryUri = null
                        }
                    },
                    enabled = !feedState.isUploadingStory
                ) {
                    Text(if (feedState.isUploadingStory) strings.uploading else strings.shareStory)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingStoryUri = null },
                    enabled = !feedState.isUploadingStory
                ) { Text(strings.cancel) }
            }
        )
    }

    val showBottomBar = currentRoute in listOf(
        Routes.FEED,
        Routes.REELS,
        Routes.CHAT_LIST,
        Routes.EXPLORE,
        Routes.MY_PROFILE
    )

    fun navigateBottomTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .height(60.dp)
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val tabItems = listOf(
                                Triple(Routes.FEED, strings.feedTab, Icons.Filled.Home to Icons.Outlined.Home),
                                Triple(Routes.REELS, strings.reelsTab, Icons.Filled.SmartDisplay to Icons.Outlined.SmartDisplay),
                                Triple(Routes.CHAT_LIST, strings.messagesTitle, Icons.Filled.ChatBubble to Icons.Outlined.ChatBubbleOutline),
                                Triple(Routes.EXPLORE, strings.exploreTab, Icons.Filled.Search to Icons.Outlined.Search)
                            )

                            tabItems.forEach { (route, label, icons) ->
                                val selected = currentRoute == route
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) { navigateBottomTab(route) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 56.dp, height = 42.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (selected) {
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                                } else {
                                                    MaterialTheme.colorScheme.surface
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = label,
                                            tint = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(25.dp)
                                        )
                                    }
                                }
                            }

                            val profileSelected = currentRoute == Routes.MY_PROFILE
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { navigateBottomTab(Routes.MY_PROFILE) },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 56.dp, height = 42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (profileSelected) {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            } else {
                                                MaterialTheme.colorScheme.surface
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    UserAvatar(
                                        imageUrl = resolveUrl(currentUser.avatarUrl),
                                        fallbackName = currentUser.fullName,
                                        size = 28.dp,
                                        showRing = profileSelected
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.FEED,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.FEED) {
                val state by feedViewModel.uiState.collectAsState()
                FeedScreen(
                    uiState = state,
                    currentUser = currentUser,
                    currentLanguage = currentLanguage,
                    resolveUrl = resolveUrl,
                    onLanguageChange = onLanguageChange,
                    onCreatePostClick = { showCreateMenu = true },
                    onScopeChange = feedViewModel::setScope,
                    onRefresh = feedViewModel::loadFeed,
                    onOpenChat = { navController.navigate(Routes.CHAT_LIST) },
                    onUploadStory = feedViewModel::uploadStory,
                    onMarkStoryViewed = feedViewModel::markStoryViewed,
                    onDeleteStory = feedViewModel::deleteStory,
                    onAuthorClick = { username ->
                        if (username == currentUser.username) {
                            navController.navigate(Routes.MY_PROFILE)
                        } else {
                            navController.navigate(Routes.userProfile(username))
                        }
                    },
                    onLikeToggle = feedViewModel::toggleLike,
                    onBookmarkToggle = feedViewModel::toggleBookmark,
                    onDeletePost = feedViewModel::deletePost,
                    onOpenComments = feedViewModel::openComments,
                    onCloseComments = feedViewModel::closeComments,
                    onAddComment = feedViewModel::addComment,
                    onDeleteComment = feedViewModel::deleteComment
                )
            }

            composable(Routes.REELS) {
                val state by feedViewModel.uiState.collectAsState()
                ReelsScreen(
                    uiState = state,
                    currentUserId = currentUser.id,
                    resolveUrl = resolveUrl,
                    onRefresh = feedViewModel::loadReels,
                    onCreatePostClick = { showCreateMenu = true },
                    onAuthorClick = { username ->
                        if (username == currentUser.username) {
                            navigateBottomTab(Routes.MY_PROFILE)
                        } else {
                            navController.navigate(Routes.userProfile(username))
                        }
                    },
                    onLikeToggle = feedViewModel::toggleLike,
                    onBookmarkToggle = feedViewModel::toggleBookmark,
                    onOpenComments = feedViewModel::openComments,
                    onCloseComments = feedViewModel::closeComments,
                    onAddComment = feedViewModel::addComment,
                    onDeleteComment = feedViewModel::deleteComment
                )
            }

            composable(Routes.EXPLORE) {
                val state by exploreViewModel.uiState.collectAsState()
                ExploreScreen(
                    uiState = state,
                    currentUserId = currentUser.id,
                    resolveUrl = resolveUrl,
                    onQueryChange = exploreViewModel::updateQuery,
                    onUserClick = { username ->
                        if (username == currentUser.username) {
                            navController.navigate(Routes.MY_PROFILE)
                        } else {
                            navController.navigate(Routes.userProfile(username))
                        }
                    },
                    onToggleFollow = exploreViewModel::toggleFollow
                )
            }

            composable(
                route = Routes.CREATE_WITH_TYPE,
                arguments = listOf(navArgument("type") { type = NavType.StringType })
            ) { entry ->
                val isReel = entry.arguments?.getString("type") == "reel"
                val state by createPostViewModel.uiState.collectAsState()
                CreatePostScreen(
                    uiState = state,
                    onImageSelected = createPostViewModel::setImage,
                    onCaptionChange = createPostViewModel::setCaption,
                    onLocationChange = createPostViewModel::setLocation,
                    onShareClick = {
                        createPostViewModel.uploadPost {
                            feedViewModel.loadFeed()
                            feedViewModel.loadReels()
                            exploreViewModel.search()
                            if (isReel) {
                                navigateBottomTab(Routes.REELS)
                            } else {
                                navController.navigate(Routes.FEED) {
                                    popUpTo(Routes.FEED) { inclusive = true }
                                }
                            }
                        }
                    },
                    onBackClick = { navController.popBackStack() },
                    isReelMode = isReel
                )
            }

            composable(Routes.CREATE) {
                val state by createPostViewModel.uiState.collectAsState()
                CreatePostScreen(
                    uiState = state,
                    onImageSelected = createPostViewModel::setImage,
                    onCaptionChange = createPostViewModel::setCaption,
                    onLocationChange = createPostViewModel::setLocation,
                    onShareClick = {
                        createPostViewModel.uploadPost {
                            feedViewModel.loadFeed()
                            feedViewModel.loadReels()
                            exploreViewModel.search()
                            navController.navigate(Routes.FEED) {
                                popUpTo(Routes.FEED) { inclusive = true }
                            }
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Routes.LIVE) {
                LiveScreen(
                    currentUser = currentUser,
                    resolveUrl = resolveUrl,
                    onCloseClick = { navController.popBackStack() }
                )
            }

            composable(Routes.MY_PROFILE) {
                val profileVm: ProfileViewModel = viewModel()
                val state by profileVm.uiState.collectAsState()
                LaunchedEffect(currentUser.username) {
                    profileVm.loadProfile(currentUser.username)
                }
                ProfileScreen(
                    uiState = state,
                    currentLanguage = currentLanguage,
                    showBackButton = false,
                    resolveUrl = resolveUrl,
                    onBackClick = {},
                    onLanguageChange = onLanguageChange,
                    onEditProfileClick = { navController.navigate(Routes.EDIT_PROFILE) },
                    onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                    onOpenChat = { navController.navigate(Routes.CHAT_LIST) },
                    onMessageUserClick = { partnerId -> navController.navigate(Routes.chatThread(partnerId)) },
                    onToggleFollow = profileVm::toggleFollow,
                    onOpenFollowers = { profileVm.openConnections(strings.followers, followers = true) },
                    onOpenFollowing = { profileVm.openConnections(strings.following, followers = false) },
                    onCloseConnections = profileVm::closeConnections,
                    onUserClick = { username ->
                        if (username != currentUser.username) {
                            navController.navigate(Routes.userProfile(username))
                        }
                    },
                    onDeletePost = { post ->
                        profileVm.deletePost(post)
                        feedViewModel.loadFeed()
                    },
                    onLogoutClick = onLogout,
                    onRetry = { profileVm.loadProfile(currentUser.username) },
                    onCreatePostClick = { navController.navigate(Routes.CREATE) }
                )
            }

            composable(
                route = Routes.USER_PROFILE,
                arguments = listOf(navArgument("username") { type = NavType.StringType })
            ) { entry ->
                val username = entry.arguments?.getString("username") ?: return@composable
                val profileVm: ProfileViewModel = viewModel()
                val state by profileVm.uiState.collectAsState()
                LaunchedEffect(username) {
                    profileVm.loadProfile(username)
                }
                ProfileScreen(
                    uiState = state,
                    currentLanguage = currentLanguage,
                    showBackButton = true,
                    resolveUrl = resolveUrl,
                    onBackClick = { navController.popBackStack() },
                    onLanguageChange = onLanguageChange,
                    onEditProfileClick = { navController.navigate(Routes.EDIT_PROFILE) },
                    onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                    onOpenChat = { navController.navigate(Routes.CHAT_LIST) },
                    onMessageUserClick = { partnerId -> navController.navigate(Routes.chatThread(partnerId)) },
                    onToggleFollow = {
                        profileVm.toggleFollow()
                        feedViewModel.loadFeed()
                    },
                    onOpenFollowers = { profileVm.openConnections(strings.followers, followers = true) },
                    onOpenFollowing = { profileVm.openConnections(strings.following, followers = false) },
                    onCloseConnections = profileVm::closeConnections,
                    onUserClick = { nextUser ->
                        if (nextUser == currentUser.username) {
                            navController.navigate(Routes.MY_PROFILE)
                        } else if (nextUser != username) {
                            navController.navigate(Routes.userProfile(nextUser))
                        }
                    },
                    onDeletePost = profileVm::deletePost,
                    onLogoutClick = onLogout,
                    onRetry = { profileVm.loadProfile(username) }
                )
            }

            composable(Routes.EDIT_PROFILE) {
                val profileVm: ProfileViewModel = viewModel()
                val state by profileVm.uiState.collectAsState()
                EditProfileScreen(
                    user = currentUser,
                    currentLanguage = currentLanguage,
                    isSaving = state.isSavingProfile,
                    error = state.error,
                    resolveUrl = resolveUrl,
                    onBackClick = { navController.popBackStack() },
                    onSaveClick = { fullName, bio, lang, avatarUri ->
                        profileVm.saveProfile(fullName, bio, lang, avatarUri) {
                            navController.popBackStack()
                        }
                    }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    user = currentUser,
                    currentLanguage = currentLanguage,
                    backendMode = backendMode,
                    currentBaseUrl = currentBaseUrl,
                    firebaseConfig = firebaseConfig,
                    isFirebaseBundled = isFirebaseBundled,
                    onBackClick = { navController.popBackStack() },
                    onLanguageChange = onLanguageChange,
                    onBackendSave = onBackendSave,
                    onEditProfileClick = { navController.navigate(Routes.EDIT_PROFILE) },
                    onLogoutClick = onLogout
                )
            }

            composable(Routes.CHAT_LIST) {
                val state by chatViewModel.listState.collectAsState()
                LaunchedEffect(Unit) {
                    chatViewModel.loadInbox()
                }
                ChatListScreen(
                    uiState = state,
                    currentUserId = currentUser.id,
                    resolveUrl = resolveUrl,
                    onBackClick = { navController.popBackStack() },
                    onSearchChange = chatViewModel::updateSearch,
                    onConversationClick = { partnerId ->
                        navController.navigate(Routes.chatThread(partnerId))
                    },
                    showBackButton = false
                )
            }

            composable(
                route = Routes.CHAT_THREAD,
                arguments = listOf(navArgument("partnerId") { type = NavType.StringType })
            ) { entry ->
                val partnerId = entry.arguments?.getString("partnerId") ?: return@composable
                val state by chatViewModel.threadState.collectAsState()
                LaunchedEffect(partnerId) {
                    chatViewModel.loadThread(partnerId, showSpinner = true)
                }
                ChatThreadScreen(
                    partnerId = partnerId,
                    currentUserId = currentUser.id,
                    uiState = state,
                    resolveUrl = resolveUrl,
                    onBackClick = { navController.popBackStack() },
                    onPartnerClick = { username ->
                        navController.navigate(Routes.userProfile(username))
                    },
                    onRefreshThread = { chatViewModel.loadThread(partnerId, showSpinner = false) },
                    onSendMessage = { body -> chatViewModel.sendMessage(partnerId, body) }
                )
            }
        }
    }
}
