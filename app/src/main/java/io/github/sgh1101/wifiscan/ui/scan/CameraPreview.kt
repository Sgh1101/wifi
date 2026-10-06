package io.github.sgh1101.wifiscan.ui.scan

import android.util.Log
import android.util.Size
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.Preview
import androidx.camera.core.UseCase
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.TimeUnit

private const val TAG = "CameraPreview"

/** 프리뷰와 분석 이미지가 같은 화각을 갖도록 모두 16:9로 맞춰요. */
internal fun cameraResolutionSelector(preferred: Size): ResolutionSelector =
    ResolutionSelector.Builder()
        .setAspectRatioStrategy(AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY)
        .setResolutionStrategy(
            ResolutionStrategy(preferred, ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER),
        )
        .build()

/** 화면을 탭한 곳 (초점 표시용). 같은 곳을 또 탭해도 다시 보이도록 [id]가 달라요. */
private class FocusTap(val point: Offset, val id: Long)

/**
 * 카메라 프리뷰(후면 카메라).
 * [useCases](글자 분석, 사진 촬영 등)를 프리뷰와 함께 연결해요.
 * 두 손가락으로 벌리면 확대·오므리면 축소, 한 번 탭하면 그곳에 초점을 맞춰요.
 * 화면을 벗어나면(컴포지션에서 빠지면) 카메라를 놓아줘요.
 */
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    useCases: List<UseCase> = emptyList(),
    onCameraReady: (Camera) -> Unit = {},
    onCameraError: (Throwable) -> Unit = {},
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnReady by rememberUpdatedState(onCameraReady)
    val currentOnError by rememberUpdatedState(onCameraError)
    var camera by remember { mutableStateOf<Camera?>(null) }
    var focusTap by remember { mutableStateOf<FocusTap?>(null) }
    val focusRing = remember { Animatable(0f) }

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    LaunchedEffect(focusTap) {
        if (focusTap != null) {
            focusRing.snapTo(1f)
            focusRing.animateTo(0f, tween(durationMillis = 900))
        }
    }

    Box(modifier) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

        // 확대(두 손가락)와 초점(탭) 제스처. 카메라가 준비되면 그때부터 동작해요.
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(camera) {
                    detectTapGestures { offset ->
                        val cam = camera ?: return@detectTapGestures
                        val point = previewView.meteringPointFactory.createPoint(offset.x, offset.y)
                        val action = FocusMeteringAction.Builder(point)
                            .setAutoCancelDuration(3, TimeUnit.SECONDS)
                            .build()
                        cam.cameraControl.startFocusAndMetering(action)
                        focusTap = FocusTap(offset, System.nanoTime())
                    }
                }
                .pointerInput(camera) {
                    detectTransformGestures { _, _, zoomChange, _ ->
                        val cam = camera ?: return@detectTransformGestures
                        val zoom = cam.cameraInfo.zoomState.value ?: return@detectTransformGestures
                        val ratio = (zoom.zoomRatio * zoomChange).coerceIn(zoom.minZoomRatio, zoom.maxZoomRatio)
                        cam.cameraControl.setZoomRatio(ratio)
                    }
                },
        )

        // 탭한 곳에 잠깐 보이는 초점 동그라미
        val tap = focusTap
        if (tap != null && focusRing.value > 0f) {
            Canvas(Modifier.fillMaxSize()) {
                val progress = focusRing.value
                drawCircle(
                    color = Color.White.copy(alpha = progress),
                    radius = 34.dp.toPx() * (1f + 0.35f * progress),
                    center = tap.point,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        var provider: ProcessCameraProvider? = null
        var disposed = false

        providerFuture.addListener({
            if (disposed) return@addListener
            try {
                val cameraProvider = providerFuture.get()
                provider = cameraProvider

                val preview = Preview.Builder()
                    .setResolutionSelector(cameraResolutionSelector(Size(1920, 1080)))
                    .build()
                preview.setSurfaceProvider(previewView.surfaceProvider)

                cameraProvider.unbindAll()
                val bound = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    *useCases.toTypedArray(),
                )
                camera = bound
                currentOnReady(bound)
            } catch (e: Exception) {
                Log.e(TAG, "카메라를 연결하지 못했어요", e)
                currentOnError(e)
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed = true
            provider?.unbindAll()
        }
    }
}
