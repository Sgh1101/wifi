package io.github.sgh1101.wifiscan.core

enum class SsidIssue { EMPTY, TOO_LONG }

enum class PasswordIssue { EMPTY, TOO_SHORT, TOO_LONG, NOT_ASCII }

/** 안드로이드가 받아주는 와이파이 이름·비밀번호 규칙 */
object WifiRules {
    const val MAX_SSID_BYTES = 32
    const val WPA2_MIN_LENGTH = 8
    const val WPA3_MIN_LENGTH = 1
    const val MAX_PASSPHRASE_LENGTH = 63

    fun ssidIssue(ssid: String): SsidIssue? = when {
        ssid.isEmpty() -> SsidIssue.EMPTY
        ssid.toByteArray(Charsets.UTF_8).size > MAX_SSID_BYTES -> SsidIssue.TOO_LONG
        else -> null
    }

    fun minLength(security: SecurityType): Int = when (security) {
        SecurityType.WPA2 -> WPA2_MIN_LENGTH
        SecurityType.WPA3 -> WPA3_MIN_LENGTH
        SecurityType.OPEN -> 0
    }

    fun passwordIssue(password: String, security: SecurityType): PasswordIssue? = when {
        security == SecurityType.OPEN -> null
        password.isEmpty() -> PasswordIssue.EMPTY
        // 영문·숫자·기호(ASCII)만 쓸 수 있어요.
        password.any { it.code !in 0x20..0x7E } -> PasswordIssue.NOT_ASCII
        password.length < minLength(security) -> PasswordIssue.TOO_SHORT
        password.length > MAX_PASSPHRASE_LENGTH -> PasswordIssue.TOO_LONG
        else -> null
    }

    fun isValid(ssid: String, password: String, security: SecurityType): Boolean =
        ssidIssue(ssid) == null && passwordIssue(password, security) == null
}
