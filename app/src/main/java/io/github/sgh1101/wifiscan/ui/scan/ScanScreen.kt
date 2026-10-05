package io.github.sgh1101.wifiscan.ui.scan

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.ui.common.SystemBarIcons
import io.github.sgh1101.wifiscan.ui.common.findActivity
import io.github.sgh1101.wifiscan.ui.result.ResultSheet
import io.github.sgh1101.wifiscan.wifi.WifiSaver

private fun Context.hasCameraPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

@Composable
fun ScanScreen(vm: ScanViewModel = viewModel()) {
    val context = LocalContext.current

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

    var hasPermission by remember { mutableStateOf(context.hasCameraPermission()) }
    var askedOnce by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        askedOnce = true
    }

    // 앱을 켜면 바로 카메라 권한부터 물어봐요.
    LaunchedEffect(Unit) {
        if (!hasPermission && !askedOnce) permissionLauncher.launch(Manifest.permission.CAMERA)
    }
    // 설정 화면에서 권한을 켜고 돌아온 경우
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasPermission = context.hasCameraPermission()
    }

    // 한 번만 보여줄 안내
    val message = vm.message
    LaunchedEffect(message) {
        if (message != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            vm.messageShown()
        }
    }

    val showComingSoon = {
        Toast.makeText(context, R.string.coming_soon, Toast.LENGTH_SHORT).show()
    }

    SystemBarIcons(lightIcons = hasPermission)

    if (!hasPermission) {
        val activity = context.findActivity()
        val permanentlyDenied = askedOnce && activity != null &&
            !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
        PermissionContent(
            permanentlyDenied = permanentlyDenied,
            onRequest = {
                if (permanentlyDenied) {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                        ),
                    )
                } else {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
        )
        return
    }

    // 인식에 성공하면 프레임이 파랗게 반짝여요.
    val flash = remember { Animatable(0f) }
    LaunchedEffect(vm.recognizedCount) {
        if (vm.recognizedCount > 0) {
            flash.snapTo(1f)
            flash.animateTo(0f, tween(durationMillis = 700))
        }
    }

    val draft = vm.draft
    BackHandler(enabled = draft != null) { vm.dismissResult() }

    var viewSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged {
                viewSize = it
                vm.viewSize = it
            },
    ) {
        CameraPreview(
            modifier = Modifier.fillMaxSize(),
            analyzer = vm.analyzer,
            analysisExecutor = vm.analysisExecutor,
            imageCapture = vm.imageCapture,
        )
        if (draft == null) {
            RecognizedTextOverlay(frameText = vm.liveText, viewSize = viewSize)
        }
        ScanOverlay(hint = stringResource(vm.hint.text), flash = flash.value)
        ScanControls(
            onGallery = showComingSoon,
            onShutter = vm::capture,
            onTorch = showComingSoon,
            torchOn = false,
            torchAvailable = true,
            shutterEnabled = draft == null,
            busy = vm.processing,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
        ResultSheet(
            draft = draft,
            onDismiss = vm::dismissResult,
            onSsidChange = { value -> vm.updateDraft { it.copy(ssid = value) } },
            onPasswordChange = { value -> vm.updateDraft { it.copy(password = value) } },
            onSecurityChange = { type -> vm.updateDraft { it.copy(security = type) } },
            onConnect = connect,
            connecting = vm.connecting,
        )
    }
}
