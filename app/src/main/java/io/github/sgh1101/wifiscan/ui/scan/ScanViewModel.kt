package io.github.sgh1101.wifiscan.ui.scan

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.os.SystemClock
import android.util.Log
import android.util.Size
import androidx.annotation.StringRes
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.UseCase
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.camera.FrameText
import io.github.sgh1101.wifiscan.camera.TextAnalyzer
import io.github.sgh1101.wifiscan.camera.toOcrLines
import io.github.sgh1101.wifiscan.core.CredentialExtractor
import io.github.sgh1101.wifiscan.core.Extraction
import io.github.sgh1101.wifiscan.core.NetworkHistory
import io.github.sgh1101.wifiscan.core.OcrLine
import io.github.sgh1101.wifiscan.core.SavedNetwork
import io.github.sgh1101.wifiscan.core.SecurityType
import io.github.sgh1101.wifiscan.core.SsidCandidate
import io.github.sgh1101.wifiscan.core.StableResultGate
import io.github.sgh1101.wifiscan.core.WifiCredentials
import io.github.sgh1101.wifiscan.core.uprightSize
import io.github.sgh1101.wifiscan.history.HistoryStore
import io.github.sgh1101.wifiscan.settings.AppSettings
import io.github.sgh1101.wifiscan.wifi.SaveOutcome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

private const val TAG = "ScanViewModel"

/** 같은 결과가 이만큼 연속으로 나와야 결과 카드를 띄워요. */
private const val REQUIRED_STREAK = 3

/** 프레임이 반짝이는 걸 보여준 뒤 카드를 띄우기까지의 시간 */
private const val REVEAL_DELAY_MS = 380L

/** 글자는 보이는데 라벨을 이만큼 못 찾으면 촬영 버튼을 권해요. */
private const val NO_LABEL_HINT_MS = 4_000L

enum class ScanHint(@param:StringRes val text: Int) {
    AIM(R.string.hint_aim),
    HOLD_STILL(R.string.hint_hold_still),
    NEED_PASSWORD(R.string.hint_need_password),
    NEED_NAME(R.string.hint_need_name),
    TRY_SHUTTER(R.string.hint_try_shutter),
}

enum class ResultSource { AUTO, MANUAL, GALLERY, HISTORY }

/** 아래 탭 3개. 저장이 끝나면 완료 화면이 위에 나와요. */
enum class AppTab { HISTORY, SCAN, SETTINGS }

/** 결과 카드에서 고치는 중인 값 */
data class ResultDraft(
    val ssid: String,
    val password: String,
    val security: SecurityType,
    val ssidCandidates: List<SsidCandidate>,
    val tokens: List<String>,
    /** 라벨로 이름·비번을 모두 찾았는지 (아니면 "직접 골라 주세요") */
    val complete: Boolean,
    val source: ResultSource,
    /** 카드마다 다른 값 (화면 상태를 카드별로 초기화할 때 써요) */
    val id: Long = SystemClock.elapsedRealtimeNanos(),
)

/** 저장 완료 화면에 보여줄 내용 */
data class DoneState(val credentials: WifiCredentials, val alreadySaved: Boolean)

class ScanViewModel(app: Application) : AndroidViewModel(app) {

    // 한국어 모델(라틴 문자도 함께 읽어요). 앱 안에 내장돼서 다운로드가 필요 없어요.
    // 실제로 스캔이나 갤러리 인식을 쓸 때 처음 만들어서 앱 시작 속도를 지키고 불필요한 초기화를 피해요.
    private val recognizerLazy = lazy {
        TextRecognition.getClient(KoreanTextRecognizerOptions.Builder().build())
    }
    private val recognizer: TextRecognizer by recognizerLazy

    private val mainExecutor = app.mainExecutor
    private val analysisExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private val analyzer = TextAnalyzer({ recognizer }, ::onFrame)

    /** 실시간 글자 인식: 1280x720이면 충분하고 빨라요. */
    private val imageAnalysis: ImageAnalysis = ImageAnalysis.Builder()
        .setResolutionSelector(cameraResolutionSelector(Size(1280, 720)))
        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        .build()
        .also { it.setAnalyzer(analysisExecutor, analyzer) }

    /** 촬영 버튼용: 프리뷰보다 선명한 사진으로 한 번 더 읽어요. */
    private val imageCapture: ImageCapture = ImageCapture.Builder()
        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
        .setResolutionSelector(cameraResolutionSelector(Size(1920, 1080)))
        .build()

    /** 카메라 프리뷰에 함께 연결할 것들 */
    val cameraUseCases: List<UseCase> = listOf(imageAnalysis, imageCapture)

    private val gate = StableResultGate(REQUIRED_STREAK)
    private var textSeenSince = 0L

    /** 자동 인식 직후, 카드가 뜨기 전까지 true (그 사이 촬영·갤러리는 막아요) */
    private var revealPending = false

    /** 화면(프리뷰) 크기. 프레임 안의 글자만 고를 때 써요. */
    var viewSize: IntSize = IntSize.Zero

    /** 가장 최근 프레임에서 읽은 글자 */
    var liveText by mutableStateOf<FrameText?>(null)
        private set

    var hint by mutableStateOf(ScanHint.AIM)
        private set

    /** 자동 인식에 성공할 때마다 1씩 올라가요 (프레임 반짝임·진동 신호). */
    var recognizedCount by mutableIntStateOf(0)
        private set

    /** 촬영한 사진을 읽는 중 */
    var processing by mutableStateOf(false)
        private set

    /** 떠 있는 결과 카드 (없으면 null) */
    var draft by mutableStateOf<ResultDraft?>(null)
        private set

    /** 한 번만 보여줄 안내 (토스트) */
    var message by mutableStateOf<Int?>(null)
        private set

    /** 시스템 저장 창이 떠 있는 동안 true */
    var connecting by mutableStateOf(false)
        private set

    /** 저장이 끝나면 완료 화면을 보여줘요. */
    var done by mutableStateOf<DoneState?>(null)
        private set

    /** 앱을 켜면 기록 탭이 먼저 나와요. 카메라는 스캔 탭을 눌러야 켜져요. */
    var tab by mutableStateOf(AppTab.HISTORY)
        private set

    // ---- 최근 기록 (기본 꺼짐) · QR ----

    private val historyStore = HistoryStore(app)

    var historyEnabled by mutableStateOf(historyStore.isEnabled)
        private set

    /** 최신이 맨 앞 */
    var history by mutableStateOf<List<SavedNetwork>>(emptyList())
        private set

    private val settings = AppSettings(app)

    /** 인식되면 진동 (설정 탭) */
    var vibrateEnabled by mutableStateOf(settings.vibrate)
        private set

    /** 보여줄 와이파이 QR (없으면 null) */
    var qrTarget by mutableStateOf<WifiCredentials?>(null)
        private set

    init {
        if (historyEnabled) {
            viewModelScope.launch {
                val loaded = withContext(Dispatchers.IO) { historyStore.load() }
                // 불러오는 사이에 추가된 기록이 있으면 그것을 앞에 둬요.
                history = NetworkHistory.merge(history, loaded)
            }
        }
    }

    private fun onFrame(frame: FrameText) {
        if (draft != null || processing) return
        liveText = frame
        val lines = frame.linesInGuideFrame(viewSize)
        val extraction = CredentialExtractor.extract(lines)
        updateHint(lines, extraction)

        if (gate.offer(extraction.stableKey)) {
            gate.reset()
            analyzer.paused = true
            revealPending = true
            recognizedCount++
            viewModelScope.launch {
                delay(REVEAL_DELAY_MS)
                showResult(extraction, ResultSource.AUTO)
            }
        }
    }

    private fun updateHint(lines: List<OcrLine>, extraction: Extraction) {
        if (lines.isEmpty()) {
            textSeenSince = 0L
            hint = ScanHint.AIM
            return
        }
        val now = SystemClock.elapsedRealtime()
        if (textSeenSince == 0L) textSeenSince = now
        hint = when {
            extraction.isComplete -> ScanHint.HOLD_STILL
            extraction.ssids.isNotEmpty() -> ScanHint.NEED_PASSWORD
            extraction.password != null -> ScanHint.NEED_NAME
            now - textSeenSince > NO_LABEL_HINT_MS -> ScanHint.TRY_SHUTTER
            else -> ScanHint.AIM
        }
    }

    private fun showResult(extraction: Extraction, source: ResultSource) {
        analyzer.paused = true
        revealPending = false
        draft = ResultDraft(
            ssid = extraction.ssids.firstOrNull()?.ssid.orEmpty(),
            password = extraction.password.orEmpty(),
            security = if (extraction.password == "") SecurityType.OPEN else SecurityType.WPA2,
            ssidCandidates = extraction.ssids,
            tokens = extraction.tokens,
            complete = extraction.isComplete,
            source = source,
        )
    }

    fun updateDraft(transform: (ResultDraft) -> ResultDraft) {
        draft = draft?.let(transform)
    }

    /** 결과 카드를 닫고 다시 스캔해요. */
    fun dismissResult() {
        draft = null
        resetScanState()
    }

    /** 스캔 중이던 상태(읽은 글자, 연속 확인, 안내 문구)를 처음으로 되돌려요. */
    private fun resetScanState() {
        liveText = null
        gate.reset()
        textSeenSince = 0L
        hint = ScanHint.AIM
        analyzer.paused = false
    }

    // ---- 탭 이동 ----

    /** 아래 탭을 눌렀을 때. 스캔 탭에 들어올 때마다 스캔 상태를 처음으로 되돌려요. */
    fun selectTab(target: AppTab) {
        if (target == tab) return
        if (target == AppTab.SCAN) resetScanState() else liveText = null
        tab = target
    }

    /** 뒤로가기로 되돌아갈 곳이 있는지. 없으면 시스템이 앱을 닫아요. */
    val canGoBack: Boolean
        get() = qrTarget != null || draft != null || done != null || tab != AppTab.HISTORY

    /** 뒤로가기: 위에 열려 있는 것부터 하나씩 닫고, 마지막에 첫 탭(기록)으로 가요. */
    fun onBack() {
        when {
            qrTarget != null -> closeQr()
            draft != null -> dismissResult()
            done != null -> backToFirstTab()
            tab != AppTab.HISTORY -> selectTab(AppTab.HISTORY)
        }
    }

    // ---- 촬영 버튼: 자동 인식이 안 될 때 ----

    fun capture() {
        if (processing || draft != null || revealPending) return
        processing = true
        analyzer.paused = true
        gate.reset()
        imageCapture.takePicture(analysisExecutor, object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val rotation = image.imageInfo.rotationDegrees
                val bitmap = try {
                    image.toBitmap()
                } catch (e: Exception) {
                    Log.w(TAG, "사진 변환 실패", e)
                    null
                } finally {
                    image.close()
                }
                mainExecutor.execute {
                    if (bitmap == null) failProcessing(R.string.capture_failed) else recognizeStill(bitmap, rotation)
                }
            }

            override fun onError(exception: ImageCaptureException) {
                Log.w(TAG, "촬영 실패", exception)
                mainExecutor.execute { failProcessing(R.string.capture_failed) }
            }
        })
    }

    private fun recognizeStill(bitmap: Bitmap, rotation: Int) {
        val (width, height) = uprightSize(bitmap.width, bitmap.height, rotation)
        recognizer.process(InputImage.fromBitmap(bitmap, rotation))
            .addOnSuccessListener { text ->
                // 촬영은 프레임 밖이라도 화면에 보이는 글자는 모두 써요.
                val lines = FrameText(text.toOcrLines(), width, height).visibleLines(viewSize)
                onStillRecognized(CredentialExtractor.extract(lines), ResultSource.MANUAL)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "글자 인식 실패", e)
                failProcessing(R.string.capture_nothing_found)
            }
    }

    // ---- 갤러리 사진 ----

    fun recognizeGallery(uri: Uri) {
        if (processing || draft != null || revealPending) return
        processing = true
        analyzer.paused = true
        gate.reset()
        // 사진 파일을 읽고 줄이는 일은 무거워서 백그라운드에서 해요.
        analysisExecutor.execute {
            val image = try {
                InputImage.fromFilePath(getApplication<Application>(), uri)
            } catch (e: IOException) {
                Log.w(TAG, "사진을 열지 못했어요", e)
                null
            }
            mainExecutor.execute {
                if (image == null) {
                    failProcessing(R.string.gallery_failed)
                    return@execute
                }
                recognizer.process(image)
                    .addOnSuccessListener { text ->
                        // 사진은 전체에서 찾아요.
                        onStillRecognized(CredentialExtractor.extract(text.toOcrLines()), ResultSource.GALLERY)
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "글자 인식 실패", e)
                        failProcessing(R.string.gallery_failed)
                    }
            }
        }
    }

    private fun onStillRecognized(extraction: Extraction, source: ResultSource) {
        processing = false
        if (extraction.ssids.isEmpty() && extraction.password == null && extraction.tokens.isEmpty()) {
            message = if (source == ResultSource.GALLERY) R.string.gallery_nothing_found else R.string.capture_nothing_found
            analyzer.paused = false
            return
        }
        showResult(extraction, source)
    }

    private fun failProcessing(@StringRes text: Int) {
        processing = false
        message = text
        analyzer.paused = draft != null
    }

    fun messageShown() {
        message = null
    }

    // ---- 와이파이 저장 ----

    fun onSaveStarted() {
        connecting = true
    }

    /** 저장 창을 열 수 없을 때 (이름·비번이 규칙에 안 맞거나 폰이 지원하지 않음) */
    fun onSaveFailedToStart(@StringRes reason: Int) {
        connecting = false
        message = reason
    }

    fun onSaveResult(outcome: SaveOutcome) {
        connecting = false
        val current = draft ?: return
        when (outcome) {
            SaveOutcome.SAVED, SaveOutcome.ALREADY_SAVED -> {
                val credentials = WifiCredentials(
                    ssid = current.ssid,
                    password = if (current.security == SecurityType.OPEN) "" else current.password,
                    security = current.security,
                )
                done = DoneState(credentials, alreadySaved = outcome == SaveOutcome.ALREADY_SAVED)
                draft = null
                liveText = null
                if (historyEnabled) addToHistory(credentials)
            }
            SaveOutcome.CANCELLED -> message = R.string.save_cancelled
            SaveOutcome.FAILED -> message = R.string.save_failed
        }
    }

    /** 완료 화면의 [다시 스캔]: 카메라로 돌아가요. */
    fun rescan() {
        done = null
        dismissResult()
        tab = AppTab.SCAN
    }

    /** 완료 화면에서 뒤로가기: 기록 탭으로 가요. (기록을 켰다면 방금 저장한 와이파이가 맨 위에 있어요) */
    private fun backToFirstTab() {
        done = null
        dismissResult()
        tab = AppTab.HISTORY
    }

    // ---- 최근 기록 ----

    /** 완료 화면·설정 탭의 스위치. 끄면 기록을 모두 지워요. */
    fun changeHistoryEnabled(enabled: Boolean) {
        if (enabled == historyEnabled) return
        historyEnabled = enabled
        historyStore.isEnabled = enabled
        if (enabled) {
            done?.let { addToHistory(it.credentials) }
        } else {
            history = emptyList()
            viewModelScope.launch(Dispatchers.IO) { historyStore.clear() }
        }
    }

    private fun addToHistory(credentials: WifiCredentials) {
        history = NetworkHistory.add(history, SavedNetwork(credentials, System.currentTimeMillis()))
        persistHistory()
    }

    fun deleteHistoryEntry(entry: SavedNetwork) {
        history = history - entry
        persistHistory()
    }

    private fun persistHistory() {
        val snapshot = history
        viewModelScope.launch(Dispatchers.IO) { historyStore.save(snapshot) }
    }

    /** 기록을 탭하면 결과 카드로 열어서 [연결하기]로 다시 저장할 수 있어요. */
    fun openHistoryEntry(entry: SavedNetwork) {
        if (processing) return
        analyzer.paused = true
        val credentials = entry.credentials
        draft = ResultDraft(
            ssid = credentials.ssid,
            password = credentials.password,
            security = credentials.security,
            ssidCandidates = emptyList(),
            tokens = emptyList(),
            complete = true,
            source = ResultSource.HISTORY,
        )
    }

    // ---- 설정 ----

    fun changeVibrate(enabled: Boolean) {
        vibrateEnabled = enabled
        settings.vibrate = enabled
    }

    // ---- QR ----

    fun showQr(credentials: WifiCredentials) {
        qrTarget = credentials
    }

    fun closeQr() {
        qrTarget = null
    }

    override fun onCleared() {
        analyzer.paused = true
        imageAnalysis.clearAnalyzer()
        analysisExecutor.shutdown()
        if (recognizerLazy.isInitialized()) recognizer.close()
    }
}
