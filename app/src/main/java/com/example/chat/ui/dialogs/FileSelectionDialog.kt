package com.example.chat.ui.dialogs

import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.chat.data.model.MessageType
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

@Composable
fun FileSelectionDialog(
    onDismiss: () -> Unit,
    onSendAttachment: (content: String, type: MessageType, imageUrl: String?) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    
    // Gallery States
    var galleryImages by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var selectedItemIndex by remember { mutableStateOf<Int?>(null) }
    var isLocalSelected by remember { mutableStateOf(false) }

    // Camera Simulator States
    var showCameraSimulator by remember { mutableStateOf(false) }
    var simSceneIndex by remember { mutableStateOf(0) }
    var simFilterIndex by remember { mutableStateOf(0) }
    var flashOn by remember { mutableStateOf(false) }
    var isFrontCamera by remember { mutableStateOf(false) }

    val presetPhotos = remember {
        listOf(
            Pair("🌅 Sunrise Beach.jpg", Color(0xFF0EA5E9)),
            Pair("🏔️ Alpine Snow.jpg", Color(0xFF10B981)),
            Pair("🌆 Tokyo Lights.jpg", Color(0xFF8B5CF6)),
            Pair("🐱 Lazy Kitten.jpg", Color(0xFFEC4899)),
            Pair("☕ Morning Chai.jpg", Color(0xFFF59E0B)),
            Pair("🏎️ Sportscar.jpg", Color(0xFF14B8A6)),
            Pair("🌌 Milkyway.jpg", Color(0xFF6366F1)),
            Pair("🌴 Tropical Resort.jpg", Color(0xFF84CC16))
        )
    }

    val simulatedScenes = listOf(
        Pair("🌅 Beach Sunrise", listOf(Color(0xFFFF7E5F), Color(0xFFFEB47B))),
        Pair("🏔️ Mountain Peak", listOf(Color(0xFF2193B0), Color(0xFF6DD5ED))),
        Pair("🌆 Tokyo Skyline", listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))),
        Pair("🐱 Fluffy Kitten", listOf(Color(0xFFF3904F), Color(0xFF3B4371))),
        Pair("☕ Premium Coffee", listOf(Color(0xFF3D2B1F), Color(0xFFD2B48C))),
        Pair("🌌 Deep Space", listOf(Color(0xFF000428), Color(0xFF004E92)))
    )

    val filters = listOf("Normal", "Retro Chrome", "Cyberpunk Neon", "Cinematic Noir", "Sunset Glow")

    // Retrieve real device MediaStore images securely
    LaunchedEffect(Unit) {
        try {
            val list = mutableListOf<Uri>()
            val projection = arrayOf(MediaStore.Images.Media._ID)
            val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                sortOrder
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                var count = 0
                while (cursor.moveToNext() && count < 10) {
                    val id = cursor.getLong(idColumn)
                    val contentUri = Uri.withAppendedPath(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        id.toString()
                    )
                    list.add(contentUri)
                    count++
                }
            }
            galleryImages = list
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Native Camera Launcher
    val nativeCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            try {
                val cacheFile = File(context.cacheDir, "camera_capture_${System.currentTimeMillis()}.jpg")
                val out = FileOutputStream(cacheFile)
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                out.flush()
                out.close()
                onSendAttachment("📷 Foto camera", MessageType.IMAGE, cacheFile.absolutePath)
                onDismiss()
            } catch (e: Exception) {
                e.printStackTrace()
                // Fallback on error
                onSendAttachment("📷 Captured Photo", MessageType.IMAGE, null)
                onDismiss()
            }
        }
    }

    // Native Document Picker launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val (fileName, fileSize) = getFileNameAndSize(context, uri)
            val mimeType = context.contentResolver.getType(uri)
            if (mimeType != null && mimeType.startsWith("image/")) {
                onSendAttachment("📷 $fileName", MessageType.IMAGE, uri.toString())
            } else {
                onSendAttachment("📄 $fileName", MessageType.TEXT, null)
            }
            onDismiss()
        }
    }

    // Native Image Library Picker launcher (Mostra la biblioteca)
    val libraryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onSendAttachment("📷 Photo from Library", MessageType.IMAGE, uri.toString())
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            color = Color(0xFFF8FAFC)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Main Container
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                ) {
                    // Header Row: "Select a file" and X button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(modifier = Modifier.width(32.dp))
                        Text(
                            text = "Select a file",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                            fontSize = 18.sp
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("close_file_selection")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color(0xFF64748B)
                              )
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

                    // Search Bar Section
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text("Cerca...", color = Color(0xFF94A3B8), fontSize = 15.sp)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = Color(0xFF64748B)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("file_search_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFF1F5F9),
                                unfocusedContainerColor = Color(0xFFF1F5F9),
                                focusedBorderColor = Color(0xFF0EA5E9),
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            )
                        )
                    }

                    // Content Area (Results or Search placeholder)
                    if (searchQuery.isNotBlank()) {
                        // Search Results / Filter presets by query
                        val filteredPresets = presetPhotos.filter { it.first.contains(searchQuery, ignoreCase = true) }
                        if (filteredPresets.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "Risultati della ricerca",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF64748B),
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                                filteredPresets.forEach { preset ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onSendAttachment(preset.first, MessageType.IMAGE, null)
                                                onDismiss()
                                            }
                                            .padding(vertical = 10.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(preset.second),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = preset.first.substring(0, 2), fontSize = 18.sp)
                                        }
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Text(
                                            text = preset.first,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF0F172A),
                                            fontSize = 15.sp
                                        )
                                    }
                                }
                            }
                        } else {
                            // Empty State
                            SearchEmptyState()
                        }
                    } else {
                        // Empty State if no search query
                        SearchEmptyState()
                    }

                    // Bottom Sheet Overlay Container (Foto e video + options)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        color = Color.White,
                        shadowElevation = 16.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                        ) {
                            // Section Header: "Foto e video" | "Mostra la biblioteca"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Foto e video",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A),
                                    fontSize = 16.sp
                                )

                                Text(
                                    text = "Mostra la biblioteca",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF0EA5E9),
                                    fontSize = 14.sp,
                                    modifier = Modifier
                                        .clickable {
                                            libraryPickerLauncher.launch("image/*")
                                        }
                                        .testTag("show_library_link")
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Horizontal Grid of Recent Media
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Camera Tile
                                item {
                                    Box(
                                        modifier = Modifier
                                            .size(80.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                                            .background(Color(0xFFF8FAFC))
                                            .clickable {
                                                showCameraSimulator = true
                                            }
                                            .testTag("camera_tile"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = "Take Photo",
                                            tint = Color(0xFF64748B),
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }

                                // Local Gallery Media if present
                                itemsIndexed(galleryImages) { idx, uri ->
                                    val isSelected = isLocalSelected && selectedItemIndex == idx
                                    Box(
                                        modifier = Modifier
                                            .size(80.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .border(
                                                width = if (isSelected) 3.dp else 0.dp,
                                                color = if (isSelected) Color(0xFF0EA5E9) else Color.Transparent,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .background(Color(0xFFE2E8F0))
                                            .clickable {
                                                selectedItemIndex = idx
                                                isLocalSelected = true
                                            }
                                    ) {
                                        // Colored preview
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color(0xFF94A3B8)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CameraAlt,
                                                contentDescription = null,
                                                tint = Color.White.copy(alpha = 0.6f)
                                            )
                                        }
                                        
                                        // Circular Check Icon on Top-Right matching screenshot
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) Color(0xFF0EA5E9) else Color.Black.copy(alpha = 0.4f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Image Preset Thumbnails
                                itemsIndexed(presetPhotos) { index, preset ->
                                    val isSelected = !isLocalSelected && selectedItemIndex == index
                                    Box(
                                        modifier = Modifier
                                            .size(80.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .border(
                                                width = if (isSelected) 3.dp else 0.dp,
                                                color = if (isSelected) Color(0xFF0EA5E9) else Color.Transparent,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .background(preset.second)
                                            .clickable {
                                                selectedItemIndex = index
                                                isLocalSelected = false
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(text = preset.first.substring(0, 2), fontSize = 24.sp)
                                        }
                                        
                                        // Circular Check Icon on Top-Right matching screenshot
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) Color(0xFF0EA5E9) else Color.Black.copy(alpha = 0.3f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Dynamic Action Bar if an image is selected
                            AnimatedVisibility(selectedItemIndex != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = {
                                            val idx = selectedItemIndex
                                            if (idx != null) {
                                                if (isLocalSelected) {
                                                    val uri = galleryImages.getOrNull(idx)
                                                    if (uri != null) {
                                                        onSendAttachment("📷 Gallery Photo", MessageType.IMAGE, uri.toString())
                                                    }
                                                } else {
                                                    val preset = presetPhotos.getOrNull(idx)
                                                    if (preset != null) {
                                                        onSendAttachment("📷 " + preset.first, MessageType.IMAGE, null)
                                                    }
                                                }
                                                onDismiss()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Send Selected Photo", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
                            Spacer(modifier = Modifier.height(8.dp))

                            // Actions List:
                            // 1. Registra un video clip
                            FileActionItem(
                                icon = Icons.Default.Videocam,
                                label = "Registra un video clip",
                                onClick = {
                                    // Let them record via simulator
                                    showCameraSimulator = true
                                },
                                tag = "action_record_video"
                            )

                            // 2. Carica il file
                            FileActionItem(
                                icon = Icons.Default.Description,
                                label = "Carica il file",
                                onClick = {
                                    filePickerLauncher.launch("*/*")
                                },
                                tag = "action_upload_file"
                            )

                            // 3. Seleziona i file da Superchat
                            FileActionItem(
                                icon = Icons.Default.AttachFile,
                                label = "Seleziona i file da Superchat",
                                onClick = {
                                    filePickerLauncher.launch("*/*")
                                },
                                tag = "action_select_superchat_files"
                            )
                        }
                    }
                }

                // Modern Camera View matching real camera UI
                AnimatedVisibility(
                    visible = showCameraSimulator,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    ModernCameraScreen(
                        onDismiss = { showCameraSimulator = false },
                        onSendAttachment = onSendAttachment,
                        recentGalleryImageUri = galleryImages.firstOrNull()
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(Color(0xFFEEF2FF)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.FindInPage,
                contentDescription = null,
                tint = Color(0xFF6366F1),
                modifier = Modifier.size(60.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Nessun risultato di ricerca",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B),
            fontSize = 17.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Purtroppo, non riusciamo a trovare il file che sta cercando.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF64748B),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

@Composable
private fun FileActionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF0F172A),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF0F172A)
        )
    }
}

private fun getFileNameAndSize(context: Context, uri: Uri): Pair<String, String> {
    var name = "File"
    var sizeStr = ""
    val cursor = context.contentResolver.query(uri, null, null, null, null)
    cursor?.use {
        if (it.moveToFirst()) {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1) {
                name = it.getString(nameIndex)
            }
            val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
            if (sizeIndex != -1) {
                val sizeBytes = it.getLong(sizeIndex)
                sizeStr = when {
                    sizeBytes >= 1024 * 1024 -> String.format(Locale.getDefault(), "%.1f MB", sizeBytes.toFloat() / (1024 * 1024))
                    sizeBytes >= 1024 -> String.format(Locale.getDefault(), "%.1f KB", sizeBytes.toFloat() / 1024)
                    else -> "$sizeBytes Bytes"
                }
            }
        }
    }
    return Pair(name, sizeStr)
}
