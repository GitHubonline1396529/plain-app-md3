package com.ismartcoding.plain.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeSchemeTest {
    @Test
    fun fallbackSchemeUsesStockMaterial3Baseline() {
        val light = resolveColorScheme(useDarkTheme = false, amoledDarkTheme = false)
        val baselineLight = lightColorScheme()
        assertEquals(baselineLight.primary, light.primary)
        assertEquals(baselineLight.background, light.background)
        assertEquals(baselineLight.surfaceContainerLow, light.surfaceContainerLow)

        val dark = resolveColorScheme(useDarkTheme = true, amoledDarkTheme = false)
        val baselineDark = darkColorScheme()
        assertEquals(baselineDark.primary, dark.primary)
        assertEquals(baselineDark.background, dark.background)
        assertEquals(baselineDark.surfaceContainerLow, dark.surfaceContainerLow)
    }

    @Test
    fun amoledDarkThemeOnlyOverridesNeutralRampBottoms() {
        val scheme = resolveColorScheme(useDarkTheme = true, amoledDarkTheme = true)
        val baselineDark = darkColorScheme()
        assertEquals(Color.Black, scheme.background)
        assertEquals(Color.Black, scheme.surface)
        assertEquals(Color.Black, scheme.surfaceDim)
        assertEquals(baselineDark.primary, scheme.primary)
        assertEquals(baselineDark.surfaceContainerLow, scheme.surfaceContainerLow)
    }

    @Test
    fun amoledFlagIsIgnoredInLightTheme() {
        val scheme = resolveColorScheme(useDarkTheme = false, amoledDarkTheme = true)
        assertEquals(lightColorScheme().background, scheme.background)
        assertEquals(lightColorScheme().surface, scheme.surface)
    }

    @Test
    fun dynamicSchemeWinsOverBaselineAndStillHonorsAmoled() {
        val dynamicLight = lightColorScheme(primary = Color(0xFF123456), surface = Color(0xFF654321))
        val light = resolveColorScheme(useDarkTheme = false, amoledDarkTheme = false, dynamic = dynamicLight)
        assertEquals(Color(0xFF123456), light.primary)
        assertEquals(Color(0xFF654321), light.surface)

        val dynamicDark = darkColorScheme(primary = Color(0xFFABCDEF), surface = Color(0xFF102030))
        val amoled = resolveColorScheme(useDarkTheme = true, amoledDarkTheme = true, dynamic = dynamicDark)
        assertEquals(Color(0xFFABCDEF), amoled.primary)
        assertEquals(Color.Black, amoled.surface)
    }
}
