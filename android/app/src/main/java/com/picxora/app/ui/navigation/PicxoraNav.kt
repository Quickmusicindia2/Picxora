package com.picxora.app.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
import com.picxora.app.ui.screens.*
import com.picxora.app.viewmodel.*

object Routes {
    const val FEED = "feed"
    const val EXPLORE = "explore"
    const val CREATE = "create"
    const val MY_PROFILE = "my_profile"
    const val USER_PROFILE = "user_profile/{username}"
    const val EDIT_PROFILE = "edit_profile"
    const val SETTINGS = "settings"
    const val CHAT_LIST = "chat_list"
    const val CHAT_THREAD = "chat_thread/{partnerId}"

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

    val showBottomBar = currentRoute in listOf(
        Routes.FEED,
        Routes.EXPLORE,
        Routes.CREATE,
        Routes.MY_PROFILE
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        val items = listOf(
                            Triple(Routes.FEED, strings.feedTab, Icons.Filled.Home to Icons.Outlined.Home),
                            Triple(Routes.EXPLORE, strings.exploreTab, Icons.Filled.Search to Icons.Outlined.Search),
                            Triple(Routes.CREATE, strings.createTab, Icons.Filled.AddBox to Icons.Outlined.AddBox),
                            Triple(Routes.MY_PROFILE, strings.profileTab, Icons.Filled.Person to Icons.Outlined.Person)
                        )
                        items.forEach { (route, label, icons) ->
                            val selected = currentRoute == route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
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
                    onCreatePostClick = { navController.navigate(Routes.CREATE) },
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
                            exploreViewModel.search()
                            navController.navigate(Routes.FEED) {
                                popUpTo(Routes.FEED) { inclusive = true }
                            }
                        }
                    }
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
                    onRetry = { profileVm.loadProfile(currentUser.username) }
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
                    }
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
