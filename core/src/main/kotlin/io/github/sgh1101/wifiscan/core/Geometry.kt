package io.github.sgh1101.wifiscan.core

/** 똑바로 세운 이미지 기준 좌표(픽셀)의 사각형 */
data class Box(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f

    fun contains(x: Float, y: Float): Boolean = x in left..right && y in top..bottom
}

/** 글자 인식이 읽은 한 줄 */
data class OcrLine(val text: String, val box: Box? = null)

/** 회전을 적용한(똑바로 세운) 이미지의 크기 */
fun uprightSize(width: Int, height: Int, rotationDegrees: Int): Pair<Int, Int> =
    if (rotationDegrees % 180 == 0) width to height else height to width
