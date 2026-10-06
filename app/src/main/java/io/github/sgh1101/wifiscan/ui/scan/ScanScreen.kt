package io.github.sgh1101.wifiscan.ui.scan

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.TorchState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.ui.common.SystemBarIcons
import io.github.sgh1101.wifiscan.ui.common.findActivity
import io.github.sgh1101.wifiscan.ui.common.vibrateShort

private fun Context.hasCameraPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

/**
 * 카메라 스캔 화면. 홈에서 [스캔하기]를 눌러야 들어오고, 벗어나면 카메라가 꺼져요.
 * 결과 카드·최근 기록·저장 창은 위(WifiScanApp)에서 덮어서 보여줘요.
 */
@Composable
fun ScanScreen(vm: ScanViewModel, onGallery: () -> Unit) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(context.hasCameraPermission()) }
    var askedOnce by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        askedOnce = true
    }

    // 홈에서 [스캔하기]를 눌러 이 화면에 들어오면 그때 카메라 권한을 물어봐요.
    LaunchedEffect(Unit) {
        if (!hasPermission && !askedOnce) permissionLauncher.launch(Manifest.permission.CAMERA)
    }
    // 설정 화면에서 권한을 켜고 돌아온 경우
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasPermission = context.hasCameraPermission()
    }

    // 인식에 성공하면 프레임이 파랗게 반짝이고 짧게 진동해요.
    // 이 화면에 들어올 때 이미 있던 인식 횟수는 무시해요. (안 그러면 들어올 때마다 잘못 진동·반짝여요)
    val flash = remember { Animatable(0f) }
    val countOnEnter = remember { vm.recognizedCount }
    LaunchedEffect(vm.recognizedCount) {
        if (vm.recognizedCount > countOnEnter) {
            context.vibrateShort()
            flash.snapTo(1f)
            flash.animateTo(0f, tween(durationMillis = 700))
        }
    }

    val draft = vm.draft
    var viewSize by remember { mutableStateOf(IntSize.Zero) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var torchOn by remember { mutableStateOf(false) }
    val darkTheme = isSystemInDarkTheme()

    // 손전등 버튼은 카메라의 실제 상태를 따라가요. (저장 창에 다녀오면 꺼질 수 있어요)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(camera, lifecycleOwner) {
        val torchState = camera?.cameraInfo?.torchState
        val observer = Observer<Int> { state -> torchOn = state == TorchState.ON }
        torchState?.observe(lifecycleOwner, observer)
        onDispose { torchState?.removeObserver(observer) }
    }

    // 카메라 화면은 늘 어두워서 흰 아이콘, 권한 안내 화면은 테마를 따라요.
    SystemBarIcons(lightIcons = hasPermission || darkTheme)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged {
                viewSize = it
                vm.viewSize = it
            },
    ) {
        if (hasPermission) {
            CameraPreview(
                modifier = Modifier.fillMaxSize(),
                useCases = vm.cameraUseCases,
                onCameraReady = { camera = it },
                onCameraError = {
                    camera = null
                    Toast.makeText(context, R.string.camera_unavailable, Toast.LENGTH_LONG).show()
                },
            )
            if (draft == null) {
                RecognizedTextOverlay(frameText = vm.liveText, viewSize = viewSize)
            }
            ScanOverlay(hint = stringResource(vm.hint.text), flash = flash.value)
            Column(
                modifier = Modifier.align(Alignment.BottomCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // 최근 기록을 켠 경우에만 보여요.
                if (vm.historyEnabled && vm.history.isNotEmpty() && draft == null) {
                    HistoryChip(count = vm.history.size, onClick = vm::showHistory)
                }
                ScanControls(
                    onGallery = onGallery,
                    onShutter = vm::capture,
                    onTorch = { camera?.cameraControl?.enableTorch(!torchOn) },
                    torchOn = torchOn,
                    torchAvailable = camera?.cameraInfo?.hasFlashUnit() == true,
                    shutterEnabled = draft == null && camera != null,
                    busy = vm.processing,
                )
            }
        } else {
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
                secondaryAction = {
                    // 카메라 없이도 갤러리 사진으로 쓸 수 있어요.
                    TextButton(
                        onClick = onGallery,
                        enabled = !vm.processing,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text(stringResource(R.string.permission_use_gallery))
                    }
                },
            )
        }

        // 홈으로 돌아가는 버튼 (시스템 뒤로가기도 같아요)
        BackButton(
            onClick = vm::goHome,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(12.dp),
        )
    }
}

@Composable
private fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.cd_back)
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_back),
            contentDescription = description,
            tint = Color.White,
        )
    }
}

@Composable
private fun HistoryChip(count: Int, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.5f),
        contentColor = Color.White,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_history),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.history_open, count), style = MaterialTheme.typography.labelLarge)
        }
    }
}
