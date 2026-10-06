package io.github.sgh1101.wifiscan.ui.ads

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import io.github.sgh1101.wifiscan.BuildConfig
import io.github.sgh1101.wifiscan.R
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 광고 SDK는 앱을 켠 뒤 처음 광고가 필요할 때 한 번만 준비해요. */
private val adsStarted = AtomicBoolean(false)

/**
 * 작은 배너 광고(Google AdMob, 320x50) 하나.
 *
 * 기록·설정 탭의 맨 아래에만 넣어요. 비밀번호가 보이는 스캔 화면 · 결과 카드 · 완료 화면 · QR 화면에는
 * 넣지 않아요. 호출하는 쪽에서 `showAds`로 막아 주고, 이 함수가 화면에서 빠지면 광고 뷰도 같이 정리돼요.
 *
 * 광고를 못 받아 오면(인터넷 없음 등) "광고" 글자 없이 빈 칸으로 둬요. 이 광고 코드는 와이파이 이름이나
 * 비밀번호를 전혀 모르고, 광고 요청에도 아무 정보도 실어 보내지 않아요.
 */
@Composable
fun AdBanner(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var loaded by remember { mutableStateOf(false) }

    val adView = remember {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = BuildConfig.ADMOB_BANNER_UNIT_ID
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    loaded = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loaded = false
                }
            }
        }
    }

    LaunchedEffect(adView) {
        if (adsStarted.compareAndSet(false, true)) {
            // 초기화는 시간이 걸릴 수 있어서 화면 그리기를 막지 않게 백그라운드에서 해요.
            withContext(Dispatchers.IO) {
                MobileAds.initialize(context.applicationContext) { }
            }
        }
        adView.loadAd(AdRequest.Builder().build())
    }

    DisposableEffect(lifecycleOwner, adView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> adView.resume()
                Lifecycle.Event.ON_PAUSE -> adView.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            adView.destroy()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.height(18.dp), contentAlignment = Alignment.Center) {
            if (loaded) {
                Text(
                    text = stringResource(R.string.ad_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        AndroidView(
            factory = { adView },
            modifier = Modifier.size(
                width = AdSize.BANNER.width.dp,
                height = AdSize.BANNER.height.dp,
            ),
        )
    }
}
