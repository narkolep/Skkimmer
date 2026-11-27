package com.narkolep.skkimmer.keyboard.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import com.narkolep.skkimmer.ALPHA_KEY
import com.narkolep.skkimmer.HUE_KEY
import com.narkolep.skkimmer.SATURATION_KEY
import com.narkolep.skkimmer.COLOR_SELECT_KEY
import com.narkolep.skkimmer.THEME_KEY
import com.narkolep.skkimmer.ThemeKey
import com.narkolep.skkimmer.VALUE_KEY
import com.narkolep.skkimmer.dataStore
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

val LocalKeyboardColors = staticCompositionLocalOf {
    /* default */
    KeyboardColors(
        background = Color(0xFF1C1B1F),
        keyBackground = Color(0xFF2B2930),
        keyText = Color(0xFFE6E1E5),
        flickKeyBackground = Color(0xFF4A4458),
        specialKeyBackground = Color(0xFFD0BCFF),
        specialKeyText = Color(0xFF381E72),
        border = Color(0xFF302F36),
    )
}

@Composable
fun KeyboardTheme(
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current

    /* テーマ */
    val currentTheme by remember(context) {
        context.dataStore.data.map { preferences ->
            preferences[THEME_KEY]?.let { enumValueOf<ThemeKey>(it) } ?: ThemeKey.FOLLOW_SYSTEM
        }.distinctUntilChanged()
    }.collectAsState(initial = ThemeKey.FOLLOW_SYSTEM)

    /* 色のカスタマイズ */
    val isCustomTheme by remember(context) {
        context.dataStore.data.map { preferences ->
            preferences[COLOR_SELECT_KEY] ?: false
        }.distinctUntilChanged()
    }.collectAsState(initial = false)

    /* 選択されている色 */
    val currentHsv by remember(context) {
        context.dataStore.data.map { preferences ->
            HSVColor(
                hue = preferences[HUE_KEY] ?: 0f,
                saturation = preferences[SATURATION_KEY] ?: 0f,
                value = preferences[VALUE_KEY] ?: 0f,
                alpha = preferences[ALPHA_KEY] ?: 1f,
            )
        }.distinctUntilChanged()
    }.collectAsState(initial = HSVColor.Default)

    val baseColors = if (isCustomTheme) {
        /* Custom Color */
        keyboardColors(currentHsv, currentTheme)
    } else {
        /* Material Color */
        val isDarkTheme = when (currentTheme) {
            ThemeKey.FOLLOW_SYSTEM -> isSystemInDarkTheme()
            ThemeKey.LIGHT -> false
            ThemeKey.DARK, ThemeKey.PURE_BLACK -> true
        }

        val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (isDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (isDarkTheme) darkColorScheme() else lightColorScheme()
        }

        val isPureBlack = currentTheme == ThemeKey.PURE_BLACK

        KeyboardColors(
            background =
                if (isPureBlack) Color.Black.copy(alpha = currentHsv.alpha)
                else colorScheme.surfaceDim.copy(alpha = currentHsv.alpha),
            keyBackground =
                if (isPureBlack) Color.Transparent
                else colorScheme.surfaceBright.copy(alpha = currentHsv.alpha),
            keyText = colorScheme.onBackground,
            flickKeyBackground = colorScheme.onSecondary.copy(alpha = currentHsv.alpha),
            specialKeyBackground = colorScheme.primary.copy(alpha = currentHsv.alpha),
            specialKeyText = colorScheme.onPrimary,
            border =
                if (isPureBlack) colorScheme.outline.copy(alpha = currentHsv.alpha)
                else colorScheme.surfaceBright.copy(alpha = currentHsv.alpha),
        )
    }

    CompositionLocalProvider(
        LocalKeyboardColors provides baseColors,
        content = content
    )
}