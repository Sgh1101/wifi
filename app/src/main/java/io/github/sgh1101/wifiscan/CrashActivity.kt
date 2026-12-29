package io.github.sgh1101.wifiscan

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * 시험용 빌드에서 예기치 못한 오류가 났을 때 별도 프로세스(:crash)로 떠서 오류 원인을 보여 줘요.
 * Compose·ML Kit·AdMob을 전혀 쓰지 않아 메인 프로세스가 시작 단계에서 죽어도 안전하게 열려요.
 */
class CrashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val trace = intent.getStringExtra(EXTRA_TRACE).orEmpty().ifBlank { "오류 내용을 가져오지 못했어요." }
        val dp = resources.displayMetrics.density
        val pad = (16 * dp).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(pad, (48 * dp).toInt(), pad, pad)
        }

        val title = TextView(this).apply {
            text = "앱 실행 중 오류가 발생했어요"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.BLACK)
        }

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, (12 * dp).toInt(), 0, (12 * dp).toInt())
        }

        val copyBtn = Button(this).apply {
            text = "오류 내용 복사"
            setOnClickListener {
                val cm = getSystemService(ClipboardManager::class.java)
                cm?.setPrimaryClip(ClipData.newPlainText("wifiscan-crash", trace))
                Toast.makeText(this@CrashActivity, "오류 내용을 복사했어요", Toast.LENGTH_SHORT).show()
            }
        }
        val closeBtn = Button(this).apply {
            text = "닫기"
            setOnClickListener { finishAffinity() }
        }
        buttons.addView(copyBtn)
        buttons.addView(closeBtn)

        val logView = TextView(this).apply {
            text = trace
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.DKGRAY)
            setTextIsSelectable(true)
        }
        val scroll = ScrollView(this).apply {
            addView(logView)
        }

        root.addView(title)
        root.addView(buttons)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f,
            ),
        )
        setContentView(root)
    }

    companion object {
        const val EXTRA_TRACE = "trace"
    }
}
