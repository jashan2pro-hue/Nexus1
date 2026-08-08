package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AppDownloadDialog
import com.example.ui.components.CallOverlayDialog
import com.example.ui.components.ChannelDrawerContent
import com.example.ui.components.ChatTopBar
import com.example.ui.components.CreateChannelDialog
import com.example.ui.components.MembersSheet
import com.example.ui.components.MessageComposer
import com.example.ui.components.MessageItem
import com.example.ui.components.ModerationDialog
import com.example.ui.components.PinnedSheet
import com.example.ui.components.ProfileDialog
import com.example.ui.components.ScreenshotPreviewDialog
import com.example.ui.components.SearchSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.launch

@Composable
fun MainScreen(viewModel: ChatViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val channels by viewModel.allChannels.collectAsStateWithLifecycle()
    val activeChannelId by viewModel.activeChannelId.collectAsStateWithLifecycle()
    val messages by viewModel.currentChannelMessages.collectAsStateWithLifecycle()
    val pinnedMessages by viewModel.currentChannelPinnedMessages.collectAsStateWithLifecycle()
    val currentUserProfile by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val allUserProfiles by viewModel.allUserProfiles.collectAsStateWithLifecycle()
    val allReports by viewModel.allReports.collectAsStateWithLifecycle()

    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()
    val activeOnlineCount by viewModel.activeOnlineCount.collectAsStateWithLifecycle()
    val replyTarget by viewModel.replyTarget.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val customWallpaperUri by viewModel.customWallpaperUri.collectAsStateWithLifecycle()
    val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()

    // Dialog state collectors
    val showProfileDialog by viewModel.showProfileDialog.collectAsStateWithLifecycle()
    val showCreateChannelDialog by viewModel.showCreateChannelDialog.collectAsStateWithLifecycle()
    val showModerationDialog by viewModel.showModerationDialog.collectAsStateWithLifecycle()
    val showSearchSheet by viewModel.showSearchSheet.collectAsStateWithLifecycle()
    val showPinnedSheet by viewModel.showPinnedSheet.collectAsStateWithLifecycle()
    val showMembersSheet by viewModel.showMembersSheet.collectAsStateWithLifecycle()
    val showAppDownloadDialog by viewModel.showAppDownloadDialog.collectAsStateWithLifecycle()

    val activeCallSession by viewModel.activeCallSession.collectAsStateWithLifecycle()
    val showScreenshotPreview by viewModel.showScreenshotPreview.collectAsStateWithLifecycle()
    val screenshotTimestamp by viewModel.screenshotTimestamp.collectAsStateWithLifecycle()

    val activeChannel = channels.find { it.id == activeChannelId }
        ?: channels.firstOrNull()

    // Auto-scroll to bottom when new messages arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    if (currentScreen == ChatViewModel.Screen.HOME) {
        HomeScreen(viewModel = viewModel)
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ChannelDrawerContent(
                    channels = channels,
                    activeChannelId = activeChannelId,
                    currentUser = currentUserProfile,
                    onlineCount = activeOnlineCount,
                    pendingReportsCount = allReports.size,
                    onSelectChannel = { channelId ->
                        viewModel.selectChannel(channelId)
                        coroutineScope.launch { drawerState.close() }
                    },
                    onOpenProfile = { viewModel.setShowProfileDialog(true) },
                    onCreateChannel = { viewModel.setShowCreateChannelDialog(true) },
                    onOpenModeration = { viewModel.setShowModerationDialog(true) },
                    onOpenAppDownload = { viewModel.setShowAppDownloadDialog(true) }
                )
            }
        ) {
            Scaffold(
                topBar = {
                    ChatTopBar(
                        currentChannel = activeChannel,
                        pinnedCount = pinnedMessages.size,
                        onBackToHome = { viewModel.navigateToHome() },
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                        onOpenSearch = { viewModel.setShowSearchSheet(true) },
                        onOpenPinned = { viewModel.setShowPinnedSheet(true) },
                        onOpenMembers = { viewModel.setShowMembersSheet(true) },
                        onOpenModeration = { viewModel.setShowModerationDialog(true) },
                        onStartVoiceCall = { viewModel.startCall(activeChannel?.name ?: "Chat Room", false) },
                        onStartVideoCall = { viewModel.startCall(activeChannel?.name ?: "Chat Room", true) },
                        onTakeScreenshot = { viewModel.takeChatScreenshot() }
                    )
                },
                bottomBar = {
                    MessageComposer(
                        activeChannelName = activeChannel?.name ?: "room",
                        replyTarget = replyTarget,
                        onSendMessage = { text, mediaUri, mediaType -> viewModel.sendMessage(text, mediaUri, mediaType) },
                        onCancelReply = { viewModel.setReplyTarget(null) },
                        isBroadcastChannel = (activeChannel?.channelType == "BROADCAST"),
                        isOwner = (currentUserProfile?.handle == activeChannel?.ownerHandle),
                        ownerHandle = activeChannel?.ownerHandle ?: "@Alex_Dev"
                    )
                },
                modifier = Modifier.fillMaxSize()
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    if (selectedTheme == ChatViewModel.ChatTheme.CUSTOM_WALLPAPER && !customWallpaperUri.isNullOrBlank()) {
                        coil.compose.AsyncImage(
                            model = customWallpaperUri,
                            contentDescription = "Chat Wallpaper",
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            alpha = 0.25f
                        )
                    }

                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                    // Connection Disconnected Banner
                    AnimatedVisibility(visible = !isConnected) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WifiOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Reconnecting to Nexus real-time chat gateway...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    // Room Topic Banner Card
                    if (activeChannel != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = activeChannel.topic,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Messages Feed
                    if (messages.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ChatBubbleOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Welcome to ${if (activeChannel?.channelType == "PUBLIC") "#${activeChannel.name}" else activeChannel?.name ?: "room"}!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = when (activeChannel?.channelType) {
                                        "BROADCAST" -> "Official announcements channel. Followers will receive live updates posted by ${activeChannel.ownerHandle}."
                                        "GROUP" -> "Private group room for members. Send a message to start collaborating!"
                                        else -> "Public chat room open to everyone. Send a message or mention @ai to begin!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(vertical = 8.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f)
                        ) {
                            items(
                                items = messages,
                                key = { it.id }
                            ) { message ->
                                MessageItem(
                                    message = message,
                                    currentHandle = currentUserProfile?.handle ?: "@Guest",
                                    onReaction = { msgId, emoji -> viewModel.toggleReaction(msgId, emoji) },
                                    onReply = { targetMsg -> viewModel.setReplyTarget(targetMsg) },
                                    onTogglePin = { msgId -> viewModel.togglePinMessage(msgId) },
                                    onReport = { msgId -> viewModel.reportMessage(msgId, "User flag") },
                                    onDelete = { msgId -> viewModel.deleteMessage(msgId) },
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }

    // Modal Dialogs & Sheets
    if (showProfileDialog) {
        ProfileDialog(
            currentUser = currentUserProfile,
            onDismiss = { viewModel.setShowProfileDialog(false) },
            onSave = { handle, displayName, bio, avatarColorHex ->
                viewModel.updateProfile(handle, displayName, bio, avatarColorHex)
            }
        )
    }

    if (showAppDownloadDialog) {
        AppDownloadDialog(
            onDismiss = { viewModel.setShowAppDownloadDialog(false) }
        )
    }

    if (showCreateChannelDialog) {
        CreateChannelDialog(
            onDismiss = { viewModel.setShowCreateChannelDialog(false) },
            onCreate = { name, topic, category, channelType, groupPicUri ->
                viewModel.createChannel(name, topic, category, channelType, groupPicUri)
            }
        )
    }

    if (showModerationDialog) {
        ModerationDialog(
            reports = allReports,
            onDismiss = { viewModel.setShowModerationDialog(false) },
            onResolveReport = { reportId, removeMsg ->
                viewModel.resolveReport(reportId, removeMsg)
            }
        )
    }

    if (showMembersSheet) {
        MembersSheet(
            users = allUserProfiles,
            channelName = activeChannel?.name ?: "room",
            currentChannel = activeChannel,
            onChangeGroupPic = { channelId, picUri ->
                viewModel.updateChannelPic(channelId, picUri)
            },
            onDismiss = { viewModel.setShowMembersSheet(false) }
        )
    }

    if (showSearchSheet) {
        SearchSheet(
            query = searchQuery,
            results = searchResults,
            currentHandle = currentUserProfile?.handle ?: "@Guest",
            onQueryChange = { viewModel.setSearchQuery(it) },
            onDismiss = { viewModel.setShowSearchSheet(false) }
        )
    }

    if (showPinnedSheet) {
        PinnedSheet(
            pinnedMessages = pinnedMessages,
            channelName = activeChannel?.name ?: "room",
            currentHandle = currentUserProfile?.handle ?: "@Guest",
            onUnpin = { viewModel.togglePinMessage(it) },
            onDismiss = { viewModel.setShowPinnedSheet(false) }
        )
    }

    // Call Overlay Dialog (Voice & Video Calls)
    activeCallSession?.let { call ->
        CallOverlayDialog(
            callSession = call,
            onToggleMute = { viewModel.toggleMute() },
            onToggleVideo = { viewModel.toggleVideo() },
            onEndCall = { viewModel.endCall() }
        )
    }

    // Chat Screenshot Frame Dialog
    if (showScreenshotPreview) {
        ScreenshotPreviewDialog(
            channelName = activeChannel?.name ?: "room",
            timestamp = screenshotTimestamp,
            onDismiss = { viewModel.closeScreenshotPreview() }
        )
    }
}

