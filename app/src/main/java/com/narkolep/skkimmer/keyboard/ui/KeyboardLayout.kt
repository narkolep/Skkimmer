package com.narkolep.skkimmer.keyboard.ui

import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.composables.icons.lucide.R
import com.narkolep.skkimmer.keyboard.ui.layouts.FlickKanaMap.flickLayout
import com.narkolep.skkimmer.keyboard.ui.components.CandidateBar
import com.narkolep.skkimmer.keyboard.ui.components.SkkKey
import com.narkolep.skkimmer.data.EmojiManager
import com.narkolep.skkimmer.keyboard.ui.components.EmojiPicker
import com.narkolep.skkimmer.dataStore
import com.narkolep.skkimmer.KEYBOARD_HEIGHT_KEY
import com.narkolep.skkimmer.KEYBOARD_HEIGHT_LANDSCAPE_KEY
import com.narkolep.skkimmer.KEYBOARD_BOTTOM_PADDING_KEY
import com.narkolep.skkimmer.KEYBOARD_PADDING_KEY
import com.narkolep.skkimmer.keyboard.InputMode
import com.narkolep.skkimmer.keyboard.KeyboardAction
import com.narkolep.skkimmer.keyboard.ShiftState
import com.narkolep.skkimmer.keyboard.SkkMode
import com.narkolep.skkimmer.keyboard.KeyboardState
import com.narkolep.skkimmer.keyboard.KeyboardType
import com.narkolep.skkimmer.keyboard.ui.layouts.QwertyMap.qwertyKeyLayout
import com.narkolep.skkimmer.keyboard.ui.layouts.QwertyMap.numericQwertyKeyLayout
import com.narkolep.skkimmer.keyboard.ui.layouts.NumericMap.numericLayout
import com.narkolep.skkimmer.keyboard.ui.components.FlickKey
import com.composables.icons.lucide.R.drawable.lucide_ic_space
import com.composables.icons.lucide.R.drawable.lucide_ic_square_asterisk
import com.composables.icons.lucide.R.drawable.lucide_ic_square_dashed
import com.composables.icons.lucide.R.drawable.lucide_ic_square_library
import com.narkolep.skkimmer.keyboard.getOutputString
import com.narkolep.skkimmer.keyboard.isNumber
import com.narkolep.skkimmer.keyboard.mappings.KanaMap
import com.narkolep.skkimmer.keyboard.ui.components.CandidateScreen
import com.narkolep.skkimmer.keyboard.ui.components.rememberFeedback
import com.narkolep.skkimmer.keyboard.ui.theme.LocalKeyboardColors

@Composable
fun KeyboardLayout(
    uiState: KeyboardState,
    categories: List<EmojiManager.Category>,
    onKeyClick: (String) -> Unit,
    onActionClick: (KeyboardAction) -> Unit
) {
    val context = LocalContext.current
    val performFeedback = rememberFeedback()

    /* 端末の向きを取得 */
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val portraitHeight by remember(context) {
        context.dataStore.data.map { preferences ->
            preferences[KEYBOARD_HEIGHT_KEY] ?: 54f
        }.distinctUntilChanged()
    }.collectAsState(initial = 54f)

    val landscapeHeight by remember(context) {
        context.dataStore.data.map { preferences ->
            preferences[KEYBOARD_HEIGHT_LANDSCAPE_KEY] ?: 44f
        }.distinctUntilChanged()
    }.collectAsState(initial = 44f)

    val sidePadding by remember(context) {
        context.dataStore.data.map { preferences ->
            preferences[KEYBOARD_PADDING_KEY] ?: 0f
        }.distinctUntilChanged()
    }.collectAsState(initial = 0f)

    val bottomPadding by remember(context) {
        context.dataStore.data.map { preferences ->
            preferences[KEYBOARD_BOTTOM_PADDING_KEY] ?: 51f
        }.distinctUntilChanged()
    }.collectAsState(initial = 51f)

    val keyboardHeight = if (isLandscape) landscapeHeight else portraitHeight
    val colors = LocalKeyboardColors.current
    val isShifted = uiState.shiftState != ShiftState.LOWERCASE

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height((keyboardHeight * 4.8f + bottomPadding).dp)
            .background(colors.background) // キーボード全体の背景色
            .padding(
                start = sidePadding.dp,
                end = sidePadding.dp,
                bottom = bottomPadding.dp,
            )
    ) {
        /* 絵文字入力画面 */
        if (uiState.keyboardType == KeyboardType.EMOJI) {
            EmojiPicker(
                textColor = colors.keyText,
                actionColor = colors.specialKeyBackground,
                actionTextColor = colors.specialKeyText,
                categories = categories,
                onBackToKeyboard = { onActionClick(KeyboardAction.ToggleKeyboard) },
                onEmojiSelected = { emoji -> onKeyClick(emoji) }
            )
            return
        }

        /* 候補一覧画面 */
        if (uiState.keyboardType == KeyboardType.CANDIDATE) {
            CandidateScreen(
                candidates = uiState.candidates,
                keyHeight = keyboardHeight,
                onCandidateClick = { index ->
                    onActionClick(KeyboardAction.CandidateIndex(index))
                    onActionClick(KeyboardAction.ToggleCandidate)
                },
                onToggleClick = { onActionClick(KeyboardAction.ToggleCandidate) },
            )
            return
        }

        /* キーボード */
        Column(modifier = Modifier.padding(horizontal = 3.dp)) {
            /* 候補/数字バー */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((keyboardHeight * 0.8f).dp)
            ) {
                if (!uiState.isFlick && uiState.candidates.isEmpty() && uiState.keyboardType != KeyboardType.NUMERIC) {
                    Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                        numericQwertyKeyLayout.forEach { config ->
                            SkkKey(
                                mainText = config.main,
                                modifier = Modifier.weight(1f),
                                keyColor = Color.Transparent,
                                textColor = colors.keyText.copy(alpha = 0.8f),
                                keyboardHeight = keyboardHeight,
                                onClick = { onKeyClick(config.main) },
                                onFeedback = performFeedback,
                            )
                        }
                    }
                } else if (uiState.candidates.isNotEmpty()) {
                    CandidateBar(
                        candidates = uiState.candidates,
                        selectedIndex = uiState.selectedIndex,
                        keyHeight = keyboardHeight,
                        onCandidateClick = { index -> onActionClick(KeyboardAction.CandidateIndex(index)) },
                        onToggleClick = { onActionClick(KeyboardAction.ToggleCandidate) },
                    )
                }
            }

            /* テンキー */
            if (uiState.keyboardType == KeyboardType.NUMERIC) {
                numericLayout.forEach { rowKeys ->
                    Row(modifier = Modifier.fillMaxWidth().height(keyboardHeight.dp)) {
                        rowKeys.forEach { config ->
                            if (config.action != null) {
                                val keyColor = when (config.action) {
                                    KeyboardAction.Shift -> if (isShifted) colors.specialKeyBackground else Color.Transparent
                                    KeyboardAction.ToggleWidth -> if (uiState.inputMode == InputMode.FULL_ASCII) colors.specialKeyBackground else Color.Transparent
                                    KeyboardAction.Enter -> colors.specialKeyBackground
                                    else -> Color.Transparent
                                }

                                SkkKey(
                                    mainText = config.label,
                                    modifier = Modifier.weight(1f),
                                    keyColor = keyColor,
                                    textColor = if (keyColor == colors.specialKeyBackground) colors.specialKeyText else colors.keyText,
                                    iconResId = config.iconResId,
                                    keyboardHeight = keyboardHeight,
                                    cornerShape = if (config.action == KeyboardAction.Enter) (keyboardHeight*0.5).dp else 8.dp,
                                    keyRepeat = config.keyRepeat,
                                    onClick = { onActionClick(config.action) },
                                    onFeedback = performFeedback,
                                )
                            } else {
                                FlickKey(
                                    modifier = Modifier.weight(1f),
                                    config = config,
                                    keyColor = colors.keyBackground,
                                    textColor = colors.keyText,
                                    borderColor = colors.border,
                                    isNumberKeyboard = config.label.isNumber(),
                                    onInput = { text ->
                                        onKeyClick(text)
                                    },
                                    onFeedback = performFeedback,
                                )
                            }
                        }
                    }
                }
                return
            }

            /* フリックキーボード */
            if (uiState.isFlick) {
                flickLayout.forEach { rowKeys ->
                    Row(modifier = Modifier.fillMaxWidth().height(keyboardHeight.dp)) {
                        rowKeys.forEach { config ->
                            if (config.action != null) {
                                val keyColor = when (config.action) {
                                    KeyboardAction.Ctrl -> if (uiState.isCtrlPressed) colors.specialKeyBackground else Color.Transparent
                                    KeyboardAction.Shift -> if (isShifted) colors.specialKeyBackground else Color.Transparent
                                    KeyboardAction.Enter -> colors.specialKeyBackground
                                    KeyboardAction.Dakuten -> colors.keyBackground
                                    else -> Color.Transparent
                                }

                                val actionIcon = when (config.action) {
                                    KeyboardAction.Space -> {
                                        when (uiState.currentSkkState.skkMode) {
                                            SkkMode.MIDASHI -> lucide_ic_square_dashed
                                            SkkMode.OKURIGANA -> lucide_ic_square_asterisk
                                            SkkMode.HENKAN -> lucide_ic_square_library
                                            else -> lucide_ic_space
                                        }
                                    }
                                    KeyboardAction.Shift -> {
                                        when (uiState.shiftState) {
                                            ShiftState.LOWERCASE -> R.drawable.lucide_ic_arrow_up
                                            ShiftState.SHIFTED -> R.drawable.lucide_ic_arrow_up_from_dot
                                            ShiftState.CAPS_LOCK -> R.drawable.lucide_ic_arrow_up_from_line
                                        }
                                    }
                                    KeyboardAction.Ctrl -> {
                                        if (uiState.isCtrlPressed) R.drawable.lucide_ic_circle_dot
                                        else R.drawable.lucide_ic_circle
                                    }
                                    else -> config.iconResId
                                }

                                SkkKey(
                                    mainText = config.label,
                                    modifier = Modifier.weight(1f),
                                    keyColor = keyColor,
                                    textColor = if (keyColor == colors.specialKeyBackground) colors.specialKeyText else colors.keyText,
                                    borderColor = if (config.action == KeyboardAction.Dakuten) colors.border else Color.Transparent,
                                    iconResId = actionIcon,
                                    keyboardHeight = keyboardHeight,
                                    cornerShape = if (config.action == KeyboardAction.Enter) (keyboardHeight*0.5).dp else 8.dp,
                                    keyRepeat = config.keyRepeat,
                                    onClick = { onActionClick(config.action) },
                                    onFeedback = performFeedback,
                                )
                            } else {
                                fun convert(value: String): String {
                                    val key = config.consonant + value

                                    return KanaMap.romajiToKana[key]?.let {
                                        getOutputString(it, uiState.inputMode)
                                    } ?: value
                                }
                                val displayText = config.flickPosition.map(::convert)

                                FlickKey(
                                    modifier = Modifier.weight(1f),
                                    config = config,
                                    displayText = displayText,
                                    keyColor = if (config.label == "Q") Color.Transparent else colors.keyBackground,
                                    textColor = colors.keyText,
                                    borderColor = if (config.label == "Q") Color.Transparent else colors.border,
                                    iconResId = config.iconResId,
                                    onInput = { text ->
                                        onKeyClick(text)
                                    },
                                    onFeedback = performFeedback,
                                )
                            }
                        }
                    }
                }
                return
            }

            /* qwerty キーボード */
            qwertyKeyLayout.forEach { rowKeys ->
                Row(modifier = Modifier.fillMaxWidth().height(keyboardHeight.dp)) {
                    rowKeys.forEach { config ->
                        if (config.action != null) {
                            val mainText = if (config.action == KeyboardAction.Space) {
                                val dictKey = if (uiState.isRegistering) "辞書登録 / " else ""
                                when (uiState.inputMode) {
                                    InputMode.HALF_ASCII -> "半角英数"
                                    InputMode.FULL_ASCII -> "全角英数"
                                    InputMode.HIRAGANA, InputMode.KATAKANA, InputMode.HALF_KATAKANA -> when (uiState.currentSkkState.skkMode) {
                                        SkkMode.NORMAL -> {
                                            dictKey + when (uiState.inputMode) {
                                                InputMode.KATAKANA -> "カタカナ"
                                                InputMode.HALF_KATAKANA -> "ｶﾀｶﾅ"
                                                else -> "NORMAL"
                                            }
                                        }
                                        SkkMode.MIDASHI -> dictKey + "見出し"
                                        SkkMode.OKURIGANA -> dictKey + "送り仮名"
                                        SkkMode.HENKAN -> dictKey + "変換"
                                        SkkMode.ABBREV -> dictKey + "abbrev"
                                    }
                                }
                            } else config.main

                            val iconResId = if (config.action == KeyboardAction.Shift) {
                                when (uiState.shiftState) {
                                    ShiftState.LOWERCASE -> R.drawable.lucide_ic_arrow_up
                                    ShiftState.SHIFTED -> R.drawable.lucide_ic_arrow_up_from_dot
                                    ShiftState.CAPS_LOCK -> R.drawable.lucide_ic_arrow_up_from_line
                                }
                            } else if (config.action == KeyboardAction.Ctrl) {
                                if (uiState.isCtrlPressed) R.drawable.lucide_ic_circle_dot
                                else R.drawable.lucide_ic_circle
                            } else {
                                config.iconResId
                            }

                            val keyColor = when (config.action) {
                                KeyboardAction.Shift -> if (isShifted) colors.specialKeyBackground else Color.Transparent
                                KeyboardAction.Ctrl -> if (uiState.isCtrlPressed) colors.specialKeyBackground else Color.Transparent
                                KeyboardAction.Space -> colors.keyBackground
                                KeyboardAction.Enter -> colors.specialKeyBackground
                                else -> Color.Transparent
                            }

                            val textColor = if (keyColor == colors.specialKeyBackground) {
                                colors.specialKeyText
                            } else if (config.action == KeyboardAction.Space) {
                                colors.keyText.copy(alpha = 0.6f)
                            } else colors.keyText

                            SkkKey(
                                mainText = mainText,
                                modifier = Modifier.weight(config.weight),
                                iconResId = iconResId,
                                keyColor = keyColor,
                                textColor = textColor,
                                borderColor = if (config.action == KeyboardAction.Space) colors.border else Color.Transparent,
                                keyboardHeight = keyboardHeight,
                                cornerShape = if (config.action == KeyboardAction.Enter) (keyboardHeight*0.5).dp else 8.dp,
                                keyRepeat = config.keyRepeat,
                                onClick = { onActionClick(config.action) },
                                onFeedback = performFeedback,
                            )
                        } else {
                            SkkKey(
                                mainText = if (isShifted) config.main.uppercase() else config.main,
                                flickText = if (isShifted) config.shiftFlick else config.flick,
                                modifier = Modifier.weight(config.weight),
                                keyColor = colors.keyBackground,
                                textColor = colors.keyText,
                                flickColor = colors.flickKeyBackground.copy(alpha = 1.0f),
                                borderColor = colors.border,
                                keyboardHeight = keyboardHeight,
                                spaceLeftRight = config.padding,
                                weight = config.weight,
                                onFlick = { onKeyClick(if (isShifted) config.shiftFlick else config.flick) },
                                onClick = { onKeyClick(config.main) },
                                onFeedback = performFeedback,
                            )
                        }
                    }
                }
            }
        }
    }
}