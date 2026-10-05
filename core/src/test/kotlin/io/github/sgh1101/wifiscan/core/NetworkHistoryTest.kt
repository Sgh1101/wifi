package io.github.sgh1101.wifiscan.core

import org.junit.Assert.assertEquals
import org.junit.Test

class NetworkHistoryTest {

    private fun entry(ssid: String, at: Long, password: String = "pw$at", security: SecurityType = SecurityType.WPA2) =
        SavedNetwork(WifiCredentials(ssid, password, security), at)

    @Test
    fun `최신이 맨 앞이고 같은 이름은 하나만`() {
        var history = emptyList<SavedNetwork>()
        history = NetworkHistory.add(history, entry("A", 1))
        history = NetworkHistory.add(history, entry("B", 2))
        history = NetworkHistory.add(history, entry("A", 3))
        assertEquals(listOf("A", "B"), history.map { it.credentials.ssid })
        assertEquals(3L, history.first().savedAt)
    }

    @Test
    fun `최대 개수를 넘으면 오래된 것부터 빠져요`() {
        var history = emptyList<SavedNetwork>()
        for (i in 1..5) history = NetworkHistory.add(history, entry("N$i", i.toLong()), max = 3)
        assertEquals(listOf("N5", "N4", "N3"), history.map { it.credentials.ssid })
    }

    @Test
    fun `불러오는 중에 추가된 기록을 지키며 합쳐요`() {
        val merged = NetworkHistory.merge(listOf(entry("A", 9)), listOf(entry("B", 2), entry("A", 1)))
        assertEquals(listOf("A", "B"), merged.map { it.credentials.ssid })
        assertEquals(9L, merged.first().savedAt)
    }

    @Test
    fun `저장 형식으로 바꿨다가 되돌려도 같아요`() {
        val history = listOf(
            entry("우리집\t와이파이\n5G", 1700000000000, password = "p@ss\tword|;:\"", security = SecurityType.WPA3),
            entry("FreeZone", 1700000000001, password = "", security = SecurityType.OPEN),
        )
        assertEquals(history, NetworkHistory.decode(NetworkHistory.encode(history)))
    }

    @Test
    fun `망가진 줄은 건너뛰어요`() {
        val good = NetworkHistory.encode(listOf(entry("A", 1)))
        val decoded = NetworkHistory.decode("garbage\n$good\nx\ty\tWPA9\t1")
        assertEquals(listOf("A"), decoded.map { it.credentials.ssid })
    }
}
