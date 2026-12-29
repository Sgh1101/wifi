package io.github.sgh1101.wifiscan

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.util.Log
import kotlin.system.exitProcess

/**
 * 시험용 빌드(디버그 · 릴리스 시험 APK)에서만 예상치 못한 오류가 날 때 원인 스택트레이스를
 * 별도 프로세스([CrashActivity])에 띄워 줘서, 실기기에서 바로 원인을 확인할 수 있게 해요.
 *
 * attachBaseContext는 ContentProvider보다 먼저 실행되므로, 시작 단계의 Provider 크래시도 잡을 수 있어요.
 * 플레이스토어용 빌드(BuildConfig.ADS_USE_TEST_IDS == false)에서는 동작하지 않아요.
 */
class WifiScanApplication : Application() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        if (!BuildConfig.ADS_USE_TEST_IDS) return
        val proc = runCatching { getProcessName() }.getOrNull().orEmpty()
        if (proc.endsWith(":crash")) return

        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val trace = buildString {
                appendLine("App: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
                appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                appendLine("Thread: ${thread.name}")
                appendLine()
                append(Log.getStackTraceString(throwable))
            }
            Log.e("WifiScanCrash", trace)
            val launched = runCatching {
                val intent = Intent(base, CrashActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    putExtra(CrashActivity.EXTRA_TRACE, trace)
                }
                base.startActivity(intent)
                true
            }.getOrDefault(false)

            if (launched) {
                Process.killProcess(Process.myPid())
                exitProcess(10)
            } else {
                previous?.uncaughtException(thread, throwable)
            }
        }
    }
}
