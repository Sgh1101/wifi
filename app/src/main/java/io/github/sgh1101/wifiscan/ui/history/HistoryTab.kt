package io.github.sgh1101.wifiscan.ui.history

import android.text.format.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.core.SavedNetwork
import io.github.sgh1101.wifiscan.core.SecurityType
import io.github.sgh1101.wifiscan.ui.ads.AdBanner
import io.github.sgh1101.wifiscan.ui.home.WelcomeContent
import io.github.sgh1101.wifiscan.ui.theme.Spacing

/**
 * 기록 탭.
 * 최근 기록을 켰고 저장한 게 있으면 목록(탭하면 다시 연결 · QR 보기 · 지우기),
 * 아니면 앱 소개와 [스캔하기]가 있는 첫 화면을 보여줘요.
 */
@Composable
fun HistoryTab(
    historyEnabled: Boolean,
    history: List<SavedNetwork>,
    busy: Boolean,
    showAds: Boolean,
    onScan: () -> Unit,
    onGallery: () -> Unit,
    onOpen: (SavedNetwork) -> Unit,
    onShowQr: (SavedNetwork) -> Unit,
    onDelete: (SavedNetwork) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!historyEnabled || history.isEmpty()) {
        WelcomeContent(
            historyEnabled = historyEnabled,
            busy = busy,
            showAds = showAds,
            onScan = onScan,
            onGallery = onGallery,
            modifier = modifier,
        )
        return
    }

    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding(),
    ) {
        Column(Modifier.padding(start = Spacing.screen, end = Spacing.screen, top = Spacing.xl, bottom = Spacing.lg)) {
            Text(
                text = stringResource(R.string.history_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onBackground,
            )
            Text(
                text = stringResource(R.string.history_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = Spacing.lg, end = Spacing.lg, bottom = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            items(history, key = { it.credentials.ssid }) { entry ->
                HistoryRow(
                    modifier = Modifier.animateItem(),
                    entry = entry,
                    onOpen = { onOpen(entry) },
                    onShowQr = { onShowQr(entry) },
                    onDelete = { onDelete(entry) },
                )
            }
            // 광고는 목록 맨 끝에만 둬요. 지우기·QR 버튼과 떨어져 있어서 잘못 누를 일이 없어요.
            if (showAds) {
                item(key = "ad") {
                    AdBanner(Modifier.padding(top = 24.dp, bottom = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(
    entry: SavedNetwork,
    onOpen: () -> Unit,
    onShowQr: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val credentials = entry.credentials
    val security = stringResource(
        when (credentials.security) {
            SecurityType.WPA2 -> R.string.security_label_wpa2
            SecurityType.WPA3 -> R.string.security_label_wpa3
            SecurityType.OPEN -> R.string.security_open
        },
    )
    val date = DateUtils.formatDateTime(
        context,
        entry.savedAt,
        DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_MONTH,
    )

    // 흰 카드 한 장이 기록 하나예요. 카드를 탭하면 다시 연결해요.
    Surface(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(start = Spacing.lg, top = Spacing.sm, bottom = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_wifi),
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(
                    text = credentials.ssid,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$security · $date",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onShowQr) {
                Icon(
                    painter = painterResource(R.drawable.ic_qr_code),
                    contentDescription = stringResource(R.string.cd_history_qr),
                    tint = colors.primary,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = stringResource(R.string.cd_history_delete),
                    tint = colors.onSurfaceVariant,
                )
            }
        }
    }
}
