package com.example.chat.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val dialCode: String,
    val countryFlag: String,
    val countryName: String,
    val avatarColorHex: String = "#075E54",
    val about: String = "Hey there! I am using GlobalChat.",
    val isOnline: Boolean = false,
    val lastSeenText: String = "online",
    val isPinned: Boolean = false,
    val unreadCount: Int = 0,
    val isFavorite: Boolean = false,
    val isGroup: Boolean = false,
    val avatarEmoji: String? = null,
    val avatarUrl: String? = null
) {
    val fullFormattedNumber: String
        get() = "$dialCode $phoneNumber"
}
