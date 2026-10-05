package io.github.sgh1101.wifiscan.core

import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.google.zxing.qrcode.encoder.Encoder

/** 저장·공유할 와이파이 정보 */
data class WifiCredentials(val ssid: String, val password: String, val security: SecurityType)

/** QR 코드의 칸들 (true = 검은 칸). 바깥 여백은 들어 있지 않아요. */
class QrMatrix internal constructor(val size: Int, private val cells: BooleanArray) {
    operator fun get(x: Int, y: Int): Boolean = cells[y * size + x]
}

/**
 * 다른 폰의 기본 카메라로 비추면 바로 연결되는 와이파이 QR.
 * 형식: WIFI:T:WPA;S:이름;P:비밀번호;;
 */
object WifiQr {

    fun content(credentials: WifiCredentials): String {
        val type = when (credentials.security) {
            SecurityType.WPA2 -> "WPA"
            SecurityType.WPA3 -> "SAE"
            SecurityType.OPEN -> "nopass"
        }
        return buildString {
            append("WIFI:T:").append(type)
            append(";S:").append(escape(credentials.ssid)).append(';')
            if (credentials.security != SecurityType.OPEN) {
                append("P:").append(escape(credentials.password)).append(';')
            }
            append(';')
        }
    }

    /** \ ; , " : 는 앞에 \ 를 붙여야 해요. */
    internal fun escape(value: String): String = buildString(value.length) {
        for (c in value) {
            if (c == '\\' || c == ';' || c == ',' || c == '"' || c == ':') append('\\')
            append(c)
        }
    }

    fun matrix(content: String): QrMatrix {
        val hints = mapOf(EncodeHintType.CHARACTER_SET to "UTF-8")
        val qr = Encoder.encode(content, ErrorCorrectionLevel.M, hints).matrix
        val size = qr.width
        val cells = BooleanArray(size * size) { i -> qr.get(i % size, i / size).toInt() == 1 }
        return QrMatrix(size, cells)
    }

    fun matrix(credentials: WifiCredentials): QrMatrix = matrix(content(credentials))
}
