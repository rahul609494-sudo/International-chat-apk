package com.example.chat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.filled.Description
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chat.data.model.CallType
import com.example.chat.data.model.ChatMessage
import com.example.chat.data.model.MessageType
import com.example.chat.data.vm.ChatViewModel
import com.example.chat.ui.components.ContactAvatar
import com.example.chat.ui.dialogs.ContactProfileDialog
import com.example.chat.ui.dialogs.FileSelectionDialog
import com.example.chat.ui.dialogs.ModernCameraScreen
import androidx.compose.material.icons.filled.CameraAlt
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatDetailScreen(
    viewModel: ChatViewModel,
    modifier: Modifier = Modifier
) {
    val contact by viewModel.selectedContact.collectAsState()
    val messages by viewModel.activeMessages.collectAsState()
    val isPartnerTyping by viewModel.isPartnerTyping.collectAsState()
    var inputText by remember { mutableStateOf("") }
    var selectedMsgForReaction by remember { mutableStateOf<ChatMessage?>(null) }
    var replyingToMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var showOptionsMenu by remember { mutableStateOf(false) }
    var showFileSelectionDialog by remember { mutableStateOf(false) }
    var showDirectCamera by remember { mutableStateOf(false) }
    var showContactProfile by remember { mutableStateOf(false) }

    // 6 Option Dialog States
    var showHelpDialog by remember { mutableStateOf(false) }
    var showClearChatDialog by remember { mutableStateOf(false) }
    var showChatHistoryDialog by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showActiveStatusDialog by remember { mutableStateOf(false) }
    var showDeleteChatDialog by remember { mutableStateOf(false) }
    var isContactBlocked by remember { mutableStateOf(false) }

    val currentContact = contact ?: return
    val listState = rememberLazyListState()

    val wallpaperIndex by viewModel.wallpaperIndex.collectAsState()
    val fontSizeSetting by viewModel.fontSize.collectAsState()

    val wallpapers = listOf(
        "Ocean Blue" to Color(0xFFE0F2FE),
        "Emerald Mint" to Color(0xFFD1FAE5),
        "Sunset Rose" to Color(0xFFFFE4E6),
        "Charcoal" to Color(0xFF334155),
        "Warm Sand" to Color(0xFFFEF3C7)
    )
    val wallpaperColor = wallpapers.getOrNull(wallpaperIndex)?.second ?: Color.White
    val messageTextSize = when (fontSizeSetting) {
        "Small" -> 12.sp
        "Large" -> 18.sp
        else -> 15.sp
    }

    // 1. Help Dialog
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.HelpOutline,
                    contentDescription = null,
                    tint = Color(0xFF0284C7),
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Help & Support 💬",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Need help with your chat or international calling?",
                        fontSize = 14.sp,
                        color = Color(0xFF334155)
                    )
                    Text(
                        text = "🔒 Messages are encrypted end-to-end.\n🌐 International phone numbers supported.\n⚡ Tap media or file icon to share attachments.",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showHelpDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                ) {
                    Text("Got It")
                }
            }
        )
    }

    // 2. Clear Chat Dialog
    if (showClearChatDialog) {
        AlertDialog(
            onDismissRequest = { showClearChatDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.CleaningServices,
                    contentDescription = null,
                    tint = Color(0xFFD97706),
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Clear Chat?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to clear all messages with ${currentContact.name}? This cannot be undone.",
                    fontSize = 14.sp,
                    color = Color(0xFF475569)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearChat(currentContact.id)
                        showClearChatDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706))
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearChatDialog = false }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }

    // 3. Chat History Dialog
    if (showChatHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showChatHistoryDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = Color(0xFF4F46E5),
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Chat History 📜",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Conversation with ${currentContact.name}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "• Total Messages: ${messages.size}\n• Status: Active & Secured\n• Region: ${currentContact.countryFlag} ${currentContact.countryName}",
                        fontSize = 13.sp,
                        color = Color(0xFF475569)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showChatHistoryDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5))
                ) {
                    Text("Export History")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChatHistoryDialog = false }) {
                    Text("Close", color = Color(0xFF64748B))
                }
            }
        )
    }

    // 4. Block Dialog
    if (showBlockDialog) {
        AlertDialog(
            onDismissRequest = { showBlockDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Block,
                    contentDescription = null,
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = if (isContactBlocked) "Unblock ${currentContact.name}?" else "Block ${currentContact.name}?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = if (isContactBlocked)
                        "Unblocking will allow them to send you messages and make calls again."
                    else
                        "Blocked contacts will no longer be able to send you messages or make calls.",
                    fontSize = 14.sp,
                    color = Color(0xFF475569)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        isContactBlocked = !isContactBlocked
                        showBlockDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text(if (isContactBlocked) "Unblock" else "Block Contact")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBlockDialog = false }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }

    // 5. Active Status Dialog
    if (showActiveStatusDialog) {
        AlertDialog(
            onDismissRequest = { showActiveStatusDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF16A34A),
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Active Status 🟢",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${currentContact.name} is " + if (currentContact.isOnline) "Active Now" else "Offline",
                        fontWeight = FontWeight.Bold,
                        color = if (currentContact.isOnline) Color(0xFF16A34A) else Color(0xFF64748B),
                        fontSize = 15.sp
                    )
                    Text(
                        text = "• Dial Code: ${currentContact.dialCode}\n• Country: ${currentContact.countryFlag} ${currentContact.countryName}\n• Connection: Online via GlobalChat Network",
                        fontSize = 13.sp,
                        color = Color(0xFF475569)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showActiveStatusDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    Text("OK")
                }
            }
        )
    }

    // 6. Delete Chat Dialog
    if (showDeleteChatDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteChatDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Delete Chat?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete this chat with ${currentContact.name}? The entire message history will be removed.",
                    fontSize = 14.sp,
                    color = Color(0xFF475569)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteChatDialog = false
                        viewModel.deleteChat(currentContact.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteChatDialog = false }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }

    val userProfile by viewModel.userProfile.collectAsState()

    if (showContactProfile) {
        ContactProfileDialog(
            contact = currentContact,
            userProfile = userProfile,
            onStartVoiceCall = {
                showContactProfile = false
                viewModel.startCall(currentContact, CallType.VOICE)
            },
            onStartVideoCall = {
                showContactProfile = false
                viewModel.startCall(currentContact, CallType.VIDEO)
            },
            onClearChat = {
                viewModel.clearChat(currentContact.id)
            },
            onUpdateContact = { updated ->
                viewModel.updateContact(updated)
            },
            onSaveUserProfile = { updatedProf ->
                viewModel.updateUserProfile(updatedProf)
            },
            onDismiss = { showContactProfile = false }
        )
    }

    LaunchedEffect(messages.size, isPartnerTyping) {
        if (isPartnerTyping) {
            listState.animateScrollToItem(messages.size)
        } else if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(wallpaperColor)
    ) {
        // Top Navigation Bar matching screenshot: < Name & Avatar -> Opens Profile
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.closeChat() },
                    modifier = Modifier.testTag("back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFF0F172A)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Clickable User Name & Avatar Header Row -> Opens Profile Dialog
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showContactProfile = true }
                        .padding(vertical = 4.dp)
                        .testTag("contact_header_clickable")
                ) {
                    ContactAvatar(
                        name = currentContact.name,
                        flagEmoji = currentContact.countryFlag,
                        colorHex = currentContact.avatarColorHex,
                        avatarEmoji = currentContact.avatarEmoji,
                        avatarUrl = currentContact.avatarUrl,
                        size = 38.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = currentContact.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = if (isPartnerTyping) "typing..." else if (currentContact.isOnline) "online" else "last seen recently",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isPartnerTyping || currentContact.isOnline) Color(0xFF10B981) else Color(0xFF64748B),
                            fontSize = 11.sp,
                            fontWeight = if (isPartnerTyping) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.testTag("typing_status_indicator")
                        )
                    }
                }

                IconButton(
                    onClick = { showOptionsMenu = true },
                    modifier = Modifier.testTag("info_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Info Options",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box {
                    IconButton(
                        onClick = { showOptionsMenu = true },
                        modifier = Modifier.testTag("more_options_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More Options",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showOptionsMenu,
                        onDismissRequest = { showOptionsMenu = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        // 1. Help
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.HelpOutline,
                                        contentDescription = "Help",
                                        tint = Color(0xFF0284C7),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Help",
                                        color = Color(0xFF0F172A),
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                }
                            },
                            onClick = {
                                showOptionsMenu = false
                                showHelpDialog = true
                            },
                            modifier = Modifier.testTag("option_help")
                        )

                        // 2. Clear chat
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CleaningServices,
                                        contentDescription = "Clear chat",
                                        tint = Color(0xFFD97706),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Clear chat",
                                        color = Color(0xFF0F172A),
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                }
                            },
                            onClick = {
                                showOptionsMenu = false
                                showClearChatDialog = true
                            },
                            modifier = Modifier.testTag("option_clear_chat")
                        )

                        // 3. Chat history
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = "Chat history",
                                        tint = Color(0xFF4F46E5),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Chat history",
                                        color = Color(0xFF0F172A),
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                }
                            },
                            onClick = {
                                showOptionsMenu = false
                                showChatHistoryDialog = true
                            },
                            modifier = Modifier.testTag("option_chat_history")
                        )

                        // 4. Block
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Block,
                                        contentDescription = "Block",
                                        tint = Color(0xFFDC2626),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = if (isContactBlocked) "Unblock" else "Block",
                                        color = Color(0xFFDC2626),
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                }
                            },
                            onClick = {
                                showOptionsMenu = false
                                showBlockDialog = true
                            },
                            modifier = Modifier.testTag("option_block")
                        )

                        // 5. Active
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Active",
                                        tint = Color(0xFF16A34A),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Active",
                                        color = Color(0xFF0F172A),
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                }
                            },
                            onClick = {
                                showOptionsMenu = false
                                showActiveStatusDialog = true
                            },
                            modifier = Modifier.testTag("option_active")
                        )

                        // 6. Delete chat
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete chat",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Delete chat",
                                        color = Color(0xFFEF4444),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            },
                            onClick = {
                                showOptionsMenu = false
                                showDeleteChatDialog = true
                            },
                            modifier = Modifier.testTag("option_delete_chat")
                        )
                    }
                }
            }
        }

        // Messages & Header List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Info matching screenshot 2: Title, Description, Created Info
            item {
                Spacer(modifier = Modifier.height(20.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = currentContact.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }

                if (currentContact.about.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = currentContact.about,
                        fontSize = 14.sp,
                        color = Color(0xFF475569)
                    )
                }

                if (messages.isEmpty()) {
                    Spacer(modifier = Modifier.height(32.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFEF3C7), shape = RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🔒 Messages are end-to-end encrypted. Type a message below to start chatting.",
                            fontSize = 12.sp,
                            color = Color(0xFF92400E),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Message list items
            items(messages, key = { it.id }) { msg ->
                ChatMessageBubble(
                    message = msg,
                    textSize = messageTextSize,
                    onLongClick = { selectedMsgForReaction = msg }
                )
            }

            // Animated Typing Indicator Bubble in message feed
            if (isPartnerTyping) {
                item {
                    TypingIndicatorBubble(senderName = currentContact.name)
                }
            }
        }

        // Reaction & Reply Bar when long pressed
        if (selectedMsgForReaction != null) {
            val targetMsg = selectedMsgForReaction!!
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFF1F5F9)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val reactions = listOf("👍", "❤️", "😂", "😮", "😢", "🙏")
                    reactions.forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 24.sp,
                            modifier = Modifier
                                .clickable {
                                    viewModel.toggleReaction(targetMsg.id, emoji)
                                    selectedMsgForReaction = null
                                }
                                .padding(4.dp)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0EA5E9))
                            .clickable {
                                replyingToMessage = targetMsg
                                selectedMsgForReaction = null
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Reply,
                            contentDescription = "Reply",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reply", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "✕",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { selectedMsgForReaction = null }
                            .padding(4.dp)
                    )
                }
            }
        }

        // Replying Preview Card if active
        if (replyingToMessage != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF1F5F9)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Replying to ${replyingToMessage!!.senderName}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0EA5E9)
                        )
                        Text(
                            text = replyingToMessage!!.content,
                            fontSize = 13.sp,
                            color = Color(0xFF475569),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { replyingToMessage = null },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancel reply",
                            tint = Color(0xFF64748B)
                        )
                    }
                }
            }
        }

        // Bottom Chat Input Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1E293B)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    // Text Input Line
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = {
                            inputText = it
                            viewModel.setSelfTyping(it.isNotBlank())
                        },
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color.White,
                            fontSize = 15.sp
                        ),
                        placeholder = {
                            Text(
                                text = "Type a message...",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 15.sp
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_text_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Bottom Action Icons inside input box: 📎  ✨ AI                 🎙️
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Paperclip Attachment Icon
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = "Attach",
                                tint = Color(0xFF64748B),
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
                                        showFileSelectionDialog = true
                                    }
                                    .testTag("attachment_button")
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            // Quick Camera Launch Icon
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Open Camera",
                                tint = Color(0xFF64748B),
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
                                        showDirectCamera = true
                                    }
                                    .testTag("camera_input_button")
                            )
                        }

                        // Send or Microphone Icon on the right
                        if (inputText.isNotBlank()) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = Color(0xFF0F172A),
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
                                        viewModel.sendMessage(
                                            content = inputText,
                                            type = MessageType.TEXT,
                                            replyToContent = replyingToMessage?.content,
                                            replyToSender = replyingToMessage?.senderName
                                        )
                                        inputText = ""
                                        replyingToMessage = null
                                    }
                                    .testTag("send_button")
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice Note",
                                tint = Color(0xFF64748B),
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
                                        viewModel.sendMessage(
                                            content = "🎤 Voice message",
                                            type = MessageType.VOICE,
                                            replyToContent = replyingToMessage?.content,
                                            replyToSender = replyingToMessage?.senderName
                                        )
                                        replyingToMessage = null
                                    }
                                    .testTag("voice_note_button")
                            )
                        }
                    }
                }
            }
        }

        if (showFileSelectionDialog) {
            FileSelectionDialog(
                onDismiss = { showFileSelectionDialog = false },
                onSendAttachment = { content, type, imageUrl ->
                    viewModel.sendMessage(content, type, imageUrl = imageUrl)
                }
            )
        }

        if (showDirectCamera) {
            ModernCameraScreen(
                onDismiss = { showDirectCamera = false },
                onSendAttachment = { content, type, imageUrl ->
                    viewModel.sendMessage(content, type, imageUrl = imageUrl)
                }
            )
        }
    }
}

@Composable
fun ChatMessageBubble(
    message: ChatMessage,
    textSize: androidx.compose.ui.unit.TextUnit = 15.sp,
    onLongClick: () -> Unit
) {
    val isFromMe = message.isFromMe
    val timeFormatted = remember(message.timestamp) {
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        sdf.format(Date(message.timestamp))
    }

    val bubbleBg = if (isFromMe) Color(0xFF0F172A) else Color(0xFFF1F5F9)
    val textColor = if (isFromMe) Color.White else Color(0xFF0F172A)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isFromMe) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isFromMe) 16.dp else 4.dp,
                        bottomEnd = if (isFromMe) 4.dp else 16.dp
                    )
                )
                .background(bubbleBg)
                .clickable { onLongClick() }
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column {
                if (!isFromMe) {
                    Text(
                        text = message.senderName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(0xFF0284C7)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }

                // Render Quoted Reply if present
                if (!message.replyToContent.isNullOrEmpty()) {
                    Surface(
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isFromMe) Color(0xFF1E293B) else Color(0xFFE2E8F0)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text(
                                text = message.replyToSender ?: "Reply",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isFromMe) Color(0xFF38BDF8) else Color(0xFF0284C7)
                            )
                            Text(
                                text = message.replyToContent,
                                fontSize = 12.sp,
                                color = if (isFromMe) Color(0xFFCBD5E1) else Color(0xFF475569),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (message.messageType == MessageType.VOICE) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (isFromMe) Color.White else Color(0xFF0F172A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = if (isFromMe) Color(0xFF0F172A) else Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Voice Note (${message.voiceDurationSec}s)",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = textColor
                        )
                    }
                } else if (message.messageType == MessageType.IMAGE) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 240.dp)
                            .padding(vertical = 4.dp)
                    ) {
                        if (!message.imageUrl.isNullOrEmpty()) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                            ) {
                                AsyncImage(
                                    model = if (message.imageUrl.startsWith("/")) File(message.imageUrl) else message.imageUrl,
                                    contentDescription = "Image message",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            if (message.content.isNotBlank() && !message.content.startsWith("📷")) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = message.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = textColor,
                                    fontSize = 14.sp
                                )
                            }
                        } else {
                            val isScenery = message.content.contains("Beach") || message.content.contains("Alpine") || message.content.contains("Tokyo")
                            val isKitten = message.content.contains("Kitten")
                            val isChai = message.content.contains("Chai")
                            
                            val gradientColors = when {
                                isScenery -> listOf(Color(0xFF0EA5E9), Color(0xFF6366F1))
                                isKitten -> listOf(Color(0xFFEC4899), Color(0xFFF43F5E))
                                isChai -> listOf(Color(0xFFF59E0B), Color(0xFFD97706))
                                else -> listOf(Color(0xFF10B981), Color(0xFF059669))
                            }
                            
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .background(
                                        brush = androidx.compose.ui.graphics.Brush.linearGradient(gradientColors),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = when {
                                                isScenery -> "🌅"
                                                isKitten -> "🐱"
                                                isChai -> "☕"
                                                else -> "📷"
                                            },
                                            fontSize = 36.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = message.content.replace("📷 ", ""),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (message.content.startsWith("📄") || message.content.startsWith("📎") || message.content.startsWith("📎 ") || message.content.startsWith("📄 ")) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isFromMe) Color(0xFF1E293B) else Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier
                            .widthIn(max = 260.dp)
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        color = if (isFromMe) Color(0xFF0F172A) else Color.White,
                                        shape = RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = "File",
                                    tint = if (isFromMe) Color(0xFF38BDF8) else Color(0xFF0284C7),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = message.content.drop(2).trim(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isFromMe) Color.White else Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Click to view",
                                    fontSize = 11.sp,
                                    color = if (isFromMe) Color(0xFF94A3B8) else Color(0xFF64748B)
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor,
                        fontSize = textSize
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (message.reactionEmoji != null) {
                        Text(
                            text = message.reactionEmoji,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }

                    Text(
                        text = timeFormatted,
                        fontSize = 10.sp,
                        color = textColor.copy(alpha = 0.6f)
                    )

                    if (isFromMe) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "Status",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TypingIndicatorBubble(
    senderName: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "typing_dots")
    val dot1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1000
                0.3f at 0
                1f at 300
                0.3f at 600
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "dot1"
    )
    val dot2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1000
                0.3f at 200
                1f at 500
                0.3f at 800
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "dot2"
    )
    val dot3Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1000
                0.3f at 400
                1f at 700
                0.3f at 1000
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "dot3"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = 4.dp,
                        bottomEnd = 16.dp
                    )
                )
                .background(Color(0xFFF1F5F9))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column {
                Text(
                    text = senderName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color(0xFF0284C7)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "typing",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        fontStyle = FontStyle.Italic
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0284C7).copy(alpha = dot1Alpha))
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0284C7).copy(alpha = dot2Alpha))
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0284C7).copy(alpha = dot3Alpha))
                    )
                }
            }
        }
    }
}

