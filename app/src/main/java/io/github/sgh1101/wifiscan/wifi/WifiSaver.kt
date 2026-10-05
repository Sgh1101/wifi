package io.github.sgh1101.wifiscan.wifi

import android.app.Activity
import android.content.Intent
import android.net.wifi.WifiNetworkSuggestion
import android.provider.Settings
import io.github.sgh1101.wifiscan.core.SecurityType

enum class SaveOutcome { SAVED, ALREADY_SAVED, CANCELLED, FAILED }

/**
 * 안드로이드 11+의 시스템 "네트워크 저장" 창으로 와이파이를 저장해요.
 * 사용자가 [저장]을 누르면 폰의 저장된 네트워크에 추가되고, 근처에 있으면 자동으로 연결돼요.
 * 앱에는 와이파이 변경 권한이 필요 없어요.
 */
object WifiSaver {

    /** @throws IllegalArgumentException 이름·비밀번호가 안드로이드 규칙에 맞지 않을 때 */
    fun buildIntent(ssid: String, password: String, security: SecurityType): Intent {
        val builder = WifiNetworkSuggestion.Builder().setSsid(ssid)
        when (security) {
            SecurityType.WPA2 -> builder.setWpa2Passphrase(password)
            SecurityType.WPA3 -> builder.setWpa3Passphrase(password)
            SecurityType.OPEN -> Unit
        }
        val suggestions = arrayListOf(builder.build())
        return Intent(Settings.ACTION_WIFI_ADD_NETWORKS).apply {
            putParcelableArrayListExtra(Settings.EXTRA_WIFI_NETWORK_LIST, suggestions)
        }
    }

    fun parseResult(resultCode: Int, data: Intent?): SaveOutcome {
        if (resultCode != Activity.RESULT_OK) return SaveOutcome.CANCELLED
        val code = data?.getIntegerArrayListExtra(Settings.EXTRA_WIFI_NETWORK_RESULT_LIST)?.firstOrNull()
            ?: return SaveOutcome.SAVED
        return when (code) {
            Settings.ADD_WIFI_RESULT_SUCCESS -> SaveOutcome.SAVED
            Settings.ADD_WIFI_RESULT_ALREADY_EXISTS -> SaveOutcome.ALREADY_SAVED
            else -> SaveOutcome.FAILED
        }
    }
}
