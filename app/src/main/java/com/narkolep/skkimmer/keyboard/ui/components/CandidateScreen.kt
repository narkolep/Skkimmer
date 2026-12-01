package com.narkolep.skkimmer.keyboard.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.R
import com.narkolep.skkimmer.data.Candidate
import com.narkolep.skkimmer.keyboard.ui.theme.LocalKeyboardColors

@Composable
fun CandidateScreen(
    candidates: List<Candidate>,
    keyHeight: Float,
    onCandidateClick: (Int) -> Unit,
    onToggleClick: () -> Unit,
) {
    val colors = LocalKeyboardColors.current

    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
            )

            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
            ) {
                // 候補を描画
                candidates.forEachIndexed { index, candidate ->
                    val annotatedText = buildAnnotatedString {

                        // 候補本体
                        append(candidate.text)

                        // 注釈
                        if (candidate.annotation != null) {
                            withStyle(
                                style = SpanStyle(
                                    color = colors.keyText.copy(alpha = 0.4f),
                                    fontSize = (keyHeight * 0.25f).sp,
                                )
                            ) {
                                append(" ${candidate.annotation}")
                            }
                        }
                    }

                    Text(
                        text = annotatedText,
                        fontWeight = FontWeight.Normal,
                        fontSize = (keyHeight * 0.35f).sp,
                        color = colors.keyText,
                        modifier = Modifier
                            .clip(shape = RoundedCornerShape(8.dp))
                            .clickable { onCandidateClick(index) }
                            .padding(
                                vertical = (keyHeight * 0.15).dp,
                                horizontal = (keyHeight * 0.2).dp
                            )
                            .wrapContentHeight(Alignment.CenterVertically),
                    )
                }
            }

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((keyHeight * 0.8).dp)
            )
        }

        IconButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(horizontal = 8.dp)
                .clip(shape = CircleShape)
                .background(color = colors.keyBackground)
                .border(
                    width = 0.5.dp,
                    color = colors.border,
                    shape = CircleShape
                ),
            onClick = { onToggleClick() },
        ) {
            Icon(
                painter = painterResource(id = R.drawable.lucide_ic_chevron_up),
                contentDescription = "Toggle candidate screen",
                tint = colors.keyText,
            )
        }
    }
}