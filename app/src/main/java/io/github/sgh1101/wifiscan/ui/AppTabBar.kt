package io.github.sgh1101.wifiscan.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.ui.scan.AppTab

/** 아래 탭 막대: 기록 · 스캔 · 설정. 가운데 스캔 탭은 이 앱의 핵심이라 파란 알약으로 강조해요. */
@Composable
fun AppTabBar(selected: AppTab, onSelect: (AppTab) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
        ) {
            TabItem(AppTab.HISTORY, selected, onSelect, R.drawable.ic_history, R.string.tab_history)
            TabItem(AppTab.SCAN, selected, onSelect, R.drawable.ic_scan, R.string.tab_scan, emphasized = true)
            TabItem(AppTab.SETTINGS, selected, onSelect, R.drawable.ic_settings, R.string.tab_settings)
        }
    }
}

@Composable
private fun RowScope.TabItem(
    tab: AppTab,
    selected: AppTab,
    onSelect: (AppTab) -> Unit,
    @DrawableRes icon: Int,
    @StringRes label: Int,
    emphasized: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val colors = if (emphasized) {
        NavigationBarItemDefaults.colors(
            selectedIconColor = scheme.onPrimary,
            selectedTextColor = scheme.primary,
            indicatorColor = scheme.primary,
            unselectedIconColor = scheme.primary,
            unselectedTextColor = scheme.onSurfaceVariant,
        )
    } else {
        NavigationBarItemDefaults.colors(
            selectedIconColor = scheme.onPrimaryContainer,
            selectedTextColor = scheme.onSurface,
            indicatorColor = scheme.primaryContainer,
            unselectedIconColor = scheme.onSurfaceVariant,
            unselectedTextColor = scheme.onSurfaceVariant,
        )
    }
    NavigationBarItem(
        selected = tab == selected,
        onClick = { onSelect(tab) },
        icon = { Icon(painter = painterResource(icon), contentDescription = null) },
        label = { Text(stringResource(label)) },
        colors = colors,
    )
}
