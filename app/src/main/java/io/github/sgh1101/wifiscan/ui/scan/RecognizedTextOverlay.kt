package io.github.sgh1101.wifiscan.ui.scan

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.sgh1101.wifiscan.camera.FrameText
import io.github.sgh1101.wifiscan.core.Box
import io.github.sgh1101.wifiscan.core.OcrLine
import io.github.sgh1101.wifiscan.core.ViewMapping
import io.github.sgh1101.wifiscan.core.centeredIn

/** 프레임 이미지 → 화면 좌표 변환기 */
fun FrameText.mappingFor(viewSize: IntSize): ViewMapping =
    ViewMapping(imageWidth.toFloat(), imageHeight.toFloat(), viewSize.width.toFloat(), viewSize.height.toFloat())

/** 화면의 가이드 프레임 안(조금 넉넉하게)에 들어온 줄만 골라요. */
fun FrameText.linesInGuideFrame(viewSize: IntSize): List<OcrLine> {
    if (viewSize.width == 0 || viewSize.height == 0) return lines
    val frame = ScanFrame.rectFor(viewSize.width.toFloat(), viewSize.height.toFloat())
    val marginX = frame.width * 0.06f
    val marginY = frame.height * 0.10f
    val frameInImage = mappingFor(viewSize).toImage(
        Box(frame.left - marginX, frame.top - marginY, frame.right + marginX, frame.bottom + marginY),
    )
    return lines.centeredIn(frameInImage)
}

/** 화면에 보이는 글자만 골라요(프레임 바깥 포함). */
fun FrameText.visibleLines(viewSize: IntSize): List<OcrLine> {
    if (viewSize.width == 0 || viewSize.height == 0) return lines
    return lines.centeredIn(mappingFor(viewSize).visibleImageRegion)
}

/**
 * 인식된 글자 위치를 카메라 화면 위에 표시해요.
 * 가이드 프레임 안의 글자는 파랗게, 바깥은 희미하게.
 */
@Composable
fun RecognizedTextOverlay(
    frameText: FrameText?,
    viewSize: IntSize,
    modifier: Modifier = Modifier,
) {
    if (frameText == null || viewSize.width == 0 || viewSize.height == 0) return
    val highlight = MaterialTheme.colorScheme.primary
    val mapping = frameText.mappingFor(viewSize)
    val inside = frameText.linesInGuideFrame(viewSize).toSet()

    Canvas(modifier.fillMaxSize()) {
        val radius = CornerRadius(6.dp.toPx())
        for (line in frameText.lines) {
            val box = line.box ?: continue
            val v = mapping.toView(box)
            val topLeft = Offset(v.left, v.top)
            val size = Size(v.width, v.height)
            if (line in inside) {
                drawRoundRect(highlight.copy(alpha = 0.22f), topLeft, size, radius)
                drawRoundRect(highlight, topLeft, size, radius, style = Stroke(width = 2.dp.toPx()))
            } else {
                drawRoundRect(Color.White.copy(alpha = 0.10f), topLeft, size, radius)
            }
        }
    }
}
