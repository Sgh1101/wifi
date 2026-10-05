package io.github.sgh1101.wifiscan.core

/**
 * 같은 결과가 [required]번 연속으로 나올 때만 통과시켜서 잘못 읽은 결과가 뜨는 걸 줄여요.
 * 결과가 다르거나 비어 있는 프레임이 끼면 처음부터 다시 세요.
 */
class StableResultGate(private val required: Int = 3) {
    private var lastKey: String? = null

    /** 지금까지 연속으로 같은 결과가 나온 횟수 */
    var streak: Int = 0
        private set

    /** @return 이번 프레임으로 [required]번째 연속이 되면 true (한 번만) */
    fun offer(key: String?): Boolean {
        if (key == null) {
            reset()
            return false
        }
        if (key == lastKey) streak++ else {
            lastKey = key
            streak = 1
        }
        return streak == required
    }

    fun reset() {
        lastKey = null
        streak = 0
    }
}
