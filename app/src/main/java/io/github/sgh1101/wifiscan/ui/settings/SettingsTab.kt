package io.github.sgh1101.wifiscan.ui.settings

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.ui.ads.AdBanner
import io.github.sgh1101.wifiscan.ui.theme.Spacing

/** 설정 탭: 최근 기록 · 진동 · 앱 정보 (맨 아래에 작은 광고) */
@Composable
fun SettingsTab(
    historyEnabled: Boolean,
    onHistoryChange: (Boolean) -> Unit,
    vibrateEnabled: Boolean,
    onVibrateChange: (Boolean) -> Unit,
    showAds: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val version = remember { context.appVersionName() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(vertical = Spacing.xl),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineSmall,
            color = colors.onBackground,
            modifier = Modifier.padding(horizontal = Spacing.screen),
        )
        Spacer(Modifier.height(Spacing.lg))

        Section(R.string.settings_section_record) {
            SwitchRow(
                title = stringResource(R.string.history_toggle),
                description = stringResource(
                    if (historyEnabled) R.string.history_toggle_on_desc else R.string.history_toggle_off_desc,
                ),
                checked = historyEnabled,
                onChange = onHistoryChange,
            )
        }
        Section(R.string.settings_section_scan) {
            SwitchRow(
                title = stringResource(R.string.settings_vibrate),
                description = stringResource(R.string.settings_vibrate_desc),
                checked = vibrateEnabled,
                onChange = onVibrateChange,
            )
        }
        Section(R.string.settings_section_info) {
            InfoRow(
                title = stringResource(R.string.settings_privacy),
                description = stringResource(R.string.settings_privacy_desc),
            )
            HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = colors.outlineVariant)
            InfoRow(
                title = stringResource(R.string.settings_ads),
                description = stringResource(R.string.settings_ads_desc),
            )
            HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = colors.outlineVariant)
            InfoRow(title = stringResource(R.string.settings_version), description = version)
        }
        // 광고는 설정 맨 아래에만 둬요. 스위치와 떨어져 있어서 잘못 누를 일이 없어요.
        if (showAds) {
            Spacer(Modifier.height(8.dp))
            AdBanner()
        }
    }
}

@Composable
private fun ColumnScope.Section(@StringRes title: Int, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.labelLarge,
        color = colors.onSurfaceVariant,
        modifier = Modifier.padding(start = 28.dp, end = Spacing.screen, top = Spacing.sm, bottom = Spacing.sm),
    )
    // 같은 묶음의 줄들은 흰 카드 한 장 안에 모아요.
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg),
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column { content() }
    }
    Spacer(Modifier.height(Spacing.lg))
}

@Composable
private fun SwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(16.dp))
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun InfoRow(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** 설치된 앱 버전 이름 (모르면 빈 글자) */
private fun Context.appVersionName(): String = try {
    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, 0)
    }
    info.versionName.orEmpty()
} catch (e: PackageManager.NameNotFoundException) {
    ""
}
