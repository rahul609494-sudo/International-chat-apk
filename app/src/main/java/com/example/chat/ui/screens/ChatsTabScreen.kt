package com.example.chat.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chat.data.model.CallType
import com.example.chat.data.model.Contact
import com.example.chat.data.vm.ChatViewModel
import com.example.chat.ui.components.ContactAvatar
import com.example.chat.ui.dialogs.ContactProfileDialog

@Composable
fun ChatsTabScreen(
    viewModel: ChatViewModel,
    modifier: Modifier = Modifier
) {
    val contacts by viewModel.filteredContacts.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val currentFilter by viewModel.chatFilter.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    var selectedContactForProfile by remember { mutableStateOf<Contact?>(null) }

    if (selectedContactForProfile != null) {
        val contactToView = selectedContactForProfile!!
        ContactProfileDialog(
            contact = contactToView,
            userProfile = userProfile,
            onStartVoiceCall = {
                selectedContactForProfile = null
                viewModel.startCall(contactToView, CallType.VOICE)
            },
            onStartVideoCall = {
                selectedContactForProfile = null
                viewModel.startCall(contactToView, CallType.VIDEO)
            },
            onClearChat = {
                viewModel.clearChat(contactToView.id)
            },
            onUpdateContact = { updated ->
                viewModel.updateContact(updated)
            },
            onSaveUserProfile = { updatedProf ->
                viewModel.updateUserProfile(updatedProf)
            },
            onDismiss = { selectedContactForProfile = null }
        )
    }

    // Soft sky gradient matching screenshot 2
    val topGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFD6EEFF),
            Color(0xFFEDF6FF),
            Color(0xFFFAFCFF)
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush = topGradient)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Top Bar with Hamburger menu & Filter/Tune action icons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.openSettingsSheet() }) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = Color(0xFF1E293B)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.openCamera() }) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Camera",
                            tint = Color(0xFF0F172A),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(onClick = { viewModel.setChatFilter(if (currentFilter == "Open") "All" else "Open") }) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Tune",
                            tint = Color(0xFF1E293B)
                        )
                    }
                    IconButton(onClick = { viewModel.openNewChatDialog() }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter",
                            tint = Color(0xFF1E293B)
                        )
                    }
                }
            }

            // Screen Header Title with Dropdown Filter
            var showFilterMenu by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showFilterMenu = true }
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (currentFilter) {
                            "Country" -> "Country Chats"
                            "International" -> "International Chat"
                            "Unread" -> "Unread Chats"
                            "Favorites" -> "Favorites"
                            else -> "All conversations"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Filter Menu",
                        tint = Color(0xFF0F172A),
                        modifier = Modifier.size(32.dp)
                    )
                }

                DropdownMenu(
                    expanded = showFilterMenu,
                    onDismissRequest = { showFilterMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("All conversations") },
                        onClick = {
                            viewModel.setChatFilter("All")
                            showFilterMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Country Chats") },
                        onClick = {
                            viewModel.setChatFilter("Country")
                            showFilterMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("International Chat") },
                        onClick = {
                            viewModel.setChatFilter("International")
                            showFilterMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Unread Chats") },
                        onClick = {
                            viewModel.setChatFilter("Unread")
                            showFilterMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Favorites") },
                        onClick = {
                            viewModel.setChatFilter("Favorites")
                            showFilterMenu = false
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // White Pill Search Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(28.dp))
                        .testTag("search_input"),
                    placeholder = {
                        Text(
                            text = "Search...",
                            color = Color(0xFF94A3B8),
                            fontSize = 15.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color(0xFF64748B)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sub-header Tabs (Aperto / Più tardi / Completato)
            val tabs = listOf(
                "Aperto" to "Open",
                "Più tardi" to "Later",
                "Completato" to "Completed"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { (label, filterKey) ->
                    val isSelected = currentFilter == filterKey || (currentFilter == "All" && filterKey == "Open")
                    Column(
                        modifier = Modifier
                            .clickable { viewModel.setChatFilter(filterKey) }
                            .padding(vertical = 6.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color(0xFF0F172A) else Color(0xFF64748B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(2.5.dp)
                                    .background(Color(0xFF0F172A), CircleShape)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(2.5.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Content Area (Chats or Empty State)
            if (contacts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Illustrated 3D Chat bubbles with X badge icon
                        EmptyStateChatIllustration()

                        Spacer(modifier = Modifier.height(28.dp))

                        Text(
                            text = when (currentFilter) {
                                "Later" -> "Nessuna conversazione in attesa"
                                "Completed" -> "Nessuna conversazione completata"
                                else -> "Nessuna conversazione aperta"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "All caught up!\nStart a new conversation or tap any contact.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(contacts, key = { it.id }) { contact ->
                        ChatItemRow(
                            contact = contact,
                            onClick = { viewModel.openChat(contact) },
                            onAvatarClick = { selectedContactForProfile = contact }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateChatIllustration() {
    Box(
        modifier = Modifier.size(140.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 3.dp.toPx()
            val cardColor = Color.White
            val outlineColor = Color(0xFFCBD5E1)

            // Back chat bubble
            drawRoundRect(
                color = cardColor,
                topLeft = Offset(20.dp.toPx(), 45.dp.toPx()),
                size = Size(80.dp.toPx(), 65.dp.toPx()),
                cornerRadius = CornerRadius(16.dp.toPx()),
            )
            drawRoundRect(
                color = outlineColor,
                topLeft = Offset(20.dp.toPx(), 45.dp.toPx()),
                size = Size(80.dp.toPx(), 65.dp.toPx()),
                cornerRadius = CornerRadius(16.dp.toPx()),
                style = Stroke(width = strokeWidth)
            )

            // Front chat bubble
            drawRoundRect(
                color = cardColor,
                topLeft = Offset(38.dp.toPx(), 20.dp.toPx()),
                size = Size(85.dp.toPx(), 65.dp.toPx()),
                cornerRadius = CornerRadius(16.dp.toPx()),
            )
            drawRoundRect(
                color = outlineColor,
                topLeft = Offset(38.dp.toPx(), 20.dp.toPx()),
                size = Size(85.dp.toPx(), 65.dp.toPx()),
                cornerRadius = CornerRadius(16.dp.toPx()),
                style = Stroke(width = strokeWidth)
            )

            // Lines inside front chat bubble
            drawLine(
                color = Color(0xFF94A3B8),
                start = Offset(48.dp.toPx(), 34.dp.toPx()),
                end = Offset(88.dp.toPx(), 34.dp.toPx()),
                strokeWidth = 3.dp.toPx()
            )
            drawLine(
                color = Color(0xFFCBD5E1),
                start = Offset(48.dp.toPx(), 44.dp.toPx()),
                end = Offset(74.dp.toPx(), 44.dp.toPx()),
                strokeWidth = 3.dp.toPx()
            )
        }

        // Floating 'X' Badge on top right of bubbles
        Box(
            modifier = Modifier
                .size(42.dp)
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(Color.White)
                .shadow(2.dp, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "X",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
    }
}

@Composable
fun ChatItemRow(
    contact: Contact,
    onClick: () -> Unit,
    onAvatarClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("chat_item_${contact.id}"),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.clickable {
                    if (onAvatarClick != null) onAvatarClick() else onClick()
                }
            ) {
                ContactAvatar(
                    name = contact.name,
                    flagEmoji = contact.countryFlag,
                    colorHex = contact.avatarColorHex,
                    size = 52.dp,
                    showOnlineStatus = true,
                    isOnline = contact.isOnline,
                    avatarEmoji = contact.avatarEmoji,
                    avatarUrl = contact.avatarUrl
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = contact.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = if (contact.isOnline) "Online" else contact.lastSeenText.takeLast(8),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (contact.isOnline) Color(0xFF10B981) else Color(0xFF64748B),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "Read",
                            tint = Color(0xFF0284C7),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${contact.fullFormattedNumber} • ${contact.about}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF64748B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (contact.isPinned) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Pin,
                            contentDescription = "Pinned",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    if (contact.unreadCount > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = contact.unreadCount.toString(),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

