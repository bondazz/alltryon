package com.tryon.app.ui.screens

import com.tryon.app.R

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ZoomOutMap
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.tryon.app.domain.model.GarmentItem
import com.tryon.app.domain.model.GenerationJobState
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.service.FloatingTryOnWidgetService
import com.tryon.app.ui.adaptive.LocalAdaptiveLayout
import com.tryon.app.ui.components.AtelierHairlineCard
import com.tryon.app.ui.components.AtelierImageViewerDialog
import com.tryon.app.ui.components.AtelierPortraitAndGarmentCanvas
import com.tryon.app.ui.components.LiquidGlassPalette
import com.tryon.app.ui.components.LiquidGlassSurface
import com.tryon.app.ui.components.MeshDriftShaderView
import com.tryon.app.ui.components.AtelierPrimaryButton
import com.tryon.app.ui.components.AtelierSecondaryButton
import com.tryon.app.ui.components.ChatGptSynthesisOverlay
import com.tryon.app.ui.components.GarmentEditorialThumbnail
import com.tryon.app.ui.theme.LocalTryOnColors
import com.tryon.app.viewmodel.TryOnUiState
import java.io.File

/**
 * Screen 06 + Screen 07 + Screen 08:
 * - Signature Haute-Couture Sınaq Studiyası:
 *   Top Row: Model Square + Garment 1 Square (+) + Garment 2 Square (+) + Add Slot 3 Square (+)
 *   Main Big Div: Large Canvas displaying the Try-On AI Generated Result or Studio Model Preview
 *   Direct Cloudflare R2 Sync and Safe AI Retries
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TryOnStudioScreen(
    uiState: TryOnUiState,
    onUpdateSplitCurtain: (Float) -> Unit,
    onGenerateTryOn: () -> Unit,
    onCancelGeneration: () -> Unit,
    onOpenPhotoSetup: () -> Unit,
    onOpenExplore: () -> Unit,
    onSaveToWardrobe: () -> Unit,
    onOpenResultDetailSheet: (Boolean) -> Unit,
    onOpenGarmentSourceSheet: (Boolean) -> Unit,
    onCustomGarmentPicked: (String) -> Unit,
    onSelectGarmentSlot: (Int) -> Unit,
    onRemoveGarmentFromSlot: (Int) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalTryOnColors.current
    val strings = LocalTryOnStrings.current
    val adaptive = LocalAdaptiveLayout.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var showFullscreenViewer by remember { mutableStateOf(false) }
    var isWidgetActive by remember { mutableStateOf(FloatingTryOnWidgetService.isRunning) }
    var pendingEnableWidget by remember { mutableStateOf(false) }

    // Auto-resume observer for Floating Try-On Widget overlay permission
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val canDraw = Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)
                if (canDraw && (pendingEnableWidget || FloatingTryOnWidgetService.isRunning)) {
                    val serviceIntent = Intent(context, FloatingTryOnWidgetService::class.java).apply {
                        action = FloatingTryOnWidgetService.ACTION_START
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.startForegroundService(serviceIntent)
                    } else {
                        context.startService(serviceIntent)
                    }
                    isWidgetActive = true
                    pendingEnableWidget = false
                } else if (!canDraw) {
                    isWidgetActive = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Garment Pickers (Gallery & Camera)
    val galleryGarmentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onCustomGarmentPicked(uri.toString())
            onOpenGarmentSourceSheet(false)
        }
    }

    var tempCameraImageUri by remember { mutableStateOf<Uri?>(null) }
    val cameraGarmentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempCameraImageUri != null) {
            onCustomGarmentPicked(tempCameraImageUri.toString())
            onOpenGarmentSourceSheet(false)
        }
    }

    val isGenerating = uiState.generationJobState is GenerationJobState.Running
    val isSaved = uiState.activeTryOnResult?.isSavedToWardrobe == true
    val hasTryOnResult = !uiState.activeTryOnResult?.resultImageUrl.isNullOrBlank()
    val bigCanvasHeightDp = (adaptive.heightDp * 0.52f).coerceIn(370.dp, 530.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = adaptive.horizontalPadding,
                vertical = adaptive.verticalSpacing
            ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.studioHeaderTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = Color.White,
                    letterSpacing = (-0.4).sp
                )
                Text(
                    text = "Modelinizi və geyimləri seçin, AI sınağını yaradın",
                    fontSize = 13.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // =========================================================================
        // TOP ROW: KIÇIK KVADRATLAR (Model + Geyim 1 + Geyim 2 + Əlavə et Slot 3)
        // =========================================================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Kvadrat: MODEL BÖLMƏSİ (Şəkil Model Bölməsi)
            SmallSquareSlotCard(
                title = "Model",
                onClick = onOpenPhotoSetup
            ) {
                AtelierPortraitAndGarmentCanvas(
                    userPhoto = uiState.selectedPortrait,
                    garment = null,
                    isAfterTryOn = false,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 2. Kvadrat: GEYİM 1 (Ortasında + və ya seçilmiş geyim)
            SmallSquareGarmentSlot(
                slotIndex = 1,
                title = "Geyim 1",
                garment = uiState.selectedGarment,
                isSelectedSlot = uiState.activeGarmentSlotIndex == 1,
                onClick = {
                    onSelectGarmentSlot(1)
                    onOpenGarmentSourceSheet(true)
                },
                onRemove = null
            )

            // 3. Kvadrat: GEYİM 2 (Ortasında + və ya seçilmiş 2-ci geyim)
            SmallSquareGarmentSlot(
                slotIndex = 2,
                title = "Geyim 2",
                garment = uiState.secondaryGarment,
                isSelectedSlot = uiState.activeGarmentSlotIndex == 2,
                onClick = {
                    onSelectGarmentSlot(2)
                    onOpenGarmentSourceSheet(true)
                },
                onRemove = { onRemoveGarmentFromSlot(2) }
            )

            // 4. Kvadrat (Lap sağda): MAKSİMUM 1 ƏLAVƏ GEYİM DÜYMƏSİ (Slot 3)
            if (uiState.tertiaryGarment != null) {
                SmallSquareGarmentSlot(
                    slotIndex = 3,
                    title = "Geyim 3",
                    garment = uiState.tertiaryGarment,
                    isSelectedSlot = uiState.activeGarmentSlotIndex == 3,
                    onClick = {
                        onSelectGarmentSlot(3)
                        onOpenGarmentSourceSheet(true)
                    },
                    onRemove = { onRemoveGarmentFromSlot(3) }
                )
            } else {
                // Liquid Glass "+ Əlavə et" slot
                LiquidGlassSurface(
                    modifier = Modifier
                        .size(76.dp)
                        .clickable {
                            onSelectGarmentSlot(3)
                            onOpenGarmentSourceSheet(true)
                        },
                    shape = RoundedCornerShape(16.dp),
                    cornerRadiusForMeniscus = 16.dp,
                    elevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Geyim Əlavə Et",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "+ Əlavə et",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.90f)
                        )
                    }
                }
            }
        }

        // =========================================================================
        // BUNLARIN DA ALTINDA: BÖYÜK DİV BÖLMƏSİ (GENERASİYADAN SONRA VƏ ƏVVƏL)
        // =========================================================================
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(bigCanvasHeightDp)
                .clickable(enabled = !isGenerating) {
                    showFullscreenViewer = true
                },
            shape = RoundedCornerShape(26.dp),
            cornerRadiusForMeniscus = 26.dp,
            elevation = 10.dp,
            darkTinted = hasTryOnResult && !isGenerating
        ) {
            if (isGenerating) {
                // Animated WebGL "Mesh Drift" Blobs Shader Background (Pure fluid shader, zero text overlays)
                MeshDriftShaderView(
                    modifier = Modifier.fillMaxSize()
                )
            } else if (hasTryOnResult) {
                // Large High-Res Try-On Result
                val resultUrl = uiState.activeTryOnResult?.resultImageUrl.orEmpty()
                if (resultUrl.isNotBlank()) {
                    AsyncImage(
                        model = resultUrl,
                        contentDescription = "AI Try-On Result",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AtelierPortraitAndGarmentCanvas(
                        userPhoto = uiState.selectedPortrait,
                        garment = uiState.selectedGarment,
                        isAfterTryOn = true,
                        modifier = Modifier.fillMaxSize(),
                        resultImageUrl = uiState.activeTryOnResult?.resultImageUrl
                    )
                }

                // Top Badge: "✦ ALLTRYON NƏTİCƏ" (Burgundy Liquid Glass Pill)
                LiquidGlassSurface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 16.dp,
                    elevation = 6.dp,
                    darkTinted = true
                ) {
                    Text(
                        text = "✦ ALLTRYON NƏTİCƏ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = Color(0xFFFFD5E2),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Top-End Fullscreen Zoom Button (Burgundy Liquid Glass)
                LiquidGlassSurface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(38.dp)
                        .clickable { showFullscreenViewer = true },
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 19.dp,
                    elevation = 6.dp,
                    darkTinted = true
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.ZoomOutMap,
                            contentDescription = "Böyüt",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Bottom Gradient Scrim with Zoom Hint
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔍 Tam ekranda böyütmək üçün toxunun",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.95f)
                        )
                        LiquidGlassSurface(
                            modifier = Modifier.clickable { onSaveToWardrobe() },
                            shape = CircleShape,
                            cornerRadiusForMeniscus = 14.dp,
                            elevation = 4.dp,
                            darkTinted = isSaved
                        ) {
                            Text(
                                text = if (isSaved) "Saxlanıldı ✓" else "Yadda Saxla (R2)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            } else {
                // Before Generation: Large Model Presentation
                AtelierPortraitAndGarmentCanvas(
                    userPhoto = uiState.selectedPortrait,
                    garment = null,
                    isAfterTryOn = false,
                    modifier = Modifier.fillMaxSize()
                )

                // Top Badge: "SINAQ STUDİYASI" (Burgundy Liquid Glass Pill)
                LiquidGlassSurface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 16.dp,
                    elevation = 6.dp,
                    darkTinted = true
                ) {
                    Text(
                        text = "SINAQ STUDİYASI",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Bottom Hint
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Geyimləri yuxarıdan seçin və Virtual Sınağa Başlayın ✦",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.95f)
                    )
                }
            }
        }

        // Generation Error Notification Card (if any failure occurs)
        val failedState = uiState.generationJobState as? GenerationJobState.Failed
        if (failedState != null) {
            AtelierHairlineCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = Color(0xFFFF5252),
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI Generasiya Xətası",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFF5252)
                        )
                        Text(
                            text = failedState.errorMessageKey,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.secondaryText
                        )
                    }
                    IconButton(onClick = onCancelGeneration) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Bağla",
                            tint = colors.secondaryText
                        )
                    }
                }
            }
        }

        // Dominant Primary Action CTA Button: Generate Try-On
        AtelierPrimaryButton(
            text = if (hasTryOnResult) "Yenidən Yarat ✦" else "Virtual Sınağa Başla ✦",
            onClick = onGenerateTryOn,
            leadingIcon = Icons.Outlined.AutoAwesome,
            enabled = !isGenerating,
            modifier = Modifier.fillMaxWidth()
        )

        // Action Buttons Row: Save to Wardrobe (R2) & Share
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AtelierSecondaryButton(
                text = if (isSaved) strings.savedInWardrobeBadge else "Qarderobda Saxla (R2)",
                onClick = onSaveToWardrobe,
                leadingIcon = if (isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                modifier = Modifier.weight(1f)
            )
            AtelierSecondaryButton(
                text = strings.shareResultAction,
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "${strings.brandTitle} — ${uiState.selectedGarment.localizedTitle(uiState.language)} (${uiState.selectedGarment.brand})"
                        )
                    }
                    context.startActivity(Intent.createChooser(shareIntent, strings.shareResultAction))
                },
                leadingIcon = Icons.Outlined.Share,
                modifier = Modifier.weight(1f)
            )
        }

        // Floating Try-On Shopping Widget Switch Card
        AtelierHairlineCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
                        pendingEnableWidget = true
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    } else {
                        val serviceIntent = Intent(context, FloatingTryOnWidgetService::class.java).apply {
                            action = if (isWidgetActive) FloatingTryOnWidgetService.ACTION_STOP else FloatingTryOnWidgetService.ACTION_START
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            context.startForegroundService(serviceIntent)
                        } else {
                            context.startService(serviceIntent)
                        }
                        isWidgetActive = !isWidgetActive
                    }
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassSurface(
                        modifier = Modifier.size(42.dp),
                        shape = CircleShape,
                        cornerRadiusForMeniscus = 21.dp,
                        elevation = 4.dp,
                        darkTinted = isWidgetActive
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingBag,
                                contentDescription = null,
                                tint = if (isWidgetActive) Color(0xFFFFD5E2) else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Üzən Try-On Düyməsi (Trendyol / Alış-Veriş)",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.primaryText
                        )
                        Text(
                            text = if (isWidgetActive) "Aktivdir • Digər tətbiqlərdə ekranda görünür" else "Trendyol-da geyimləri tez sınaqdan keçirmək üçün aktiv et",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.secondaryText
                        )
                    }
                }
                Switch(
                    checked = isWidgetActive,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = LiquidGlassPalette.BurgundyPrimary,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.45f),
                        uncheckedBorderColor = LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.7f)
                    ),
                    onCheckedChange = { checked ->
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
                            pendingEnableWidget = true
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(intent)
                        } else {
                            val serviceIntent = Intent(context, FloatingTryOnWidgetService::class.java).apply {
                                action = if (checked) FloatingTryOnWidgetService.ACTION_START else FloatingTryOnWidgetService.ACTION_STOP
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                context.startForegroundService(serviceIntent)
                            } else {
                                context.startService(serviceIntent)
                            }
                            isWidgetActive = checked
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
    }

    // =========================================================================
    // MODAL BOTTOM SHEET: GARMENT SOURCE SELECTION (4 OPTIONS)
    // =========================================================================
    if (uiState.showGarmentSourceSheet) {
        ModalBottomSheet(
            onDismissRequest = { onOpenGarmentSourceSheet(false) },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFF3A0715),
            contentColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = adaptive.horizontalPadding, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Geyim ${uiState.activeGarmentSlotIndex} Mənbəyi Seçin",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Sınaq üçün geyimi 4 fərqli üsulla əlavə edə bilərsiniz:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LiquidGlassPalette.RoseMutedText
                )

                // Option 1: Explore Collection
                AtelierHairlineCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onOpenGarmentSourceSheet(false)
                            onOpenExplore()
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassSurface(
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            cornerRadiusForMeniscus = 22.dp,
                            elevation = 4.dp
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Checkroom,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kataloqdan Geyim Seç",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.primaryText
                            )
                            Text(
                                text = "ALLTRYON hazır brend kolleksiyaları və dəb nümunələri",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryText
                            )
                        }
                    }
                }

                // Option 2: Live Camera Capture
                AtelierHairlineCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            try {
                                val tmpFile = File(context.cacheDir, "camera_garment_${System.currentTimeMillis()}.jpg")
                                val tmpUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", tmpFile)
                                tempCameraImageUri = tmpUri
                                cameraGarmentLauncher.launch(tmpUri)
                            } catch (_: Exception) {
                                Toast.makeText(context, "Kamera açıla bilmədi", Toast.LENGTH_SHORT).show()
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassSurface(
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            cornerRadiusForMeniscus = 22.dp,
                            elevation = 4.dp
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.CameraAlt,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kamera ilə Geyim Çək",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.primaryText
                            )
                            Text(
                                text = "Mağazada vitrindəki və ya qarderobunuzdakı geyimi anında çəkin",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryText
                            )
                        }
                    }
                }

                // Option 3: Phone Gallery Upload (Personal Archive)
                AtelierHairlineCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            galleryGarmentPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassSurface(
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            cornerRadiusForMeniscus = 22.dp,
                            elevation = 4.dp
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoLibrary,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Qalereyadan Şəkil Seç (Personal Archive)",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.primaryText
                            )
                            Text(
                                text = "Telefon yaddaşındakı istənilən geyim şəklini dərhal yükləyin",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryText
                            )
                        }
                    }
                }

                // Option 4: Floating Shopping Widget Toggle (Trendyol / Zara)
                AtelierHairlineCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
                                pendingEnableWidget = true
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(intent)
                            } else {
                                val serviceIntent = Intent(context, FloatingTryOnWidgetService::class.java).apply {
                                    action = if (isWidgetActive) FloatingTryOnWidgetService.ACTION_STOP else FloatingTryOnWidgetService.ACTION_START
                                }
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    context.startForegroundService(serviceIntent)
                                } else {
                                    context.startService(serviceIntent)
                                }
                                isWidgetActive = !isWidgetActive
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassSurface(
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            cornerRadiusForMeniscus = 22.dp,
                            elevation = 4.dp,
                            darkTinted = isWidgetActive
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.ShoppingBag,
                                    contentDescription = null,
                                    tint = if (isWidgetActive) Color(0xFFFFD5E2) else Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Üzən Try-On Düyməsi (Trendyol)",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.primaryText
                            )
                            Text(
                                text = if (isWidgetActive) "Aktivdir • Trendyol-da geyimin şəklini çəkib bu düyməyə toxunun" else "Trendyol-da geyimləri tez sınaqdan keçirmək üçün aktiv et",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Fullscreen Pinch-to-Zoom Lightbox Dialog
    if (showFullscreenViewer) {
        val viewerUrl = if (hasTryOnResult && !uiState.activeTryOnResult?.resultImageUrl.isNullOrBlank()) {
            uiState.activeTryOnResult!!.resultImageUrl!!
        } else {
            "android.resource://${context.packageName}/${if (hasTryOnResult) R.drawable.slide_after else R.drawable.slide_before}"
        }
        AtelierImageViewerDialog(
            imageUrlOrPath = viewerUrl,
            onDismiss = { showFullscreenViewer = false }
        )
    }
}

/**
 * Small Square Slot for Model or Action Card
 */
@Composable
private fun SmallSquareSlotCard(
    title: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    LiquidGlassSurface(
        modifier = Modifier
            .size(76.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        cornerRadiusForMeniscus = 16.dp,
        elevation = 6.dp
    ) {
        content()

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xFF28050E).copy(alpha = 0.85f))
                    )
                )
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

/**
 * Small Square Slot for Garment 1, Garment 2, Garment 3
 */
@Composable
private fun SmallSquareGarmentSlot(
    slotIndex: Int,
    title: String,
    garment: GarmentItem?,
    isSelectedSlot: Boolean,
    onClick: () -> Unit,
    onRemove: (() -> Unit)?
) {
    LiquidGlassSurface(
        modifier = Modifier
            .size(76.dp)
            .then(
                if (isSelectedSlot) Modifier.border(
                    width = 1.8.dp,
                    color = Color(0xFFFFD5E2),
                    shape = RoundedCornerShape(16.dp)
                ) else Modifier
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        cornerRadiusForMeniscus = 16.dp,
        elevation = 6.dp,
        darkTinted = isSelectedSlot
    ) {
        if (garment != null) {
            GarmentEditorialThumbnail(
                garment = garment,
                modifier = Modifier.fillMaxSize()
            )

            // Bottom Label
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xFF28050E).copy(alpha = 0.85f))
                        )
                    )
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            // Remove 'x' button for slot 2 or 3
            if (onRemove != null) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .size(20.dp)
                        .clickable(onClick = onRemove),
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 10.dp,
                    elevation = 2.dp,
                    darkTinted = true
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Sil",
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        } else {
            // Empty '+' slot in Burgundy Liquid Glass
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                LiquidGlassSurface(
                    modifier = Modifier.size(30.dp),
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 15.dp,
                    elevation = 2.dp,
                    darkTinted = true
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = title,
                            tint = Color(0xFFFFD5E2),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = title,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.90f)
                )
            }
        }
    }
}
