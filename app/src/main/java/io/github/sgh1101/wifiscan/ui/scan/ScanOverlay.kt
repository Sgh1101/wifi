package io.github.sgh1101.wifiscan.ui.scan

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** 가이드 프레임 위치. 화면(프리뷰) 크기만 알면 어디서든 같은 사각형을 계산해요. */
object ScanFrame {
    fun rectFor(width: Float, height: Float): Rect {
        val frameWidth = width * 0.86f
        val frameHeight = (frameWidth * 0.66f).coerceAtMost(height * 0.42f)
        val left = (width - frameWidth) / 2f
        val top = height * 0.40f - frameHeight / 2f
        return Rect(left, top, left + frameWidth, top + frameHeight)
    }
}

/**
 * 카메라 위에 겹치는 화면: 프레임 바깥은 어둡게, 파란 모서리 가이드, 안내 문구.
 * [flash]가 1이면 프레임이 파랗게 반짝여요(인식 성공). 0이면 평소 모습.
 */
@Composable
fun ScanOverlay(
    hint: String,
    modifier: Modifier = Modifier,
    flash: Float = 0f,
) {
    val frameColor = MaterialTheme.colorScheme.primary
    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val frame = ScanFrame.rectFor(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
        val cornerRadius = with(density) { 20.dp.toPx() }

        Canvas(Modifier.fillMaxSize()) {
            drawScrim(frame, cornerRadius)
            if (flash > 0f) {
                drawRoundRect(
                    color = frameColor.copy(alpha = 0.35f * flash),
                    topLeft = frame.topLeft,
                    size = frame.size,
                    cornerRadius = CornerRadius(cornerRadius),
                )
                drawRoundRect(
                    color = frameColor.copy(alpha = flash),
                    topLeft = frame.topLeft,
                    size = frame.size,
                    cornerRadius = CornerRadius(cornerRadius),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
            drawCorners(
                rect = frame,
                color = frameColor,
                strokeWidth = (5f + 3f * flash).dp.toPx(),
                armLength = 36.dp.toPx(),
                radius = cornerRadius,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(with(density) { frame.top.toDp() })
                .padding(start = 32.dp, end = 32.dp, bottom = 20.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            // 밝은 곳을 비출 때도 잘 읽히도록 반투명한 어두운 알약 위에 올려요.
            Text(
                text = hint,
                color = Color.White,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.large)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
    }
}

private fun DrawScope.drawScrim(frame: Rect, cornerRadius: Float) {
    val scrim = Path().apply {
        fillType = PathFillType.EvenOdd
        addRect(Rect(0f, 0f, size.width, size.height))
        addRoundRect(RoundRect(frame, CornerRadius(cornerRadius)))
    }
    drawPath(scrim, Color.Black.copy(alpha = 0.5f))
}

/** 프레임의 네 모서리에 둥근 ㄱ자 가이드를 그려요. */
internal fun DrawScope.drawCorners(
    rect: Rect,
    color: Color,
    strokeWidth: Float,
    armLength: Float,
    radius: Float,
) {
    val d = radius * 2
    val path = Path().apply {
        // 왼쪽 위
        moveTo(rect.left, rect.top + armLength)
        lineTo(rect.left, rect.top + radius)
        arcTo(Rect(rect.left, rect.top, rect.left + d, rect.top + d), 180f, 90f, false)
        lineTo(rect.left + armLength, rect.top)
        // 오른쪽 위
        moveTo(rect.right - armLength, rect.top)
        lineTo(rect.right - radius, rect.top)
        arcTo(Rect(rect.right - d, rect.top, rect.right, rect.top + d), 270f, 90f, false)
        lineTo(rect.right, rect.top + armLength)
        // 오른쪽 아래
        moveTo(rect.right, rect.bottom - armLength)
        lineTo(rect.right, rect.bottom - radius)
        arcTo(Rect(rect.right - d, rect.bottom - d, rect.right, rect.bottom), 0f, 90f, false)
        lineTo(rect.right - armLength, rect.bottom)
        // 왼쪽 아래
        moveTo(rect.left + armLength, rect.bottom)
        lineTo(rect.left + radius, rect.bottom)
        arcTo(Rect(rect.left, rect.bottom - d, rect.left + d, rect.bottom), 90f, 90f, false)
        lineTo(rect.left, rect.bottom - armLength)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}
