package com.example.chat.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_statuses")
data class UserStatus(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactId: Long,
    val authorName: String,
    val countryFlag: String,
    val textContent: String,
    val imageUrl: String? = null,
    val bgGradientIndex: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val isSeen: Boolean = false,
    val viewsCount: Int = 1,
    val isMyStatus: Boolean = false
)
