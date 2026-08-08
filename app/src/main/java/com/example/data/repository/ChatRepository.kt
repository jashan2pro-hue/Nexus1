package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.ChannelEntity
import com.example.data.local.MessageEntity
import com.example.data.local.ReportEntity
import com.example.data.local.UserProfileEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.UUID

class ChatRepository(private val database: AppDatabase) {

    private val channelDao = database.channelDao()
    private val messageDao = database.messageDao()
    private val userProfileDao = database.userProfileDao()
    private val reportDao = database.reportDao()
    private val storyDao = database.storyDao()

    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    // Simulated WebSocket Connection State
    private val _isConnected = MutableStateFlow(true)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    // Real-time Active User Count (Simulated WebSocket Presence Metrics)
    private val _activeOnlineCount = MutableStateFlow(142)
    val activeOnlineCount: StateFlow<Int> = _activeOnlineCount.asStateFlow()

    val allChannels: Flow<List<ChannelEntity>> = channelDao.getAllChannels()
    val currentUserProfile: Flow<UserProfileEntity?> = userProfileDao.getCurrentUserProfile()
    val allUserProfiles: Flow<List<UserProfileEntity>> = userProfileDao.getAllUserProfiles()
    val allReports: Flow<List<ReportEntity>> = reportDao.getAllReports()
    val allStories: Flow<List<com.example.data.local.StoryEntity>> = storyDao.getAllStories()

    init {
        repositoryScope.launch {
            seedDatabaseIfEmpty()
            startRealtimeSimulationLoop()
        }
    }

    fun getMessagesForChannel(channelId: String): Flow<List<MessageEntity>> {
        return messageDao.getMessagesForChannel(channelId)
    }

    fun getPinnedMessagesForChannel(channelId: String): Flow<List<MessageEntity>> {
        return messageDao.getPinnedMessagesForChannel(channelId)
    }

    fun searchMessages(query: String): Flow<List<MessageEntity>> {
        return messageDao.searchMessages(query)
    }

    private suspend fun seedDatabaseIfEmpty() {
        if (channelDao.getChannelCount() == 0) {
            val defaultChannels = listOf(
                ChannelEntity(
                    id = "general",
                    name = "general",
                    topic = "Public lounge for general talk, announcements & welcoming new members.",
                    category = "Public Rooms",
                    iconName = "chat",
                    memberCount = 184,
                    unreadCount = 0,
                    channelType = "PUBLIC",
                    ownerHandle = "@Alex_Dev"
                ),
                ChannelEntity(
                    id = "dm_gemini",
                    name = "Google Gemini AI",
                    topic = "Private 1-on-1 AI Chat powered by Google Gemini 3.5 Flash. Ask questions, code, analyze images & chat!",
                    category = "AI Private Chat",
                    iconName = "auto_awesome",
                    memberCount = 2,
                    unreadCount = 0,
                    channelType = "AI_PRIVATE",
                    ownerHandle = "@GoogleGemini"
                ),
                ChannelEntity(
                    id = "tech-talk",
                    name = "tech-talk",
                    topic = "Android, Kotlin Compose, System Architecture, WebSockets & Cloud Tech.",
                    category = "Public Rooms",
                    iconName = "code",
                    memberCount = 96,
                    unreadCount = 2,
                    channelType = "PUBLIC",
                    ownerHandle = "@Alex_Dev"
                ),
                ChannelEntity(
                    id = "ai-lounge",
                    name = "ai-lounge",
                    topic = "Interactive Gemini AI assistant room. Mention @ai or prompt NexusAI anytime!",
                    category = "Specialty",
                    iconName = "auto_awesome",
                    memberCount = 210,
                    unreadCount = 1,
                    channelType = "PUBLIC",
                    ownerHandle = "@NexusAI"
                ),
                ChannelEntity(
                    id = "android-devs-group",
                    name = "Android Engineers Group",
                    topic = "Private group for mobile dev architecture, PR code reviews, and Kotlin tips.",
                    category = "Group Channels",
                    iconName = "group",
                    memberCount = 28,
                    unreadCount = 3,
                    channelType = "GROUP",
                    ownerHandle = "@Alex_Dev"
                ),
                ChannelEntity(
                    id = "nexus-system-updates",
                    name = "Nexus Official Broadcast",
                    topic = "Official system announcements, feature releases, and release notes from core team.",
                    category = "Broadcast Channels",
                    iconName = "campaign",
                    memberCount = 1420,
                    unreadCount = 1,
                    channelType = "BROADCAST",
                    ownerHandle = "@Alex_Dev"
                ),
                ChannelEntity(
                    id = "tech-radar-broadcast",
                    name = "Tech Radar Daily Broadcast",
                    topic = "Daily curated tech news, AI breakthroughs, and Android ecosystem news.",
                    category = "Broadcast Channels",
                    iconName = "campaign",
                    memberCount = 890,
                    unreadCount = 0,
                    channelType = "BROADCAST",
                    ownerHandle = "@CyberSamurai"
                )
            )
            channelDao.insertChannels(defaultChannels)
        }

        if (userProfileDao.getProfileByHandle("@Alex_Dev") == null) {
            val seedProfiles = listOf(
                UserProfileEntity(
                    handle = "@Alex_Dev",
                    displayName = "Alex Rivers",
                    bio = "Android Architect & Real-time Web enthusiast 🚀",
                    avatarColorHex = "#673AB7",
                    status = "Online",
                    role = "Moderator",
                    isCurrent = true
                ),
                UserProfileEntity(
                    handle = "@CyberSamurai",
                    displayName = "Kenji Sato",
                    bio = "System Performance Engineer | High Concurrency Specialist",
                    avatarColorHex = "#3F51B5",
                    status = "Online",
                    role = "Member",
                    isCurrent = false
                ),
                UserProfileEntity(
                    handle = "@NovaExplorer",
                    displayName = "Elena Rostova",
                    bio = "UX Designer & Modern Compose Specialist ✨",
                    avatarColorHex = "#E91E63",
                    status = "Online",
                    role = "Member",
                    isCurrent = false
                ),
                UserProfileEntity(
                    handle = "@DevAria",
                    displayName = "Aria Chen",
                    bio = "Full-stack developer tinkering with Kotlin Coroutines and WebSockets.",
                    avatarColorHex = "#009688",
                    status = "In a Chat",
                    role = "Member",
                    isCurrent = false
                ),
                UserProfileEntity(
                    handle = "@GoogleGemini",
                    displayName = "Google Gemini AI",
                    bio = "Official 1-on-1 Gemini 3.5 Flash AI Assistant ⚡ Ask questions, write code, analyze topics!",
                    avatarColorHex = "#4285F4",
                    status = "Online",
                    role = "AI Bot",
                    isCurrent = false
                ),
                UserProfileEntity(
                    handle = "@NexusAI",
                    displayName = "Nexus Assistant",
                    bio = "Server-side Gemini AI Moderator & Public Chat Bot 🤖",
                    avatarColorHex = "#9C27B0",
                    status = "Online",
                    role = "AI Bot",
                    isCurrent = false
                )
            )
            userProfileDao.insertProfiles(seedProfiles)
        }

        // Seed initial stories
        val defaultStories = listOf(
            com.example.data.local.StoryEntity(
                id = "story_gemini",
                authorHandle = "@GoogleGemini",
                authorDisplayName = "Google Gemini AI",
                authorAvatarColorHex = "#4285F4",
                caption = "⚡ Google Gemini 3.5 Flash is active! Try 1-on-1 private chat or send a photo for analysis!",
                timestamp = System.currentTimeMillis() - 3600000,
                likesCount = 24
            ),
            com.example.data.local.StoryEntity(
                id = "story_alex",
                authorHandle = "@Alex_Dev",
                authorDisplayName = "Alex Developer",
                authorAvatarColorHex = "#673AB7",
                caption = "🎥 Video calls, Voice calls, Friend requests & Stories feature released! Check it out!",
                timestamp = System.currentTimeMillis() - 7200000,
                likesCount = 18
            ),
            com.example.data.local.StoryEntity(
                id = "story_elena",
                authorHandle = "@Elena_R",
                authorDisplayName = "Elena Rostova",
                authorAvatarColorHex = "#0288D1",
                caption = "🎨 Customized my chat wallpaper with a custom gallery photo! Looks gorgeous!",
                timestamp = System.currentTimeMillis() - 10800000,
                likesCount = 12
            )
        )
        storyDao.insertStories(defaultStories)

        if (messageDao.getMessageCount() == 0) {
            val now = System.currentTimeMillis()
            val seedMessages = listOf(
                MessageEntity(
                    id = UUID.randomUUID().toString(),
                    channelId = "general",
                    senderHandle = "@CyberSamurai",
                    senderAvatar = "avatar_1",
                    senderRole = "Member",
                    content = "Welcome to Nexus Public Chat! High concurrency real-time rooms are now live ⚡",
                    timestamp = now - 1800000,
                    reactionsJson = "{\"🔥\": 8, \"🚀\": 5}",
                    isPinned = true
                ),
                MessageEntity(
                    id = UUID.randomUUID().toString(),
                    channelId = "general",
                    senderHandle = "@NovaExplorer",
                    senderAvatar = "avatar_2",
                    senderRole = "Member",
                    content = "Love the clean layout and smooth channel switching!",
                    timestamp = now - 1200000,
                    reactionsJson = "{\"❤️\": 4}"
                ),
                MessageEntity(
                    id = UUID.randomUUID().toString(),
                    channelId = "general",
                    senderHandle = "@DevAria",
                    senderAvatar = "avatar_3",
                    senderRole = "Member",
                    content = "Who's testing the WebSocket rate limiting and anti-spam moderation?",
                    timestamp = now - 600000,
                    reactionsJson = "{\"👍\": 3}"
                ),
                MessageEntity(
                    id = UUID.randomUUID().toString(),
                    channelId = "tech-talk",
                    senderHandle = "@CyberSamurai",
                    senderAvatar = "avatar_1",
                    senderRole = "Member",
                    content = "Kotlin Flow and Room Database work seamlessly together for live reactive queries.",
                    timestamp = now - 900000,
                    reactionsJson = "{\"💡\": 6}"
                ),
                MessageEntity(
                    id = UUID.randomUUID().toString(),
                    channelId = "ai-lounge",
                    senderHandle = "@NexusAI",
                    senderAvatar = "avatar_ai",
                    senderRole = "AI Bot",
                    content = "Hello public chat room! I am Nexus AI. Ask me any architectural questions, prompt ideas, or type @ai to generate responses in real-time!",
                    timestamp = now - 1500000,
                    reactionsJson = "{\"✨\": 12, \"🤖\": 9}",
                    isAiMessage = true,
                    isPinned = true
                )
            )
            messageDao.insertMessages(seedMessages)
        }
    }

    suspend fun getOrCreateDirectChannel(targetHandle: String, displayName: String = ""): ChannelEntity {
        val cleanHandle = if (targetHandle.startsWith("@")) targetHandle else "@$targetHandle"
        val channelId = "dm_${cleanHandle.lowercase().replace("@", "")}"

        val existing = channelDao.getChannelById(channelId)
        if (existing != null) return existing

        val isGemini = cleanHandle.equals("@GoogleGemini", ignoreCase = true)
        val name = if (isGemini) "Google Gemini AI" else (displayName.ifBlank { cleanHandle })
        val topic = if (isGemini) "Private 1-on-1 AI Assistant powered by Google Gemini 3.5 Flash."
        else "Private 1-on-1 Direct Chat with $cleanHandle."

        val newChannel = ChannelEntity(
            id = channelId,
            name = name,
            topic = topic,
            category = if (isGemini) "AI Private Chat" else "Direct Messages",
            iconName = if (isGemini) "auto_awesome" else "chat",
            memberCount = 2,
            unreadCount = 0,
            channelType = if (isGemini) "AI_PRIVATE" else "DIRECT",
            ownerHandle = cleanHandle,
            isSubscribed = true
        )
        channelDao.insertChannel(newChannel)
        return newChannel
    }

    suspend fun sendMessage(
        channelId: String,
        content: String,
        replyToId: String? = null,
        replyToText: String? = null,
        replyToHandle: String? = null,
        mediaUri: String? = null,
        mediaType: String? = null
    ): MessageEntity {
        val currentProfile = userProfileDao.getCurrentUserProfile().firstOrNull()
            ?: UserProfileEntity("@GuestUser", "Guest User", isCurrent = true)

        val message = MessageEntity(
            id = UUID.randomUUID().toString(),
            channelId = channelId,
            senderHandle = currentProfile.handle,
            senderAvatar = "avatar_me",
            senderRole = currentProfile.role,
            content = content,
            timestamp = System.currentTimeMillis(),
            replyToId = replyToId,
            replyToText = replyToText,
            replyToHandle = replyToHandle,
            mediaUri = mediaUri,
            mediaType = mediaType
        )

        messageDao.insertMessage(message)

        // Check if message is targeting AI or in Gemini DM or #ai-lounge
        if (channelId == "dm_gemini" || channelId == "ai-lounge" ||
            content.contains("@ai", ignoreCase = true) ||
            content.contains("@gemini", ignoreCase = true) ||
            content.contains("@nexus", ignoreCase = true)) {
            triggerAiBotResponse(channelId, content, currentProfile.handle)
        }

        return message
    }

    private fun triggerAiBotResponse(channelId: String, userPrompt: String, userHandle: String) {
        repositoryScope.launch {
            val cleanPrompt = userPrompt.replace("@ai", "", ignoreCase = true)
                .replace("@gemini", "", ignoreCase = true)
                .replace("@nexus", "", ignoreCase = true).trim()

            val aiSenderHandle = if (channelId == "dm_gemini") "@GoogleGemini" else "@NexusAI"

            // Call real Google Gemini API
            val responseContent = com.example.data.remote.GeminiService.generateAiResponse(
                prompt = if (cleanPrompt.isBlank()) "Hello! Please introduce yourself." else cleanPrompt
            )

            val aiMessage = MessageEntity(
                id = UUID.randomUUID().toString(),
                channelId = channelId,
                senderHandle = aiSenderHandle,
                senderAvatar = "avatar_ai",
                senderRole = "AI Bot",
                content = responseContent,
                timestamp = System.currentTimeMillis(),
                replyToHandle = userHandle,
                isAiMessage = true,
                reactionsJson = "{\"✨\": 3}"
            )
            messageDao.insertMessage(aiMessage)
        }
    }

    private fun generateAiReplyText(prompt: String, userHandle: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("architecture") || lower.contains("stack") ->
                "Great system query $userHandle! For high concurrency real-time public chat, a recommended architecture utilizes Kotlin Flow / Coroutines on mobile, Node.js + Socket.io or WebSockets on the backend gateway, Redis Pub/Sub for message broadcasting across scaled server nodes, and PostgreSQL or Cassandra for persistent message history."

            lower.contains("hello") || lower.contains("hi") || lower.contains("hey") ->
                "Hello $userHandle! Welcome to the Nexus Public Chat #ai-lounge. How can I assist you with code, moderation tools, or real-time architecture today?"

            lower.contains("moderation") || lower.contains("spam") || lower.contains("security") ->
                "In Nexus Chat, moderation is handled with multi-layered rate-limiting, client/server token bucket anti-spam algorithms, automated profanity flags, and direct user report workflows accessible from message action menus."

            prompt.isBlank() ->
                "I'm listening, $userHandle! Type `@ai [your question]` or chat here in `#ai-lounge` to explore topics with me."

            else ->
                "That's an interesting point regarding \"$prompt\"! In public chat channels, real-time message broadcasting ensures all connected handles stay in sync instantly."
        }
    }

    suspend fun toggleReaction(messageId: String, emoji: String) {
        val message = messageDao.getMessageById(messageId) ?: return
        val currentJson = JSONObject(message.reactionsJson)
        val currentCount = if (currentJson.has(emoji)) currentJson.getInt(emoji) else 0

        if (currentCount > 0) {
            currentJson.put(emoji, currentCount + 1)
        } else {
            currentJson.put(emoji, 1)
        }

        val updatedMessage = message.copy(reactionsJson = currentJson.toString())
        messageDao.updateMessage(updatedMessage)
    }

    suspend fun togglePinMessage(messageId: String) {
        val message = messageDao.getMessageById(messageId) ?: return
        val updated = message.copy(isPinned = !message.isPinned)
        messageDao.updateMessage(updated)
    }

    suspend fun reportMessage(messageId: String, reason: String) {
        val message = messageDao.getMessageById(messageId) ?: return
        messageDao.flagMessageAsReported(messageId)

        val report = ReportEntity(
            id = UUID.randomUUID().toString(),
            messageId = messageId,
            channelId = message.channelId,
            reportedHandle = message.senderHandle,
            messageContent = message.content,
            reason = reason,
            timestamp = System.currentTimeMillis()
        )
        reportDao.insertReport(report)
    }

    suspend fun deleteMessage(messageId: String) {
        messageDao.deleteMessageById(messageId)
    }

    suspend fun updateChannelPic(channelId: String, picUri: String?) {
        channelDao.updateChannelPic(channelId, picUri)
    }

    suspend fun createChannel(
        name: String,
        topic: String,
        category: String,
        channelType: String = "PUBLIC",
        groupPicUri: String? = null
    ): ChannelEntity {
        val currentProfile = userProfileDao.getCurrentUserProfile().firstOrNull()
            ?: UserProfileEntity("@GuestUser", "Guest User", isCurrent = true)

        val cleanName = name.trim().replace(" ", "-").replace("#", "")
        val iconName = when (channelType) {
            "GROUP" -> "group"
            "BROADCAST" -> "campaign"
            else -> "tag"
        }
        val categoryName = when (channelType) {
            "GROUP" -> "Group Channels"
            "BROADCAST" -> "Broadcast Channels"
            else -> category.ifBlank { "Public Rooms" }
        }

        val channel = ChannelEntity(
            id = cleanName.lowercase(),
            name = cleanName,
            topic = topic.ifBlank {
                when (channelType) {
                    "BROADCAST" -> "Official broadcast channel managed by ${currentProfile.handle}."
                    "GROUP" -> "Group chat room for $cleanName team."
                    else -> "Public chat room for $cleanName discussion."
                }
            },
            category = categoryName,
            iconName = iconName,
            groupPicUri = groupPicUri,
            memberCount = 1,
            unreadCount = 0,
            channelType = channelType,
            ownerHandle = currentProfile.handle,
            isSubscribed = true
        )
        channelDao.insertChannel(channel)
        return channel
    }

    suspend fun updateCurrentUserProfile(handle: String, displayName: String, bio: String, avatarColorHex: String) {
        userProfileDao.clearCurrentFlags()
        val cleanHandle = if (handle.startsWith("@")) handle else "@$handle"
        val existing = userProfileDao.getProfileByHandle(cleanHandle)

        val profile = if (existing != null) {
            existing.copy(
                displayName = displayName,
                bio = bio,
                avatarColorHex = avatarColorHex,
                isCurrent = true
            )
        } else {
            UserProfileEntity(
                handle = cleanHandle,
                displayName = displayName,
                bio = bio,
                avatarColorHex = avatarColorHex,
                status = "Online",
                role = "Member",
                isCurrent = true
            )
        }
        userProfileDao.insertProfile(profile)
    }

    suspend fun resolveReport(reportId: String, removeMessage: Boolean) {
        val report = reportDao.getAllReports().firstOrNull()?.find { it.id == reportId }
        if (report != null) {
            if (removeMessage) {
                messageDao.deleteMessageById(report.messageId)
            }
            reportDao.deleteReport(reportId)
        }
    }

    private fun startRealtimeSimulationLoop() {
        repositoryScope.launch {
            val virtualMessages = listOf(
                Pair("general", Triple("@CyberSamurai", "Just tested concurrent WebSocket broadcasting across 10,000 simulated clients. Latency is under 25ms! ⚡", "avatar_1")),
                Pair("tech-talk", Triple("@DevAria", "Anyone using Jetpack Compose LazyColumn with sticky headers for room date banners?", "avatar_3")),
                Pair("gaming-lounge", Triple("@NovaExplorer", "Setting up a public lobby for weekend co-op gaming. Hop into #gaming-lounge!", "avatar_2")),
                Pair("random-chatter", Triple("@CyberSamurai", "Coffee break time ☕ What IDE keybindings are you using today?", "avatar_1")),
                Pair("tech-talk", Triple("@NovaExplorer", "Room DB reactive Flow makes real-time UI updates ridiculously clean in Android.", "avatar_2"))
            )

            var index = 0
            while (true) {
                delay(15000) // Send a realistic public background chatter message every 15 seconds
                if (_isConnected.value) {
                    val target = virtualMessages[index % virtualMessages.size]
                    val channelId = target.first
                    val sender = target.second.first
                    val text = target.second.second
                    val avatar = target.second.third

                    val msg = MessageEntity(
                        id = UUID.randomUUID().toString(),
                        channelId = channelId,
                        senderHandle = sender,
                        senderAvatar = avatar,
                        senderRole = "Member",
                        content = text,
                        timestamp = System.currentTimeMillis()
                    )
                    messageDao.insertMessage(msg)
                    channelDao.incrementUnread(channelId)

                    // Periodically fluctuate online user metric slightly
                    _activeOnlineCount.value = 135 + (0..20).random()
                    index++
                }
            }
        }
    }

    suspend fun clearChannelUnread(channelId: String) {
        channelDao.clearUnread(channelId)
    }

    suspend fun toggleFriendStatus(handle: String) {
        val profile = userProfileDao.getProfileByHandle(handle) ?: return
        val newStatus = !profile.isFriend
        userProfileDao.toggleFriendStatus(handle, newStatus)
    }

    suspend fun postStory(caption: String, mediaUri: String? = null) {
        val currentProfile = userProfileDao.getCurrentUserProfile().firstOrNull()
            ?: UserProfileEntity("@GuestUser", "Guest User", isCurrent = true)

        val newStory = com.example.data.local.StoryEntity(
            id = UUID.randomUUID().toString(),
            authorHandle = currentProfile.handle,
            authorDisplayName = currentProfile.displayName,
            authorAvatarColorHex = currentProfile.avatarColorHex,
            mediaUri = mediaUri,
            caption = caption,
            timestamp = System.currentTimeMillis()
        )
        storyDao.insertStory(newStory)
    }

    suspend fun toggleStoryLike(storyId: String) {
        val stories = storyDao.getAllStories().firstOrNull() ?: return
        val story = stories.find { it.id == storyId } ?: return
        val updated = story.copy(
            isLiked = !story.isLiked,
            likesCount = if (story.isLiked) story.likesCount - 1 else story.likesCount + 1
        )
        storyDao.updateStory(updated)
    }

    suspend fun deleteStory(storyId: String) {
        storyDao.deleteStory(storyId)
    }
}
