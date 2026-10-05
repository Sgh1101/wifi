package io.github.sgh1101.wifiscan.core

import kotlin.math.max

/**
 * 카메라 이미지 좌표 ↔ 화면(프리뷰) 좌표 변환.
 *
 * 프리뷰는 FILL_CENTER 방식(화면을 꽉 채우고 넘치는 가장자리는 잘라냄)이라서
 * 이미지의 가운데 부분만 화면에 보여요.
 */
class ViewMapping(
    imageWidth: Float,
    imageHeight: Float,
    val viewWidth: Float,
    val viewHeight: Float,
) {
    private val scale = max(viewWidth / imageWidth, viewHeight / imageHeight)
    private val offsetX = (imageWidth * scale - viewWidth) / 2f
    private val offsetY = (imageHeight * scale - viewHeight) / 2f

    /** 이미지 좌표 → 화면 좌표 */
    fun toView(box: Box): Box = Box(
        left = box.left * scale - offsetX,
        top = box.top * scale - offsetY,
        right = box.right * scale - offsetX,
        bottom = box.bottom * scale - offsetY,
    )

    /** 화면 좌표 → 이미지 좌표 */
    fun toImage(box: Box): Box = Box(
        left = (box.left + offsetX) / scale,
        top = (box.top + offsetY) / scale,
        right = (box.right + offsetX) / scale,
        bottom = (box.bottom + offsetY) / scale,
    )

    /** 화면에 실제로 보이는 이미지 영역 */
    val visibleImageRegion: Box get() = toImage(Box(0f, 0f, viewWidth, viewHeight))
}

/** 줄의 가운데가 [region] 안에 있는 줄만 남겨요. 위치 정보가 없는 줄은 그대로 둬요. */
fun List<OcrLine>.centeredIn(region: Box): List<OcrLine> = filter { line ->
    val box = line.box ?: return@filter true
    region.contains(box.centerX, box.centerY)
}
