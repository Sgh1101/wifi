package io.github.sgh1101.wifiscan.ui

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.ui.common.SystemBarIcons
import io.github.sgh1101.wifiscan.ui.done.DoneScreen
import io.github.sgh1101.wifiscan.ui.history.HistoryTab
import io.github.sgh1101.wifiscan.ui.qr.QrOverlay
import io.github.sgh1101.wifiscan.ui.result.ResultSheet
import io.github.sgh1101.wifiscan.ui.scan.AppTab
import io.github.sgh1101.wifiscan.ui.scan.ScanScreen
import io.github.sgh1101.wifiscan.ui.scan.ScanViewModel
import io.github.sgh1101.wifiscan.ui.settings.SettingsTab
import io.github.sgh1101.wifiscan.wifi.WifiSaver

/**
 * 화면 구성: 아래 탭(기록 · 스캔 · 설정)과, 저장이 끝나면 나오는 완료 화면.
 * 결과 카드와 와이파이 QR은 어느 탭에서든 탭 막대까지 덮어서 나와요.
 * 사진 선택기·"네트워크 저장" 창도 여기서 열어서 탭들이 같이 써요.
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

    // 광고는 기록·설정 탭에만 나와요. 비밀번호가 보이는 결과 카드나 QR이 열려 있는 동안에는 숨겨요.
    // (스캔 화면과 완료 화면에는 아예 광고 코드가 없어요)
    val adsAllowed = vm.draft == null && vm.qrTarget == null

    Box(Modifier.fillMaxSize()) {
        // 완료 화면 ↔ 탭 화면은 부드럽게 겹쳐 바뀌어요. (바뀌는 동안에도 이전 완료 정보를 그대로 들고 있어요)
        AnimatedContent(
            targetState = vm.done,
            transitionSpec = { fadeIn(tween(240, delayMillis = 60)) togetherWith fadeOut(tween(160)) },
            label = "doneOrTabs",
        ) { done ->
            if (done != null) {
                SystemBarIcons(lightStatusIcons = darkTheme)
                DoneScreen(
                    credentials = done.credentials,
                    alreadySaved = done.alreadySaved,
                    historyEnabled = vm.historyEnabled,
                    onHistoryToggle = vm::changeHistoryEnabled,
                    onShowQr = { vm.showQr(done.credentials) },
                    onRescan = vm::rescan,
                )
            } else {
                Column(Modifier.fillMaxSize()) {
                    // 탭 막대가 아래쪽 시스템 막대 자리를 차지하니, 안쪽 화면은 그 여백을 또 넣지 않아요.
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .consumeWindowInsets(WindowInsets.navigationBars),
                    ) {
                        // 탭을 바꿀 때 살짝 떠오르며 나타나요.
                        AnimatedContent(
                            targetState = vm.tab,
                            transitionSpec = {
                                (fadeIn(tween(220, delayMillis = 60)) +
                                    slideInVertically(tween(220, delayMillis = 60)) { it / 40 }) togetherWith
                                    fadeOut(tween(120))
                            },
                            label = "tabs",
                        ) { tab ->
                            when (tab) {
                                AppTab.HISTORY -> {
                                    SystemBarIcons(lightStatusIcons = darkTheme)
                                    HistoryTab(
                                        historyEnabled = vm.historyEnabled,
                                        history = vm.history,
                                        busy = vm.processing,
                                        showAds = adsAllowed,
                                        onScan = { vm.selectTab(AppTab.SCAN) },
                                        onGallery = openGallery,
                                        onOpen = vm::openHistoryEntry,
                                        onShowQr = { vm.showQr(it.credentials) },
                                        onDelete = vm::deleteHistoryEntry,
                                    )
                                }
                                AppTab.SCAN -> ScanScreen(vm = vm, onGallery = openGallery)
                                AppTab.SETTINGS -> {
                                    SystemBarIcons(lightStatusIcons = darkTheme)
                                    SettingsTab(
                                        historyEnabled = vm.historyEnabled,
                                        onHistoryChange = vm::changeHistoryEnabled,
                                        vibrateEnabled = vm.vibrateEnabled,
                                        onVibrateChange = vm::changeVibrate,
                                        showAds = adsAllowed,
                                    )
                                }
                            }
                        }
                    }
                    AppTabBar(selected = vm.tab, onSelect = vm::selectTab)
                }
            }
        }

        ResultSheet(
            draft = vm.draft,
            dismissLabel = if (vm.tab == AppTab.SCAN) R.string.rescan else R.string.close,
            onDismiss = vm::dismissResult,
            onSsidChange = { value -> vm.updateDraft { it.copy(ssid = value) } },
            onPasswordChange = { value -> vm.updateDraft { it.copy(password = value) } },
            onSecurityChange = { type -> vm.updateDraft { it.copy(security = type) } },
            onConnect = connect,
            connecting = vm.connecting,
        )

        QrOverlay(target = vm.qrTarget, onDismiss = vm::closeQr)
    }

    // 뒤로가기: QR → 결과 카드 → 완료 화면 → 다른 탭 → 기록 탭 순서로 닫고, 기록 탭에서는 앱이 닫혀요.
    BackHandler(enabled = vm.canGoBack) { vm.onBack() }
}
