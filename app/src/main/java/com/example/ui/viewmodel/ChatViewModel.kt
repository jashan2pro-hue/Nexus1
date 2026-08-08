package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.ChannelEntity
import com.example.data.local.MessageEntity
import com.example.data.local.ReportEntity
import com.example.data.local.StoryEntity
import com.example.data.local.UserProfileEntity
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ChatRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ChatRepository(database)
    }

    val isConnected: StateFlow<Boolean> = repository.isConnected
    val activeOnlineCount: StateFlow<Int> = repository.activeOnlineCount

    val allChannels: StateFlow<List<ChannelEntity>> = repository.allChannels
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val currentUserProfile: StateFlow<UserProfileEntity?> = repository.currentUserProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allUserProfiles: StateFlow<List<UserProfileEntity>> = repository.allUserProfiles
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allReports: StateFlow<List<ReportEntity>> = repository.allReports
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allStories: StateFlow<List<com.example.data.local.StoryEntity>> = repository.allStories
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Voice & Video Call State
    data class CallSession(
        val recipientName: String,
        val isVideo: Boolean,
        val durationSeconds: Int = 0,
        val isMuted: Boolean = false,
        val isVideoOff: Boolean = false
    )

    private val _activeCallSession = MutableStateFlow<CallSession?>(null)
    val activeCallSession: StateFlow<CallSession?> = _activeCallSession.asStateFlow()

    // Screenshot Capture Preview State
    private val _showScreenshotPreview = MutableStateFlow(false)
    val showScreenshotPreview: StateFlow<Boolean> = _showScreenshotPreview.asStateFlow()

    private val _screenshotTimestamp = MutableStateFlow(System.currentTimeMillis())
    val screenshotTimestamp: StateFlow<Long> = _screenshotTimestamp.asStateFlow()

    // Stories & Status State
    private val _selectedStory = MutableStateFlow<com.example.data.local.StoryEntity?>(null)
    val selectedStory: StateFlow<com.example.data.local.StoryEntity?> = _selectedStory.asStateFlow()

    private val _showAddStoryDialog = MutableStateFlow(false)
    val showAddStoryDialog: StateFlow<Boolean> = _showAddStoryDialog.asStateFlow()

    private val _showAppDownloadDialog = MutableStateFlow(false)
    val showAppDownloadDialog: StateFlow<Boolean> = _showAppDownloadDialog.asStateFlow()

    fun setShowAppDownloadDialog(show: Boolean) {
        _showAppDownloadDialog.value = show
    }

    fun startCall(recipientName: String, isVideo: Boolean) {
        _activeCallSession.value = CallSession(
            recipientName = recipientName,
            isVideo = isVideo
        )
    }

    fun toggleMute() {
        val current = _activeCallSession.value ?: return
        _activeCallSession.value = current.copy(isMuted = !current.isMuted)
    }

    fun toggleCamera() {
        val current = _activeCallSession.value ?: return
        _activeCallSession.value = current.copy(isVideoOff = !current.isVideoOff)
    }

    fun toggleVideo() {
        toggleCamera()
    }

    fun endCall() {
        _activeCallSession.value = null
    }

    fun takeChatScreenshot() {
        _screenshotTimestamp.value = System.currentTimeMillis()
        _showScreenshotPreview.value = true
    }

    fun closeScreenshotPreview() {
        _showScreenshotPreview.value = false
    }

    fun toggleFriend(handle: String) {
        viewModelScope.launch {
            repository.toggleFriendStatus(handle)
        }
    }

    fun setSelectedStory(story: com.example.data.local.StoryEntity?) {
        _selectedStory.value = story
    }

    fun setShowAddStoryDialog(show: Boolean) {
        _showAddStoryDialog.value = show
    }

    fun postStory(caption: String, mediaUri: String? = null) {
        viewModelScope.launch {
            repository.postStory(caption, mediaUri)
            _showAddStoryDialog.value = false
        }
    }

    fun toggleStoryLike(storyId: String) {
        viewModelScope.launch {
            repository.toggleStoryLike(storyId)
        }
    }

    enum class Screen { HOME, CHAT }

    private val _currentScreen = MutableStateFlow(Screen.HOME)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _activeChannelId = MutableStateFlow("general")
    val activeChannelId: StateFlow<String> = _activeChannelId.asStateFlow()

    fun navigateToHome() {
        _currentScreen.value = Screen.HOME
    }

    fun navigateToChat(channelId: String? = null) {
        if (channelId != null) {
            selectChannel(channelId)
        }
        _currentScreen.value = Screen.CHAT
    }

    val currentChannelMessages: StateFlow<List<MessageEntity>> = _activeChannelId
        .flatMapLatest { channelId ->
            repository.getMessagesForChannel(channelId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val currentChannelPinnedMessages: StateFlow<List<MessageEntity>> = _activeChannelId
        .flatMapLatest { channelId ->
            repository.getPinnedMessagesForChannel(channelId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _replyTarget = MutableStateFlow<MessageEntity?>(null)
    val replyTarget: StateFlow<MessageEntity?> = _replyTarget.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<MessageEntity>> = _searchQuery
        .flatMapLatest { query ->
            repository.searchMessages(query)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // UI Dialog & Drawer states
    private val _showProfileDialog = MutableStateFlow(false)
    val showProfileDialog: StateFlow<Boolean> = _showProfileDialog.asStateFlow()

    private val _showCreateChannelDialog = MutableStateFlow(false)
    val showCreateChannelDialog: StateFlow<Boolean> = _showCreateChannelDialog.asStateFlow()

    private val _showModerationDialog = MutableStateFlow(false)
    val showModerationDialog: StateFlow<Boolean> = _showModerationDialog.asStateFlow()

    private val _showSearchSheet = MutableStateFlow(false)
    val showSearchSheet: StateFlow<Boolean> = _showSearchSheet.asStateFlow()

    private val _showPinnedSheet = MutableStateFlow(false)
    val showPinnedSheet: StateFlow<Boolean> = _showPinnedSheet.asStateFlow()

    private val _showMembersSheet = MutableStateFlow(false)
    val showMembersSheet: StateFlow<Boolean> = _showMembersSheet.asStateFlow()

    fun selectChannel(channelId: String) {
        _activeChannelId.value = channelId
        _replyTarget.value = null
        viewModelScope.launch {
            repository.clearChannelUnread(channelId)
        }
    }

    enum class ChatTheme(val title: String, val primaryColorHex: String) {
        DEFAULT("Nexus Dark", "#673AB7"),
        CYBERPUNK("Cyber Neon", "#00E5FF"),
        SUNSET("Sunset Rose", "#FF4081"),
        EMERALD("Emerald Forest", "#00E676"),
        ROYAL("Royal Purple", "#9C27B0"),
        OCEAN("Ocean Blue", "#0288D1"),
        CUSTOM_WALLPAPER("Custom Gallery Pic", "#673AB7")
    }

    private val _selectedTheme = MutableStateFlow(ChatTheme.DEFAULT)
    val selectedTheme: StateFlow<ChatTheme> = _selectedTheme.asStateFlow()

    private val _customWallpaperUri = MutableStateFlow<String?>(null)
    val customWallpaperUri: StateFlow<String?> = _customWallpaperUri.asStateFlow()

    private val _showThemePicker = MutableStateFlow(false)
    val showThemePicker: StateFlow<Boolean> = _showThemePicker.asStateFlow()

    fun selectTheme(theme: ChatTheme) {
        _selectedTheme.value = theme
    }

    fun setCustomWallpaper(uriString: String?) {
        _customWallpaperUri.value = uriString
        _selectedTheme.value = ChatTheme.CUSTOM_WALLPAPER
    }

    fun setShowThemePicker(show: Boolean) {
        _showThemePicker.value = show
    }

    fun startDirectChat(targetHandle: String, displayName: String = "") {
        viewModelScope.launch {
            val dmChannel = repository.getOrCreateDirectChannel(targetHandle, displayName)
            navigateToChat(dmChannel.id)
        }
    }

    fun sendMessage(content: String, mediaUri: String? = null, mediaType: String? = null) {
        if (content.isBlank() && mediaUri == null) return
        val currentChannel = _activeChannelId.value
        val reply = _replyTarget.value

        viewModelScope.launch {
            repository.sendMessage(
                channelId = currentChannel,
                content = content,
                replyToId = reply?.id,
                replyToText = reply?.content,
                replyToHandle = reply?.senderHandle,
                mediaUri = mediaUri,
                mediaType = mediaType
            )
            _replyTarget.value = null
        }
    }

    fun setReplyTarget(message: MessageEntity?) {
        _replyTarget.value = message
    }

    fun toggleReaction(messageId: String, emoji: String) {
        viewModelScope.launch {
            repository.toggleReaction(messageId, emoji)
        }
    }

    fun togglePinMessage(messageId: String) {
        viewModelScope.launch {
            repository.togglePinMessage(messageId)
        }
    }

    fun reportMessage(messageId: String, reason: String) {
        viewModelScope.launch {
            repository.reportMessage(messageId, reason)
        }
    }

    fun deleteMessage(messageId: String) {
        viewModelScope.launch {
            repository.deleteMessage(messageId)
        }
    }

    fun createChannel(name: String, topic: String, category: String, channelType: String = "PUBLIC", groupPicUri: String? = null) {
        viewModelScope.launch {
            val newChannel = repository.createChannel(name, topic, category, channelType, groupPicUri)
            navigateToChat(newChannel.id)
            setShowCreateChannelDialog(false)
        }
    }

    fun updateChannelPic(channelId: String, picUri: String?) {
        viewModelScope.launch {
            repository.updateChannelPic(channelId, picUri)
        }
    }

    fun updateProfile(handle: String, displayName: String, bio: String, avatarColorHex: String) {
        viewModelScope.launch {
            repository.updateCurrentUserProfile(handle, displayName, bio, avatarColorHex)
            setShowProfileDialog(false)
        }
    }

    fun resolveReport(reportId: String, removeMessage: Boolean) {
        viewModelScope.launch {
            repository.resolveReport(reportId, removeMessage)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setShowProfileDialog(show: Boolean) { _showProfileDialog.value = show }
    fun setShowCreateChannelDialog(show: Boolean) { _showCreateChannelDialog.value = show }
    fun setShowModerationDialog(show: Boolean) { _showModerationDialog.value = show }
    fun setShowSearchSheet(show: Boolean) { _showSearchSheet.value = show }
    fun setShowPinnedSheet(show: Boolean) { _showPinnedSheet.value = show }
    fun setShowMembersSheet(show: Boolean) { _showMembersSheet.value = show }
}
