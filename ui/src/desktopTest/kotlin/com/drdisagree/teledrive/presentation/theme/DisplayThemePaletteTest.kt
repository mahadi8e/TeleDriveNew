package com.drdisagree.teledrive.presentation.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.drdisagree.teledrive.domain.model.AppTheme
import com.drdisagree.teledrive.domain.model.ThemeColor
import com.drdisagree.teledrive.domain.model.ThemeStyle
import com.drdisagree.teledrive.domain.model.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class DisplayThemePaletteTest {
    @Test
    fun presetsUseDistinctSeedsAndPersistExistingPreferenceNames() {
        assertEquals(6, displayThemePalettes.size)
        assertEquals(6, displayThemePalettes.keys.map { it.seedColor }.distinct().size)
        displayThemePalettes.forEach { (color, style) ->
            val original = UserPreferences(theme = AppTheme.LIGHT, autoBackupEnabled = true)
            val selected = original.withDisplayPalette(color)
            assertEquals(color, ThemeColor.valueOf(selected.themeColor!!.name))
            assertEquals(style, ThemeStyle.valueOf(selected.themeStyle.name))
            assertTrue(selected.autoBackupEnabled)
            if (color != ThemeColor.AMOLED_BLACK) assertEquals(AppTheme.LIGHT, selected.theme)
        }
    }

    @Test
    fun blackPresetMatchesReferenceAndKeepsTextReadable() {
        val selected = UserPreferences(theme = AppTheme.LIGHT, pureBlack = true)
            .withDisplayPalette(ThemeColor.AMOLED_BLACK)
        assertEquals(AppTheme.DARK, selected.theme)
        assertEquals(false, selected.pureBlack)
        val scheme = darkColorScheme().withReferenceBlack(selected.themeColor, true)
        assertEquals(Color.Black, scheme.background)
        assertEquals(Color(0xFF191919), scheme.surfaceContainer)
        assertEquals(Color(0xFF1F1F1F), scheme.surfaceContainerHighest)
        fun contrast(a: Color, b: Color): Float {
            val light = maxOf(a.luminance(), b.luminance())
            val dark = minOf(a.luminance(), b.luminance())
            return (light + 0.05f) / (dark + 0.05f)
        }
        assertTrue(contrast(scheme.onSurface, scheme.surfaceContainer) >= 4.5f)
        assertTrue(contrast(scheme.onSurfaceVariant, scheme.surfaceContainer) >= 4.5f)
        assertTrue(contrast(scheme.onSecondaryContainer, scheme.secondaryContainer) >= 4.5f)
        assertTrue(contrast(scheme.primary, scheme.surfaceContainerHighest) >= 3f)
    }

    @Test
    fun ordinaryPalettesAndLightModeRetainTheirGeneratedScheme() {
        val light = lightColorScheme()
        val dark = darkColorScheme()
        assertSame(light, light.withReferenceBlack(ThemeColor.AMOLED_BLACK, false))
        assertSame(dark, dark.withReferenceBlack(ThemeColor.OCEAN, true))
    }
}
