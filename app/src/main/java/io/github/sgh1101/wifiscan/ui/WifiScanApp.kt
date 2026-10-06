package io.github.sgh1101.wifiscan.ui

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.ui.common.SystemBarIcons
import io.github.sgh1101.wifiscan.ui.done.DoneScreen
import io.github.sgh1101.wifiscan.ui.history.HistorySheet
import io.github.sgh1101.wifiscan.ui.home.HomeScreen
import io.github.sgh1101.wifiscan.ui.qr.QrOverlay
import io.github.sgh1101.wifiscan.ui.result.ResultSheet
import io.github.sgh1101.wifiscan.ui.scan.AppScreen
import io.github.sgh1101.wifiscan.ui.scan.ScanScreen
import io.github.sgh1101.wifiscan.ui.scan.ScanViewModel
import io.github.sgh1101.wifiscan.wifi.WifiSaver

/**
 * 화면 구성: 홈 → 스캔(카메라) → 완료.
 * 결과 카드·최근 기록·와이파이 QR은 홈과 스캔 어느 화면에서든 위에 덮어서 나와요.
 * 사진 선택기·"네트워크 저장" 창도 여기서 열어서 홈과 스캔이 같이 써요.
 */
@Composable
fun WifiScanApp(vm: ScanViewModel = viewModel()) {
    val context = LocalContext.current
    val darkTheme = isSystemInDarkTheme()

    // 갤러리(사진 선택기): 저장소 권한 없이 고른 사진 한 장만 받아요.
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) vm.recognizeGallery(uri)
    }
    val openGallery = {
        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    // 시스템 "네트워크 저장" 창 → [저장] 결과
    val saveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        vm.onSaveResult(WifiSaver.parseResult(result.resultCode, result.data))
    }
    val connect: () -> Unit = connect@{
        val current = vm.draft ?: return@connect
        val intent = try {
            WifiSaver.buildIntent(current.ssid, current.password, current.security)
        } catch (e: IllegalArgumentException) {
            vm.onSaveFailedToStart(R.string.save_invalid)
            return@connect
        } catch (e: IllegalStateException) {
            vm.onSaveFailedToStart(R.string.save_invalid)
            return@connect
        }
        try {
            saveLauncher.launch(intent)
            vm.onSaveStarted()
        } catch (e: ActivityNotFoundException) {
            vm.onSaveFailedToStart(R.string.save_unavailable)
        }
    }

    // 한 번만 보여줄 안내
    val message = vm.message
    LaunchedEffect(message) {
        if (message != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            vm.messageShown()
        }
    }

    val done = vm.done
    Box(Modifier.fillMaxSize()) {
        when {
            done != null -> {
                SystemBarIcons(lightIcons = darkTheme)
                DoneScreen(
                    credentials = done.credentials,
                    alreadySaved = done.alreadySaved,
                    historyEnabled = vm.historyEnabled,
                    onHistoryToggle = vm::changeHistoryEnabled,
                    onShowQr = { vm.showQr(done.credentials) },
                    onRescan = vm::rescan,
                )
            }
            vm.screen == AppScreen.SCAN -> ScanScreen(vm = vm, onGallery = openGallery)
            else -> {
                SystemBarIcons(lightIcons = darkTheme)
                HomeScreen(
                    historyCount = if (vm.historyEnabled) vm.history.size else 0,
                    busy = vm.processing,
                    onScan = vm::openScan,
                    onGallery = openGallery,
                    onHistory = vm::showHistory,
                )
            }
        }

        ResultSheet(
            draft = vm.draft,
            dismissLabel = if (vm.screen == AppScreen.HOME) R.string.close else R.string.rescan,
            onDismiss = vm::dismissResult,
            onSsidChange = { value -> vm.updateDraft { it.copy(ssid = value) } },
            onPasswordChange = { value -> vm.updateDraft { it.copy(password = value) } },
            onSecurityChange = { type -> vm.updateDraft { it.copy(security = type) } },
            onConnect = connect,
            connecting = vm.connecting,
        )

        HistorySheet(
            history = if (vm.historyVisible) vm.history else null,
            onDismiss = vm::hideHistory,
            onOpen = vm::openHistoryEntry,
            onShowQr = { vm.showQr(it.credentials) },
            onDelete = vm::deleteHistoryEntry,
            onTurnOff = { vm.changeHistoryEnabled(false) },
        )

        QrOverlay(target = vm.qrTarget, onDismiss = vm::closeQr)
    }

    // 뒤로가기: QR → 결과 카드 → 최근 기록 → (완료 → 홈) / (스캔 → 홈) 순서로 닫고, 홈에서는 앱이 닫혀요.
    BackHandler(enabled = vm.canGoBack) { vm.onBack() }
}
