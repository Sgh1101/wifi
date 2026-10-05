package io.github.sgh1101.wifiscan.core

import kotlin.math.max
import kotlin.math.min

/**
 * 글자 인식 결과(줄 목록)에서 와이파이 이름과 비밀번호를 찾아요.
 *
 * - "SSID, WiFi, 와이파이, 이름" 옆 글자 → 이름
 * - "PW, Password, 비번, 비밀번호" 옆 글자 → 비밀번호
 * - 값이 라벨 오른쪽 칸이나 아랫줄에 따로 있어도 위치(박스)로 찾아요.
 * - 공유기 스티커처럼 2.4G/5G 이름이 둘 다 있으면 둘 다 후보로 줘요.
 * - 라벨이 없으면 직접 고를 수 있도록 글자 조각([Extraction.tokens])만 줘요.
 */
object CredentialExtractor {

    private const val MAX_VALUE_LENGTH = 64
    private const val MAX_TOKENS = 30

    private class ParsedLine(val line: OcrLine, val hits: List<LabelHit>) {
        val text: String get() = line.text
        val box: Box? get() = line.box
        val isLabelLine: Boolean get() = hits.isNotEmpty()
    }

    private class Field(
        val hit: LabelHit,
        val lineIndex: Int,
        val isLastInLine: Boolean,
        var value: String,
    ) {
        var valueLine: Int? = null
        val siblings = mutableListOf<String>()
    }

    fun extract(lines: List<OcrLine>): Extraction {
        val parsed = lines
            .map { it.copy(text = it.text.trim()) }
            .filter { it.text.isNotEmpty() }
            .map { ParsedLine(it, LabelScanner.scan(it.text)) }

        val fields = mutableListOf<Field>()
        parsed.forEachIndexed { index, line ->
            line.hits.forEachIndexed { h, hit ->
                val end = line.hits.getOrNull(h + 1)?.start ?: line.text.length
                val raw = if (hit.valueStart < end) line.text.substring(hit.valueStart, end) else ""
                fields += Field(hit, index, isLastInLine = h == line.hits.lastIndex, value = cleanValue(raw))
            }
        }

        val used = mutableSetOf<Int>()

        // "ID / PW" 처럼 라벨만 있는 줄 바로 아래에 "cafe / 1234" 처럼 값이 같은 순서로 있는 경우
        parsed.forEachIndexed { index, line ->
            val lineFields = fields.filter { it.lineIndex == index }
            if (lineFields.size < 2 || lineFields.any { it.value.isNotEmpty() }) return@forEachIndexed
            val below = findLineBelow(index, parsed, used) ?: return@forEachIndexed
            val parts = parsed[below].text.split(COLUMN_SPLIT).map { cleanValue(it) }.filter { it.isNotEmpty() }
            if (parts.size != lineFields.size) return@forEachIndexed
            lineFields.zip(parts).forEach { (field, part) ->
                field.value = part
                field.valueLine = below
            }
            used += below
        }

        // 값이 같은 줄에 없으면 오른쪽 칸 → 아랫줄 순서로 찾아요.
        for (field in fields) {
            if (field.value.isNotEmpty() || !field.isLastInLine) continue
            val valueIndex = findValueLine(field.lineIndex, parsed, used) ?: continue
            field.value = cleanValue(parsed[valueIndex].text)
            field.valueLine = valueIndex
            used += valueIndex
        }

        // 이름 바로 아래에 비슷한 이름이 또 있으면(2.4G/5G) 함께 후보로
        for (field in fields) {
            if (field.hit.kind != LabelKind.SSID || field.value.isEmpty()) continue
            splitSiblings(field)
            val anchor = field.valueLine ?: field.lineIndex
            val below = findLineBelow(anchor, parsed, used) ?: continue
            val candidate = cleanValue(parsed[below].text)
            if (looksLikeSibling(field.value, candidate)) {
                field.siblings += candidate
                used += below
            }
        }

        // 비밀번호 라벨이 없어도 "No password required" 같은 문구가 있으면 개방형 와이파이
        val password = pickPassword(fields)
            ?: if (parsed.any { NO_PASSWORD_PHRASE.containsMatchIn(it.text) }) "" else null

        return Extraction(
            ssids = pickSsids(fields),
            password = password,
            tokens = collectTokens(parsed),
        )
    }

    private val COLUMN_SPLIT = Regex("\\s*[/|]\\s*|\\s{2,}")

    private fun pickSsids(fields: List<Field>): List<SsidCandidate> {
        val named = fields.filter {
            it.hit.kind == LabelKind.SSID && it.value.isNotEmpty() && it.value.length <= MAX_VALUE_LENGTH
        }
        val chosen = named.filter { it.hit.strong }.ifEmpty { named }
        return chosen
            .flatMap { field ->
                listOf(SsidCandidate(field.value, field.hit.band ?: detectBand(field.value))) +
                    field.siblings.map { SsidCandidate(it, detectBand(it)) }
            }
            .distinctBy { it.ssid }
    }

    private fun pickPassword(fields: List<Field>): String? {
        val found = fields.filter {
            it.hit.kind == LabelKind.PASSWORD && it.value.isNotEmpty() && it.value.length <= MAX_VALUE_LENGTH
        }
        val best = found.firstOrNull { it.hit.strong } ?: found.firstOrNull() ?: return null
        return if (isNoPassword(best.value)) "" else best.value
    }

    /** "KT_GiGA_2G_xxx / KT_GiGA_5G_xxx"처럼 한 줄에 이름 두 개가 있는 경우 */
    private fun splitSiblings(field: Field) {
        val parts = field.value.split(Regex("\\s+[/|]\\s+")).map { cleanValue(it) }.filter { it.isNotEmpty() }
        if (parts.size < 2) return
        if (parts.drop(1).all { looksLikeSibling(parts[0], it) }) {
            field.value = parts[0]
            field.siblings += parts.drop(1)
        }
    }

    // ---- 위치로 값 찾기 ----

    private fun findValueLine(labelIndex: Int, lines: List<ParsedLine>, used: Set<Int>): Int? {
        val labelBox = lines[labelIndex].box
            ?: return (labelIndex + 1).takeIf { it < lines.size && it !in used && !lines[it].isLabelLine }
        return findRight(labelIndex, labelBox, lines, used) ?: findBelow(labelIndex, labelBox, lines, used)
    }

    /** 같은 높이, 오른쪽에 있는 가장 가까운 줄 (사이에 다른 라벨이 없을 때) */
    private fun findRight(labelIndex: Int, label: Box, lines: List<ParsedLine>, used: Set<Int>): Int? {
        val h = label.height
        val candidates = lines.indices.filter { j ->
            val box = lines[j].box
            j != labelIndex && j !in used && !lines[j].isLabelLine && box != null &&
                verticalOverlap(label, box) >= 0.5f * min(label.height, box.height) &&
                box.left >= label.right - 0.5f * h &&
                box.left - label.right <= 15f * h
        }
        return candidates
            .filter { j ->
                val box = lines[j].box!!
                lines.indices.none { k ->
                    val other = lines[k].box
                    k != labelIndex && lines[k].isLabelLine && other != null &&
                        verticalOverlap(label, other) > 0f && other.left >= label.right && other.right <= box.left
                }
            }
            .minByOrNull { lines[it].box!!.left - label.right }
    }

    /** 바로 아랫줄 (사이에 다른 라벨이 없을 때) */
    private fun findBelow(labelIndex: Int, label: Box, lines: List<ParsedLine>, used: Set<Int>): Int? {
        val h = label.height
        val candidates = lines.indices.filter { j ->
            val box = lines[j].box
            j != labelIndex && j !in used && !lines[j].isLabelLine && box != null &&
                box.top >= label.centerY &&
                box.top - label.bottom <= 1.8f * h &&
                box.left <= label.right + 2f * h &&
                box.right >= label.left - h
        }
        return candidates
            .filter { j -> !labelBetweenVertically(labelIndex, lines[j].box!!, label, lines) }
            .minByOrNull { lines[it].box!!.top - label.bottom }
    }

    /** 이름 값 바로 아래 줄 (2.4G/5G 두 번째 이름 찾기용) */
    private fun findLineBelow(anchorIndex: Int, lines: List<ParsedLine>, used: Set<Int>): Int? {
        val anchor = lines[anchorIndex].box
            ?: return (anchorIndex + 1).takeIf { it < lines.size && it !in used && !lines[it].isLabelLine }
        val h = anchor.height
        return lines.indices
            .filter { j ->
                val box = lines[j].box
                j != anchorIndex && j !in used && !lines[j].isLabelLine && box != null &&
                    box.top >= anchor.centerY &&
                    box.top - anchor.bottom <= 1.2f * h &&
                    box.left < anchor.right && box.right > anchor.left
            }
            .filter { j -> !labelBetweenVertically(anchorIndex, lines[j].box!!, anchor, lines) }
            .minByOrNull { lines[it].box!!.top - anchor.bottom }
    }

    private fun labelBetweenVertically(fromIndex: Int, target: Box, from: Box, lines: List<ParsedLine>): Boolean =
        lines.indices.any { k ->
            val other = lines[k].box
            k != fromIndex && lines[k].isLabelLine && other != null &&
                other.centerY > from.bottom && other.centerY < target.top &&
                other.left < target.right && other.right > target.left
        }

    private fun verticalOverlap(a: Box, b: Box): Float = max(0f, min(a.bottom, b.bottom) - max(a.top, b.top))

    // ---- 값 다듬기 ----

    private val LEADING_JUNK = Regex("^[\\s:：;=\\-–—|>→·.,)）\\]】」』]+")
    private val TRAILING_JUNK = Regex("[\\s/|,;·]+$")
    private val KOREAN_ENDING = Regex("\\s*(?:입니다|이에요|예요)[.!]?$")
    private const val QUOTES = "\"'“”‘’「」『』"

    internal fun cleanValue(raw: String): String {
        var value = raw.replace(LEADING_JUNK, "").replace(TRAILING_JUNK, "")
        value = value.replace(KOREAN_ENDING, "").replace(TRAILING_JUNK, "")
        if (value.length >= 2 && value.first() in QUOTES && value.last() in QUOTES) {
            value = value.substring(1, value.length - 1)
        }
        return value.trim()
    }

    // 비밀번호 값이 이렇게 쓰여 있으면 비밀번호 없는(개방형) 와이파이예요.
    private val NO_PASSWORD_VALUE = Regex(
        "^(?:없(?:음|어요|습니다|다)?|필요\\s*없(?:음|어요|습니다|다)?|무료|NONE|NO|N/?A|FREE|OPEN|-|X|" +
            "NOT\\s*REQUIRED|NO\\s*PASSWORD)[.!)\\s]*$",
    )

    // 라벨 없이 문장으로 쓴 경우: "No password required", "비밀번호 필요 없어요"
    private val NO_PASSWORD_PHRASE = Regex(
        "(?i)\\bno\\s+password\\b|\\bpassword\\s+(?:is\\s+)?not\\s+required\\b|" +
            "(?:비밀번호|비번|암호)\\s*(?:[이가]\\s*)?(?:필요\\s*)?없",
    )

    internal fun isNoPassword(value: String): Boolean = NO_PASSWORD_VALUE.matches(value.uppercase().trim())

    private val BAND_IN_TEXT = Regex("(?<![0-9.])(2\\.4|2|5|6)\\s?G(?:HZ)?(?![A-Z0-9])")

    /** 이름에 들어 있는 대역 표시(_2G, 5G, 2.4GHz…)를 읽어요. */
    fun detectBand(ssid: String): WifiBand? =
        BAND_IN_TEXT.find(ssid.uppercase())?.let { WifiBand.parse(it.groupValues[1]) }

    /** 2.4G/5G 짝처럼 앞부분이 같은 비슷한 이름인지 */
    internal fun looksLikeSibling(first: String, other: String): Boolean {
        if (other.isEmpty() || other == first || other.length > 40) return false
        if (other.contains(' ') != first.contains(' ')) return false
        val prefix = first.uppercase().commonPrefixWith(other.uppercase()).length
        val bandA = detectBand(first)
        val bandB = detectBand(other)
        if (bandA != null && bandB != null && bandA != bandB) return prefix >= 2
        return prefix >= 4 && prefix * 2 >= min(first.length, other.length)
    }

    // ---- 직접 고르기용 글자 조각 ----

    private fun collectTokens(lines: List<ParsedLine>): List<String> {
        val tokens = LinkedHashSet<String>()
        for (line in lines) {
            val segments = if (line.hits.isEmpty()) {
                listOf(line.text)
            } else {
                buildList {
                    add(line.text.substring(0, line.hits.first().start))
                    line.hits.forEachIndexed { h, hit ->
                        val end = line.hits.getOrNull(h + 1)?.start ?: line.text.length
                        if (hit.valueStart < end) add(line.text.substring(hit.valueStart, end))
                    }
                }
            }
            for (segment in segments) {
                val value = cleanValue(segment)
                if (value.length < 2 || value.length > MAX_VALUE_LENGTH || value.none { it.isLetterOrDigit() }) continue
                tokens += value
                if (value.contains(' ')) {
                    value.split(Regex("\\s+"))
                        .map { cleanValue(it) }
                        .filter { it.length >= 2 && it.any(Char::isLetterOrDigit) }
                        .forEach { tokens += it }
                }
            }
        }
        return tokens.take(MAX_TOKENS)
    }
}
