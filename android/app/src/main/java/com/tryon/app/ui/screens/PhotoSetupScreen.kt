package com.tryon.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.tryon.app.domain.model.PhotoFramingMode
import com.tryon.app.domain.model.UserPhoto
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.ui.adaptive.LocalAdaptiveLayout
import com.tryon.app.ui.components.AtelierHairlineCard
import com.tryon.app.ui.components.AtelierPortraitAndGarmentCanvas
import com.tryon.app.ui.components.AtelierPrimaryButton
import com.tryon.app.ui.components.AtelierSecondaryButton
import com.tryon.app.ui.components.LiquidGlassAmbientBackdrop
import com.tryon.app.ui.components.LiquidGlassPalette
import com.tryon.app.ui.components.LiquidGlassSurface
import com.tryon.app.ui.theme.LocalTryOnColors
import java.io.File

/**
 * Screen 04: User Photo Setup & CameraX Capture Flow
 * Includes native CameraX PreviewView + ImageCapture with live posture/framing guide overlay,
 * Android Photo Picker gallery upload, saved portraits selector, and graceful permission handling.
 */
@Composable
fun PhotoSetupScreen(
    portraits: List<UserPhoto>,
    selectedPortrait: UserPhoto,
    framingMode: PhotoFramingMode,
    onSetFramingMode: (PhotoFramingMode) -> Unit,
    onSelectPortrait: (UserPhoto) -> Unit,
    onPhotoCapturedOrPicked: (uriString: String, title: String) -> Unit,
    onDeletePortrait: (String) -> Unit = {},
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTryOnColors.current
    val strings = LocalTryOnStrings.current
    val adaptive = LocalAdaptiveLayout.current

    var activeSourceTab by rememberSaveable { mutableIntStateOf(0) } // 0: Saved/Gallery, 1: Live CameraX
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onPhotoCapturedOrPicked(uri.toString(), "Gallery Portrait")
            onClose()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassAmbientBackdrop(modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = adaptive.horizontalPadding, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(adaptive.verticalSpacing)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.photoSetupTitle,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        color = Color.White,
                        letterSpacing = (-0.4).sp
                    )
                    Text(
                        text = strings.photoSetupSubtitle,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.SansSerif,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
                LiquidGlassSurface(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable { onClose() },
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 20.dp,
                    elevation = 6.dp
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

        // Source Mode Tabs (Saved/Gallery vs Live CameraX) in Burgundy Liquid Glass
        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape,
            cornerRadiusForMeniscus = 24.dp,
            elevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(strings.tabSavedPortraits, strings.tabLiveCamera)
                tabs.forEachIndexed { idx, label ->
                    val selected = activeSourceTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (selected) Color.White.copy(alpha = 0.24f) else Color.Transparent)
                            .border(
                                width = if (selected) 0.8.dp else 0.dp,
                                color = if (selected) LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.85f) else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { activeSourceTab = idx }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else LiquidGlassPalette.RoseMutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (activeSourceTab == 1) {
            // Live CameraX Capture Mode
            if (hasCameraPermission) {
                CameraXLiveCaptureBox(
                    context = context,
                    framingMode = framingMode,
                    guideHint = strings.cameraGuideHint,
                    captureButtonLabel = strings.capturePhotoAction,
                    onCaptured = { uriStr ->
                        onPhotoCapturedOrPicked(uriStr, "Camera Atelier Capture")
                        onClose()
                    }
                )
            } else {
                // Graceful Camera Permission Rationale Card + Gallery Fallback
                AtelierHairlineCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(adaptive.cardPadding + 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LiquidGlassSurface(
                            modifier = Modifier.size(58.dp),
                            shape = CircleShape,
                            cornerRadiusForMeniscus = 29.dp,
                            elevation = 4.dp
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.CameraAlt,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Text(
                            text = strings.cameraPermissionTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.primaryText
                        )
                        Text(
                            text = strings.cameraPermissionRationale,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText
                        )
                        AtelierPrimaryButton(
                            text = strings.grantCameraPermission,
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            leadingIcon = Icons.Outlined.CameraAlt,
                            modifier = Modifier.fillMaxWidth()
                        )
                        AtelierSecondaryButton(
                            text = strings.uploadFromGalleryAction,
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            leadingIcon = Icons.Outlined.PhotoLibrary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            // Gallery Picker Button
            AtelierPrimaryButton(
                text = strings.uploadFromGalleryAction,
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                leadingIcon = Icons.Outlined.PhotoLibrary,
                modifier = Modifier.fillMaxWidth()
            )

            // 2-Column Vertical Grid for Portraits (Clean Images, No Text, Professional Icons)
            if (portraits.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Heç bir model şəkli yoxdur.\nYuxarıdakı düymə ilə qalereyadan şəklinizi əlavə edin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    portraits.chunked(2).forEach { rowPair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowPair.forEach { portrait ->
                                val isSelected = portrait.id == selectedPortrait.id
                                LiquidGlassSurface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.74f)
                                        .then(
                                            if (isSelected) Modifier.border(
                                                width = 2.dp,
                                                color = LiquidGlassPalette.BurgundyRimBright,
                                                shape = RoundedCornerShape(22.dp)
                                            ) else Modifier
                                        )
                                        .clickable {
                                            onSelectPortrait(portrait)
                                            onClose()
                                        },
                                    shape = RoundedCornerShape(22.dp),
                                    cornerRadiusForMeniscus = 22.dp,
                                    elevation = 8.dp
                                ) {
                                    AtelierPortraitAndGarmentCanvas(
                                        userPhoto = portrait,
                                        garment = null,
                                        isAfterTryOn = false,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    // Liquid Glass Delete Icon Button (Top-Left)
                                    LiquidGlassSurface(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp)
                                            .size(34.dp)
                                            .clickable { onDeletePortrait(portrait.id) },
                                        shape = CircleShape,
                                        cornerRadiusForMeniscus = 17.dp,
                                        elevation = 4.dp,
                                        darkTinted = true
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Outlined.Delete,
                                                contentDescription = "Sil",
                                                tint = Color.White.copy(alpha = 0.95f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    // Liquid Glass Selection Badge (Top-Right)
                                    if (isSelected) {
                                        LiquidGlassSurface(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp)
                                                .size(34.dp),
                                            shape = CircleShape,
                                            cornerRadiusForMeniscus = 17.dp,
                                            elevation = 4.dp,
                                            darkTinted = true
                                        ) {
                                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Outlined.CheckCircle,
                                                    contentDescription = "Seçildi",
                                                    tint = Color(0xFFFFD5E2),
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (rowPair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Privacy & Keystore Security Note
        AtelierHairlineCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassSurface(
                    modifier = Modifier.size(34.dp),
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 17.dp,
                    elevation = 2.dp
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = strings.photoPrivacyNotice,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText
                )
            }
        }

        AtelierPrimaryButton(
            text = "Bu Modeli Təsdiq Et və Qayıt",
            onClick = onClose,
            modifier = Modifier.fillMaxWidth()
        )
        }
    }
}

@Composable
private fun CameraXLiveCaptureBox(
    context: Context,
    framingMode: PhotoFramingMode,
    guideHint: String,
    captureButtonLabel: String,
    onCaptured: (String) -> Unit
) {
    val colors = LocalTryOnColors.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var useFrontCamera by remember { mutableStateOf(true) }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }
    val previewView = remember { PreviewView(context) }

    LaunchedEffect(useFrontCamera) {
        try {
            val cameraProvider = ProcessCameraProvider.getInstance(context).get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            val selector = if (useFrontCamera) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
        } catch (_: Exception) {
            // Safe fallback if running on an emulator without camera hardware
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, colors.hairlineBorder, RoundedCornerShape(16.dp))
                .background(Color(0xFF141417))
        ) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )

            // Body Posture & Silhouette Framing Guide Overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)

                // Head guide oval
                drawOval(
                    color = Color.White.copy(alpha = 0.72f),
                    topLeft = Offset(w * 0.40f, h * 0.10f),
                    size = Size(w * 0.20f, h * 0.15f),
                    style = Stroke(width = 2.5f, pathEffect = dashEffect)
                )

                // Shoulders & torso guide frame
                val bottomRatio = if (framingMode == PhotoFramingMode.FULL_BODY) 0.88f else 0.72f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.72f),
                    topLeft = Offset(w * 0.24f, h * 0.27f),
                    size = Size(w * 0.52f, h * (bottomRatio - 0.27f)),
                    cornerRadius = CornerRadius(24f, 24f),
                    style = Stroke(width = 2.5f, pathEffect = dashEffect)
                )
            }

            // Flip Camera Button (Liquid Glass)
            LiquidGlassSurface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(40.dp)
                    .clickable { useFrontCamera = !useFrontCamera },
                shape = CircleShape,
                cornerRadiusForMeniscus = 20.dp,
                elevation = 4.dp,
                darkTinted = true
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.FlipCameraAndroid,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Framing Hint Pill at Bottom of Camera Frame (Liquid Glass)
            LiquidGlassSurface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp),
                shape = CircleShape,
                cornerRadiusForMeniscus = 16.dp,
                elevation = 4.dp,
                darkTinted = true
            ) {
                Text(
                    text = guideHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        AtelierPrimaryButton(
            text = captureButtonLabel,
            onClick = {
                val photoDir = File(context.filesDir, "photos").apply { mkdirs() }
                val photoFile = File(photoDir, "atelier_${System.currentTimeMillis()}.jpg")
                val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                imageCapture.takePicture(
                    outputOptions,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            onCaptured(Uri.fromFile(photoFile).toString())
                        }

                        override fun onError(exception: ImageCaptureException) {
                            // If emulator camera has no feed, still provide instant studio portrait capture
                            onCaptured("atelier://portrait/captured_${System.currentTimeMillis()}")
                        }
                    }
                )
            },
            leadingIcon = Icons.Outlined.CameraAlt,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
