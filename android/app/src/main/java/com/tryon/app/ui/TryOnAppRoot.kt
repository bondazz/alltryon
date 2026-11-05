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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.tryon.app.ui.screens.AiStylistChatScreen
import com.tryon.app.ui.screens.AuthScreen
import com.tryon.app.ui.screens.GarmentSelectionScreen
import com.tryon.app.ui.screens.LaunchScreen
import com.tryon.app.ui.screens.NotificationCenterScreen
import com.tryon.app.ui.screens.OnboardingScreen
import com.tryon.app.ui.screens.PhotoSetupScreen
import com.tryon.app.ui.screens.ProfileSettingsScreen
import com.tryon.app.ui.screens.StudioHomeScreen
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

                    !uiState.isAuthenticated -> {
                        AuthScreen(
                            isLoading = uiState.authLoading,
                            errorMessage = uiState.authErrorMessage,
                            successMessage = uiState.authSuccessMessage,
                            onSignIn = viewModel::signIn,
                            onSignUp = viewModel::signUp,
                            onForgotPassword = viewModel::sendPasswordReset,
                            onGoogleSignIn = viewModel::signInWithGoogle,
                            onContinueAsGuest = viewModel::continueAsGuest,
                            onClearMessages = viewModel::clearAuthMessages
                        )
                    }

                    !uiState.hasCompletedOnboarding -> {
                        OnboardingScreen(
                            currentLanguage = uiState.language,
                            onSelectLanguage = viewModel::setLanguage,
                            onFinishOnboarding = viewModel::completeOnboarding
                        )
                    }

                    uiState.showNotificationScreen -> {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = colors.primaryCanvas
                        ) {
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
                        Scaffold(
                            modifier = Modifier
                                .fillMaxSize()
                                .imePadding(),
                            contentWindowInsets = WindowInsets.systemBars,
                            containerColor = colors.primaryCanvas, // #F7F7F2
                            bottomBar = {
                                NewEditorialBottomBar(
                                    activeTab = uiState.activeTab,
                                    onSelectTab = viewModel::selectTab
                                )
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (uiState.activeTab) {
                                    MainTab.HOME -> StudioHomeScreen(
                                        uiState = uiState,
                                        onSelectLanguage = viewModel::setLanguage,
                                        onStartTryOnStudio = { viewModel.selectTab(MainTab.STUDIO) },
                                        onOpenPhotoSetup = { viewModel.openPhotoSetup(true) },
                                        onOpenProfile = { viewModel.selectTab(MainTab.PROFILE) },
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
                                        onCustomGarmentUploaded = viewModel::addCustomGarmentFromGallery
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
                                        chatSessions = uiState.chatSessions,
                                        activeSession = uiState.activeChatSession,
                                        garments = uiState.garments,
                                        onSelectSession = viewModel::selectChatSession,
                                        onStartNewSession = viewModel::startNewChatSession,
                                        onSendMessage = viewModel::sendChatMessage,
                                        onBackToSessions = viewModel::closeActiveChatSession,
                                        onSelectGarmentForStudio = { garment ->
                                            viewModel.selectGarmentForStudio(garment, navigateToStudio = true)
                                        }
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
                                        onSelectLanguage = viewModel::setLanguage,
                                        onSelectTheme = viewModel::setThemePreference,
                                        onToggleAutoDelete24h = viewModel::toggleAutoDelete24h,
                                        onToggleAiConsent = viewModel::toggleAiConsent,
                                        onUpgradeAccount = viewModel::upgradeToAuthenticatedAccount,
                                        onClearAllPersonalData = viewModel::clearAllPersonalData,
                                        onSignOut = viewModel::signOut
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

/**
 * 5-Tab Bottom Navigation matching the user's reference:
 * [Home (with lime active dot)] • [Explore] • [Try On] • [AI Chat] • [Saved]
 */
@Composable
private fun NewEditorialBottomBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val colors = LocalTryOnColors.current

    val items = listOf(
        NavigationItem(MainTab.HOME, "Home", Icons.Outlined.Home),
        NavigationItem(MainTab.EXPLORE, "Explore", Icons.Outlined.Search),
        NavigationItem(MainTab.STUDIO, "Try On", Icons.Outlined.Checkroom),
        NavigationItem(MainTab.CHAT, "AI Chat", Icons.Outlined.ChatBubbleOutline),
        NavigationItem(MainTab.PROFILE, "Profile", Icons.Outlined.PersonOutline)
    )

    Surface(
        color = colors.primaryCanvas, // #F7F7F2
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 0.5.dp, color = colors.hairlineBorder.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = activeTab == item.tab

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectTab(item.tab) }
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (selected) colors.primaryText else colors.secondaryText,
                        modifier = Modifier.size(24.dp)
                    )

                    Text(
                        text = item.label,
                        fontSize = 12.sp, // 12pt / 500 Manrope Medium
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) colors.primaryText else colors.secondaryText,
                        fontFamily = FontFamily.SansSerif
                    )

                    // Lime active indicator dot below selected item (5-8% balance rule)
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFD7F17A)) // Lime dot
                        )
                    } else {
                        Box(modifier = Modifier.size(4.dp))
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
