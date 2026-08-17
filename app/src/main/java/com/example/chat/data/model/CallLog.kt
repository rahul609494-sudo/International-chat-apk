package com.example.chat.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CallType {
    VOICE, VIDEO
}

@Entity(tableName = "call_logs")
data class CallLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactId: Long,
    val contactName: String,
    val countryFlag: String,
    val dialCode: String,
    val phoneNumber: String,
    val callType: CallType = CallType.VOICE,
    val isIncoming: Boolean = true,
    val isMissed: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0
)
