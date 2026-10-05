package io.github.sgh1101.wifiscan.core

internal enum class LabelKind { SSID, PASSWORD }

/**
 * 한 줄 안에서 찾은 라벨.
 *
 * @property strong 확실한 라벨(SSID, Wi-Fi, 비밀번호, PW…)이면 true,
 *                  애매한 라벨(이름, ID, KEY, 암호…)이면 false
 * @property valueStart 값이 시작하는 위치 (라벨·대역 표시·구분자 다음)
 */
internal data class LabelHit(
    val kind: LabelKind,
    val strong: Boolean,
    val start: Int,
    val end: Int,
    val valueStart: Int,
    val band: WifiBand?,
    val explicitSeparator: Boolean,
)

/**
 * "SSID", "와이파이", "이름" → 이름 라벨,
 * "PW", "Password", "비번", "비밀번호" → 비밀번호 라벨을 찾아요.
 *
 * 글자 인식이 I를 1·l·|로, O를 0으로, S를 5로 잘못 읽는 경우도 라벨로 인정해요.
 */
internal object LabelScanner {
    private const val I = "[I1L|!]"
    private const val O = "[O0]"
    private const val S = "[S5]"
    private const val SP = "\\s?"

    private const val WIFI = "W$I$SP-?${SP}F$I"
    private const val WAIPAI = "와${SP}이${SP}파${SP}이"
    private const val MUSEON = "무선$SP(?:랜|LAN|네트워크)?"

    // "와이파이 비밀번호", "WiFi PW", "무선랜 암호"처럼 앞에 붙는 말
    private const val PW_PREFIX = "(?:(?:$WIFI|WLAN|$WAIPAI|$MUSEON|네트워크|NETWORK)$SP)?"
    private const val PW_STRONG =
        "(?:PA$S$S${SP}W${O}RD|PA$S$S${SP}C${O}DE|PA$S$S|PWD|P$SP/${SP}W|PW|비밀${SP}번호|비번|패스${SP}워드)"
    private const val PW_WEAK =
        "(?:암호|보안${SP}키|(?:(?:NETWORK|SECURITY|WPA[23]?|$WIFI)$SP)?KEY|WPA[23]?$SP-?${SP}PSK(?:${SP}KEY)?|PSK|네트워크${SP}키)"

    private const val SSID_STRONG =
        "(?:$S$S${I}D|$WIFI|$WAIPAI|$MUSEON$SP(?:이름|명)|네트워크$SP(?:이름|명)|NETWORK${SP}NAME|WLAN${SP}NAME)"
    private const val SSID_SUFFIX = "(?:$SP(?:NAME|ID|이름|아이디|명))?"
    private const val SSID_WEAK = "(?:NETWORK|WLAN|이름|NAME|아이디|ID)"

    // 그룹 1: 확실한 비번, 2: 애매한 비번, 3: 확실한 이름, 4: 애매한 이름
    private val LABEL = Regex(
        "(?<![A-Z0-9가-힣_\\-])" +
            "(?:($PW_PREFIX$PW_STRONG)|($PW_PREFIX$PW_WEAK)|($SSID_STRONG$SSID_SUFFIX)|($SSID_WEAK))" +
            "(?:[은는이가])?" +
            "(?![A-Z0-9가-힣_])",
    )

    // 라벨 바로 뒤의 대역 표시: "SSID(2.4G)", "SSID 5GHz :"
    private val BAND_AFTER_LABEL = Regex(
        "^\\s*(?:[(\\[（]\\s*(2\\.4|2|5|6)\\s*G(?:HZ)?\\s*[)\\]）]|(2\\.4|2|5|6)\\s*G(?:HZ)?(?=\\s*[:：;=]))",
    )
    private val SEPARATOR = Regex("^\\s*([:：;=]|[-–—|>→])?\\s*")

    // "무선랜 이름(SSID)", "비밀번호(Password)"처럼 괄호 안에 라벨을 한 번 더 쓴 부분
    private val PAREN_AFTER_LABEL = Regex("^\\s*[(\\[（]([^)\\]）]{1,24})[)\\]）]")

    // 첫 라벨 앞에 와도 되는 것들: 공백, 글머리표, 괄호, 번호
    private val LEADING_JUNK = Regex("^[\\s•·∙‧*※▶▷►▸■□◆◇○●◎★☆✓✔#>\\-–—\\[(（【〔<「『0-9.)]*$")

    // 이 말 뒤의 비밀번호는 와이파이 비밀번호가 아니에요 (예: 관리자 비밀번호)
    private val NOT_WIFI_PASSWORD = listOf(
        "관리자", "로그인", "웹", "접속", "계정", "사용자", "ADMIN", "LOGIN", "WEB", "USER", "ROOT", "WPS",
    )

    // 이 말 뒤의 KEY·PSK는 보안 방식 표시예요 (예: 보안 방식: WPA2-PSK)
    private val SECURITY_TYPE_CONTEXT = listOf(
        "보안", "인증", "방식", "암호화", "SECURITY", "AUTH", "TYPE", "ENCRYPTION", "MODE",
    )

    // 이 말 뒤의 이름·ID는 와이파이 이름이 아니에요 (예: 모델 이름, 관리자 ID)
    private val NOT_WIFI_NAME = listOf(
        "모델", "제품", "사용자", "관리자", "상호", "기기", "장치", "고객", "로그인",
        "MODEL", "PRODUCT", "USER", "ADMIN", "LOGIN", "DEVICE", "HOST", "MAC", "SERIAL", "FILE",
    )

    fun scan(text: String): List<LabelHit> {
        // 대문자로만 바꾼 비교용 문자열 (글자 수가 그대로라 위치가 원문과 같아요)
        val key = buildString(text.length) { text.forEach { append(it.uppercaseChar()) } }
        val hits = mutableListOf<LabelHit>()
        var consumedUntil = 0

        for (match in LABEL.findAll(key)) {
            val kind = if (match.groups[1] != null || match.groups[2] != null) LabelKind.PASSWORD else LabelKind.SSID
            val strong = match.groups[1] != null || match.groups[3] != null
            val start = match.range.first
            val end = match.range.last + 1
            if (start < consumedUntil) continue

            if (kind == LabelKind.PASSWORD && key.precededBy(start, NOT_WIFI_PASSWORD)) continue
            if (kind == LabelKind.PASSWORD && !strong && key.precededBy(start, SECURITY_TYPE_CONTEXT)) continue
            if (kind == LabelKind.SSID && !strong && key.precededBy(start, NOT_WIFI_NAME)) continue

            var position = end
            var band: WifiBand? = null
            fun readBand() {
                BAND_AFTER_LABEL.find(key.substring(position))?.let { bandMatch ->
                    band = WifiBand.parse(bandMatch.groupValues[1].ifEmpty { bandMatch.groupValues[2] })
                    position += bandMatch.value.length
                }
            }
            readBand()
            PAREN_AFTER_LABEL.find(key.substring(position))?.let { paren ->
                if (LABEL.containsMatchIn(paren.groupValues[1])) {
                    position += paren.value.length
                    readBand()
                }
            }
            consumedUntil = position
            val separator = SEPARATOR.find(key.substring(position))
            val separatorChar = separator?.groupValues?.get(1).orEmpty()
            val explicit = separatorChar.isNotEmpty() && separatorChar[0] in ":：;="
            position += separator?.value?.length ?: 0

            val previous = hits.lastOrNull()
            val valid = if (previous == null) {
                // 줄 맨 앞의 라벨이거나 "라벨:" 형태일 때만 인정해요. ("FREE WiFi Zone" 같은 문구는 무시)
                LEADING_JUNK.matches(text.substring(0, start)) || explicit
            } else {
                // 값 안에 라벨 같은 말이 섞인 경우("SSID: Cafe WiFi")는 무시해요.
                val between = text.substring(minOf(previous.valueStart, start), start)
                explicit || between.endsWithDelimiter() || (kind != previous.kind && strong)
            }
            if (valid) hits += LabelHit(kind, strong, start, end, position, band, explicit)
        }
        return hits
    }

    private fun String.precededBy(index: Int, words: List<String>): Boolean {
        val before = substring(0, index).trimEnd { it.isWhitespace() || it in ":：-(（[" }
        return words.any { before.endsWith(it) }
    }

    private fun String.endsWithDelimiter(): Boolean {
        if (Regex("\\s{2,}$").containsMatchIn(this)) return true
        val trimmed = trimEnd()
        return trimmed.isNotEmpty() && trimmed.last() in "/|,;·"
    }
}
