package io.github.sgh1101.wifiscan.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.sgh1101.wifiscan.ui.common.SystemBarIcons
import io.github.sgh1101.wifiscan.ui.done.DoneScreen
import io.github.sgh1101.wifiscan.ui.scan.ScanScreen
import io.github.sgh1101.wifiscan.ui.scan.ScanViewModel

/** 화면 3개: 스캔(+결과 카드) → 완료 */
@Composable
fun WifiScanApp(vm: ScanViewModel = viewModel()) {
    val done = vm.done
    if (done != null) {
        SystemBarIcons(lightIcons = isSystemInDarkTheme())
        DoneScreen(ssid = done.ssid, alreadySaved = done.alreadySaved, onRescan = vm::rescan)
    } else {
        ScanScreen(vm)
    }
}
