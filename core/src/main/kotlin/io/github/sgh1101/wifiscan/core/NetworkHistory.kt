package io.github.sgh1101.wifiscan.core

import java.util.Base64

/** 최근 기록 한 줄 */
data class SavedNetwork(val credentials: WifiCredentials, val savedAt: Long)

/**
 * 최근 기록 목록 다루기 (최신이 맨 앞, 같은 이름은 하나만).
 * 저장할 때는 줄마다 이름·비번을 Base64로 적는 단순한 형식을 써요. (앱이 이걸 다시 암호화해서 저장해요)
 */
object NetworkHistory {
    const val MAX_ENTRIES = 20

    fun add(history: List<SavedNetwork>, entry: SavedNetwork, max: Int = MAX_ENTRIES): List<SavedNetwork> =
        (listOf(entry) + history.filterNot { it.credentials.ssid == entry.credentials.ssid }).take(max)

    /** 불러오는 동안 새로 추가된 기록([newer])을 잃지 않게 합쳐요. */
    fun merge(newer: List<SavedNetwork>, older: List<SavedNetwork>, max: Int = MAX_ENTRIES): List<SavedNetwork> =
        (newer + older).distinctBy { it.credentials.ssid }.take(max)

    fun encode(history: List<SavedNetwork>): String = history.joinToString("\n") { entry ->
        listOf(
            b64(entry.credentials.ssid),
            b64(entry.credentials.password),
            entry.credentials.security.name,
            entry.savedAt.toString(),
        ).joinToString("\t")
    }

    /** 망가진 줄은 건너뛰어요. */
    fun decode(text: String): List<SavedNetwork> = text.lineSequence()
        .filter { it.isNotBlank() }
        .mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size != 4) return@mapNotNull null
            runCatching {
                SavedNetwork(
                    credentials = WifiCredentials(
                        ssid = unb64(parts[0]),
                        password = unb64(parts[1]),
                        security = SecurityType.valueOf(parts[2]),
                    ),
                    savedAt = parts[3].toLong(),
                )
            }.getOrNull()
        }
        .toList()

    private fun b64(value: String): String = Base64.getEncoder().encodeToString(value.toByteArray(Charsets.UTF_8))

    private fun unb64(value: String): String = String(Base64.getDecoder().decode(value), Charsets.UTF_8)
}
