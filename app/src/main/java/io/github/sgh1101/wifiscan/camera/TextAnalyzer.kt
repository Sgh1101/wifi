package io.github.sgh1101.wifiscan.camera

import android.graphics.Rect
import android.util.Log
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognizer
import io.github.sgh1101.wifiscan.core.Box
import io.github.sgh1101.wifiscan.core.OcrLine
import io.github.sgh1101.wifiscan.core.uprightSize

private const val TAG = "TextAnalyzer"

/** 한 장(프레임)에서 읽은 글자들. 좌표는 똑바로 세운 이미지 기준이에요. */
data class FrameText(
    val lines: List<OcrLine>,
    val imageWidth: Int,
    val imageHeight: Int,
)

/**
 * 카메라 프레임마다 ML Kit으로 글자를 읽어요.
 * 인식이 끝나야 다음 프레임을 받기 때문에 폰 성능만큼만 돌아요.
 * 결과는 메인 스레드에서 [onResult]로 전달돼요.
 */
class TextAnalyzer(
    private val recognizerProvider: () -> TextRecognizer,
    private val onResult: (FrameText) -> Unit,
) : ImageAnalysis.Analyzer {

    /** 결과 카드가 떠 있는 동안 등 잠시 멈출 때 true */
    @Volatile
    var paused: Boolean = false

    @androidx.annotation.OptIn(ExperimentalGetImage::class)
    override fun analyze(image: ImageProxy) {
        val mediaImage = image.image
        if (paused || mediaImage == null) {
            image.close()
            return
        }
        val rotation = image.imageInfo.rotationDegrees
        val (width, height) = uprightSize(image.width, image.height, rotation)
        try {
            recognizerProvider().process(InputImage.fromMediaImage(mediaImage, rotation))
                .addOnSuccessListener { text ->
                    if (!paused) onResult(FrameText(text.toOcrLines(), width, height))
                }
                .addOnFailureListener { e -> Log.w(TAG, "글자 인식 실패", e) }
                .addOnCompleteListener { image.close() }
        } catch (e: Exception) {
            // 인식기가 이미 닫힌 경우 등: 프레임을 돌려줘야 카메라가 멈추지 않아요.
            Log.w(TAG, "글자 인식을 시작하지 못했어요", e)
            image.close()
        }
    }
}

fun Text.toOcrLines(): List<OcrLine> = textBlocks.flatMap { block ->
    block.lines.map { line -> OcrLine(line.text, line.boundingBox?.toBox()) }
}

private fun Rect.toBox() = Box(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat())
