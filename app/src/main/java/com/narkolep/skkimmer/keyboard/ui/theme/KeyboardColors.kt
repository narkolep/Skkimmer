package com.narkolep.skkimmer.keyboard.ui.theme

import androidx.compose.ui.graphics.Color
import com.narkolep.skkimmer.ThemeKey

data class KeyboardColors(
    val background: Color,
    val keyBackground: Color,
    val keyText: Color,
    val flickKeyBackground: Color,
    val specialKeyBackground: Color,
    val specialKeyText: Color,
    val border: Color = keyBackground,
)

fun keyboardColors(selectedColor: HSVColor, currentTheme: ThemeKey): KeyboardColors {
    return when (currentTheme) {
        ThemeKey.DARK -> {
            val backgroundHSV: HSVColor = selectedColor.copy(
                saturation = selectedColor.saturation.times(0.25f),
                value = 0.12f,
            )
            val keyBackgroundHSV: HSVColor = selectedColor.copy(
                hue = (((selectedColor.hue + 15f) % 360f) + 360f) % 360f,
                saturation = selectedColor.saturation.times(0.35f),
                value = 0.22f,
            )
            val keyTextHSV: HSVColor = selectedColor.copy(
                saturation = (selectedColor.saturation * 0.1f).coerceIn(0f, 1f),
                value = 0.95f,
                alpha = 1.0f,
            )
            val flickKeyBackgroundHSV: HSVColor = selectedColor.copy(
                hue = (((selectedColor.hue - 15f) % 360f) + 360f) % 360f,
                saturation = selectedColor.saturation.times(0.4f),
                value = 0.32f,
            )
            val specialKeyBackgroundHSV: HSVColor = selectedColor.copy(
                saturation = (0.5f + selectedColor.saturation * 0.4f).coerceIn(0f, 1f),
                value = (0.45f + selectedColor.value * 0.25f).coerceIn(0f, 0.75f),
            )
            val specialKeyTextHSV: HSVColor = selectedColor.copy(
                saturation = 0.05f,
                value = 0.98f,
                alpha = 1.0f,
            )

            KeyboardColors(
                background = backgroundHSV.toColor(),
                keyBackground = keyBackgroundHSV.toColor(),
                keyText = keyTextHSV.toColor(),
                flickKeyBackground = flickKeyBackgroundHSV.toColor(),
                specialKeyBackground = specialKeyBackgroundHSV.toColor(),
                specialKeyText = specialKeyTextHSV.toColor(),
                border = keyBackgroundHSV.toColor(),
            )
        }
        ThemeKey.PURE_BLACK -> {
            val backgroundHSV: HSVColor = selectedColor.copy(
                saturation = 0f,
                value = 0f,
            )
            val keyBackgroundHSV: HSVColor = selectedColor.copy(
                saturation = 0f,
                value = 0f,
            )
            val keyTextHSV: HSVColor = selectedColor.copy(
                saturation = (selectedColor.saturation * 0.1f).coerceIn(0f, 1f),
                value = 0.95f,
                alpha = 1.0f,
            )
            val flickKeyBackgroundHSV: HSVColor = selectedColor.copy(
                hue = (((selectedColor.hue - 15f) % 360f) + 360f) % 360f,
                saturation = selectedColor.saturation.times(0.35f),
                value = 0.20f,
            )
            val specialKeyBackgroundHSV: HSVColor = selectedColor.copy(
                saturation = (0.5f + selectedColor.saturation * 0.4f).coerceIn(0f, 1f),
                value = (0.45f + selectedColor.value * 0.25f).coerceIn(0f, 0.75f),
            )
            val specialKeyTextHSV: HSVColor = selectedColor.copy(
                saturation = 0.05f,
                value = 0.98f,
                alpha = 1.0f,
            )

            KeyboardColors(
                background = backgroundHSV.toColor(),
                keyBackground = keyBackgroundHSV.toColor(),
                keyText = keyTextHSV.toColor(),
                flickKeyBackground = flickKeyBackgroundHSV.toColor(),
                specialKeyBackground = specialKeyBackgroundHSV.toColor(),
                specialKeyText = specialKeyTextHSV.toColor(),
                border = keyTextHSV.toColor().copy(alpha = 0.3f),
            )
        }
        else -> {
            val backgroundHSV: HSVColor = selectedColor.copy(
                saturation = selectedColor.saturation.times(0.15f),
                value = 0.98f,
            )
            val keyBackgroundHSV: HSVColor = selectedColor.copy(
                hue = (((selectedColor.hue + 15f) % 360f) + 360f) % 360f,
                saturation = selectedColor.saturation.times(0.2f),
                value = 0.94f,
            )
            val keyTextHSV: HSVColor = selectedColor.copy(
                saturation = (selectedColor.saturation * 0.1f).coerceIn(0f, 1f),
                value = 0.12f,
                alpha = 1.0f,
            )
            val flickKeyBackgroundHSV: HSVColor = selectedColor.copy(
                hue = (((selectedColor.hue - 15f) % 360f) + 360f) % 360f,
                saturation = selectedColor.saturation.times(0.25f),
                value = 0.84f,
            )
            val specialKeyBackgroundHSV: HSVColor = selectedColor.copy(
                saturation = (0.35f + selectedColor.saturation * 0.4f).coerceIn(0f, 1f),
                value = (0.95f - (1f - selectedColor.value) * 0.1f).coerceIn(0f, 1f),
            )
            val specialKeyTextHSV: HSVColor = selectedColor.copy(
                saturation = 0.05f,
                value = 0.10f,
                alpha = 1.0f,
            )

            KeyboardColors(
                background = backgroundHSV.toColor(),
                keyBackground = keyBackgroundHSV.toColor(),
                keyText = keyTextHSV.toColor(),
                flickKeyBackground = flickKeyBackgroundHSV.toColor(),
                specialKeyBackground = specialKeyBackgroundHSV.toColor(),
                specialKeyText = specialKeyTextHSV.toColor(),
                border = keyBackgroundHSV.toColor(),
            )
        }
    }
}