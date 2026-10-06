package io.github.sgh1101.wifiscan.settings

import android.content.Context

/** 설정 화면에서 바꾸는 값들. (최근 기록 켜기/끄기는 기록 저장소가 따로 갖고 있어요) */
class AppSettings(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** 인식되면 짧게 진동 (기본 켜짐) */
    var vibrate: Boolean
        get() = prefs.getBoolean(KEY_VIBRATE, true)
        set(value) {
            prefs.edit().putBoolean(KEY_VIBRATE, value).apply()
        }

    private companion object {
        const val KEY_VIBRATE = "vibrate"
    }
}
