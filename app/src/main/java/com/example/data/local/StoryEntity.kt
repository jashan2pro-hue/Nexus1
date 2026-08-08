package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey
    val id: String,
    val authorHandle: String,
    val authorDisplayName: String,
    val authorAvatarColorHex: String = "#673AB7",
    val mediaUri: String? = null,
    val caption: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val isLiked: Boolean = false
)
