package io.github.sgh1101.wifiscan.core

/** 와이파이 주파수 대역 (공유기 스티커의 2.4G / 5G 표시) */
enum class WifiBand(val label: String) {
    GHZ_2_4("2.4G"),
    GHZ_5("5G"),
    GHZ_6("6G"),
    ;

    companion object {
        internal fun parse(number: String): WifiBand? = when (number) {
            "2", "2.4" -> GHZ_2_4
            "5" -> GHZ_5
            "6" -> GHZ_6
            else -> null
        }
    }
}

/** 보안 방식. 기본은 WPA2예요. */
enum class SecurityType { WPA2, WPA3, OPEN }

/** 와이파이 이름 후보 */
data class SsidCandidate(val ssid: String, val band: WifiBand? = null)

/** 글자 인식 결과에서 찾은 와이파이 정보 */
data class Extraction(
    /** 라벨로 찾은 이름 후보 (2.4G/5G처럼 여러 개일 수 있어요) */
    val ssids: List<SsidCandidate>,
    /** 라벨로 찾은 비밀번호. 못 찾으면 null, "비밀번호 없음"이면 빈 문자열 */
    val password: String?,
    /** 직접 고를 수 있게 보여줄 인식된 글자 조각들 (라벨은 뺐어요) */
    val tokens: List<String>,
) {
    /** 이름과 비밀번호를 둘 다 찾았는지 */
    val isComplete: Boolean get() = ssids.isNotEmpty() && password != null

    /** 연속 프레임 비교용 열쇠. 같은 결과면 같은 값이에요. */
    val stableKey: String?
        get() = if (isComplete) ssids.joinToString("\n") { it.ssid } + "\u0000" + password else null

    companion object {
        val EMPTY = Extraction(emptyList(), null, emptyList())
    }
}
