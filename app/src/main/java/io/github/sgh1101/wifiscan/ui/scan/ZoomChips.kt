package io.github.sgh1101.wifiscan.ui.scan

import androidx.camera.core.ZoomState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.sgh1101.wifiscan.ui.theme.Blue
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** 확대 버튼에 놓을 배율 후보 (이 폰이 지원하는 범위 안의 것만 보여요) */
private val ZoomPresets = listOf(1f, 2f, 3f, 5f)

private class ZoomItem(val ratio: Float, val selected: Boolean)

/**
 * 확대 버튼: 1x · 2x · 3x … 를 탭하면 그 배율로 바뀌어요.
 * 두 손가락으로 확대해서 후보 사이(예: 2.4x)에 있으면 지금 배율도 함께 보여줘요.
 */
@Composable
fun ZoomChips(zoom: ZoomState, onZoom: (Float) -> Unit, modifier: Modifier = Modifier) {
    val presets = ZoomPresets.filter { it >= zoom.minZoomRatio - 0.01f && it <= zoom.maxZoomRatio + 0.01f }
    if (presets.size < 2) return

    val current = zoom.zoomRatio
    val atPreset = presets.any { abs(it - current) < 0.05f }
    val items = buildList {
        presets.forEach { add(ZoomItem(it, selected = abs(it - current) < 0.05f)) }
        if (!atPreset) add(ZoomItem(current, selected = true))
    }.sortedBy { it.ratio }

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.4f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            ZoomChip(label = formatZoom(item.ratio), selected = item.selected, onClick = { onZoom(item.ratio) })
        }
    }
}

@Composable
private fun ZoomChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(36.dp)
            .widthIn(min = 44.dp)
            .clip(CircleShape)
            .background(if (selected) Color.White else Color.Transparent)
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Blue else Color.White,
        )
    }
}

private fun formatZoom(ratio: Float): String =
    if (abs(ratio - ratio.roundToInt()) < 0.05f) {
        "${ratio.roundToInt()}x"
    } else {
        String.format(Locale.US, "%.1fx", ratio)
    }
