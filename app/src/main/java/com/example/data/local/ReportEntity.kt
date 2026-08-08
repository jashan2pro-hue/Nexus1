package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey
    val id: String,
    val messageId: String,
    val channelId: String,
    val reportedHandle: String,
    val messageContent: String,
    val reason: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Pending" // Pending, Dismissed, Removed
)
