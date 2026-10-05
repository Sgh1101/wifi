package io.github.sgh1101.wifiscan.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.sgh1101.wifiscan.ui.common.SystemBarIcons
import io.github.sgh1101.wifiscan.ui.done.DoneScreen
import io.github.sgh1101.wifiscan.ui.qr.QrOverlay
import io.github.sgh1101.wifiscan.ui.scan.ScanScreen
import io.github.sgh1101.wifiscan.ui.scan.ScanViewModel

/** 화면 3개: 스캔(+결과 카드·최근 기록) → 완료. 와이파이 QR은 어느 화면에서든 위에 덮어요. */
@Composable
fun WifiScanApp(vm: ScanViewModel = viewModel()) {
    val done = vm.done
    Box(Modifier.fillMaxSize()) {
        if (done != null) {
            SystemBarIcons(lightIcons = isSystemInDarkTheme())
            DoneScreen(
                credentials = done.credentials,
                alreadySaved = done.alreadySaved,
                historyEnabled = vm.historyEnabled,
                onHistoryToggle = vm::changeHistoryEnabled,
                onShowQr = { vm.showQr(done.credentials) },
                onRescan = vm::rescan,
            )
        } else {
            ScanScreen(vm)
        }
        QrOverlay(target = vm.qrTarget, onDismiss = vm::closeQr)
    }
    BackHandler(enabled = vm.qrTarget != null) { vm.closeQr() }
}
