package io.github.sgh1101.wifiscan.ui.scan

import android.util.Log
import android.util.Size
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.core.UseCase
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executor

private const val TAG = "CameraPreview"

/** 프리뷰와 분석 이미지가 같은 화각을 갖도록 모두 16:9로 맞춰요. */
internal fun cameraResolutionSelector(preferred: Size): ResolutionSelector =
    ResolutionSelector.Builder()
        .setAspectRatioStrategy(AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY)
        .setResolutionStrategy(
            ResolutionStrategy(preferred, ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER),
        )
        .build()

/**
 * 전체 화면 카메라 프리뷰(후면 카메라).
 * [analyzer]를 주면 프레임마다 분석(글자 인식)도 하고, [imageCapture]를 주면 사진도 찍을 수 있어요.
 * 화면을 벗어나면(컴포지션에서 빠지면) 카메라를 놓아줘요.
 */
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    analyzer: ImageAnalysis.Analyzer? = null,
    analysisExecutor: Executor? = null,
    imageCapture: ImageCapture? = null,
    onCameraReady: (Camera) -> Unit = {},
    onCameraError: (Throwable) -> Unit = {},
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnReady by rememberUpdatedState(onCameraReady)
    val currentOnError by rememberUpdatedState(onCameraError)

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)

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
                val useCases = mutableListOf<UseCase>(preview)

                if (analyzer != null && analysisExecutor != null) {
                    // 글자 인식에는 1280x720이면 충분하고 빨라요.
                    val analysis = ImageAnalysis.Builder()
                        .setResolutionSelector(cameraResolutionSelector(Size(1280, 720)))
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                    analysis.setAnalyzer(analysisExecutor, analyzer)
                    useCases += analysis
                }
                if (imageCapture != null) useCases += imageCapture

                cameraProvider.unbindAll()
                val camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    *useCases.toTypedArray(),
                )
                currentOnReady(camera)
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
