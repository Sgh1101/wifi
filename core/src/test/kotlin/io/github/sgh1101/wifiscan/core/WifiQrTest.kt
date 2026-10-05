package io.github.sgh1101.wifiscan.core

import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.client.result.ParsedResultType
import com.google.zxing.client.result.ResultParser
import com.google.zxing.client.result.WifiParsedResult
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import org.junit.Assert.assertEquals
import org.junit.Test

class WifiQrTest {

    @Test
    fun `WPA2 형식`() {
        val content = WifiQr.content(WifiCredentials("Cafe_5G", "abc12345", SecurityType.WPA2))
        assertEquals("WIFI:T:WPA;S:Cafe_5G;P:abc12345;;", content)
    }

    @Test
    fun `비밀번호 없는 와이파이`() {
        val content = WifiQr.content(WifiCredentials("FreeZone", "", SecurityType.OPEN))
        assertEquals("WIFI:T:nopass;S:FreeZone;;", content)
    }

    @Test
    fun `특수문자는 역슬래시로 감싸요`() {
        val b = '\\'
        assertEquals("a${b};b${b},c${b}:d${b}\"e${b}${b}f", WifiQr.escape("a;b,c:d\"e${b}f"))
    }

    /** 만든 QR을 다시 읽어서 (사진처럼) 같은 이름·비번이 나오는지 확인 */
    private fun decode(matrix: QrMatrix): String {
        val scale = 4
        val quiet = 4
        val side = (matrix.size + quiet * 2) * scale
        val pixels = IntArray(side * side) { 0xFFFFFFFF.toInt() }
        for (y in 0 until matrix.size) for (x in 0 until matrix.size) {
            if (!matrix[x, y]) continue
            for (dy in 0 until scale) for (dx in 0 until scale) {
                pixels[((y + quiet) * scale + dy) * side + (x + quiet) * scale + dx] = 0xFF000000.toInt()
            }
        }
        val bitmap = BinaryBitmap(HybridBinarizer(RGBLuminanceSource(side, side, pixels)))
        return QRCodeReader().decode(bitmap, mapOf(DecodeHintType.PURE_BARCODE to true)).text
    }

    @Test
    fun `만든 QR을 다시 읽으면 같은 와이파이 정보`() {
        val credentials = WifiCredentials("우리집 와이파이;5G", "p@ss:w,rd\"1", SecurityType.WPA2)
        val content = WifiQr.content(credentials)
        val decoded = decode(WifiQr.matrix(credentials))
        assertEquals(content, decoded)

        val parsed = ResultParser.parseResult(com.google.zxing.Result(decoded, null, null, null))
        assertEquals(ParsedResultType.WIFI, parsed.type)
        parsed as WifiParsedResult
        assertEquals(credentials.ssid, parsed.ssid)
        assertEquals(credentials.password, parsed.password)
        assertEquals("WPA", parsed.networkEncryption)
    }
}
