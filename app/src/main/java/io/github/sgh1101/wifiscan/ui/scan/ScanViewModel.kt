package io.github.sgh1101.wifiscan.ui.scan

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import io.github.sgh1101.wifiscan.camera.FrameText
import io.github.sgh1101.wifiscan.camera.TextAnalyzer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class ScanViewModel(app: Application) : AndroidViewModel(app) {

    // 한국어 모델(라틴 문자도 함께 읽어요). 앱 안에 내장돼서 다운로드가 필요 없어요.
    private val recognizer: TextRecognizer =
        TextRecognition.getClient(KoreanTextRecognizerOptions.Builder().build())

    val analysisExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    val analyzer = TextAnalyzer(recognizer, ::onFrame)

    /** 가장 최근 프레임에서 읽은 글자 */
    var liveText by mutableStateOf<FrameText?>(null)
        private set

    private fun onFrame(frame: FrameText) {
        liveText = frame
    }

    override fun onCleared() {
        analyzer.paused = true
        analysisExecutor.shutdown()
        recognizer.close()
    }
}
