package com.fabulouslife.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val Cream = Color(0xFFFAF8F3)
private val Ink = Color(0xFF242321)
private val Purple = Color(0xFF7868B5)
private val Peach = Color(0xFFE9B99E)
private val Sage = Color(0xFF91A98B)
private val Muted = Color(0xFF89847E)

private val LightColors = lightColorScheme(
    primary = Purple,
    onPrimary = Color.White,
    secondary = Peach,
    onSecondary = Ink,
    tertiary = Sage,
    background = Cream,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF0ECE6),
    onSurfaceVariant = Muted
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC4B8F1),
    onPrimary = Color(0xFF30245C),
    secondary = Color(0xFFF0C7AE),
    tertiary = Color(0xFFB2C9AC),
    background = Color(0xFF17161A),
    onBackground = Color(0xFFF2EEE9),
    surface = Color(0xFF222126),
    onSurface = Color(0xFFF2EEE9),
    surfaceVariant = Color(0xFF343139),
    onSurfaceVariant = Color(0xFFC0B9B2)
)

@Composable
fun FabulousTheme(themeMode: String = "system", content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }
    val context = LocalContext.current
    val colors = if (themeMode == "dynamic" && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (dark) androidx.compose.material3.dynamicDarkColorScheme(context) else androidx.compose.material3.dynamicLightColorScheme(context)
    } else if (dark) DarkColors else LightColors

    MaterialTheme(colorScheme = colors, typography = androidx.compose.material3.Typography(), content = content)
}
