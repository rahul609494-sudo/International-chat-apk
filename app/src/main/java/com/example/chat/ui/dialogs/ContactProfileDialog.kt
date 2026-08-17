package com.example.chat.ui.dialogs

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.chat.data.model.Contact
import com.example.chat.data.model.UserProfile
import com.example.chat.ui.components.ContactAvatar

@Composable
fun ContactProfileDialog(
    contact: Contact,
    isSelf: Boolean = false,
    userProfile: UserProfile? = null,
    onStartVoiceCall: () -> Unit = {},
    onStartVideoCall: () -> Unit = {},
    onClearChat: () -> Unit = {},
    onUpdateContact: ((Contact) -> Unit)? = null,
    onSaveUserProfile: ((UserProfile) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val isCurrentUser = isSelf ||
            contact.name.contains("(You)", ignoreCase = true) ||
            contact.name.equals("You", ignoreCase = true) ||
            contact.name.equals("Tu", ignoreCase = true) ||
            contact.name.contains("Babli", ignoreCase = true) ||
            contact.name.contains("GABRU", ignoreCase = true) ||
            contact.name.equals("Me", ignoreCase = true) ||
            contact.id == 0L

    // Editable State for user profile
    val initialName = if (isCurrentUser && userProfile != null) userProfile.fullName else contact.name
    val initialPhone = if (isCurrentUser && userProfile != null) userProfile.phoneNumber else contact.phoneNumber
    val initialDialCode = if (isCurrentUser && userProfile != null) userProfile.dialCode else contact.dialCode
    val initialFlag = if (isCurrentUser && userProfile != null) userProfile.countryFlag else contact.countryFlag
    val initialAbout = if (isCurrentUser && userProfile != null) userProfile.about else contact.about
    val initialAvatarColor = if (isCurrentUser && userProfile != null) userProfile.avatarColorHex else contact.avatarColorHex
    val initialAvatarEmoji = if (isCurrentUser && userProfile != null) userProfile.avatarEmoji else (contact.avatarEmoji ?: "👨‍💼")
    val initialAvatarUrl = if (isCurrentUser && userProfile != null) userProfile.avatarUrl else null

    var currentName by remember(initialName) { mutableStateOf(initialName) }
    var currentPhone by remember(initialPhone) { mutableStateOf(initialPhone) }
    var currentDialCode by remember(initialDialCode) { mutableStateOf(initialDialCode) }
    var currentFlag by remember(initialFlag) { mutableStateOf(initialFlag) }
    var currentAbout by remember(initialAbout) { mutableStateOf(initialAbout) }
    var currentAvatarColor by remember(initialAvatarColor) { mutableStateOf(initialAvatarColor) }
    var currentAvatarEmoji by remember(initialAvatarEmoji) { mutableStateOf(initialAvatarEmoji) }
    var currentAvatarUrl by remember(initialAvatarUrl) { mutableStateOf(initialAvatarUrl) }

    // Settings States for Other Contacts
    var isMuted by remember { mutableStateOf(false) }
    var isChatLocked by remember { mutableStateOf(false) }
    var isFavorite by remember { mutableStateOf(contact.isFavorite) }
    var disappearingTime by remember { mutableStateOf("Off") }
    var mediaVisibilityChoice by remember { mutableStateOf("Default (Yes)") }
    var isBlocked by remember { mutableStateOf(false) }

    // Dialog state controllers
    var showPhotoPickerDialog by remember { mutableStateOf(false) }
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showEditPhoneDialog by remember { mutableStateOf(false) }
    var showEditAboutDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    // Other contact dialogs
    var showQrShareDialog by remember { mutableStateOf(false) }
    var showMediaDocsDialog by remember { mutableStateOf(false) }
    var showStorageDialog by remember { mutableStateOf(false) }
    var showMediaVisibilityDialog by remember { mutableStateOf(false) }
    var showDisappearingDialog by remember { mutableStateOf(false) }
    var showChatPrivacyDialog by remember { mutableStateOf(false) }
    var showClearChatDialog by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }

    val presetEmojis = listOf("👨‍💼", "👩‍💻", "🦸‍♂️", "🎨", "⚽", "🌟", "🐱", "🚀", "🎧", "🌺", "🦊", "👑", "🔥", "💎", "🦁", "⚡")
    val presetColors = listOf("#0284C7", "#075E54", "#7C3AED", "#DB2777", "#EA580C", "#059669", "#D97706", "#4F46E5", "#0F172A", "#E11D48")

    // Helper to notify updates
    fun notifyProfileUpdated() {
        val updated = contact.copy(
            name = currentName,
            phoneNumber = currentPhone,
            dialCode = currentDialCode,
            countryFlag = currentFlag,
            about = currentAbout,
            avatarColorHex = currentAvatarColor,
            avatarEmoji = currentAvatarEmoji,
            avatarUrl = currentAvatarUrl
        )
        onUpdateContact?.invoke(updated)

        if (isCurrentUser) {
            val cleanName = currentName.replace("(You)", "").replace("(Tu)", "").trim()
            val parts = cleanName.split(" ").filter { it.isNotBlank() }
            val fName = parts.firstOrNull() ?: cleanName.ifBlank { "Babli" }
            val lName = parts.drop(1).joinToString(" ")
            val updatedUserProf = (userProfile ?: UserProfile()).copy(
                firstName = fName,
                lastName = lName,
                phoneNumber = currentPhone,
                dialCode = currentDialCode,
                countryFlag = currentFlag,
                about = currentAbout,
                avatarColorHex = currentAvatarColor,
                avatarEmoji = currentAvatarEmoji,
                avatarUrl = currentAvatarUrl
            )
            onSaveUserProfile?.invoke(updatedUserProf)
        }
    }

    // Gallery Picker for self profile
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            currentAvatarUrl = uri.toString()
            notifyProfileUpdated()
            showPhotoPickerDialog = false
        }
    }

    // Generate handle from name
    val usernameHandle = if (isCurrentUser) {
        if (currentName.contains("(You)", ignoreCase = true)) {
            "@" + currentName.replace(" ", "_").uppercase()
        } else {
            "@" + currentName.replace(" ", "_").uppercase() + " (You)"
        }
    } else {
        "@" + contact.name.replace(" ", "_").uppercase()
    }

    // ==========================================
    // 1. DIALOGS FOR EDITING PROFILE (SELF ONLY)
    // ==========================================

    // Photo / Avatar Picker Dialog
    if (showPhotoPickerDialog) {
        Dialog(onDismissRequest = { showPhotoPickerDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Change Profile Picture & Avatar",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Preview
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clip(CircleShape)
                            .border(3.dp, Color(0xFF0EA5E9), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        ContactAvatar(
                            name = currentName,
                            flagEmoji = currentFlag,
                            colorHex = currentAvatarColor,
                            avatarEmoji = currentAvatarEmoji,
                            avatarUrl = currentAvatarUrl,
                            size = 86.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Choose from Gallery Button
                    Button(
                        onClick = {
                            galleryLauncher.launch("image/*")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("contact_dialog_gallery_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A3FF)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "Gallery",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Choose from Gallery",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    if (!currentAvatarUrl.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = "",
                            onValueChange = {},
                            enabled = false,
                            modifier = Modifier.size(0.dp)
                        )
                        Button(
                            onClick = {
                                currentAvatarUrl = null
                                notifyProfileUpdated()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Remove Gallery Photo",
                                color = Color(0xFFEF4444),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Or Choose Avatar Emoji",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Color(0xFF475569)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(presetEmojis) { emoji ->
                            val isSelected = currentAvatarEmoji == emoji && currentAvatarUrl.isNullOrEmpty()
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) Color(0xFFE0F2FE) else Color(0xFFF1F5F9))
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) Color(0xFF0EA5E9) else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        currentAvatarEmoji = emoji
                                        currentAvatarUrl = null
                                        notifyProfileUpdated()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 22.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Choose Background Color",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Color(0xFF475569)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(70.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(presetColors) { colorHex ->
                            val parsedColor = try {
                                Color(android.graphics.Color.parseColor(colorHex))
                            } catch (e: Exception) {
                                Color(0xFF0EA5E9)
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(parsedColor)
                                    .border(
                                        width = if (currentAvatarColor == colorHex) 3.dp else 1.dp,
                                        color = if (currentAvatarColor == colorHex) Color(0xFF0F172A) else Color.White,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        currentAvatarColor = colorHex
                                        notifyProfileUpdated()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (currentAvatarColor == colorHex) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            showPhotoPickerDialog = false
                            notifyProfileUpdated()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Edit Name Dialog
    if (showEditNameDialog) {
        var tempName by remember { mutableStateOf(currentName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Change Your Name", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "This name will be visible to your contacts.",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tempName.isNotBlank()) {
                            currentName = tempName.trim()
                            notifyProfileUpdated()
                        }
                        showEditNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9))
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }

    // Edit Phone Dialog
    if (showEditPhoneDialog) {
        var tempDial by remember { mutableStateOf(currentDialCode) }
        var tempPhone by remember { mutableStateOf(currentPhone) }
        var tempFlag by remember { mutableStateOf(currentFlag) }

        AlertDialog(
            onDismissRequest = { showEditPhoneDialog = false },
            title = { Text("Change Phone Number", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your country code & international phone number.",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = tempDial,
                            onValueChange = { tempDial = it },
                            label = { Text("Code") },
                            modifier = Modifier.weight(0.35f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = tempPhone,
                            onValueChange = { tempPhone = it },
                            label = { Text("Number") },
                            modifier = Modifier.weight(0.65f),
                            singleLine = true
                        )
                    }
                    OutlinedTextField(
                        value = tempFlag,
                        onValueChange = { tempFlag = it },
                        label = { Text("Country Flag Emoji") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tempPhone.isNotBlank()) {
                            currentDialCode = tempDial.trim()
                            currentPhone = tempPhone.trim()
                            currentFlag = tempFlag.trim().ifBlank { "🌐" }
                            notifyProfileUpdated()
                        }
                        showEditPhoneDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9))
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditPhoneDialog = false }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }

    // Edit About Dialog
    if (showEditAboutDialog) {
        var tempAbout by remember { mutableStateOf(currentAbout) }
        AlertDialog(
            onDismissRequest = { showEditAboutDialog = false },
            title = { Text("Change About / Bio", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Write a short status message or bio.",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                    OutlinedTextField(
                        value = tempAbout,
                        onValueChange = { tempAbout = it },
                        label = { Text("About Status") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        currentAbout = tempAbout.trim()
                        notifyProfileUpdated()
                        showEditAboutDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9))
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditAboutDialog = false }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }

    // Full Edit Profile Dialog (matching Screenshot 1)
    if (showEditProfileDialog) {
        val parts = currentName.trim().split(" ")
        val fName = parts.firstOrNull() ?: "GABRU"
        val lName = parts.drop(1).joinToString(" ")
        val activeProf = (userProfile ?: UserProfile()).copy(
            firstName = fName,
            lastName = lName,
            phoneNumber = currentPhone,
            dialCode = currentDialCode,
            countryFlag = currentFlag,
            avatarColorHex = currentAvatarColor,
            avatarEmoji = currentAvatarEmoji,
            avatarUrl = currentAvatarUrl,
            about = currentAbout
        )

        EditProfileDialog(
            userProfile = activeProf,
            onSaveProfile = { updatedProf ->
                currentName = updatedProf.fullName
                currentPhone = updatedProf.phoneNumber
                currentDialCode = updatedProf.dialCode
                currentFlag = updatedProf.countryFlag
                currentAvatarColor = updatedProf.avatarColorHex
                currentAvatarEmoji = updatedProf.avatarEmoji
                currentAvatarUrl = updatedProf.avatarUrl
                currentAbout = updatedProf.about
                notifyProfileUpdated()
                onSaveUserProfile?.invoke(updatedProf)
                showEditProfileDialog = false
            },
            onDismiss = { showEditProfileDialog = false }
        )
    }

    // ==========================================
    // OTHER CONTACT DIALOGS (FOR NON-SELF ONLY)
    // ==========================================

    // QR Code / Share Dialog
    if (showQrShareDialog) {
        Dialog(onDismissRequest = { showQrShareDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isCurrentUser) "My Profile QR Code" else "Contact QR Code",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(2.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode2,
                            contentDescription = "QR Code",
                            tint = Color(0xFF0F172A),
                            modifier = Modifier.size(120.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isCurrentUser) currentName else contact.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = if (isCurrentUser) "$currentFlag $currentDialCode $currentPhone" else contact.fullFormattedNumber,
                        color = Color(0xFF64748B),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showQrShareDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }

    // Media, Links, Docs Dialog
    if (showMediaDocsDialog) {
        Dialog(onDismissRequest = { showMediaDocsDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Media, Links, and Docs (5)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = Color(0xFF0EA5E9), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Shared Photo: project_spec.png", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Yesterday, 10:24 AM • 1.2 MB", fontSize = 12.sp, color = Color(0xFF64748B))
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Document: report_2026.pdf", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Aug 12 • 404 kB", fontSize = 12.sp, color = Color(0xFF64748B))
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Link, contentDescription = null, tint = Color(0xFF6366F1), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Link: https://globalchat.io/invite", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Aug 10 • Web URL", fontSize = 12.sp, color = Color(0xFF64748B))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showMediaDocsDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }

    // Storage Dialog
    if (showStorageDialog) {
        AlertDialog(
            onDismissRequest = { showStorageDialog = false },
            title = { Text("Storage Usage", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Total Storage Used: 404 kB", fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))
                    Text("• Messages: 12 kB\n• Photos: 310 kB\n• Documents: 82 kB", fontSize = 13.sp, color = Color(0xFF64748B))
                }
            },
            confirmButton = {
                Button(
                    onClick = { showStorageDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9))
                ) {
                    Text("OK")
                }
            }
        )
    }

    // Media Visibility Dialog
    if (showMediaVisibilityDialog) {
        val options = listOf("Default (Yes)", "Always", "Never")
        var selectedOpt by remember { mutableStateOf(mediaVisibilityChoice) }
        AlertDialog(
            onDismissRequest = { showMediaVisibilityDialog = false },
            title = { Text("Media Visibility", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Show newly downloaded media from this chat in your phone's gallery?", fontSize = 13.sp, color = Color(0xFF64748B))
                    Spacer(modifier = Modifier.height(12.dp))
                    options.forEach { opt ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedOpt = opt }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = selectedOpt == opt,
                                onClick = { selectedOpt = opt },
                                colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF0EA5E9))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(opt, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        mediaVisibilityChoice = selectedOpt
                        showMediaVisibilityDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9))
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMediaVisibilityDialog = false }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }

    // Disappearing Messages Dialog
    if (showDisappearingDialog) {
        val options = listOf("Off", "24 hours", "7 days", "90 days")
        var selectedOpt by remember { mutableStateOf(disappearingTime) }
        AlertDialog(
            onDismissRequest = { showDisappearingDialog = false },
            title = { Text("Disappearing Messages", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("When turned on, new messages will disappear from this chat after the selected duration.", fontSize = 13.sp, color = Color(0xFF64748B))
                    Spacer(modifier = Modifier.height(12.dp))
                    options.forEach { opt ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedOpt = opt }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = selectedOpt == opt,
                                onClick = { selectedOpt = opt },
                                colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF0EA5E9))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(opt, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        disappearingTime = selectedOpt
                        showDisappearingDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9))
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDisappearingDialog = false }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }

    // Chat Privacy Dialog
    if (showChatPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showChatPrivacyDialog = false },
            title = { Text("Advanced Chat Privacy", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Protect IP address in calls, disable link previews, and enforce biometric verification before accessing chat attachments.",
                    fontSize = 14.sp,
                    color = Color(0xFF475569)
                )
            },
            confirmButton = {
                Button(
                    onClick = { showChatPrivacyDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9))
                ) {
                    Text("Got It")
                }
            }
        )
    }

    // Clear Chat Dialog
    if (showClearChatDialog) {
        AlertDialog(
            onDismissRequest = { showClearChatDialog = false },
            title = { Text("Clear Chat?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to clear all messages with ${contact.name}?") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearChat()
                        showClearChatDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearChatDialog = false }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }

    // Block Dialog
    if (showBlockDialog) {
        AlertDialog(
            onDismissRequest = { showBlockDialog = false },
            title = { Text(if (isBlocked) "Unblock ${contact.name}?" else "Block ${contact.name}?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (isBlocked)
                        "Unblocked contacts will be able to call you and send you messages."
                    else
                        "Blocked contacts will no longer be able to call you or send you messages."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        isBlocked = !isBlocked
                        showBlockDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text(if (isBlocked) "Unblock" else "Block")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBlockDialog = false }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }

    // Report Dialog
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report ${contact.name}?", fontWeight = FontWeight.Bold) },
            text = { Text("The last 5 messages from this contact will be forwarded to GlobalChat security team.") },
            confirmButton = {
                Button(
                    onClick = { showReportDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Report")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }

    // Search Dialog
    if (showSearchDialog) {
        var searchQuery by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showSearchDialog = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                modifier = Modifier.padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Search in Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search messages, media, info...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showSearchDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Search")
                    }
                }
            }
        }
    }

    // ==========================================
    // FULL SCREEN PROFILE DIALOG CONTAINER (MATCHING SCREENSHOT 2)
    // ==========================================
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                // Top Bar with Back Arrow and 3-Dots Menu (Strictly Matching Screenshot 2)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_contact_profile")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF0F172A),
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Box {
                        IconButton(onClick = { showOverflowMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More Options",
                                tint = Color(0xFF0F172A),
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false }
                        ) {
                            if (isCurrentUser) {
                                DropdownMenuItem(
                                    text = { Text("Edit Profile") },
                                    onClick = {
                                        showOverflowMenu = false
                                        showEditProfileDialog = true
                                    },
                                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Change Photo") },
                                    onClick = {
                                        showOverflowMenu = false
                                        showPhotoPickerDialog = true
                                    },
                                    leadingIcon = { Icon(Icons.Default.CameraAlt, contentDescription = null) }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Share QR Code") },
                                onClick = {
                                    showOverflowMenu = false
                                    showQrShareDialog = true
                                },
                                leadingIcon = { Icon(Icons.Default.QrCode2, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Search") },
                                onClick = {
                                    showOverflowMenu = false
                                    showSearchDialog = true
                                },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Clear chat") },
                                onClick = {
                                    showOverflowMenu = false
                                    showClearChatDialog = true
                                },
                                leadingIcon = { Icon(Icons.Default.RemoveCircleOutline, contentDescription = null) }
                            )
                        }
                    }
                }

                // Scrollable Content matching Screenshot 2
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .background(Color.White),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // 1. Centered Large Circular Profile Photo
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color(0xFFE2E8F0), CircleShape)
                            .clickable {
                                if (isCurrentUser) {
                                    showPhotoPickerDialog = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        ContactAvatar(
                            name = if (isCurrentUser) currentName else contact.name,
                            flagEmoji = if (isCurrentUser) currentFlag else contact.countryFlag,
                            colorHex = if (isCurrentUser) currentAvatarColor else contact.avatarColorHex,
                            avatarEmoji = if (isCurrentUser) currentAvatarEmoji else contact.avatarEmoji,
                            avatarUrl = if (isCurrentUser) currentAvatarUrl else null,
                            size = 130.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Centered Handle / Name (e.g. "@GABRU_I (You)")
                    Text(
                        text = if (isCurrentUser) {
                            if (currentName.contains("(You)", ignoreCase = true)) {
                                "@" + currentName.replace(" ", "_").uppercase()
                            } else {
                                "@" + currentName.replace(" ", "_").uppercase() + " (You)"
                            }
                        } else {
                            contact.name
                        },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF0F172A)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Thick Section Divider
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 8.dp)

                    // 3. Section 1: Media, links, and docs (5 >)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showMediaDocsDialog = true }
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Media, links, and docs",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF0F172A)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "5",
                                fontSize = 15.sp,
                                color = Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = null,
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // Thick Section Divider
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 8.dp)

                    // 4. Section 2: Manage storage & Media visibility
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        // Manage storage
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showStorageDialog = true }
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PermMedia,
                                contentDescription = null,
                                tint = Color(0xFF475569),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(22.dp))
                            Column {
                                Text(
                                    text = "Manage storage",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "404 kB",
                                    fontSize = 14.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }

                        // Media visibility
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showMediaVisibilityDialog = true }
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = Color(0xFF475569),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(22.dp))
                            Text(
                                text = "Media visibility",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color(0xFF0F172A)
                            )
                        }
                    }

                    // Thick Section Divider
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 8.dp)

                    // 5. Section 3: Disappearing messages, Chat lock, Advanced chat privacy
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        // Disappearing messages
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDisappearingDialog = true }
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = Color(0xFF475569),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(22.dp))
                            Column {
                                Text(
                                    text = "Disappearing messages",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = disappearingTime,
                                    fontSize = 14.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }

                        // Chat lock (with animated switch toggle)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Color(0xFF475569),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(22.dp))
                                Column {
                                    Text(
                                        text = "Chat lock",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = Color(0xFF0F172A)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Lock and hide this chat on this device.",
                                        fontSize = 13.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Switch(
                                checked = isChatLocked,
                                onCheckedChange = { isChatLocked = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF0EA5E9),
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = Color(0xFFCBD5E1)
                                )
                            )
                        }

                        // Advanced chat privacy
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showChatPrivacyDialog = true }
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = Color(0xFF475569),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(22.dp))
                            Column {
                                Text(
                                    text = "Advanced chat privacy",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Off",
                                    fontSize = 14.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }

                    // Thick Section Divider
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 8.dp)

                    // 6. Section 4: Add to Favourites & Clear chat
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        // Add to Favourites
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isFavorite = !isFavorite }
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = if (isFavorite) Color(0xFFEF4444) else Color(0xFF475569),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(22.dp))
                            Text(
                                text = if (isFavorite) "Added to Favourites" else "Add to Favourites",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color(0xFF0F172A)
                            )
                        }

                        // Clear chat
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showClearChatDialog = true }
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.RemoveCircleOutline,
                                contentDescription = null,
                                tint = Color(0xFF475569),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(22.dp))
                            Text(
                                text = "Clear chat",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color(0xFF0F172A)
                            )
                        }

                        // Block & Report (Only if other contact)
                        if (!isCurrentUser) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showBlockDialog = true }
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Block,
                                    contentDescription = null,
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(22.dp))
                                Text(
                                    text = if (isBlocked) "Unblock ${contact.name}" else "Block ${contact.name}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color(0xFFEF4444)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showReportDialog = true }
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ThumbDown,
                                    contentDescription = null,
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(22.dp))
                                Text(
                                    text = "Report ${contact.name}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color(0xFFEF4444)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

@Composable
private fun EditableProfileFieldCard(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF0EA5E9),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = label,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF64748B),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = value.ifBlank { "Not set" },
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        fontSize = 15.sp
                    )
                }
            }

            IconButton(
                onClick = onClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit $label",
                    tint = Color(0xFF0EA5E9),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFFF0F9FF),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color(0xFF0EA5E9),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF0F172A)
        )
    }
}

@Composable
private fun ProfileDetailRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF0EA5E9),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = Color(0xFF64748B),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun SettingClickableRow(
    icon: ImageVector,
    title: String,
    trailingText: String? = null,
    showArrow: Boolean = false,
    iconTint: Color = Color(0xFF0EA5E9),
    titleColor: Color = Color(0xFF0F172A),
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                    fontSize = 15.sp
                )
            }

            if (trailingText != null || showArrow) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (trailingText != null) {
                        Text(
                            text = trailingText,
                            fontSize = 13.sp,
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (showArrow) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                            contentDescription = "Arrow",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
