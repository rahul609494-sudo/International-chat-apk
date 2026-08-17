package com.example.chat.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chat.data.vm.ChatViewModel
import com.example.chat.data.vm.MainTab
import com.example.chat.ui.dialogs.ActiveCallScreen
import com.example.chat.ui.dialogs.CallSettingsDialog
import com.example.chat.ui.dialogs.DirectChatDialog
import com.example.chat.ui.dialogs.ModernCameraScreen
import com.example.chat.ui.dialogs.NewStatusDialog
import com.example.chat.ui.dialogs.SettingsBottomSheet

@Composable
fun MainScreen(
    viewModel: ChatViewModel
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val selectedContact by viewModel.selectedContact.collectAsState()
    val showNewChatDialog by viewModel.showNewChatDialog.collectAsState()
    val showCamera by viewModel.showCamera.collectAsState()
    val showNewStatusDialog by viewModel.showNewStatusDialog.collectAsState()
    val showSettingsSheet by viewModel.showSettingsSheet.collectAsState()
    val activeCall by viewModel.activeCall.collectAsState()
    val contacts by viewModel.allContacts.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    var showMoreMenu by remember { mutableStateOf(false) }
    var showCallSettingsDialog by remember { mutableStateOf(false) }

    val totalUnread = contacts.sumOf { it.unreadCount }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        if (selectedContact != null) {
            // Full Screen Conversation View
            ChatDetailScreen(viewModel = viewModel)
        } else {
            // Main App Content with Floating Navigation Bar
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                // Tab Content
                when (selectedTab) {
                    MainTab.CHATS -> ChatsTabScreen(viewModel = viewModel)
                    MainTab.STATUS -> StatusTabScreen(viewModel = viewModel)
                    MainTab.CALLS -> CallsTabScreen(viewModel = viewModel)
                    MainTab.COMMUNITIES -> CommunitiesTabScreen(viewModel = viewModel)
                }

                // Floating Capsule Navigation Bar matching screenshot 2
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Capsule Pill Nav Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .shadow(4.dp, RoundedCornerShape(30.dp))
                            .clip(RoundedCornerShape(30.dp))
                            .background(Color(0xFFF1F5F9))
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Inbox Tab
                        Box(
                            modifier = Modifier
                                .size(width = 54.dp, height = 44.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (selectedTab == MainTab.CHATS) Color(0xFFE2E8F0) else Color.Transparent)
                                .clickable { viewModel.selectTab(MainTab.CHATS) }
                                .testTag("tab_inbox"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selectedTab == MainTab.CHATS) Icons.Default.Inbox else Icons.Outlined.Inbox,
                                contentDescription = "Inbox",
                                tint = Color(0xFF0F172A),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Chat Tab
                        Box(
                            modifier = Modifier
                                .size(width = 54.dp, height = 44.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (selectedTab == MainTab.STATUS) Color(0xFFE2E8F0) else Color.Transparent)
                                .clickable { viewModel.selectTab(MainTab.STATUS) }
                                .testTag("tab_chat"),
                            contentAlignment = Alignment.Center
                        ) {
                            BadgedBox(
                                badge = {
                                    if (totalUnread > 0) {
                                        Badge(containerColor = Color(0xFF10B981)) {
                                            Text(totalUnread.toString(), color = Color.White)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (selectedTab == MainTab.STATUS) Icons.Default.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = "Chats",
                                    tint = Color(0xFF0F172A),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        // Settings Tab
                        Box(
                            modifier = Modifier
                                .size(width = 54.dp, height = 44.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (selectedTab == MainTab.CALLS) Color(0xFFE2E8F0) else Color.Transparent)
                                .clickable { viewModel.openSettingsSheet() }
                                .testTag("tab_settings"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = Color(0xFF0F172A),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // More Tab
                        Box {
                            Box(
                                modifier = Modifier
                                    .size(width = 54.dp, height = 44.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(if (showMoreMenu || selectedTab == MainTab.COMMUNITIES) Color(0xFFE2E8F0) else Color.Transparent)
                                    .clickable { showMoreMenu = true }
                                    .testTag("tab_more"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreHoriz,
                                    contentDescription = "More",
                                    tint = Color(0xFF0F172A),
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showMoreMenu,
                                onDismissRequest = { showMoreMenu = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Call,
                                                contentDescription = "Calls History",
                                                tint = Color(0xFF0EA5E9),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = "Calls History",
                                                color = Color(0xFF0F172A),
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 14.sp
                                            )
                                        }
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        viewModel.selectTab(MainTab.CALLS)
                                    },
                                    modifier = Modifier.testTag("more_calls_history")
                                )

                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Settings,
                                                contentDescription = "Call Settings",
                                                tint = Color(0xFF0EA5E9),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = "Call Settings",
                                                color = Color(0xFF0F172A),
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 14.sp
                                            )
                                        }
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        showCallSettingsDialog = true
                                    },
                                    modifier = Modifier.testTag("more_call_settings")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Call Overlay
        if (activeCall != null) {
            ActiveCallScreen(
                callState = activeCall!!,
                onEndCall = { viewModel.endCall() },
                onToggleMute = { viewModel.toggleMute() },
                onToggleSpeaker = { viewModel.toggleSpeaker() }
            )
        }

        // Direct International Chat Dialog
        if (showNewChatDialog) {
            DirectChatDialog(
                userProfile = userProfile,
                onDismiss = { viewModel.closeNewChatDialog() },
                onStartChat = { name, dialCode, phone, country ->
                    viewModel.createDirectInternationalChat(name, dialCode, phone, country)
                }
            )
        }

        // New Status Dialog
        if (showNewStatusDialog) {
            NewStatusDialog(
                onDismiss = { viewModel.closeNewStatusDialog() },
                onPostStatus = { text -> viewModel.postStatus(text) }
            )
        }

        // Settings Bottom Sheet
        if (showSettingsSheet) {
            SettingsBottomSheet(
                viewModel = viewModel,
                onDismiss = { viewModel.closeSettingsSheet() }
            )
        }

        // Modern Camera View Screen
        if (showCamera) {
            ModernCameraScreen(
                onDismiss = { viewModel.closeCamera() },
                onSendAttachment = { content, type, imageUrl ->
                    // If a contact is open send to contact, otherwise post to status or notification
                    val current = selectedContact
                    if (current != null) {
                        viewModel.sendMessage(content, type, imageUrl = imageUrl)
                    } else {
                        viewModel.postStatus(content)
                    }
                    viewModel.closeCamera()
                }
            )
        }

        // Call Settings Dialog
        if (showCallSettingsDialog) {
            CallSettingsDialog(
                onDismiss = { showCallSettingsDialog = false }
            )
        }
    }
}

