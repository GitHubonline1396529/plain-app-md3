package com.ismartcoding.plain.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

@Composable
fun AppTheme(
    useDarkTheme: Boolean,
    amoledDarkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dynamic = rememberDynamicColorScheme(useDarkTheme)
    val scheme = resolveColorScheme(useDarkTheme, amoledDarkTheme, dynamic)
    CompositionLocalProvider(
        LocalDarkTheme provides useDarkTheme,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = ContentTypography,
            shapes = Shapes,
            content = content,
        )
    }
}

internal fun resolveColorScheme(
    useDarkTheme: Boolean,
    amoledDarkTheme: Boolean,
    dynamic: ColorScheme? = null,
): ColorScheme {
    val base = dynamic ?: if (useDarkTheme) darkColorScheme() else lightColorScheme()
    // AMOLED keeps a true-black background even when Material You supplies the
    // accents: override only the ramp bottoms, leaving the containers lifted
    // so cards stay visible.
    return if (useDarkTheme && amoledDarkTheme) {
        base.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceDim = Color.Black,
        )
    } else {
        base
    }
}

private val LightSuccess = Color(0xFF2E7D32)
private val DarkSuccess = Color(0xFFA5D6A7)
private val LightOnSuccess = Color(0xFFFFFFFF)
private val DarkOnSuccess = Color(0xFF0B3D16)
private val LightSuccessContainer = Color(0xFFC8E6C9)
private val DarkSuccessContainer = Color(0xFF1B5E20)
private val LightOnSuccessContainer = Color(0xFF0B3D16)
private val DarkOnSuccessContainer = Color(0xFFC8E6C9)
private val LightWarning = Color(0xFF8A4F00)
private val DarkWarning = Color(0xFFFFB95C)
private val LightWarningContainer = Color(0xFFFFDCBE)
private val DarkWarningContainer = Color(0xFF5C3D00)
private val LightOnWarningContainer = Color(0xFF2E1500)
private val DarkOnWarningContainer = Color(0xFFFFDCBE)

// Material 3 has no success or warning roles. Keep only these two semantic
// extensions fixed; every other UI color comes from the active ColorScheme.
val ColorScheme.success: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalDarkTheme.current) DarkSuccess else LightSuccess

val ColorScheme.onSuccess: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalDarkTheme.current) DarkOnSuccess else LightOnSuccess

val ColorScheme.successContainer: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalDarkTheme.current) DarkSuccessContainer else LightSuccessContainer

val ColorScheme.onSuccessContainer: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalDarkTheme.current) DarkOnSuccessContainer else LightOnSuccessContainer

val ColorScheme.warning: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalDarkTheme.current) DarkWarning else LightWarning

val ColorScheme.warningContainer: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalDarkTheme.current) DarkWarningContainer else LightWarningContainer

val ColorScheme.onWarningContainer: Color
    @Composable @ReadOnlyComposable
    get() = if (LocalDarkTheme.current) DarkOnWarningContainer else LightOnWarningContainer

// Content-level scrims used over media thumbnails and camera previews. These are
// intentionally fixed overlay masks rather than theme surface roles.
@Composable
fun ColorScheme.lightMask(): Color = Color.White.copy(alpha = 0.4f)

@Composable
fun ColorScheme.darkMask(alpha: Float = 0.4f): Color = Color.Black.copy(alpha = alpha)
