package com.example.chat.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MessageType {
    TEXT, VOICE, IMAGE, LOCATION, VIDEO
}

enum class MessageStatus {
    SENDING, SENT, DELIVERED, READ
}

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactId: Long,
    val senderName: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFromMe: Boolean = false,
    val messageType: MessageType = MessageType.TEXT,
    val status: MessageStatus = MessageStatus.READ,
    val voiceDurationSec: Int = 0,
    val imageUrl: String? = null,
    val reactionEmoji: String? = null,
    val replyToContent: String? = null,
    val replyToSender: String? = null,
    val isStarred: Boolean = false,
    val translatedText: String? = null
)
