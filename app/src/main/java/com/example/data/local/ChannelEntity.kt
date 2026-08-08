package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val topic: String,
    val category: String = "Public Rooms",
    val iconName: String = "tag",
    val groupPicUri: String? = null,
    val memberCount: Int = 12,
    val isPrivate: Boolean = false,
    val unreadCount: Int = 0,
    val channelType: String = "PUBLIC", // "PUBLIC", "GROUP", "BROADCAST"
    val ownerHandle: String = "@Alex_Dev",
    val isSubscribed: Boolean = true
)

