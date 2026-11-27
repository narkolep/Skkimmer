package com.narkolep.skkimmer.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ListItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.narkolep.skkimmer.ThemeKey

// ラジオボタン付きのポップアップ
@Composable
fun ThemeSelectorItem(
    selected: ThemeKey,
    onThemeSelected: (ThemeKey) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    ListItem(
        headlineContent = { Text("テーマの選択") },
        supportingContent = { Text(selected.name) },
        modifier = Modifier.clickable { showDialog = true }
    )

    if (showDialog) {
        var tempSelected by remember { mutableStateOf(selected) }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("テーマの選択") },
            text = {
                Column {
                    ThemeKey.entries.forEach { theme ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    /* タップした時は一時的な状態を更新するだけ（保存はしない） */
                                    tempSelected = theme
                                }
                                .padding(vertical = 0.dp)
                        ) {
                            RadioButton(
                                selected = (theme == tempSelected),
                                onClick = { tempSelected = theme }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = theme.name)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onThemeSelected(tempSelected)
                    showDialog = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDialog = false
                }) {
                    Text("キャンセル")
                }
            }
        )
    }
}