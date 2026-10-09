package io.github.sgh1101.wifiscan.ui.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * 결과 카드의 알약 모양 선택 칩(이름 후보 · 인식된 글자 · 보안 방식)을 한 모양으로 맞춘 거예요.
 * 고르면 파랗게 채워지고, 아니면 테두리만 있어요.
 */
@Composable
fun AppChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(if (selected) colors.primary else colors.surface, label = "chipContainer")
    val content0 by animateColorAsState(if (selected) colors.onPrimary else colors.onSurface, label = "chipContent")
    val border by animateColorAsState(if (selected) colors.primary else colors.outline, label = "chipBorder")

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        color = container,
        contentColor = content0,
        border = BorderStroke(1.dp, border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}
