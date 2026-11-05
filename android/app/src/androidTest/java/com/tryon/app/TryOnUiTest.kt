package com.tryon.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.tryon.app.domain.model.AppLanguage
import com.tryon.app.localization.TryOnStringsCatalog
import com.tryon.app.ui.TryOnAppRoot
import com.tryon.app.viewmodel.TryOnViewModel
import org.junit.Rule
import org.junit.Test

class TryOnUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun onboardingSkipNavigatesToHomeAndSwitchesLanguagesLive() {
        val viewModel = TryOnViewModel()

        composeTestRule.setContent {
            TryOnAppRoot(viewModel = viewModel)
        }

        // Verify Onboarding screen displays Azerbaijani skip CTA by default
        val azStrings = TryOnStringsCatalog.forLanguage(AppLanguage.AZ)
        composeTestRule.onNodeWithText(azStrings.skip).assertIsDisplayed()
        composeTestRule.onNodeWithText(azStrings.skip).performClick()

        // Verify Home screen dominant CTA is displayed
        composeTestRule.onNodeWithText(azStrings.ctaTrySomethingOn).assertIsDisplayed()

        // Switch live language to English via top pill
        composeTestRule.onNodeWithText("EN").performClick()
        val enStrings = TryOnStringsCatalog.forLanguage(AppLanguage.EN)
        composeTestRule.onNodeWithText(enStrings.ctaTrySomethingOn).assertIsDisplayed()

        // Navigate to Fitting Studio
        composeTestRule.onNodeWithText(enStrings.ctaTrySomethingOn).performClick()
        composeTestRule.onNodeWithText(enStrings.studioHeaderTitle).assertIsDisplayed()
    }
}
