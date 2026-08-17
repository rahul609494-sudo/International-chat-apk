package com.example.chat.data.repository

import com.example.chat.data.local.ChatDao
import com.example.chat.data.model.CallLog
import com.example.chat.data.model.CallType
import com.example.chat.data.model.ChatMessage
import com.example.chat.data.model.Contact
import com.example.chat.data.model.MessageStatus
import com.example.chat.data.model.MessageType
import com.example.chat.data.model.UserStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ChatRepository(private val chatDao: ChatDao) {

    val allContacts: Flow<List<Contact>> = chatDao.getAllContacts()
    val allCallLogs: Flow<List<CallLog>> = chatDao.getAllCallLogs()
    val allStatuses: Flow<List<UserStatus>> = chatDao.getAllStatuses()

    suspend fun getAllContactsSync(): List<Contact> = chatDao.getAllContactsSync()

    fun getMessagesForContact(contactId: Long): Flow<List<ChatMessage>> {
        return chatDao.getMessagesForContact(contactId)
    }

    suspend fun sendMessage(
        contactId: Long,
        content: String,
        type: MessageType = MessageType.TEXT,
        replyToContent: String? = null,
        replyToSender: String? = null,
        imageUrl: String? = null
    ): Long {
        val contact = chatDao.getContactById(contactId) ?: return 0L
        val userMsg = ChatMessage(
            contactId = contactId,
            senderName = "Me",
            content = content,
            timestamp = System.currentTimeMillis(),
            isFromMe = true,
            messageType = type,
            status = MessageStatus.SENT,
            replyToContent = replyToContent,
            replyToSender = replyToSender,
            imageUrl = imageUrl
        )
        val msgId = chatDao.insertMessage(userMsg)

        // Trigger realistic international auto-reply
        simulateAutoReply(contact, content)
        return msgId
    }

    suspend fun addReaction(messageId: Long, emoji: String?) {
        chatDao.updateReaction(messageId, emoji)
    }

    suspend fun clearChat(contactId: Long) {
        chatDao.clearChatHistory(contactId)
    }

    suspend fun clearAllMessages() {
        chatDao.deleteAllMessages()
    }

    suspend fun deleteChat(contactId: Long) {
        chatDao.clearChatHistory(contactId)
        chatDao.deleteContactById(contactId)
    }

    suspend fun updateContact(contact: Contact) {
        chatDao.updateContact(contact)
    }

    suspend fun addContact(name: String, dialCode: String, phoneNumber: String, countryFlag: String, countryName: String, about: String): Long {
        val contact = Contact(
            name = name,
            dialCode = dialCode,
            phoneNumber = phoneNumber,
            countryFlag = countryFlag,
            countryName = countryName,
            about = about.ifEmpty { "Hey there! I am using GlobalChat." },
            isOnline = true,
            avatarColorHex = getRandomAvatarColor()
        )
        return chatDao.insertContact(contact)
    }

    suspend fun logCall(contactId: Long, type: CallType, isIncoming: Boolean, durationSeconds: Int): Long {
        val contact = chatDao.getContactById(contactId)
        val log = CallLog(
            contactId = contactId,
            contactName = contact?.name ?: "Unknown Contact",
            countryFlag = contact?.countryFlag ?: "🌐",
            dialCode = contact?.dialCode ?: "+1",
            phoneNumber = contact?.phoneNumber ?: "000000",
            callType = type,
            isIncoming = isIncoming,
            isMissed = durationSeconds == 0 && isIncoming,
            durationSeconds = durationSeconds,
            timestamp = System.currentTimeMillis()
        )
        return chatDao.insertCallLog(log)
    }

    suspend fun addStatus(textContent: String, isMyStatus: Boolean = true): Long {
        val status = UserStatus(
            contactId = 0,
            authorName = if (isMyStatus) "My Status" else "International Friend",
            countryFlag = if (isMyStatus) "🌐" else "🇮🇳",
            textContent = textContent,
            timestamp = System.currentTimeMillis(),
            isMyStatus = isMyStatus,
            bgGradientIndex = (0..4).random()
        )
        return chatDao.insertStatus(status)
    }

    suspend fun seedSampleDataIfEmpty() {
        withContext(Dispatchers.IO) {
            val existing = chatDao.getContactById(1L)
            if (existing != null) return@withContext

            val initialContacts = listOf(
                Contact(
                    id = 1L,
                    name = "Vishnu Gurjar (Admin)",
                    dialCode = "+91",
                    phoneNumber = "98765 43210",
                    countryFlag = "🇮🇳",
                    countryName = "India",
                    about = "App Admin • Using GlobalChat 🚀",
                    isOnline = true,
                    isPinned = true,
                    unreadCount = 2,
                    avatarColorHex = "#075E54"
                ),
                Contact(
                    id = 2L,
                    name = "Sophia Chen",
                    dialCode = "+1",
                    phoneNumber = "(555) 234-5678",
                    countryFlag = "🇺🇸",
                    countryName = "United States",
                    about = "Exploring new places & building mobile apps ✈️💻",
                    isOnline = true,
                    isPinned = true,
                    unreadCount = 0,
                    avatarColorHex = "#128C7E"
                ),
                Contact(
                    id = 3L,
                    name = "Tariq Al-Mansoor",
                    dialCode = "+971",
                    phoneNumber = "50 987 6543",
                    countryFlag = "🇦🇪",
                    countryName = "UAE",
                    about = "Ahlan! Coffee & International Logistics ☕️🌴",
                    isOnline = false,
                    lastSeenText = "last seen today at 11:42 AM",
                    unreadCount = 1,
                    avatarColorHex = "#25D366"
                ),
                Contact(
                    id = 4L,
                    name = "Kenji Sato",
                    dialCode = "+81",
                    phoneNumber = "90 1234 5678",
                    countryFlag = "🇯🇵",
                    countryName = "Japan",
                    about = "Konnichiwa! Designing beautiful UI components 🎨✨",
                    isOnline = true,
                    unreadCount = 0,
                    avatarColorHex = "#34B7F1"
                ),
                Contact(
                    id = 5L,
                    name = "Elena Rostova",
                    dialCode = "+49",
                    phoneNumber = "151 98765432",
                    countryFlag = "🇩🇪",
                    countryName = "Germany",
                    about = "Guten Tag! Machine Learning & Data Science 📊🧠",
                    isOnline = false,
                    lastSeenText = "last seen yesterday at 9:15 PM",
                    unreadCount = 0,
                    avatarColorHex = "#075E54"
                )
            )

            for (c in initialContacts) {
                chatDao.insertContact(c)
            }

            // Messages start completely empty until the user types and sends a message!
            chatDao.deleteAllMessages()

            // Seed Call logs
            chatDao.insertCallLog(
                CallLog(
                    contactId = 1L,
                    contactName = "Vishnu Gurjar (Admin)",
                    countryFlag = "🇮🇳",
                    dialCode = "+91",
                    phoneNumber = "98765 43210",
                    callType = CallType.VIDEO,
                    isIncoming = true,
                    isMissed = false,
                    durationSeconds = 245,
                    timestamp = System.currentTimeMillis() - 7200000
                )
            )
            chatDao.insertCallLog(
                CallLog(
                    contactId = 3L,
                    contactName = "Tariq Al-Mansoor",
                    countryFlag = "🇦🇪",
                    dialCode = "+971",
                    phoneNumber = "50 987 6543",
                    callType = CallType.VOICE,
                    isIncoming = true,
                    isMissed = true,
                    durationSeconds = 0,
                    timestamp = System.currentTimeMillis() - 86400000
                )
            )

            // Seed Statuses
            chatDao.insertStatus(
                UserStatus(
                    contactId = 0L,
                    authorName = "My Status",
                    countryFlag = "🌐",
                    textContent = "Connecting the world with GlobalChat! 🌍",
                    timestamp = System.currentTimeMillis() - 1800000,
                    isMyStatus = true,
                    bgGradientIndex = 0
                )
            )
            chatDao.insertStatus(
                UserStatus(
                    contactId = 1L,
                    authorName = "Vishnu Gurjar (Admin)",
                    countryFlag = "🇮🇳",
                    textContent = "Morning chai in New Delhi ☕️🇮🇳 Have a great day everyone!",
                    timestamp = System.currentTimeMillis() - 3600000 * 4,
                    isMyStatus = false,
                    bgGradientIndex = 1
                )
            )
            chatDao.insertStatus(
                UserStatus(
                    contactId = 4L,
                    authorName = "Kenji Sato",
                    countryFlag = "🇯🇵",
                    textContent = "Cherry blossom season in Tokyo 🌸🇯🇵 桜が満開です！",
                    timestamp = System.currentTimeMillis() - 3600000 * 7,
                    isMyStatus = false,
                    bgGradientIndex = 2
                )
            )
        }
    }

    private suspend fun simulateAutoReply(contact: Contact, userMsg: String) {
        val replyText = when {
            userMsg.contains("hello", ignoreCase = true) || userMsg.contains("hi", ignoreCase = true) || userMsg.contains("namaste", ignoreCase = true) -> {
                "${contact.countryFlag} Hello from ${contact.countryName}! Great hearing from you."
            }
            userMsg.contains("call", ignoreCase = true) -> {
                "${contact.countryFlag} Sure! Tap the call button above to start an international HD call."
            }
            userMsg.contains("how are you", ignoreCase = true) -> {
                "${contact.countryFlag} I'm doing fantastic! How is everything on your side?"
            }
            userMsg.contains("whatsapp", ignoreCase = true) -> {
                "${contact.countryFlag} GlobalChat brings international friends together just like WhatsApp!"
            }
            else -> {
                "${contact.countryFlag} Got your message: \"$userMsg\". Let's catch up soon!"
            }
        }

        val reply = ChatMessage(
            contactId = contact.id,
            senderName = contact.name,
            content = replyText,
            timestamp = System.currentTimeMillis() + 500,
            isFromMe = false,
            status = MessageStatus.READ
        )
        chatDao.insertMessage(reply)
    }

    private fun getRandomAvatarColor(): String {
        val colors = listOf("#075E54", "#128C7E", "#25D366", "#34B7F1", "#00A884", "#0288D1", "#7B1FA2")
        return colors.random()
    }
}
