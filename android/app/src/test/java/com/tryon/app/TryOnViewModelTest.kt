package com.tryon.app

import com.tryon.app.domain.model.AppLanguage
import com.tryon.app.domain.model.GarmentCategory
import com.tryon.app.domain.model.ThemePreference
import com.tryon.app.localization.TryOnStringsCatalog
import com.tryon.app.viewmodel.MainTab
import com.tryon.app.viewmodel.TryOnViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TryOnViewModelTest {

    @Test
    fun `all 4 languages provide complete non-empty localized strings`() {
        AppLanguage.entries.forEach { lang ->
            val strings = TryOnStringsCatalog.forLanguage(lang)
            assertEquals(lang, strings.language)
            assertTrue(strings.brandTitle.isNotBlank())
            assertTrue(strings.ctaTrySomethingOn.isNotBlank())
            assertTrue(strings.generateTryOnCta.isNotBlank())
            assertTrue(strings.visualPreviewDisclaimer.isNotBlank())
            GarmentCategory.entries.forEach { category ->
                assertTrue(strings.categoryLabel(category).isNotBlank())
            }
        }
    }

    @Test
    fun `language and theme switching updates uiState immediately`() {
        val viewModel = TryOnViewModel()
        viewModel.setLanguage(AppLanguage.TR)
        assertEquals(AppLanguage.TR, viewModel.uiState.value.language)

        viewModel.setLanguage(AppLanguage.RU)
        assertEquals(AppLanguage.RU, viewModel.uiState.value.language)

        viewModel.setThemePreference(ThemePreference.DARK)
        assertEquals(ThemePreference.DARK, viewModel.uiState.value.themePreference)
    }

    @Test
    fun `garment filtering by category and search query works across locales`() {
        val viewModel = TryOnViewModel()
        viewModel.selectCategory(GarmentCategory.JACKETS)
        val jackets = viewModel.uiState.value.filteredGarments
        assertTrue(jackets.isNotEmpty())
        assertTrue(jackets.all { it.category == GarmentCategory.JACKETS })

        viewModel.selectCategory(GarmentCategory.ALL)
        viewModel.setLanguage(AppLanguage.AZ)
        viewModel.updateSearchQuery("Kaşmir")
        val cashmereMatches = viewModel.uiState.value.filteredGarments
        assertTrue(cashmereMatches.isNotEmpty())
    }

    @Test
    fun `split curtain fraction is safely clamped within bounds`() {
        val viewModel = TryOnViewModel()
        viewModel.updateSplitCurtainFraction(1.4f)
        assertEquals(0.95f, viewModel.uiState.value.splitCurtainFraction, 0.001f)

        viewModel.updateSplitCurtainFraction(-0.5f)
        assertEquals(0.05f, viewModel.uiState.value.splitCurtainFraction, 0.001f)
    }

    @Test
    fun `custom garment upload prepends to catalog and navigates to studio`() {
        val viewModel = TryOnViewModel()
        val initialCount = viewModel.uiState.value.garments.size
        viewModel.addCustomGarmentFromGallery("content://media/external/images/media/101")

        val updatedState = viewModel.uiState.value
        assertEquals(initialCount + 1, updatedState.garments.size)
        assertTrue(updatedState.selectedGarment.isCustomUpload)
        assertEquals(MainTab.STUDIO, updatedState.activeTab)
    }

    @Test
    fun `clearAllPersonalData purges saved wardrobe history and resets session`() {
        val viewModel = TryOnViewModel()
        assertNotNull(viewModel.uiState.value.activeTryOnResult)
        assertFalse(viewModel.uiState.value.savedTryOnResults.isEmpty())

        viewModel.clearAllPersonalData("Purged")
        val state = viewModel.uiState.value
        assertTrue(state.savedTryOnResults.isEmpty())
        assertEquals("Purged", state.transientToastMessage)
    }
}
