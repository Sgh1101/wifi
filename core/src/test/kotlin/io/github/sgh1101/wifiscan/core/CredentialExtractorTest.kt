package io.github.sgh1101.wifiscan.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CredentialExtractorTest {

    private fun extract(vararg lines: String) = CredentialExtractor.extract(lines.map { OcrLine(it) })

    /** 위치가 있는 줄: (글자, 왼쪽, 위, 오른쪽, 아래) */
    private fun line(text: String, left: Int, top: Int, right: Int, bottom: Int) =
        OcrLine(text, Box(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat()))

    private fun Extraction.names() = ssids.map { it.ssid }

    // ---- 기본 ----

    @Test
    fun `카페 안내문 - 영어 라벨`() {
        val result = extract("WiFi : Cafe_Moa_5G", "PW : 12345678")
        assertEquals(listOf("Cafe_Moa_5G"), result.names())
        assertEquals(WifiBand.GHZ_5, result.ssids[0].band)
        assertEquals("12345678", result.password)
        assertTrue(result.isComplete)
    }

    @Test
    fun `한국어 라벨`() {
        val result = extract("와이파이 이름: 스타카페", "비밀번호: star1234!")
        assertEquals(listOf("스타카페"), result.names())
        assertEquals("star1234!", result.password)
    }

    @Test
    fun `비번 줄임말과 SSID`() {
        val result = extract("SSID: home_net", "비번 qwer1234")
        assertEquals(listOf("home_net"), result.names())
        assertEquals("qwer1234", result.password)
    }

    @Test
    fun `한 줄에 ID와 PW가 같이 있음`() {
        val result = extract("ID: cafe24 / PW: 0101234567")
        assertEquals(listOf("cafe24"), result.names())
        assertEquals("0101234567", result.password)
    }

    @Test
    fun `한 줄에 구분자 없이 ID와 PW`() {
        val result = extract("ID cafe24 PW 0101234567")
        assertEquals(listOf("cafe24"), result.names())
        assertEquals("0101234567", result.password)
    }

    @Test
    fun `Password 전체 단어와 Network 라벨`() {
        val result = extract("Network: GuestWiFi", "Password: welcome123")
        assertEquals(listOf("GuestWiFi"), result.names())
        assertEquals("welcome123", result.password)
    }

    @Test
    fun `와이파이 비밀번호 처럼 앞에 와이파이가 붙은 비번 라벨`() {
        val result = extract("Wi-Fi: Office", "Wi-Fi PW: zxcv0987")
        assertEquals(listOf("Office"), result.names())
        assertEquals("zxcv0987", result.password)
    }

    @Test
    fun `조사와 끝맺음 말이 붙은 안내문`() {
        val result = extract("와이파이는 cafe_guest", "비밀번호는 guest1234입니다")
        assertEquals(listOf("cafe_guest"), result.names())
        assertEquals("guest1234", result.password)
    }

    @Test
    fun `OCR이 SSID의 I를 l로 읽어도 라벨로 인정`() {
        val result = extract("SSlD: home", "PW: 1234abcd")
        assertEquals(listOf("home"), result.names())
        assertEquals("1234abcd", result.password)
    }

    @Test
    fun `따옴표는 벗겨요`() {
        val result = extract("SSID: \"MyHome\"", "PW: 'abc12345'")
        assertEquals(listOf("MyHome"), result.names())
        assertEquals("abc12345", result.password)
    }

    // ---- 공유기 스티커: 2.4G / 5G ----

    @Test
    fun `대역 표시가 붙은 SSID 두 개`() {
        val result = extract("SSID(2.4G): iptime_A1B2", "SSID(5G): iptime_A1B2_5G", "Password: qwer1234")
        assertEquals(listOf("iptime_A1B2", "iptime_A1B2_5G"), result.names())
        assertEquals(WifiBand.GHZ_2_4, result.ssids[0].band)
        assertEquals(WifiBand.GHZ_5, result.ssids[1].band)
        assertEquals("qwer1234", result.password)
    }

    @Test
    fun `SSID 라벨 하나 아래에 이름 두 개 (KT 스티커)`() {
        val result = CredentialExtractor.extract(
            listOf(
                line("SSID", 40, 100, 120, 130),
                line("KT_GiGA_2G_Wave2_7A1B", 200, 100, 560, 130),
                line("KT_GiGA_5G_Wave2_7A1B", 200, 140, 560, 170),
                line("보안키", 40, 190, 130, 220),
                line("dd5f01ab9c", 200, 190, 400, 220),
            ),
        )
        assertEquals(listOf("KT_GiGA_2G_Wave2_7A1B", "KT_GiGA_5G_Wave2_7A1B"), result.names())
        assertEquals(WifiBand.GHZ_2_4, result.ssids[0].band)
        assertEquals(WifiBand.GHZ_5, result.ssids[1].band)
        assertEquals("dd5f01ab9c", result.password)
    }

    @Test
    fun `한 줄에 슬래시로 나뉜 이름 두 개`() {
        val result = extract("SSID: SK_WiFiGIGA7A1B_2.4G / SK_WiFiGIGA7A1B_5G", "WPA2-PSK: abcd5678")
        assertEquals(listOf("SK_WiFiGIGA7A1B_2.4G", "SK_WiFiGIGA7A1B_5G"), result.names())
        assertEquals("abcd5678", result.password)
    }

    @Test
    fun `라벨 열과 값 열이 따로 인식된 표`() {
        // ML Kit이 라벨 열과 값 열을 다른 블록으로 나눈 경우 (순서도 열 단위)
        val result = CredentialExtractor.extract(
            listOf(
                line("SSID", 40, 100, 120, 130),
                line("Password", 40, 150, 200, 180),
                line("CafeNet", 260, 100, 400, 130),
                line("12345678", 260, 150, 420, 180),
            ),
        )
        assertEquals(listOf("CafeNet"), result.names())
        assertEquals("12345678", result.password)
    }

    @Test
    fun `라벨 아래 줄에 값이 있는 세로 배치`() {
        val result = CredentialExtractor.extract(
            listOf(
                line("WiFi", 100, 100, 180, 130),
                line("Cafe_Bloom", 100, 140, 300, 170),
                line("PW", 100, 200, 140, 230),
                line("bloom2024", 100, 240, 280, 270),
            ),
        )
        assertEquals(listOf("Cafe_Bloom"), result.names())
        assertEquals("bloom2024", result.password)
    }

    @Test
    fun `위치 정보가 없으면 다음 줄을 값으로`() {
        val result = extract("WiFi", "Cafe_Bloom", "PW", "bloom2024")
        assertEquals(listOf("Cafe_Bloom"), result.names())
        assertEquals("bloom2024", result.password)
    }

    // ---- 헷갈리는 라벨 걸러내기 ----

    @Test
    fun `관리자 비밀번호는 와이파이 비밀번호가 아니에요`() {
        val result = extract("SSID: Home", "관리자 비밀번호: admin123", "무선 비밀번호: home5678")
        assertEquals("home5678", result.password)
    }

    @Test
    fun `Admin Password도 무시`() {
        val result = extract("Admin Password: admin", "SSID: Home", "PW: home5678")
        assertEquals(listOf("Home"), result.names())
        assertEquals("home5678", result.password)
    }

    @Test
    fun `WPS PIN은 비밀번호가 아니에요`() {
        val result = extract("SSID: Home", "WPS PIN: 12345670")
        assertEquals(listOf("Home"), result.names())
        assertNull(result.password)
        assertFalse(result.isComplete)
    }

    @Test
    fun `보안 방식 표시는 비밀번호 라벨이 아니에요`() {
        val result = extract("SSID: Home", "보안 방식: WPA2-PSK", "Password: abcd1234")
        assertEquals("abcd1234", result.password)
    }

    @Test
    fun `모델 이름은 와이파이 이름이 아니에요`() {
        val result = extract("모델 이름: A3004NS", "와이파이: MyRouter", "비번: router99")
        assertEquals(listOf("MyRouter"), result.names())
    }

    @Test
    fun `제목의 FREE WiFi는 라벨이 아니에요`() {
        val result = extract("FREE WiFi Zone", "ID: cafe_5G", "PW: 11112222")
        assertEquals(listOf("cafe_5G"), result.names())
        assertEquals("11112222", result.password)
    }

    @Test
    fun `이름 안에 WiFi가 들어 있어도 잘리지 않아요`() {
        val result = extract("SSID: Cafe WiFi", "PW: 11112222")
        assertEquals(listOf("Cafe WiFi"), result.names())
    }

    @Test
    fun `밑줄로 붙은 WiFi도 이름의 일부`() {
        val result = extract("SSID: Hotel_WiFi", "Password: hotel1234")
        assertEquals(listOf("Hotel_WiFi"), result.names())
        assertEquals("hotel1234", result.password)
    }

    @Test
    fun `비밀번호에 password가 들어 있어도 괜찮아요`() {
        val result = extract("SSID: Home", "PW: password1")
        assertEquals("password1", result.password)
    }

    // ---- 비밀번호 없음 / 못 찾음 ----

    @Test
    fun `비밀번호 없음은 개방형 와이파이`() {
        val result = extract("WiFi: FreeZone", "비밀번호 없음")
        assertEquals(listOf("FreeZone"), result.names())
        assertEquals("", result.password)
        assertTrue(result.isComplete)
    }

    @Test
    fun `비밀번호 필요 없어요도 개방형`() {
        val result = extract("WiFi: FreeZone", "비밀번호 필요 없어요")
        assertEquals("", result.password)
    }

    @Test
    fun `라벨 없이 No password required 문장만 있어도 개방형`() {
        val result = extract("Free Wi-Fi", "Network: Starbucks", "No password required")
        assertEquals(listOf("Starbucks"), result.names())
        assertEquals("", result.password)
    }

    @Test
    fun `괄호 안에 라벨을 한 번 더 쓴 경우`() {
        val result = extract("무선랜 이름(SSID) : iptime", "무선랜 암호(Password) : abcd1234")
        assertEquals(listOf("iptime"), result.names())
        assertEquals("abcd1234", result.password)
    }

    @Test
    fun `ID PW 머리줄 아래에 값이 같은 순서로`() {
        val result = extract("ID / PW", "cafe_wifi / 12341234")
        assertEquals(listOf("cafe_wifi"), result.names())
        assertEquals("12341234", result.password)
    }

    @Test
    fun `라벨이 없으면 후보만 줘요`() {
        val result = extract("cafe_guest", "guest1234")
        assertTrue(result.ssids.isEmpty())
        assertNull(result.password)
        assertEquals(listOf("cafe_guest", "guest1234"), result.tokens)
    }

    @Test
    fun `후보 글자에서는 라벨을 빼고 띄어쓰기로도 나눠요`() {
        val result = extract("SSID: abc", "PW: 1234 5678")
        assertTrue(result.tokens.containsAll(listOf("abc", "1234 5678", "1234", "5678")))
        assertFalse(result.tokens.any { it.contains("SSID") || it.contains("PW") })
    }

    @Test
    fun `같은 결과면 열쇠가 같아요`() {
        val a = extract("WiFi: A", "PW: 12345678")
        val b = extract("WiFi : A", "PW 12345678")
        assertEquals(a.stableKey, b.stableKey)
        assertNull(extract("WiFi: A").stableKey)
    }

    // ---- 대역 읽기 ----

    @Test
    fun `이름에서 대역을 읽어요`() {
        assertEquals(WifiBand.GHZ_2_4, CredentialExtractor.detectBand("KT_GiGA_2G_Wave2"))
        assertEquals(WifiBand.GHZ_5, CredentialExtractor.detectBand("iptime5G"))
        assertEquals(WifiBand.GHZ_2_4, CredentialExtractor.detectBand("SK_WiFi_2.4GHz"))
        assertNull(CredentialExtractor.detectBand("5GUYS"))
        assertNull(CredentialExtractor.detectBand("U+Net7A1B"))
    }
}
