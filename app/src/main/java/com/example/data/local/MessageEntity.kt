package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey
    val id: String,
    val channelId: String,
    val senderHandle: String,
    val senderAvatar: String = "avatar_1",
    val senderRole: String = "Member",
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false,
    val replyToId: String? = null,
    val replyToText: String? = null,
    val replyToHandle: String? = null,
    val reactionsJson: String = "{}", // JSON map of emoji to count: e.g. {"❤️": 2, "👍": 5}
    val mediaUri: String? = null,
    val mediaType: String? = null, // "IMAGE", "VIDEO"
    val isAiMessage: Boolean = false,
    val isSystemMessage: Boolean = false,
    val isReported: Boolean = false
)
