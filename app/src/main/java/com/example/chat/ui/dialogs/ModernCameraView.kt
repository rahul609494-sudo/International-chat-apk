package com.example.chat.ui.dialogs

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.chat.data.model.MessageType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

enum class CameraFlashMode {
    OFF, AUTO, ON
}

enum class CameraShootingMode(val label: String) {
    NIGHT("NIGHT"),
    VIDEO("VIDEO"),
    PHOTO("PHOTO"),
    PORTRAIT("PORTRAIT"),
    MORE("MORE")
}

@Composable
fun ModernCameraScreen(
    onDismiss: () -> Unit,
    onSendAttachment: (content: String, type: MessageType, imageUrl: String?) -> Unit,
    recentGalleryImageUri: Uri? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    // Camera hardware states
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // System Gallery Picker Launcher for bottom-left thumbnail
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onSendAttachment("📷 Gallery photo", MessageType.IMAGE, uri.toString())
            onDismiss()
        }
    }

    // Camera settings states matching Screenshot 2
    var flashMode by remember { mutableStateOf(CameraFlashMode.OFF) }
    var isHdrEnabled by remember { mutableStateOf(true) }
    var selectedMode by remember { mutableStateOf(CameraShootingMode.PHOTO) }
    var isFrontCamera by remember { mutableStateOf(false) }
    var selectedZoom by remember { mutableStateOf("1X") }
    var zoomLevel by remember { mutableFloatStateOf(0f) } // 0f to 1f

    // Overlays & filter tool states
    var showColorPaletteSheet by remember { mutableStateOf(false) }
    var activeFilterIndex by remember { mutableIntStateOf(0) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showBeautySlider by remember { mutableStateOf(false) }
    var beautyLevel by remember { mutableFloatStateOf(50f) }
    var gridEnabled by remember { mutableStateOf(false) }
    var timerSeconds by remember { mutableIntStateOf(0) }

    // Tap-to-focus indicator
    var focusPoint by remember { mutableStateOf<Offset?>(null) }
    var isFocusing by remember { mutableStateOf(false) }

    // Shutter animation states
    var isShutterPressed by remember { mutableStateOf(false) }
    var showFlashScreenEffect by remember { mutableStateOf(false) }
    var isRecordingVideo by remember { mutableStateOf(false) }
    var videoRecordSeconds by remember { mutableIntStateOf(0) }

    // Flip camera rotation animation
    var flipAngle by remember { mutableFloatStateOf(0f) }
    val animatedFlipAngle by animateFloatAsState(
        targetValue = flipAngle,
        animationSpec = tween(durationMillis = 400),
        label = "flipCameraRotation"
    )

    // CameraX instance references
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    var activeCamera: Camera? by remember { mutableStateOf(null) }
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    val colorFilters = listOf(
        Pair("Original", Color.Transparent),
        Pair("Warm", Color(0xFFD97706).copy(alpha = 0.18f)),
        Pair("Vivid", Color(0xFF0284C7).copy(alpha = 0.15f)),
        Pair("Mono", Color(0xFF0F172A).copy(alpha = 0.35f)),
        Pair("Cinematic", Color(0xFF0D9488).copy(alpha = 0.18f)),
        Pair("Sunset", Color(0xFFEA580C).copy(alpha = 0.22f)),
        Pair("Cyberpunk", Color(0xFFDB2777).copy(alpha = 0.20f))
    )

    // Rebind Camera whenever camera permission, lens direction (front/back), or flash changes
    LaunchedEffect(hasCameraPermission, isFrontCamera, flashMode) {
        if (!hasCameraPermission) return@LaunchedEffect
        try {
            val cameraProvider = ProcessCameraProvider.getInstance(context).get()
            val preview = Preview.Builder().build()
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                .setFlashMode(
                    when (flashMode) {
                        CameraFlashMode.ON -> ImageCapture.FLASH_MODE_ON
                        CameraFlashMode.AUTO -> ImageCapture.FLASH_MODE_AUTO
                        CameraFlashMode.OFF -> ImageCapture.FLASH_MODE_OFF
                    }
                )
                .build()

            val cameraSelector = if (isFrontCamera) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }

            cameraProvider.unbindAll()
            val camera = cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                capture
            )
            imageCapture = capture
            activeCamera = camera
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    LaunchedEffect(isRecordingVideo) {
        if (isRecordingVideo) {
            videoRecordSeconds = 0
            while (isRecordingVideo) {
                delay(1000)
                videoRecordSeconds++
            }
        }
    }

    // Action to capture photo
    val performCapture = {
        isShutterPressed = true
        showFlashScreenEffect = true

        scope.launch {
            delay(150)
            showFlashScreenEffect = false
            delay(100)
            isShutterPressed = false

            val captureInstance = imageCapture
            if (hasCameraPermission && captureInstance != null) {
                val photoFile = File(
                    context.cacheDir,
                    "IMG_${System.currentTimeMillis()}.jpg"
                )
                val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

                captureInstance.takePicture(
                    outputOptions,
                    cameraExecutor,
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            scope.launch {
                                val filterTag = if (activeFilterIndex > 0) " (${colorFilters[activeFilterIndex].first})" else ""
                                val modeTag = if (selectedMode != CameraShootingMode.PHOTO) "[${selectedMode.label}] " else ""
                                onSendAttachment(
                                    "📷 ${modeTag}Captured Photo$filterTag",
                                    MessageType.IMAGE,
                                    photoFile.absolutePath
                                )
                                onDismiss()
                            }
                        }

                        override fun onError(exception: ImageCaptureException) {
                            exception.printStackTrace()
                            scope.launch {
                                onSendAttachment("📷 Captured Photo", MessageType.IMAGE, null)
                                onDismiss()
                            }
                        }
                    }
                )
            } else {
                // Fallback snapshot delivery
                val filterTag = if (activeFilterIndex > 0) " (${colorFilters[activeFilterIndex].first})" else ""
                val modeTag = if (selectedMode != CameraShootingMode.PHOTO) "[${selectedMode.label}] " else ""
                onSendAttachment(
                    "📷 ${modeTag}High-Res Capture$filterTag",
                    MessageType.IMAGE,
                    recentGalleryImageUri?.toString()
                )
                onDismiss()
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        color = Color.Black
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            // ==========================================
            // 1. LIVE CAMERA VIEWFINDER / PREVIEW
            // ==========================================
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            focusPoint = offset
                            isFocusing = true
                            // Trigger tap to focus on CameraControl
                            activeCamera?.cameraControl?.let { control ->
                                val factory = androidx.camera.core.SurfaceOrientedMeteringPointFactory(
                                    size.width.toFloat(),
                                    size.height.toFloat()
                                )
                                val point = factory.createPoint(offset.x, offset.y)
                                val action = androidx.camera.core.FocusMeteringAction.Builder(point).build()
                                control.startFocusAndMetering(action)
                            }
                            scope.launch {
                                delay(1800)
                                isFocusing = false
                            }
                        }
                    }
            ) {
                if (hasCameraPermission) {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                            }

                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                try {
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.setSurfaceProvider(previewView.surfaceProvider)
                                    }

                                    val capture = ImageCapture.Builder()
                                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                                        .setFlashMode(
                                            when (flashMode) {
                                                CameraFlashMode.ON -> ImageCapture.FLASH_MODE_ON
                                                CameraFlashMode.AUTO -> ImageCapture.FLASH_MODE_AUTO
                                                CameraFlashMode.OFF -> ImageCapture.FLASH_MODE_OFF
                                            }
                                        )
                                        .build()

                                    val cameraSelector = if (isFrontCamera) {
                                        CameraSelector.DEFAULT_FRONT_CAMERA
                                    } else {
                                        CameraSelector.DEFAULT_BACK_CAMERA
                                    }

                                    cameraProvider.unbindAll()
                                    val camera = cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        cameraSelector,
                                        preview,
                                        capture
                                    )

                                    imageCapture = capture
                                    activeCamera = camera
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }, ContextCompat.getMainExecutor(ctx))

                            previewView
                        },
                        update = { previewView ->
                            // Update flash or zoom
                            activeCamera?.cameraControl?.setLinearZoom(zoomLevel)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Realistic Ambient Live Lens Background (When permission pending or sandbox)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF1E293B),
                                        Color(0xFF0F172A),
                                        Color(0xFF020617)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Camera Permission",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Camera Permission Required",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap below to allow camera access for capturing photos and videos.",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF0284C7)
                                ),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Text("Allow Camera", fontWeight = FontWeight.SemiBold, color = Color.White)
                            }
                        }
                    }
                }

                // Live Color Filter Overlay
                if (activeFilterIndex > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colorFilters[activeFilterIndex].second)
                    )
                }

                // 3x3 Grid Overlay (If Enabled in Settings)
                if (gridEnabled) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 1.dp.toPx()
                        val gridColor = Color.White.copy(alpha = 0.25f)
                        // Vertical lines
                        drawLine(gridColor, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), strokeW)
                        drawLine(gridColor, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), strokeW)
                        // Horizontal lines
                        drawLine(gridColor, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), strokeW)
                        drawLine(gridColor, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), strokeW)
                    }
                }

                // Tap-to-Focus Reticle Ring
                if (isFocusing && focusPoint != null) {
                    val pt = focusPoint!!
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(pt.x.toInt() - 40, pt.y.toInt() - 40) }
                            .size(80.dp)
                            .border(1.5.dp, Color(0xFFFACC15), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color(0xFFFACC15), CircleShape)
                        )
                    }
                }

                // White Shutter Flash Effect
                if (showFlashScreenEffect) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                    )
                }
            }

            // ==========================================
            // 2. TOP STATUS / CONTROL BAR (Matching Screenshot 2)
            // ==========================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
            ) {
                // Top Centered Swipe Handle `—`
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.5f))
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Close Camera Button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("camera_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Camera",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // 1. Flash Toggle Button
                    IconButton(
                        onClick = {
                            flashMode = when (flashMode) {
                                CameraFlashMode.OFF -> CameraFlashMode.AUTO
                                CameraFlashMode.AUTO -> CameraFlashMode.ON
                                CameraFlashMode.ON -> CameraFlashMode.OFF
                            }
                        },
                        modifier = Modifier.testTag("camera_flash_toggle_btn")
                    ) {
                        Icon(
                            imageVector = when (flashMode) {
                                CameraFlashMode.OFF -> Icons.Default.FlashOff
                                CameraFlashMode.AUTO -> Icons.Default.FlashAuto
                                CameraFlashMode.ON -> Icons.Default.FlashOn
                            },
                            contentDescription = "Flash Mode",
                            tint = if (flashMode == CameraFlashMode.OFF) Color.White.copy(alpha = 0.8f) else Color(0xFFFACC15),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // 2. HDR Toggle Button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isHdrEnabled) Color.White.copy(alpha = 0.2f) else Color.Transparent)
                            .clickable { isHdrEnabled = !isHdrEnabled }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("camera_hdr_toggle_btn")
                    ) {
                        Text(
                            text = "HDR",
                            color = if (isHdrEnabled) Color(0xFFFACC15) else Color.White.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    // 3. Color AI Filters Palette Button (3 overlapping colored dots)
                    IconButton(
                        onClick = {
                            showColorPaletteSheet = !showColorPaletteSheet
                        },
                        modifier = Modifier.testTag("camera_ai_filters_btn")
                    ) {
                        // 3 overlapping color circles icon
                        Box(modifier = Modifier.size(26.dp), contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .offset(x = (-4).dp, y = (-3).dp)
                                    .background(Color(0xFFEF4444), CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .offset(x = (4).dp, y = (-3).dp)
                                    .background(Color(0xFF3B82F6), CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .offset(x = 0.dp, y = (4).dp)
                                    .background(Color(0xFFFACC15), CircleShape)
                            )
                        }
                    }

                    // 4. Settings Gear Button
                    IconButton(
                        onClick = { showSettingsSheet = !showSettingsSheet },
                        modifier = Modifier.testTag("camera_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Camera Settings",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Video Recording Counter Badge
                if (isRecordingVideo) {
                    val minutes = videoRecordSeconds / 60
                    val seconds = videoRecordSeconds % 60
                    val timeFormatted = String.format("%02d:%02d", minutes, seconds)
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 8.dp)
                            .background(Color.Red.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color.White, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "REC $timeFormatted",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // ==========================================
            // 3. COLOR PALETTE / FILTERS SELECTOR POPUP
            // ==========================================
            AnimatedVisibility(
                visible = showColorPaletteSheet,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 65.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xDD1E293B),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    LazyRow(
                        modifier = Modifier.padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(colorFilters) { index, filter ->
                            val isSelected = activeFilterIndex == index
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) Color(0xFF00A3FF) else Color.White.copy(alpha = 0.1f)
                                    )
                                    .clickable {
                                        activeFilterIndex = index
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = filter.first,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            // ==========================================
            // 4. SETTINGS QUICK SHEET POPUP
            // ==========================================
            AnimatedVisibility(
                visible = showSettingsSheet,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 65.dp, end = 16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xEE1E293B),
                    modifier = Modifier.width(180.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { gridEnabled = !gridEnabled }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.GridOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Grid (3x3)", color = Color.White, fontSize = 13.sp)
                            }
                            if (gridEnabled) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF00A3FF), modifier = Modifier.size(16.dp))
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    timerSeconds = when (timerSeconds) {
                                        0 -> 3
                                        3 -> 10
                                        else -> 0
                                    }
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Timer, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Timer", color = Color.White, fontSize = 13.sp)
                            }
                            Text(
                                text = if (timerSeconds == 0) "Off" else "${timerSeconds}s",
                                color = Color(0xFF38BDF8),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ==========================================
            // 5. BEAUTY / RETOUCH SLIDER OVERLAY
            // ==========================================
            AnimatedVisibility(
                visible = showBeautySlider,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xCC0F172A),
                    modifier = Modifier
                        .width(44.dp)
                        .height(180.dp)
                        .padding(vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${beautyLevel.toInt()}%",
                            color = Color(0xFFFACC15),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = beautyLevel,
                            onValueChange = { beautyLevel = it },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFACC15),
                                activeTrackColor = Color(0xFFFACC15),
                                inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .rotate(-90f)
                                .width(120.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.AutoFixHigh,
                            contentDescription = "Beauty Level",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // ==========================================
            // 6. VIEWFINDER FLOATING CONTROLS (LENS, ZOOM PILLS, BEAUTY)
            // ==========================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 190.dp)
                    .padding(horizontal = 24.dp)
            ) {
                // Left: Google Lens / QR Scanner Icon Button
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable {
                            // Quick scan / focus trigger
                            focusPoint = Offset(500f, 800f)
                            isFocusing = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CropFree,
                        contentDescription = "Google Lens / Scanner",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Center: Zoom Selector (0.6X, 1X, 2X, 5X with 1X active pill matching Screenshot 2)
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("0.6X", "1X", "2X", "5X").forEach { zoomLabel ->
                        val isSelected = selectedZoom == zoomLabel
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) Color.White.copy(alpha = 0.28f) else Color.Transparent
                                )
                                .clickable {
                                    selectedZoom = zoomLabel
                                    zoomLevel = when (zoomLabel) {
                                        "0.6X" -> 0.0f
                                        "1X" -> 0.1f
                                        "2X" -> 0.4f
                                        "5X" -> 0.8f
                                        else -> 0.1f
                                    }
                                    activeCamera?.cameraControl?.setLinearZoom(zoomLevel)
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = zoomLabel,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                // Right: Beauty / Retouch Icon Button
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (showBeautySlider) Color(0xFFFACC15).copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.45f)
                        )
                        .clickable { showBeautySlider = !showBeautySlider },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoFixHigh,
                        contentDescription = "Beauty Filter",
                        tint = if (showBeautySlider) Color(0xFFFACC15) else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // ==========================================
            // 7. CAMERA MODE SELECTOR BAR (Matching Screenshot 2)
            // ==========================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 120.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    itemsIndexed(CameraShootingMode.values()) { _, mode ->
                        val isSelected = selectedMode == mode
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable {
                                    selectedMode = mode
                                    if (mode != CameraShootingMode.VIDEO) {
                                        isRecordingVideo = false
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .testTag("camera_mode_${mode.name.lowercase()}")
                        ) {
                            Text(
                                text = mode.label,
                                color = if (isSelected) Color(0xFFEAB308) else Color.White.copy(alpha = 0.8f),
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            // Yellow / Amber Underline Indicator for Selected Mode (Screenshot 2)
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(2.dp)
                                    .background(
                                        if (isSelected) Color(0xFFEAB308) else Color.Transparent,
                                        RoundedCornerShape(1.dp)
                                    )
                            )
                        }
                    }
                }
            }

            // ==========================================
            // 8. BOTTOM SHUTTER CONTROL BAR (Matching Screenshot 2)
            // ==========================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 28.dp, start = 32.dp, end = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT: Recent Gallery Photo Thumbnail Preview
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF27272A))
                        .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                        .clickable {
                            galleryLauncher.launch("image/*")
                        }
                        .testTag("camera_gallery_thumbnail_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    if (recentGalleryImageUri != null) {
                        AsyncImage(
                            model = recentGalleryImageUri,
                            contentDescription = "Gallery Thumbnail",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "Gallery",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // CENTER: Master Shutter Button (Screenshot 2: Outer White Circle Border + Solid Inner Core)
                val shutterScale by animateFloatAsState(
                    targetValue = if (isShutterPressed) 0.88f else 1f,
                    animationSpec = tween(durationMillis = 100),
                    label = "shutterScale"
                )

                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .scale(shutterScale)
                        .clip(CircleShape)
                        .border(3.5.dp, Color.White, CircleShape)
                        .padding(5.dp)
                        .clip(CircleShape)
                        .background(
                            if (selectedMode == CameraShootingMode.VIDEO) {
                                if (isRecordingVideo) Color.Red else Color.White
                            } else {
                                Color.White
                            }
                        )
                        .clickable {
                            if (selectedMode == CameraShootingMode.VIDEO) {
                                if (!isRecordingVideo) {
                                    isRecordingVideo = true
                                } else {
                                    isRecordingVideo = false
                                    onSendAttachment(
                                        "🎥 Video recorded (${videoRecordSeconds}s)",
                                        MessageType.VIDEO,
                                        null
                                    )
                                    onDismiss()
                                }
                            } else {
                                performCapture()
                            }
                        }
                        .testTag("camera_master_shutter_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedMode == CameraShootingMode.VIDEO && isRecordingVideo) {
                        // Square stop icon inside red recording button
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White)
                        )
                    }
                }

                // RIGHT: Flip / Switch Camera Lens (Rear ⇄ Front) with 180° rotation
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF27272A).copy(alpha = 0.8f))
                        .clickable {
                            flipAngle += 180f
                            isFrontCamera = !isFrontCamera
                        }
                        .testTag("camera_switch_lens_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FlipCameraAndroid,
                        contentDescription = "Switch Camera",
                        tint = Color.White,
                        modifier = Modifier
                            .size(26.dp)
                            .rotate(animatedFlipAngle)
                    )
                }
            }
        }
    }
}
