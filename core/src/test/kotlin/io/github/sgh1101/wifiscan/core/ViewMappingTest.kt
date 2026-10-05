package io.github.sgh1101.wifiscan.core

import org.junit.Assert.assertEquals
import org.junit.Test

class ViewMappingTest {

    private fun assertBox(expected: Box, actual: Box) {
        assertEquals(expected.left, actual.left, 0.01f)
        assertEquals(expected.top, actual.top, 0.01f)
        assertEquals(expected.right, actual.right, 0.01f)
        assertEquals(expected.bottom, actual.bottom, 0.01f)
    }

    @Test
    fun `세로로 긴 화면이면 이미지 좌우가 잘려요`() {
        // 이미지 720x1280(9:16), 화면 1080x2400(9:20)
        val mapping = ViewMapping(720f, 1280f, 1080f, 2400f)
        assertBox(Box(72f, 0f, 648f, 1280f), mapping.visibleImageRegion)
    }

    @Test
    fun `가로로 넓은 화면이면 이미지 위아래가 잘려요`() {
        val mapping = ViewMapping(1000f, 1000f, 2000f, 1000f)
        assertBox(Box(0f, 250f, 1000f, 750f), mapping.visibleImageRegion)
    }

    @Test
    fun `이미지와 화면 좌표를 오가도 같은 값이에요`() {
        val mapping = ViewMapping(720f, 1280f, 1080f, 2400f)
        val box = Box(100f, 200f, 300f, 260f)
        assertBox(box, mapping.toImage(mapping.toView(box)))
    }

    @Test
    fun `회전하면 가로세로가 바뀌어요`() {
        assertEquals(720 to 1280, uprightSize(1280, 720, 90))
        assertEquals(1280 to 720, uprightSize(1280, 720, 180))
        assertEquals(720 to 1280, uprightSize(1280, 720, 270))
    }

    @Test
    fun `가운데가 영역 안에 있는 줄만 남겨요`() {
        val lines = listOf(
            OcrLine("안", Box(10f, 10f, 30f, 20f)),
            OcrLine("밖", Box(200f, 200f, 220f, 210f)),
            OcrLine("위치 없음"),
        )
        val kept = lines.centeredIn(Box(0f, 0f, 100f, 100f)).map { it.text }
        assertEquals(listOf("안", "위치 없음"), kept)
    }
}
