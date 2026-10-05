package io.github.sgh1101.wifiscan.ui.scan

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.sgh1101.wifiscan.R

/**
 * 화면 아래쪽(엄지가 닿는 곳)의 버튼 줄: 갤러리 · 촬영 · 손전등.
 */
@Composable
fun ScanControls(
    onGallery: () -> Unit,
    onShutter: () -> Unit,
    onTorch: () -> Unit,
    torchOn: Boolean,
    torchAvailable: Boolean,
    shutterEnabled: Boolean,
    busy: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 40.dp, vertical = 28.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIconButton(
            icon = R.drawable.ic_photo_library,
            contentDescription = stringResource(R.string.cd_gallery),
            onClick = onGallery,
        )
        ShutterButton(enabled = shutterEnabled && !busy, busy = busy, onClick = onShutter)
        if (torchAvailable) {
            RoundIconButton(
                icon = if (torchOn) R.drawable.ic_flash_on else R.drawable.ic_flash_off,
                contentDescription = stringResource(if (torchOn) R.string.cd_torch_off else R.string.cd_torch_on),
                onClick = onTorch,
                highlighted = torchOn,
            )
        } else {
            Spacer(Modifier.size(56.dp))
        }
    }
}

@Composable
private fun RoundIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    highlighted: Boolean = false,
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(if (highlighted) Color.White else Color.White.copy(alpha = 0.18f))
            .clickable(role = Role.Button, onClickLabel = contentDescription, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = if (highlighted) MaterialTheme.colorScheme.primary else Color.White,
        )
    }
}

@Composable
private fun ShutterButton(enabled: Boolean, busy: Boolean, onClick: () -> Unit) {
    val description = stringResource(R.string.cd_shutter)
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(CircleShape)
            .border(4.dp, Color.White, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = description, onClick = onClick)
            .semantics { contentDescription = description }
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .alpha(if (enabled || busy) 1f else 0.5f)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            if (busy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = Color.White,
                    strokeWidth = 3.dp,
                )
            }
        }
    }
}
