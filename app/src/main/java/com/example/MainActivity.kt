package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.AppStrings
import com.example.ui.AppScreen
import com.example.ui.AppTab
import com.example.ui.MainViewModel
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.SirajulBottomBar
import com.example.ui.components.SirajulBrandLogo
import com.example.ui.components.SirajulFullLogo
import kotlinx.coroutines.delay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShortsScreen
import com.example.ui.screens.SubscriptionsScreen
import com.example.ui.screens.UploadScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.SirajulRed
import com.example.ui.theme.SirajulYouTubeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            SirajulYouTubeTheme(darkTheme = settings.darkMode) {
                var showSplash by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    delay(1450L)
                    showSplash = false
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    SirajulYouTubeApp(viewModel = viewModel)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showSplash,
                        exit = fadeOut(animationSpec = tween(350))
                    ) {
                        SirajulSplashScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun SirajulYouTubeApp(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allVideos by viewModel.allVideos.collectAsStateWithLifecycle()
    val homeVideos by viewModel.homeVideos.collectAsStateWithLifecycle()
    val shortsVideos by viewModel.shortsVideos.collectAsStateWithLifecycle()
    val subscriptionVideos by viewModel.subscriptionVideos.collectAsStateWithLifecycle()
    val allChannels by viewModel.allChannels.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val activeComments by viewModel.activeVideoComments.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isSearchActive by viewModel.isSearchActive.collectAsStateWithLifecycle()
    val selectedSubChannelId by viewModel.selectedSubChannelId.collectAsStateWithLifecycle()

    val strings = remember(settings.isBengali) { AppStrings(isBengali = settings.isBengali) }
    val snackbarHostState = remember { SnackbarHostState() }

    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Main(AppTab.HOME)) }
    var previousTab by remember { mutableStateOf(AppTab.HOME) }
    var shortsInitialVideoId by remember { mutableStateOf<Long?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val unreadNotifications = remember(notifications) { notifications.count { !it.isRead } }
    val myChannel = remember(allChannels) { allChannels.firstOrNull { it.id == AppDatabase.MY_CHANNEL_ID } }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(currentScreen) {
        val screen = currentScreen
        if (screen is AppScreen.VideoPlayer) {
            viewModel.setActiveCommentVideoId(screen.videoId)
            viewModel.recordVideoWatch(screen.videoId)
        }
    }

    if (!settings.isLoggedIn) {
        SignedOutScreen(
            strings = strings,
            onSignInAgain = { viewModel.setLoggedIn(true) }
        )
        return
    }

    // Back handler when on non-Home tab inside Main shell
    val activeMainTab = (currentScreen as? AppScreen.Main)?.tab
    if (activeMainTab != null && activeMainTab != AppTab.HOME) {
        BackHandler {
            currentScreen = AppScreen.Main(AppTab.HOME)
        }
    }

    val openVideo: (Long) -> Unit = { videoId ->
        val tabNow = (currentScreen as? AppScreen.Main)?.tab
        if (tabNow != null) previousTab = tabNow
        currentScreen = AppScreen.VideoPlayer(videoId)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (currentScreen is AppScreen.Main) {
                SirajulBottomBar(
                    currentTab = (currentScreen as AppScreen.Main).tab,
                    strings = strings,
                    onTabSelected = { tab ->
                        if (tab != AppTab.SHORTS) shortsInitialVideoId = null
                        currentScreen = AppScreen.Main(tab)
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (currentScreen is AppScreen.Main) innerPadding.calculateBottomPadding() else 0.dp)
        ) {
            when (val screen = currentScreen) {
                is AppScreen.Main -> {
                    when (screen.tab) {
                        AppTab.HOME -> HomeScreen(
                            videos = homeVideos,
                            shorts = shortsVideos,
                            selectedCategory = selectedCategory,
                            searchQuery = searchQuery,
                            isSearchActive = isSearchActive,
                            unreadNotificationCount = unreadNotifications,
                            userName = settings.userName,
                            strings = strings,
                            onCategorySelected = viewModel::selectCategory,
                            onSearchToggle = viewModel::setSearchActive,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onNotificationClick = { showNotificationsSheet = true },
                            onProfileClick = { currentScreen = AppScreen.Main(AppTab.PROFILE) },
                            onVideoClick = openVideo,
                            onShortClick = { id ->
                                shortsInitialVideoId = id
                                currentScreen = AppScreen.Main(AppTab.SHORTS)
                            },
                            onToggleDownload = { id ->
                                viewModel.toggleDownload(id, strings.offlineSavedMsg, strings.offlineRemovedMsg)
                            },
                            onDeleteVideo = viewModel::deleteVideo
                        )

                        AppTab.SHORTS -> ShortsScreen(
                            shorts = shortsVideos,
                            initialVideoId = shortsInitialVideoId,
                            activeComments = activeComments,
                            userName = settings.userName,
                            strings = strings,
                            onRequestComments = viewModel::setActiveCommentVideoId,
                            onLikeClick = viewModel::toggleLike,
                            onDislikeClick = viewModel::toggleDislike,
                            onSubscribeClick = viewModel::toggleSubscription,
                            onAddComment = viewModel::addComment,
                            onToggleCommentLike = viewModel::toggleCommentLike,
                            onUploadClick = { currentScreen = AppScreen.Main(AppTab.UPLOAD) }
                        )

                        AppTab.UPLOAD -> UploadScreen(
                            strings = strings,
                            onUploadSubmit = { title, desc, cat, thumbUri, vidUri, isShort ->
                                viewModel.uploadVideo(
                                    title = title,
                                    description = desc,
                                    category = cat,
                                    thumbnailUri = thumbUri,
                                    videoUri = vidUri,
                                    isShort = isShort,
                                    successMsg = strings.uploadSuccess,
                                    onComplete = { newId ->
                                        if (isShort) {
                                            shortsInitialVideoId = newId
                                            currentScreen = AppScreen.Main(AppTab.SHORTS)
                                        } else {
                                            currentScreen = AppScreen.Main(AppTab.PROFILE)
                                        }
                                    }
                                )
                            }
                        )

                        AppTab.SUBSCRIPTIONS -> SubscriptionsScreen(
                            allChannels = allChannels,
                            subscriptionVideos = subscriptionVideos,
                            selectedChannelId = selectedSubChannelId,
                            strings = strings,
                            onChannelSelected = viewModel::selectSubChannel,
                            onToggleSubscribe = viewModel::toggleSubscription,
                            onVideoClick = openVideo,
                            onToggleDownload = { id ->
                                viewModel.toggleDownload(id, strings.offlineSavedMsg, strings.offlineRemovedMsg)
                            },
                            onDeleteVideo = viewModel::deleteVideo
                        )

                        AppTab.PROFILE -> ProfileScreen(
                            settings = settings,
                            myChannel = myChannel,
                            allVideos = allVideos,
                            strings = strings,
                            onSettingsClick = { currentScreen = AppScreen.Settings },
                            onUploadClick = { currentScreen = AppScreen.Main(AppTab.UPLOAD) },
                            onVideoClick = openVideo
                        )
                    }
                }

                is AppScreen.VideoPlayer -> {
                    val activeVideo = allVideos.firstOrNull { it.video.id == screen.videoId }
                    if (activeVideo != null) {
                        val related = remember(allVideos, screen.videoId) {
                            allVideos.filter { it.video.id != screen.videoId && !it.video.isShort }
                        }
                        VideoPlayerScreen(
                            item = activeVideo,
                            comments = activeComments,
                            relatedVideos = related,
                            userName = settings.userName,
                            strings = strings,
                            onBack = { currentScreen = AppScreen.Main(previousTab) },
                            onLikeClick = { viewModel.toggleLike(activeVideo.video.id) },
                            onDislikeClick = { viewModel.toggleDislike(activeVideo.video.id) },
                            onDownloadClick = {
                                viewModel.toggleDownload(
                                    activeVideo.video.id,
                                    strings.offlineSavedMsg,
                                    strings.offlineRemovedMsg
                                )
                            },
                            onSubscribeClick = { viewModel.toggleSubscription(activeVideo.channel.id) },
                            onAddComment = { text -> viewModel.addComment(activeVideo.video.id, text) },
                            onToggleCommentLike = viewModel::toggleCommentLike,
                            onRelatedVideoClick = { nextId -> currentScreen = AppScreen.VideoPlayer(nextId) }
                        )
                    } else {
                        currentScreen = AppScreen.Main(previousTab)
                    }
                }

                AppScreen.Settings -> SettingsScreen(
                    settings = settings,
                    strings = strings,
                    onBack = { currentScreen = AppScreen.Main(AppTab.PROFILE) },
                    onDarkModeChange = viewModel::setDarkMode,
                    onLanguageChange = viewModel::setLanguage,
                    onNotificationsChange = viewModel::setNotificationsEnabled,
                    onPrivateModeChange = viewModel::setPrivateMode,
                    onClearHistory = { viewModel.clearWatchHistory(strings.historyClearedMsg) },
                    onUpdateAccount = viewModel::updateAccount,
                    onLogout = {
                        viewModel.setLoggedIn(false)
                        currentScreen = AppScreen.Main(AppTab.HOME)
                    }
                )
            }
        }
    }

    if (showNotificationsSheet) {
        NotificationsSheet(
            notifications = notifications,
            strings = strings,
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onNotificationClick = { videoId ->
                showNotificationsSheet = false
                openVideo(videoId)
            },
            onDismiss = { showNotificationsSheet = false }
        )
    }
}

@Composable
private fun SirajulSplashScreen() {
    var startAnim by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { startAnim = true }
    val scale by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0.88f,
        animationSpec = tween(durationMillis = 550),
        label = "splash_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 450),
        label = "splash_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        SirajulFullLogo(
            size = 270.dp,
            contentDescription = "Sirajul YouTube",
            modifier = Modifier
                .scale(scale)
                .alpha(alpha)
        )
    }
}

@Composable
private fun SignedOutScreen(
    strings: AppStrings,
    onSignInAgain: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SirajulFullLogo(
            size = 230.dp,
            contentDescription = "Sirajul YouTube"
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = strings.signedOutTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF0F0F0F),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = strings.signedOutDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF606060),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = onSignInAgain,
            colors = ButtonDefaults.buttonColors(
                containerColor = SirajulRed,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = strings.signInAgain,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}
