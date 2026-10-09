package io.github.sgh1101.wifiscan.ui.qr

import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.ui.common.PrimaryButton
import io.github.sgh1101.wifiscan.core.QrMatrix
import io.github.sgh1101.wifiscan.core.WifiCredentials
import io.github.sgh1101.wifiscan.core.WifiQr
import io.github.sgh1101.wifiscan.ui.common.SystemBarIcons
import io.github.sgh1101.wifiscan.ui.common.findActivity
import io.github.sgh1101.wifiscan.ui.theme.Navy
import kotlin.math.floor

/**
 * 와이파이 QR 화면. [target]이 null이 아니면 화면 전체를 덮어요.
 * 다른 폰이 잘 읽도록 보여주는 동안 화면을 최대 밝기로 올려요.
 */
@Composable
fun QrOverlay(target: WifiCredentials?, onDismiss: () -> Unit) {
    val last = remember { mutableStateOf<WifiCredentials?>(null) }
    SideEffect { if (target != null) last.value = target }
    val shown = target ?: last.value

    AnimatedVisibility(visible = target != null, enter = fadeIn(), exit = fadeOut()) {
        if (shown != null) QrScreen(shown, onDismiss)
    }
}

@Composable
private fun QrScreen(credentials: WifiCredentials, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val matrix = remember(credentials) { runCatching { WifiQr.matrix(credentials) }.getOrNull() }
    MaxBrightness()
    SystemBarIcons(lightStatusIcons = isSystemInDarkTheme())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            // 아래 화면이 눌리지 않게 터치를 막아요.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            .systemBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.qr_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onBackground,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.dp, colors.outlineVariant, CircleShape)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_wifi),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = credentials.ssid,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(24.dp))
            // QR은 다크모드에서도 흰 바탕에 짙은 칸이어야 잘 읽혀요.
            Box(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .shadow(8.dp, MaterialTheme.shapes.large)
                    .clip(MaterialTheme.shapes.large)
                    .background(Color.White),
                contentAlignment = Alignment.Center,
            ) {
                if (matrix != null) {
                    QrCodeImage(matrix, Modifier.fillMaxSize())
                } else {
                    Text(stringResource(R.string.qr_failed), color = Navy)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.qr_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        PrimaryButton(onClick = onDismiss) {
            Text(stringResource(R.string.close), style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** QR 칸을 그려요. 둘레에 QR 규격대로 4칸 여백을 둬요. */
@Composable
fun QrCodeImage(matrix: QrMatrix, modifier: Modifier = Modifier, color: Color = Navy) {
    Canvas(modifier) {
        val quiet = 4
        val cells = matrix.size + quiet * 2
        val cell = floor(size.minDimension / cells)
        if (cell <= 0f) return@Canvas
        val left = (size.width - cell * cells) / 2f + quiet * cell
        val top = (size.height - cell * cells) / 2f + quiet * cell
        val cellSize = Size(cell, cell)
        for (y in 0 until matrix.size) {
            for (x in 0 until matrix.size) {
                if (matrix[x, y]) drawRect(color, topLeft = Offset(left + x * cell, top + y * cell), size = cellSize)
            }
        }
    }
}

/** 이 화면이 보이는 동안만 최대 밝기 */
@Composable
private fun MaxBrightness() {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = view.context.findActivity()?.window
        val previous = window?.attributes?.screenBrightness
        if (window != null) {
            window.attributes = window.attributes.also {
                it.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
            }
        }
        onDispose {
            if (window != null && previous != null) {
                window.attributes = window.attributes.also { it.screenBrightness = previous }
            }
        }
    }
}
