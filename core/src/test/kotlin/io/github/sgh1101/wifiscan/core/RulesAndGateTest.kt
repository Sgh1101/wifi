package io.github.sgh1101.wifiscan.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesAndGateTest {

    // ---- 연속 3프레임 ----

    @Test
    fun `같은 결과가 3번 연속이면 통과`() {
        val gate = StableResultGate(3)
        assertFalse(gate.offer("a"))
        assertFalse(gate.offer("a"))
        assertTrue(gate.offer("a"))
        // 이미 통과한 뒤에는 다시 알리지 않아요.
        assertFalse(gate.offer("a"))
    }

    @Test
    fun `중간에 다른 결과가 끼면 처음부터`() {
        val gate = StableResultGate(3)
        gate.offer("a")
        gate.offer("a")
        assertFalse(gate.offer("b"))
        assertEquals(1, gate.streak)
        gate.offer("b")
        assertTrue(gate.offer("b"))
    }

    @Test
    fun `빈 프레임이 끼어도 처음부터`() {
        val gate = StableResultGate(3)
        gate.offer("a")
        gate.offer("a")
        assertFalse(gate.offer(null))
        assertEquals(0, gate.streak)
        assertFalse(gate.offer("a"))
    }

    // ---- 이름 규칙 ----

    @Test
    fun `이름은 비어 있으면 안 되고 32바이트까지`() {
        assertEquals(SsidIssue.EMPTY, WifiRules.ssidIssue(""))
        assertNull(WifiRules.ssidIssue("a".repeat(32)))
        assertEquals(SsidIssue.TOO_LONG, WifiRules.ssidIssue("a".repeat(33)))
        // 한글은 한 글자에 3바이트: 10글자 = 30바이트, 11글자 = 33바이트
        assertNull(WifiRules.ssidIssue("가".repeat(10)))
        assertEquals(SsidIssue.TOO_LONG, WifiRules.ssidIssue("가".repeat(11)))
    }

    // ---- 비밀번호 규칙 ----

    @Test
    fun `WPA2 비밀번호는 8자에서 63자`() {
        assertEquals(PasswordIssue.EMPTY, WifiRules.passwordIssue("", SecurityType.WPA2))
        assertEquals(PasswordIssue.TOO_SHORT, WifiRules.passwordIssue("1234567", SecurityType.WPA2))
        assertNull(WifiRules.passwordIssue("12345678", SecurityType.WPA2))
        assertNull(WifiRules.passwordIssue("a".repeat(63), SecurityType.WPA2))
        assertEquals(PasswordIssue.TOO_LONG, WifiRules.passwordIssue("a".repeat(64), SecurityType.WPA2))
    }

    @Test
    fun `WPA3는 짧은 비밀번호도 돼요`() {
        assertNull(WifiRules.passwordIssue("abc", SecurityType.WPA3))
    }

    @Test
    fun `한글 비밀번호는 저장할 수 없어요`() {
        assertEquals(PasswordIssue.NOT_ASCII, WifiRules.passwordIssue("비밀번호1234", SecurityType.WPA2))
    }

    @Test
    fun `개방형은 비밀번호가 없어도 돼요`() {
        assertNull(WifiRules.passwordIssue("", SecurityType.OPEN))
        assertTrue(WifiRules.isValid("FreeZone", "", SecurityType.OPEN))
    }

    // ---- 헷갈리는 글자 ----

    @Test
    fun `0 O o 와 1 l I 를 찾고 돌려가며 바꿔요`() {
        assertEquals(listOf(1, 3, 5), Confusables.indicesIn("a0bOc1"))
        assertEquals('O', Confusables.next('0'))
        assertEquals('o', Confusables.next('O'))
        assertEquals('0', Confusables.next('o'))
        assertEquals('l', Confusables.next('1'))
        assertEquals('x', Confusables.next('x'))
        assertEquals("abOd", Confusables.cycleAt("ab0d", 2))
    }
}
