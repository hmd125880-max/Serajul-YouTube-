package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CommentEntity
import com.example.data.NotificationEntity
import com.example.data.ReactionType
import com.example.data.SettingsPreferences
import com.example.data.UserSettings
import com.example.data.VideoCategory
import com.example.data.VideoRepository
import com.example.data.VideoWithDetails
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val route: String) {
    HOME("home"),
    SHORTS("shorts"),
    UPLOAD("upload"),
    SUBSCRIPTIONS("subscriptions"),
    PROFILE("profile")
}

sealed interface AppScreen {
    data class Main(val tab: AppTab = AppTab.HOME) : AppScreen
    data class VideoPlayer(val videoId: Long) : AppScreen
    data object Settings : AppScreen
}

enum class ProfileSectionFilter {
    MY_VIDEOS,
    HISTORY,
    LIKED,
    DOWNLOADS
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = VideoRepository(database.appDao())
    private val settingsPrefs = SettingsPreferences(application)

    private val _selectedCategory = MutableStateFlow(VideoCategory.ALL)
    val selectedCategory: StateFlow<VideoCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearchActive = MutableStateFlow(false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive.asStateFlow()

    private val _selectedSubChannelId = MutableStateFlow<String?>(null)
    val selectedSubChannelId: StateFlow<String?> = _selectedSubChannelId.asStateFlow()

    private val _activeCommentVideoId = MutableStateFlow<Long?>(null)

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    val settings: StateFlow<UserSettings> = settingsPrefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val allVideos: StateFlow<List<VideoWithDetails>> = repository.allVideosWithDetails
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allChannels = repository.allChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val homeVideos: StateFlow<List<VideoWithDetails>> = combine(
        allVideos,
        _selectedCategory,
        _searchQuery
    ) { videos, category, query ->
        val trimmed = query.trim().lowercase()
        videos.filter { item ->
            val matchesType = !item.video.isShort || trimmed.isNotEmpty()
            val matchesCat = category == VideoCategory.ALL || item.video.categoryId == category.id
            val matchesSearch = trimmed.isEmpty() ||
                item.video.title.lowercase().contains(trimmed) ||
                item.channel.name.lowercase().contains(trimmed) ||
                item.video.description.lowercase().contains(trimmed)
            matchesType && matchesCat && matchesSearch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shortsVideos: StateFlow<List<VideoWithDetails>> = allVideos
        .combine(_selectedCategory) { videos, _ ->
            videos.filter { it.video.isShort }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val subscriptionVideos: StateFlow<List<VideoWithDetails>> = combine(
        allVideos,
        _selectedSubChannelId
    ) { videos, selectedChannelId ->
        videos.filter { item ->
            item.channel.isSubscribed &&
                (selectedChannelId == null || item.channel.id == selectedChannelId)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeVideoComments: StateFlow<List<CommentEntity>> = _activeCommentVideoId
        .flatMapLatest { videoId ->
            if (videoId == null) flowOf(emptyList())
            else repository.observeComments(videoId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectCategory(category: VideoCategory) {
        _selectedCategory.value = category
    }

    fun setSearchActive(active: Boolean) {
        _isSearchActive.value = active
        if (!active) _searchQuery.value = ""
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectSubChannel(channelId: String?) {
        _selectedSubChannelId.value = if (_selectedSubChannelId.value == channelId) null else channelId
    }

    fun setActiveCommentVideoId(videoId: Long?) {
        _activeCommentVideoId.value = videoId
    }

    fun recordVideoWatch(videoId: Long) {
        viewModelScope.launch {
            val saveHistory = !settings.value.privateMode
            repository.recordWatch(videoId, saveHistory)
        }
    }

    fun toggleLike(videoId: Long) {
        viewModelScope.launch {
            repository.toggleReaction(videoId, ReactionType.LIKE)
        }
    }

    fun toggleDislike(videoId: Long) {
        viewModelScope.launch {
            repository.toggleReaction(videoId, ReactionType.DISLIKE)
        }
    }

    fun toggleDownload(videoId: Long, savedMsg: String, removedMsg: String) {
        viewModelScope.launch {
            val downloaded = repository.toggleDownload(videoId)
            _snackbarMessage.emit(if (downloaded) savedMsg else removedMsg)
        }
    }

    fun toggleSubscription(channelId: String) {
        viewModelScope.launch {
            repository.toggleSubscription(channelId)
        }
    }

    fun addComment(videoId: Long, text: String) {
        viewModelScope.launch {
            repository.addComment(videoId, settings.value.userName, text)
        }
    }

    fun toggleCommentLike(comment: CommentEntity) {
        viewModelScope.launch {
            repository.toggleCommentLike(comment)
        }
    }

    fun uploadVideo(
        title: String,
        description: String,
        category: VideoCategory,
        thumbnailUri: String?,
        videoUri: String?,
        isShort: Boolean,
        successMsg: String,
        onComplete: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val newId = repository.uploadVideo(
                title = title,
                description = description,
                category = category,
                thumbnailUri = thumbnailUri,
                videoUri = videoUri,
                isShort = isShort,
                authorName = settings.value.userName
            )
            _snackbarMessage.emit(successMsg)
            onComplete(newId)
        }
    }

    fun deleteVideo(videoId: Long) {
        viewModelScope.launch {
            repository.deleteVideo(videoId)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsPrefs.setDarkMode(enabled)
        }
    }

    fun setLanguage(langCode: String) {
        viewModelScope.launch {
            settingsPrefs.setLanguage(langCode)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsPrefs.setNotificationsEnabled(enabled)
        }
    }

    fun setPrivateMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsPrefs.setPrivateMode(enabled)
        }
    }

    fun clearWatchHistory(clearedMsg: String) {
        viewModelScope.launch {
            repository.clearWatchHistory()
            _snackbarMessage.emit(clearedMsg)
        }
    }

    fun updateAccount(name: String, handle: String, email: String) {
        viewModelScope.launch {
            val cleanName = name.trim().ifEmpty { "সিরাজুল হোসেন" }
            val cleanHandle = handle.trim().ifEmpty { "@sirajul_official" }
            val cleanEmail = email.trim().ifEmpty { "sirajulhosen4321@gmail.com" }
            settingsPrefs.updateAccount(cleanName, cleanHandle, cleanEmail)
            repository.updateMyChannelProfile(cleanName, cleanHandle)
        }
    }

    fun setLoggedIn(loggedIn: Boolean) {
        viewModelScope.launch {
            settingsPrefs.setLoggedIn(loggedIn)
        }
    }

    fun emitMessage(msg: String) {
        viewModelScope.launch {
            _snackbarMessage.emit(msg)
        }
    }
}
