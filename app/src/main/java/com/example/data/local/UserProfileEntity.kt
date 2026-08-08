package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey
    val handle: String, // e.g. "@Alex_Dev"
    val displayName: String,
    val bio: String = "Chatting on Nexus Public Chat",
    val avatarColorHex: String = "#673AB7",
    val status: String = "Online", // Online, Away, Busy, In a Chat
    val role: String = "Member", // Member, Moderator, AI Bot, Admin
    val isFriend: Boolean = false,
    val isCurrent: Boolean = false
)
