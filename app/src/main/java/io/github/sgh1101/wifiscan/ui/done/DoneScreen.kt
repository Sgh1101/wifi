package io.github.sgh1101.wifiscan.ui.done

import android.content.ActivityNotFoundException
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.core.WifiCredentials
import io.github.sgh1101.wifiscan.ui.common.PrimaryButton
import io.github.sgh1101.wifiscan.ui.common.SecondaryButton
import io.github.sgh1101.wifiscan.ui.history.HistoryToggleRow
import io.github.sgh1101.wifiscan.wifi.isWifiEnabled
import io.github.sgh1101.wifiscan.wifi.wifiPanelIntent

/** 완료 화면: 큰 파란 체크, "저장했어요! 곧 연결돼요", 최근 기록 스위치, [QR 만들기] [다시 스캔] */
@Composable
fun DoneScreen(
    credentials: WifiCredentials,
    alreadySaved: Boolean,
    historyEnabled: Boolean,
    onHistoryToggle: (Boolean) -> Unit,
    onShowQr: () -> Unit,
    onRescan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    // 와이파이가 꺼져 있으면 "곧 연결돼요"가 안 되니까 켜는 버튼을 보여줘요.
    var wifiOn by remember { mutableStateOf(context.isWifiEnabled()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { wifiOn = context.isWifiEnabled() }
    val scale = remember { Animatable(0.5f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // 체크 뒤에 은은한 후광이 두 겹 퍼져 있어요. 같이 통통 튀어 올라요.
            Box(
                modifier = Modifier
                    .size(176.dp)
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                    }
                    .clip(CircleShape)
                    .background(colors.primary.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .clip(CircleShape)
                        .background(colors.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = colors.onPrimary,
                            modifier = Modifier.size(64.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(if (alreadySaved) R.string.done_title_existing else R.string.done_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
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
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(if (wifiOn) R.string.done_note else R.string.done_wifi_off),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(Modifier.height(24.dp))
            // 최근 기록 (기본 꺼짐): 켜면 이 와이파이부터 기록해요.
            HistoryToggleRow(enabled = historyEnabled, onToggle = onHistoryToggle)
        }
        if (!wifiOn) {
            SecondaryButton(
                onClick = {
                    try {
                        context.startActivity(wifiPanelIntent())
                    } catch (e: ActivityNotFoundException) {
                        // 패널을 지원하지 않는 폰이면 아무것도 하지 않아요.
                    }
                },
            ) {
                Text(stringResource(R.string.turn_on_wifi), style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(12.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SecondaryButton(
                onClick = onShowQr,
                fillWidth = false,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_qr_code),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.qr_make), style = MaterialTheme.typography.labelLarge)
            }
            PrimaryButton(
                onClick = onRescan,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.rescan), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
