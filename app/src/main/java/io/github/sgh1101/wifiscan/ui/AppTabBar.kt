package io.github.sgh1101.wifiscan.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.ui.scan.AppTab

/** 아래 탭 막대: 기록 · 스캔 · 설정 */
@Composable
fun AppTabBar(selected: AppTab, onSelect: (AppTab) -> Unit, modifier: Modifier = Modifier) {
    NavigationBar(modifier = modifier) {
        TabItem(AppTab.HISTORY, selected, onSelect, R.drawable.ic_history, R.string.tab_history)
        TabItem(AppTab.SCAN, selected, onSelect, R.drawable.ic_scan, R.string.tab_scan)
        TabItem(AppTab.SETTINGS, selected, onSelect, R.drawable.ic_settings, R.string.tab_settings)
    }
}

@Composable
private fun RowScope.TabItem(
    tab: AppTab,
    selected: AppTab,
    onSelect: (AppTab) -> Unit,
    @DrawableRes icon: Int,
    @StringRes label: Int,
) {
    NavigationBarItem(
        selected = tab == selected,
        onClick = { onSelect(tab) },
        icon = { Icon(painter = painterResource(icon), contentDescription = null) },
        label = { Text(stringResource(label)) },
    )
}
