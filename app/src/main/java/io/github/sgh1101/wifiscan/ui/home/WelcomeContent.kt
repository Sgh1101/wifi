package io.github.sgh1101.wifiscan.ui.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.ui.ads.AdBanner
import io.github.sgh1101.wifiscan.ui.scan.drawCorners
import io.github.sgh1101.wifiscan.ui.theme.Blue

/**
 * 기록 탭의 첫 화면(저장한 기록이 없을 때): 앱 소개와 사용 순서,
 * 그리고 엄지가 닿는 아래쪽에 [스캔하기] · [갤러리 사진으로 하기].
 * 카메라는 스캔 탭에 들어가야 켜져요.
 *
 * @param historyEnabled 최근 기록을 켰는지 (켰다면 "여기에 기록돼요" 안내를 보여줘요)
 * @param busy 갤러리 사진을 읽는 중
 * @param showAds 작은 광고를 안내 글 아래에 보여줄지 (버튼과는 떨어져 있어요)
 */
@Composable
fun WelcomeContent(
    historyEnabled: Boolean,
    busy: Boolean,
    showAds: Boolean,
    onScan: () -> Unit,
    onGallery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 작은 화면·큰 글씨에서는 스크롤돼요. 여유가 있으면 가운데에 놓여요.
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AppEmblem(Modifier.size(120.dp))
            Spacer(Modifier.height(28.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))
            HowItWorks()
            if (historyEnabled) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.home_history_on_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            if (showAds) {
                Spacer(Modifier.height(32.dp))
                AdBanner()
            }
        }

        Button(
            onClick = onScan,
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            ButtonIcon(R.drawable.ic_camera)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.home_scan), style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onGallery,
            enabled = !busy,
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            if (busy) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                ButtonIcon(R.drawable.ic_photo_library)
            }
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.home_gallery), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ButtonIcon(@DrawableRes icon: Int) {
    Icon(
        painter = painterResource(icon),
        contentDescription = null,
        modifier = Modifier.size(20.dp),
    )
}

/** 앱 아이콘과 같은 모양: 파란 바탕, 흰 스캔 프레임 모서리, 와이파이 */
@Composable
private fun AppEmblem(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Blue),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val side = size.minDimension
            val inset = side * 0.22f
            drawCorners(
                rect = Rect(inset, inset, size.width - inset, size.height - inset),
                color = Color.White,
                strokeWidth = 4.dp.toPx(),
                armLength = side * 0.14f,
                radius = side * 0.07f,
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_wifi),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.fillMaxSize(0.42f),
        )
    }
}

/** 사용 순서 3단계 */
@Composable
private fun HowItWorks(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .widthIn(max = 360.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 8.dp, vertical = 16.dp),
    ) {
        Step(1, R.string.home_step_1, R.string.home_step_1_desc)
        Step(2, R.string.home_step_2, R.string.home_step_2_desc)
        Step(3, R.string.home_step_3, R.string.home_step_3_desc)
    }
}

@Composable
private fun RowScope.Step(number: Int, @StringRes title: Int, @StringRes description: Int) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .weight(1f)
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(colors.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onPrimary,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleSmall,
            color = colors.onPrimaryContainer,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(description),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onPrimaryContainer.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
        )
    }
}
