package com.example.chat.data.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import com.example.chat.data.local.AppDatabase
import com.example.chat.data.model.CallLog
import com.example.chat.data.model.CallType
import com.example.chat.data.model.ChatMessage
import com.example.chat.data.model.Contact
import com.example.chat.data.model.CountryCode
import com.example.chat.data.model.CountryCodes
import com.example.chat.data.model.MessageType
import com.example.chat.data.model.UserProfile
import com.example.chat.data.model.UserStatus
import com.example.chat.data.repository.ChatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    CHATS, STATUS, CALLS, COMMUNITIES
}

data class ActiveCallState(
    val contactName: String,
    val countryFlag: String,
    val dialCode: String,
    val callType: CallType,
    val isConnected: Boolean = false,
    val durationSeconds: Int = 0,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isVideoOn: Boolean = true
)

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("user_profile_prefs", Context.MODE_PRIVATE)
    private val repository: ChatRepository

    // User Profile State
    private val _userProfile = MutableStateFlow(loadUserProfileFromPrefs())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    val isLoggedIn: MutableStateFlow<Boolean> = MutableStateFlow(prefs.getBoolean("is_logged_in", false))

    val appTheme = MutableStateFlow(prefs.getString("app_theme", "Light Mode") ?: "Light Mode")
    val wallpaperIndex = MutableStateFlow(prefs.getInt("wallpaper_index", 0))
    val fontSize = MutableStateFlow(prefs.getString("font_size", "Medium") ?: "Medium")

    fun setAppTheme(theme: String) {
        prefs.edit().putString("app_theme", theme).apply()
        appTheme.value = theme
    }

    fun setWallpaperIndex(index: Int) {
        prefs.edit().putInt("wallpaper_index", index).apply()
        wallpaperIndex.value = index
    }

    fun setFontSize(size: String) {
        prefs.edit().putString("font_size", size).apply()
        fontSize.value = size
    }

    fun completeSignUp(phone: String, password: String, name: String, email: String) {
        prefs.edit().apply {
            putBoolean("is_logged_in", true)
            putString("phone", phone)
            putString("first_name", name)
            putString("email", email)
            putString("password_pin", password)
            apply()
        }
        isLoggedIn.value = true
        val current = _userProfile.value
        _userProfile.value = current.copy(
            phoneNumber = phone,
            firstName = name,
            email = email
        )
    }

    fun logout() {
        prefs.edit().putBoolean("is_logged_in", false).apply()
        isLoggedIn.value = false
    }

    fun loginWithPassword(phone: String, password: String): Boolean {
        val savedPhone = prefs.getString("phone", "") ?: ""
        val savedPassword = prefs.getString("password_pin", "") ?: "1234"
        
        val cleanSavedPhone = savedPhone.replace(Regex("[^0-9]"), "")
        val cleanEnteredPhone = phone.replace(Regex("[^0-9]"), "")
        
        val effectivePassword = if (savedPassword.isEmpty()) "1234" else savedPassword
        
        val phoneMatches = cleanEnteredPhone.isEmpty() || cleanSavedPhone.isEmpty() || cleanSavedPhone.endsWith(cleanEnteredPhone) || cleanEnteredPhone.endsWith(cleanSavedPhone)
        
        if (password == effectivePassword && (phoneMatches || cleanEnteredPhone.length < 4)) {
            prefs.edit().putBoolean("is_logged_in", true).apply()
            isLoggedIn.value = true
            return true
        }
        return false
    }

    init {
        val dao = AppDatabase.getInstance(application).chatDao()
        repository = ChatRepository(dao)
        viewModelScope.launch {
            repository.seedSampleDataIfEmpty()
            repository.clearAllMessages()
        }
    }

    private fun loadUserProfileFromPrefs(): UserProfile {
        return UserProfile(
            firstName = prefs.getString("first_name", "Babli") ?: "Babli",
            lastName = prefs.getString("last_name", "Rawat") ?: "Rawat",
            email = prefs.getString("email", "br4535115@gmail.com") ?: "br4535115@gmail.com",
            phoneNumber = prefs.getString("phone", "62394 08569") ?: "62394 08569",
            dialCode = prefs.getString("dial_code", "+91") ?: "+91",
            countryFlag = prefs.getString("country_flag", "🇮🇳") ?: "🇮🇳",
            countryName = prefs.getString("country_name", "India") ?: "India",
            avatarEmoji = prefs.getString("avatar_emoji", "👩‍💼") ?: "👩‍💼",
            avatarColorHex = prefs.getString("avatar_color", "#1E293B") ?: "#1E293B",
            avatarUrl = prefs.getString("avatar_url", null),
            about = prefs.getString("about", "Hey there! I am using GlobalChat.") ?: "Hey there! I am using GlobalChat."
        )
    }

    fun updateUserProfile(newProfile: UserProfile) {
        prefs.edit().apply {
            putString("first_name", newProfile.firstName)
            putString("last_name", newProfile.lastName)
            putString("email", newProfile.email)
            putString("phone", newProfile.phoneNumber)
            putString("dial_code", newProfile.dialCode)
            putString("country_flag", newProfile.countryFlag)
            putString("country_name", newProfile.countryName)
            putString("avatar_emoji", newProfile.avatarEmoji)
            putString("avatar_color", newProfile.avatarColorHex)
            putString("avatar_url", newProfile.avatarUrl)
            putString("about", newProfile.about)
            apply()
        }
        _userProfile.value = newProfile

        viewModelScope.launch {
            val contactsList = repository.getAllContactsSync()
            for (c in contactsList) {
                val isUserSelfContact = c.name.contains("(You)", ignoreCase = true) ||
                        c.name.contains("(Tu)", ignoreCase = true) ||
                        c.name.equals("You", ignoreCase = true) ||
                        c.name.equals("Tu", ignoreCase = true) ||
                        c.name.contains("Babli", ignoreCase = true) ||
                        c.name.contains("GABRU", ignoreCase = true) ||
                        c.name.equals("Me", ignoreCase = true) ||
                        c.id == 0L

                if (isUserSelfContact) {
                    val updated = c.copy(
                        name = "${newProfile.fullName} (You)",
                        phoneNumber = newProfile.phoneNumber,
                        dialCode = newProfile.dialCode,
                        countryFlag = newProfile.countryFlag,
                        countryName = newProfile.countryName,
                        avatarColorHex = newProfile.avatarColorHex,
                        avatarEmoji = newProfile.avatarEmoji,
                        avatarUrl = newProfile.avatarUrl,
                        about = newProfile.about
                    )
                    repository.updateContact(updated)
                    if (_selectedContact.value?.id == c.id) {
                        _selectedContact.value = updated
                    }
                }
            }

            val current = _selectedContact.value
            if (current != null && (
                    current.name.contains("(You)", ignoreCase = true) ||
                    current.name.contains("(Tu)", ignoreCase = true) ||
                    current.name.equals("You", ignoreCase = true) ||
                    current.name.equals("Tu", ignoreCase = true) ||
                    current.name.contains("Babli", ignoreCase = true) ||
                    current.name.contains("GABRU", ignoreCase = true) ||
                    current.name.equals("Me", ignoreCase = true) ||
                    current.id == 0L
                )) {
                _selectedContact.value = current.copy(
                    name = "${newProfile.fullName} (You)",
                    phoneNumber = newProfile.phoneNumber,
                    dialCode = newProfile.dialCode,
                    countryFlag = newProfile.countryFlag,
                    countryName = newProfile.countryName,
                    avatarColorHex = newProfile.avatarColorHex,
                    avatarEmoji = newProfile.avatarEmoji,
                    avatarUrl = newProfile.avatarUrl,
                    about = newProfile.about
                )
            }
        }
    }

    // Tabs & Navigation State
    private val _selectedTab = MutableStateFlow(MainTab.CHATS)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _selectedContact = MutableStateFlow<Contact?>(null)
    val selectedContact: StateFlow<Contact?> = _selectedContact.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _chatFilter = MutableStateFlow("All") // All, Open, Unread, Later, Completed, Favorites, Pinned
    val chatFilter: StateFlow<String> = _chatFilter.asStateFlow()

    // Dialogs & Sheets
    private val _showNewChatDialog = MutableStateFlow(false)
    val showNewChatDialog: StateFlow<Boolean> = _showNewChatDialog.asStateFlow()

    private val _showCamera = MutableStateFlow(false)
    val showCamera: StateFlow<Boolean> = _showCamera.asStateFlow()

    private val _showNewStatusDialog = MutableStateFlow(false)
    val showNewStatusDialog: StateFlow<Boolean> = _showNewStatusDialog.asStateFlow()

    private val _showSettingsSheet = MutableStateFlow(false)
    val showSettingsSheet: StateFlow<Boolean> = _showSettingsSheet.asStateFlow()

    private val _viewingStatus = MutableStateFlow<UserStatus?>(null)
    val viewingStatus: StateFlow<UserStatus?> = _viewingStatus.asStateFlow()

    // Call state
    private val _activeCall = MutableStateFlow<ActiveCallState?>(null)
    val activeCall: StateFlow<ActiveCallState?> = _activeCall.asStateFlow()

    private var callTimerJob: Job? = null

    // Language setting
    private val _appLanguage = MutableStateFlow("English")
    val appLanguage: StateFlow<String> = _appLanguage.asStateFlow()

    // Data Flows from Repository
    val allContacts: StateFlow<List<Contact>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredContacts: StateFlow<List<Contact>> = combine(allContacts, searchQuery, chatFilter) { contacts, query, filter ->
        contacts.filter { contact ->
            // Exclude groups from main chat screen
            if (contact.isGroup) return@filter false

            val matchesQuery = query.isEmpty() ||
                    contact.name.contains(query, ignoreCase = true) ||
                    contact.fullFormattedNumber.contains(query) ||
                    contact.countryName.contains(query, ignoreCase = true)

            val matchesFilter = when (filter) {
                "Open" -> contact.unreadCount > 0 || contact.isOnline || contact.id % 2L == 0L
                "Unread" -> contact.unreadCount > 0
                "Later" -> contact.isPinned
                "Completed" -> contact.unreadCount == 0 && !contact.isOnline && contact.id % 2L != 0L
                "Favorites" -> contact.isFavorite
                "Pinned" -> contact.isPinned
                "Country" -> contact.countryName.equals("India", ignoreCase = true) || contact.dialCode == "+91"
                "International" -> !contact.countryName.equals("India", ignoreCase = true) && contact.dialCode != "+91"
                else -> true
            }

            matchesQuery && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCallLogs: StateFlow<List<CallLog>> = repository.allCallLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStatuses: StateFlow<List<UserStatus>> = repository.allStatuses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Messages Flow
    private val _activeMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val activeMessages: StateFlow<List<ChatMessage>> = _activeMessages.asStateFlow()

    // Typing Status Flow
    private val _isPartnerTyping = MutableStateFlow(false)
    val isPartnerTyping: StateFlow<Boolean> = _isPartnerTyping.asStateFlow()

    private var typingJob: Job? = null

    fun setSelfTyping(isTyping: Boolean) {
        typingJob?.cancel()
        if (isTyping) {
            typingJob = viewModelScope.launch {
                delay(500)
                _isPartnerTyping.value = true
            }
        } else {
            _isPartnerTyping.value = false
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun openChat(contact: Contact) {
        _selectedContact.value = contact
        _isPartnerTyping.value = false
        observeMessagesFor(contact.id)
    }

    fun closeChat() {
        _selectedContact.value = null
        _activeMessages.value = emptyList()
        _isPartnerTyping.value = false
    }

    private fun observeMessagesFor(contactId: Long) {
        viewModelScope.launch {
            repository.getMessagesForContact(contactId).collect { msgs ->
                _activeMessages.value = msgs
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setChatFilter(filter: String) {
        _chatFilter.value = filter
    }

    fun sendMessage(
        content: String,
        type: MessageType = MessageType.TEXT,
        replyToContent: String? = null,
        replyToSender: String? = null,
        imageUrl: String? = null
    ) {
        val contact = _selectedContact.value ?: return
        if (content.isBlank() && type == MessageType.TEXT && imageUrl == null) return

        setSelfTyping(false)

        viewModelScope.launch {
            repository.sendMessage(contact.id, content, type, replyToContent, replyToSender, imageUrl)

            // Trigger typing indicator for participant after sending message
            delay(1000)
            _isPartnerTyping.value = true
            delay(2200)
            _isPartnerTyping.value = false
        }
    }

    fun toggleReaction(messageId: Long, emoji: String) {
        viewModelScope.launch {
            val currentMsg = _activeMessages.value.find { it.id == messageId }
            val newEmoji = if (currentMsg?.reactionEmoji == emoji) null else emoji
            repository.addReaction(messageId, newEmoji)
        }
    }

    fun clearChat(contactId: Long) {
        viewModelScope.launch {
            repository.clearChat(contactId)
        }
    }

    fun deleteChat(contactId: Long) {
        viewModelScope.launch {
            repository.deleteChat(contactId)
            closeChat()
        }
    }

    fun openNewChatDialog() {
        _showNewChatDialog.value = true
    }

    fun openCamera() {
        _showCamera.value = true
    }

    fun closeCamera() {
        _showCamera.value = false
    }

    fun openNewGroupDialog() {
        _showNewChatDialog.value = true
    }

    fun closeNewChatDialog() {
        _showNewChatDialog.value = false
    }

    fun createDirectInternationalChat(name: String, dialCode: String, phone: String, country: CountryCode) {
        viewModelScope.launch {
            val contactId = repository.addContact(
                name = name.ifEmpty { "${country.name} Contact" },
                dialCode = dialCode,
                phoneNumber = phone,
                countryFlag = country.flagEmoji,
                countryName = country.name,
                about = "International friend from ${country.name} 🌐"
            )
            closeNewChatDialog()
            val newContact = Contact(
                id = contactId,
                name = name.ifEmpty { "${country.name} Contact" },
                dialCode = dialCode,
                phoneNumber = phone,
                countryFlag = country.flagEmoji,
                countryName = country.name
            )
            openChat(newContact)
        }
    }

    fun startCall(contact: Contact, type: CallType) {
        val call = ActiveCallState(
            contactName = contact.name,
            countryFlag = contact.countryFlag,
            dialCode = contact.dialCode,
            callType = type,
            isConnected = false,
            durationSeconds = 0
        )
        _activeCall.value = call

        viewModelScope.launch {
            // Simulate ringing then connecting
            delay(1500)
            _activeCall.value = _activeCall.value?.copy(isConnected = true)

            callTimerJob?.cancel()
            callTimerJob = viewModelScope.launch {
                while (_activeCall.value != null && _activeCall.value?.isConnected == true) {
                    delay(1000)
                    _activeCall.value = _activeCall.value?.copy(
                        durationSeconds = (_activeCall.value?.durationSeconds ?: 0) + 1
                    )
                }
            }
        }
    }

    fun endCall() {
        val call = _activeCall.value
        callTimerJob?.cancel()
        callTimerJob = null
        if (call != null) {
            val contact = allContacts.value.find { it.name == call.contactName }
            if (contact != null) {
                viewModelScope.launch {
                    repository.logCall(contact.id, call.callType, isIncoming = false, durationSeconds = call.durationSeconds)
                }
            }
        }
        _activeCall.value = null
    }

    fun toggleMute() {
        _activeCall.value = _activeCall.value?.copy(isMuted = !(_activeCall.value?.isMuted ?: false))
    }

    fun toggleSpeaker() {
        _activeCall.value = _activeCall.value?.copy(isSpeakerOn = !(_activeCall.value?.isSpeakerOn ?: false))
    }

    fun openNewStatusDialog() {
        _showNewStatusDialog.value = true
    }

    fun closeNewStatusDialog() {
        _showNewStatusDialog.value = false
    }

    fun postStatus(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addStatus(text, isMyStatus = true)
            closeNewStatusDialog()
        }
    }

    fun viewStatus(status: UserStatus) {
        _viewingStatus.value = status
    }

    fun closeViewingStatus() {
        _viewingStatus.value = null
    }

    fun openSettingsSheet() {
        _showSettingsSheet.value = true
    }

    fun closeSettingsSheet() {
        _showSettingsSheet.value = false
    }

    fun setAppLanguage(lang: String) {
        _appLanguage.value = lang
    }

    fun updateContact(contact: Contact) {
        viewModelScope.launch {
            repository.updateContact(contact)
            if (_selectedContact.value?.id == contact.id) {
                _selectedContact.value = contact
            }
        }
    }
}
