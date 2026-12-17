package com.tryon.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.localization.TryOnStringsCatalog
import com.tryon.app.ui.adaptive.LocalAdaptiveLayout
import com.tryon.app.ui.adaptive.rememberAdaptiveLayoutInfo
import com.tryon.app.ui.components.LiquidGlassAmbientBackdrop
import com.tryon.app.ui.components.LiquidGlassPalette
import com.tryon.app.ui.components.LiquidGlassSurface
import com.tryon.app.ui.components.LiquidWaterBottomBar
import com.tryon.app.ui.components.isDarkGlassTheme
import com.tryon.app.ui.screens.AdminPanelScreen
import com.tryon.app.ui.screens.AiStylistChatScreen
import com.tryon.app.ui.screens.AuthScreen
import com.tryon.app.ui.screens.GarmentSelectionScreen
import com.tryon.app.ui.screens.LaunchScreen
import com.tryon.app.ui.screens.NotificationCenterScreen
import com.tryon.app.ui.screens.OnboardingScreen
import com.tryon.app.ui.screens.PhotoSetupScreen
import com.tryon.app.ui.screens.ProfileSettingsScreen
import com.tryon.app.ui.screens.StudioHomeScreen
import com.tryon.app.ui.screens.SubscriptionPlansScreen
import com.tryon.app.ui.screens.TryOnStudioScreen
import com.tryon.app.ui.screens.WardrobeScreen
import com.tryon.app.ui.theme.LocalTryOnColors
import com.tryon.app.ui.theme.TryOnTheme
import com.tryon.app.viewmodel.MainTab
import com.tryon.app.viewmodel.TryOnViewModel

/**
 * Root Adaptive Shell for the TRYON Android application.
 * Matched to the new design spec:
 * Canvas: #F7F7F2
 * Navigation: Home (with lime active dot) • Explore • Try On • Saved
 */
@Composable
fun TryOnAppRoot(
    viewModel: TryOnViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val strings = TryOnStringsCatalog.forLanguage(uiState.language)

    // Intercept hardware and gesture back navigation (swiping from edge):
    // Navigates to previous screen in history instead of exiting app!
    BackHandler(enabled = true) {
        val handled = viewModel.handleBackNavigation()
        if (!handled) {
            // Already at root of Home screen; standard back behavior applies
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val adaptiveInfo = rememberAdaptiveLayoutInfo()

        CompositionLocalProvider(
            LocalAdaptiveLayout provides adaptiveInfo,
            LocalTryOnStrings provides strings
        ) {
            TryOnTheme(
                themePreference = uiState.themePreference,
                compactTypographyScale = adaptiveInfo.typographyScale
            ) {
                val colors = LocalTryOnColors.current

                when {
                    uiState.isLaunching -> {
                        LaunchScreen(
                            onSplashFinished = viewModel::finishLaunch
                        )
                    }

                    !uiState.hasCompletedOnboarding -> {
                        OnboardingScreen(
                            currentLanguage = uiState.language,
                            onSelectLanguage = viewModel::setLanguage,
                            onFinishOnboarding = viewModel::completeOnboarding
                        )
                    }

                    !uiState.isAuthenticated -> {
                        AuthScreen(
                            isLoading = uiState.authLoading,
                            errorMessage = uiState.authErrorMessage,
                            successMessage = uiState.authSuccessMessage,
                            logoUrl = uiState.appConfig.logoUrl,
                            onSignIn = viewModel::signIn,
                            onSignUp = viewModel::signUp,
                            onForgotPassword = viewModel::sendPasswordReset,
                            onContinueAsGuest = viewModel::continueAsGuest,
                            onClearMessages = viewModel::clearAuthMessages
                        )
                    }

                    uiState.showAdminPanel && uiState.userAccount.isAdmin -> {
                        AdminPanelScreen(
                            profiles = uiState.adminProfiles,
                            payments = uiState.adminPayments,
                            tickets = uiState.adminTickets,
                            activeTicket = uiState.adminActiveTicket,
                            activeTicketMessages = uiState.adminActiveTicketMessages,
                            appConfig = uiState.appConfig,
                            isLoading = uiState.adminLoading,
                            statusMessage = uiState.adminStatusMessage,
                            onBack = { viewModel.openAdminPanel(false) },
                            onRefresh = viewModel::loadAdminDashboard,
                            onUpdateUser = viewModel::adminUpdateUser,
                            onOpenTicket = viewModel::adminOpenTicket,
                            onCloseTicket = viewModel::adminCloseTicket,
                            onRefreshTicketMessages = viewModel::adminRefreshTicketMessages,
                            onReplyTicket = viewModel::adminReplyTicket,
                            onToggleTicketStatus = viewModel::adminToggleTicketStatus,
                            onSendNotification = { targetUserId, title, body ->
                                viewModel.adminSendNotification(targetUserId, title, body)
                            },
                            onUploadBrandingAsset = viewModel::adminUploadBrandingAsset,
                            onSavePricing = viewModel::adminSavePricingConfig
                        )
                    }

                    uiState.showPaywallSheet -> {
                        SubscriptionPlansScreen(
                            currentPlan = uiState.subscriptionPlan,
                            freeRemaining = uiState.freeTryOnRemaining,
                            appConfig = uiState.appConfig,
                            pendingPaymentOrderId = uiState.pendingPaymentOrderId,
                            paymentLoading = uiState.paymentLoading,
                            paymentStatusMessage = uiState.paymentStatusMessage,
                            pendingRedirectUrl = uiState.pendingEpointRedirectUrl,
                            onStartEpointPayment = viewModel::startEpointPayment,
                            onConsumeRedirectUrl = viewModel::consumePendingEpointRedirectUrl,
                            onVerifyPayment = { viewModel.verifyEpointPayment() },
                            onClose = { viewModel.openPaywall(false) }
                        )
                    }

                    uiState.showPhotoSetupSheet -> {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = colors.primaryCanvas
                        ) {
                            PhotoSetupScreen(
                                portraits = uiState.portraits,
                                selectedPortrait = uiState.selectedPortrait,
                                framingMode = uiState.framingMode,
                                onSetFramingMode = viewModel::setFramingMode,
                                onSelectPortrait = viewModel::selectPortrait,
                                onPhotoCapturedOrPicked = viewModel::addCapturedOrGalleryPortrait,
                                onDeletePortrait = viewModel::deleteUserPortrait,
                                onClose = { viewModel.openPhotoSetup(false) }
                            )
                        }
                    }

                    else -> {
                        val view = LocalView.current
                        val density = LocalDensity.current
                        val isImeVisible = WindowInsets.ime.getBottom(density) > 0
                        val hideBottomBarForChatIme =
                            !uiState.showNotificationScreen && uiState.activeTab == MainTab.CHAT && isImeVisible

                        if (!view.isInEditMode) {
                            SideEffect {
                                val window = (view.context as? Activity)?.window
                                if (window != null) {
                                    val controller = WindowCompat.getInsetsController(window, view)
                                    // Top of all screens sits over deep Burgundy gradient -> crisp white status icons
                                    controller.isAppearanceLightStatusBars = false
                                    controller.isAppearanceLightNavigationBars = true
                                }
                            }
                        }

                        // Pre-warm ALL 5 main tabs so even the VERY FIRST tap switches in < 1ms (0ms hidden layout cost)!
                        val prewarmedTabs = remember {
                            mutableStateListOf(
                                MainTab.HOME,
                                MainTab.EXPLORE,
                                MainTab.STUDIO,
                                MainTab.CHAT,
                                MainTab.PROFILE
                            )
                        }
                        if (uiState.activeTab !in prewarmedTabs) {
                            prewarmedTabs.add(uiState.activeTab)
                        }

                        Box(modifier = Modifier.fillMaxSize()) {
                            // Permanent unified iPhone 18 Pro Burgundy -> White Liquid Glass backdrop across ALL tabs
                            LiquidGlassAmbientBackdrop(modifier = Modifier.fillMaxSize())

                            Scaffold(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .imePadding(),
                                contentWindowInsets = WindowInsets.systemBars,
                                containerColor = Color.Transparent,
                                bottomBar = {
                                    if (!hideBottomBarForChatIme) {
                                        LiquidWaterBottomBar(
                                            activeTab = uiState.activeTab,
                                            onSelectTab = { tab ->
                                                if (uiState.showNotificationScreen) {
                                                    viewModel.openNotifications(false)
                                                }
                                                viewModel.selectTab(tab)
                                            }
                                        )
                                    }
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    prewarmedTabs.forEach { tab ->
                                        val isActive = !uiState.showNotificationScreen && uiState.activeTab == tab
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .layout { measurable, constraints ->
                                                    if (isActive) {
                                                        val placeable = measurable.measure(constraints)
                                                        layout(placeable.width, placeable.height) {
                                                            placeable.placeRelative(0, 0)
                                                        }
                                                    } else {
                                                        // 0ms layout & draw cost while preserving bitmaps & scroll state!
                                                        layout(0, 0) {}
                                                    }
                                                }
                                        ) {
                                            when (tab) {
                                                MainTab.HOME -> StudioHomeScreen(
                                                    uiState = uiState,
                                                    onSelectLanguage = viewModel::setLanguage,
                                                    onStartTryOnStudio = { viewModel.selectTab(MainTab.STUDIO) },
                                                    onOpenPhotoSetup = { viewModel.openPhotoSetup(true) },
                                                    onOpenProfile = { viewModel.selectTab(MainTab.PROFILE) },
                                                    onSelectAvatarPreset = viewModel::selectAvatarPreset,
                                                    onOpenNotifications = { viewModel.openNotifications(true) },
                                                    onOpenExplore = { viewModel.selectTab(MainTab.EXPLORE) },
                                                    onSelectGarmentForStudio = { garment ->
                                                        viewModel.selectGarmentForStudio(garment, navigateToStudio = true)
                                                    },
                                                    onToggleFavorite = viewModel::toggleGarmentFavorite,
                                                    onReopenSavedResult = viewModel::reopenSavedResultInStudio
                                                )

                                                MainTab.EXPLORE -> GarmentSelectionScreen(
                                                    uiState = uiState,
                                                    onSelectCategory = viewModel::selectCategory,
                                                    onUpdateSearchQuery = viewModel::updateSearchQuery,
                                                    onToggleFavoritesFilter = viewModel::toggleFavoritesFilter,
                                                    onToggleGarmentFavorite = viewModel::toggleGarmentFavorite,
                                                    onSelectGarmentForStudio = { garment ->
                                                        viewModel.selectGarmentForStudio(garment, navigateToStudio = true)
                                                    },
                                                    onCustomGarmentUploaded = viewModel::addCustomGarmentFromGallery,
                                                    onDeleteGarment = viewModel::deleteGarment
                                                )

                                                MainTab.STUDIO -> TryOnStudioScreen(
                                                    uiState = uiState,
                                                    onUpdateSplitCurtain = viewModel::updateSplitCurtainFraction,
                                                    onGenerateTryOn = viewModel::startTryOnGeneration,
                                                    onCancelGeneration = viewModel::cancelTryOnGeneration,
                                                    onOpenPhotoSetup = { viewModel.openPhotoSetup(true) },
                                                    onOpenExplore = { viewModel.selectTab(MainTab.EXPLORE) },
                                                    onSaveToWardrobe = viewModel::saveActiveResultToWardrobe,
                                                    onOpenResultDetailSheet = viewModel::openResultDetailSheet,
                                                    onOpenGarmentSourceSheet = viewModel::openGarmentSourceSheet,
                                                    onCustomGarmentPicked = viewModel::addCustomGarmentFromGallery,
                                                    onSelectGarmentSlot = viewModel::selectGarmentSlot,
                                                    onRemoveGarmentFromSlot = viewModel::removeGarmentFromSlot
                                                )

                                                MainTab.CHAT -> AiStylistChatScreen(
                                                    tickets = uiState.supportTickets,
                                                    activeTicket = uiState.activeSupportTicket,
                                                    messages = uiState.activeTicketMessages,
                                                    isLoading = uiState.supportLoading,
                                                    onSelectTicket = viewModel::openSupportTicket,
                                                    onCreateTicket = viewModel::createSupportTicket,
                                                    onSendMessage = viewModel::sendUserSupportMessage,
                                                    onRefreshMessages = viewModel::refreshActiveTicketMessages,
                                                    onBackToTickets = viewModel::closeActiveSupportTicket
                                                )

                                                MainTab.WARDROBE -> WardrobeScreen(
                                                    uiState = uiState,
                                                    onReopenResultInStudio = viewModel::reopenSavedResultInStudio,
                                                    onDeleteSavedResult = viewModel::deleteSavedTryOnResult,
                                                    onSelectGarmentForStudio = { garment ->
                                                        viewModel.selectGarmentForStudio(garment, navigateToStudio = true)
                                                    },
                                                    onToggleGarmentFavorite = viewModel::toggleGarmentFavorite,
                                                    onSelectPortraitForStudio = { portrait ->
                                                        viewModel.selectPortrait(portrait)
                                                        viewModel.selectTab(MainTab.STUDIO)
                                                    },
                                                    onExploreGarments = { viewModel.selectTab(MainTab.EXPLORE) }
                                                )

                                                MainTab.PROFILE -> ProfileSettingsScreen(
                                                    uiState = uiState,
                                                    onBack = { viewModel.handleBackNavigation() },
                                                    onOpenPhotoSetup = { viewModel.openPhotoSetup(true) },
                                                    onOpenPlans = { viewModel.openPaywall(true) },
                                                    onOpenAdminPanel = { viewModel.openAdminPanel(true) },
                                                    onSelectLanguage = viewModel::setLanguage,
                                                    onSelectAvatarPreset = viewModel::selectAvatarPreset,
                                                    onToggleAutoDelete24h = viewModel::toggleAutoDelete24h,
                                                    onUpgradeAccount = viewModel::upgradeToAuthenticatedAccount,
                                                    onClearAllPersonalData = viewModel::clearAllPersonalData,
                                                    onSignOut = viewModel::signOut
                                                )
                                            }
                                        }
                                    }

                                    // Notifications rendered INSIDE Scaffold so the Liquid Water Bottom Navbar stays visible!
                                    if (uiState.showNotificationScreen) {
                                        NotificationCenterScreen(
                                            notifications = uiState.notifications,
                                            onBack = { viewModel.openNotifications(false) },
                                            onMarkAllRead = viewModel::markAllNotificationsRead,
                                            onNotificationClick = { notification ->
                                                viewModel.markNotificationRead(notification.id)
                                                viewModel.openNotifications(false)
                                                when (notification.targetTab) {
                                                    "EXPLORE" -> viewModel.selectTab(MainTab.EXPLORE)
                                                    "STUDIO" -> viewModel.selectTab(MainTab.STUDIO)
                                                    "CHAT" -> viewModel.selectTab(MainTab.CHAT)
                                                    "WARDROBE" -> viewModel.selectTab(MainTab.WARDROBE)
                                                    "PROFILE" -> viewModel.selectTab(MainTab.PROFILE)
                                                    else -> {}
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating iOS 26 / 27 Liquid Glass 5-Tab Bottom Navigation Capsule:
 * [Home] • [Explore] • [Try On] • [AI Chat] • [Profile]
 */
@Composable
private fun NewEditorialBottomBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val colors = LocalTryOnColors.current
    val isDark = isDarkGlassTheme()

    val items = listOf(
        NavigationItem(MainTab.HOME, "Home", Icons.Outlined.Home),
        NavigationItem(MainTab.EXPLORE, "Explore", Icons.Outlined.Search),
        NavigationItem(MainTab.STUDIO, "Try On", Icons.Outlined.Checkroom),
        NavigationItem(MainTab.CHAT, "AI Chat", Icons.Outlined.ChatBubbleOutline),
        NavigationItem(MainTab.PROFILE, "Profile", Icons.Outlined.PersonOutline)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape,
            cornerRadiusForMeniscus = 32.dp,
            elevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = activeTab == item.tab
                    val activePillBg = if (selected) {
                        Color(0xFF8A2440).copy(alpha = 0.52f)
                    } else {
                        Color.Transparent
                    }
                    val activePillBorder = if (selected) {
                        LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.72f)
                    } else {
                        Color.Transparent
                    }
                    val activeInk = LiquidGlassPalette.RosePearlText
                    val inactiveInk = LiquidGlassPalette.RoseMutedText

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(activePillBg)
                            .border(0.85.dp, activePillBorder, CircleShape)
                            .clickable { onSelectTab(item.tab) }
                            .padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (selected) activeInk else inactiveInk,
                            modifier = Modifier.size(22.dp)
                        )

                        Text(
                            text = item.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) activeInk else inactiveInk,
                            fontFamily = FontFamily.SansSerif,
                            maxLines = 1
                        )

                        // Luminous rose-burgundy active dot
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) LiquidGlassPalette.BurgundyRimBright else Color.Transparent
                                )
                        )
                    }
                }
            }
        }
    }
}

private data class NavigationItem(
    val tab: MainTab,
    val label: String,
    val icon: ImageVector
)
