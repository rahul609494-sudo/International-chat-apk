package com.example.chat.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.chat.data.model.CallLog
import com.example.chat.data.model.ChatMessage
import com.example.chat.data.model.Contact
import com.example.chat.data.model.UserStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    // Contacts
    @Query("SELECT * FROM contacts ORDER BY isPinned DESC, name ASC")
    fun getAllContacts(): Flow<List<Contact>>

    @Query("SELECT * FROM contacts")
    suspend fun getAllContactsSync(): List<Contact>

    @Query("SELECT * FROM contacts WHERE id = :id LIMIT 1")
    suspend fun getContactById(id: Long): Contact?

    @Query("SELECT * FROM contacts WHERE phoneNumber = :phone AND dialCode = :dialCode LIMIT 1")
    suspend fun getContactByPhone(dialCode: String, phone: String): Contact?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: Contact): Long

    @Update
    suspend fun updateContact(contact: Contact)

    @Query("DELETE FROM contacts WHERE id = :id")
    suspend fun deleteContactById(id: Long)

    // Chat Messages
    @Query("SELECT * FROM chat_messages WHERE contactId = :contactId ORDER BY timestamp ASC")
    fun getMessagesForContact(contactId: Long): Flow<List<ChatMessage>>

    @Query("SELECT * FROM chat_messages WHERE contactId = :contactId ORDER BY timestamp DESC LIMIT 1")
    fun getLastMessageForContact(contactId: Long): Flow<ChatMessage?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage): Long

    @Query("UPDATE chat_messages SET reactionEmoji = :reaction WHERE id = :messageId")
    suspend fun updateReaction(messageId: Long, reaction: String?)

    @Query("UPDATE chat_messages SET status = :status WHERE contactId = :contactId AND isFromMe = 0")
    suspend fun markMessagesAsRead(contactId: Long, status: String = "READ")

    @Query("DELETE FROM chat_messages WHERE contactId = :contactId")
    suspend fun clearChatHistory(contactId: Long)

    @Query("DELETE FROM chat_messages")
    suspend fun deleteAllMessages()

    // Call Logs
    @Query("SELECT * FROM call_logs ORDER BY timestamp DESC")
    fun getAllCallLogs(): Flow<List<CallLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(callLog: CallLog): Long

    @Query("DELETE FROM call_logs")
    suspend fun clearAllCallLogs()

    // Status Updates
    @Query("SELECT * FROM user_statuses ORDER BY isMyStatus DESC, timestamp DESC")
    fun getAllStatuses(): Flow<List<UserStatus>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatus(status: UserStatus): Long

    @Query("UPDATE user_statuses SET isSeen = 1 WHERE id = :statusId")
    suspend fun markStatusSeen(statusId: Long)
}
