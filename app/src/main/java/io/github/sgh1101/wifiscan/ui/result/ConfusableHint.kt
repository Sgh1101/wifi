package io.github.sgh1101.wifiscan.ui.result

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.core.Confusables
import io.github.sgh1101.wifiscan.ui.theme.PasswordTextStyle

@StringRes
private fun charName(c: Char): Int? = when (c) {
    '0' -> R.string.char_zero
    'O' -> R.string.char_upper_o
    'o' -> R.string.char_lower_o
    '1' -> R.string.char_one
    'l' -> R.string.char_lower_l
    'I' -> R.string.char_upper_i
    else -> null
}

/**
 * 비밀번호에 0/O, 1/l/I 처럼 헷갈리는 글자가 있으면 주황색으로 알려줘요.
 * 비밀번호를 보이게 하면 글자별로 보여주고, 주황 글자를 탭하면 비슷한 글자로 바꿔요.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConfusableHint(
    password: String,
    revealed: Boolean,
    onReveal: () -> Unit,
    onPasswordChange: (String) -> Unit,
) {
    val confusable = Confusables.indicesIn(password).toSet()
    if (confusable.isEmpty()) return
    val colors = MaterialTheme.colorScheme

    Spacer(Modifier.height(8.dp))
    Surface(
        onClick = { if (!revealed) onReveal() },
        enabled = !revealed,
        shape = RoundedCornerShape(16.dp),
        color = colors.tertiaryContainer,
        contentColor = colors.onTertiaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_warning),
                    contentDescription = null,
                    tint = colors.tertiary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.confusable_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(if (revealed) R.string.confusable_tap else R.string.confusable_reveal),
                style = MaterialTheme.typography.bodySmall,
            )
            if (revealed) {
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    password.forEachIndexed { index, c ->
                        CharTile(
                            char = c,
                            highlighted = index in confusable,
                            onClick = { onPasswordChange(Confusables.cycleAt(password, index)) },
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                val legend = password.filter { Confusables.isConfusable(it) }.toSet().sorted()
                    .mapNotNull { c -> charName(c)?.let { id -> "$c ${stringResource(id)}" } }
                Text(
                    text = legend.joinToString("  ·  "),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun CharTile(char: Char, highlighted: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val label = if (char == ' ') "␣" else char.toString()
    if (highlighted) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(8.dp),
            color = colors.surface,
            contentColor = colors.onSurface,
            border = BorderStroke(2.dp, colors.tertiary),
        ) {
            TileText(label, Modifier.padding(horizontal = 6.dp, vertical = 4.dp))
        }
    } else {
        Box(Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
            TileText(label, Modifier, color = colors.onTertiaryContainer.copy(alpha = 0.75f))
        }
    }
}

@Composable
private fun TileText(text: String, modifier: Modifier, color: Color = Color.Unspecified) {
    Text(
        text = text,
        style = PasswordTextStyle.copy(fontSize = 20.sp, letterSpacing = 0.sp),
        color = color,
        modifier = modifier,
    )
}
