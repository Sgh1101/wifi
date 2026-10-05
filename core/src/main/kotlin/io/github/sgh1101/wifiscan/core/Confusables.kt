package io.github.sgh1101.wifiscan.core

/** 글자 인식이 자주 헷갈리는 글자: 0·O·o, 1·l·I */
object Confusables {
    private val groups = listOf(
        listOf('0', 'O', 'o'),
        listOf('1', 'l', 'I'),
    )

    fun isConfusable(c: Char): Boolean = groups.any { c in it }

    /** 같은 무리의 다음 글자 (0 → O → o → 0). 헷갈리는 글자가 아니면 그대로. */
    fun next(c: Char): Char {
        val group = groups.firstOrNull { c in it } ?: return c
        return group[(group.indexOf(c) + 1) % group.size]
    }

    /** 헷갈리는 글자의 위치들 */
    fun indicesIn(text: String): List<Int> = text.indices.filter { isConfusable(text[it]) }

    /** [index] 글자를 다음 후보로 바꾼 문자열 */
    fun cycleAt(text: String, index: Int): String {
        if (index !in text.indices) return text
        return text.substring(0, index) + next(text[index]) + text.substring(index + 1)
    }
}
