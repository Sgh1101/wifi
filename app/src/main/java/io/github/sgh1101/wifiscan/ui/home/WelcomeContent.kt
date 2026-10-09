package io.github.sgh1101.wifiscan.ui.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.sgh1101.wifiscan.R
import io.github.sgh1101.wifiscan.ui.ads.AdBanner
import io.github.sgh1101.wifiscan.ui.common.PrimaryButton
import io.github.sgh1101.wifiscan.ui.common.SecondaryButton
import io.github.sgh1101.wifiscan.ui.scan.drawCorners
import io.github.sgh1101.wifiscan.ui.theme.Blue
import io.github.sgh1101.wifiscan.ui.theme.BlueDark
import io.github.sgh1101.wifiscan.ui.theme.Spacing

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
            .padding(horizontal = Spacing.screen, vertical = Spacing.xl),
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
            AppEmblem(Modifier.size(112.dp))
            Spacer(Modifier.height(28.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onBackground,
            )
            Spacer(Modifier.height(Spacing.md))
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Spacing.xxl))
            HowItWorks()
            if (historyEnabled) {
                Spacer(Modifier.height(Spacing.lg))
                Text(
                    text = stringResource(R.string.home_history_on_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            if (showAds) {
                Spacer(Modifier.height(Spacing.xxl))
                AdBanner()
            }
        }

        PrimaryButton(onClick = onScan) {
            ButtonIcon(R.drawable.ic_camera)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.home_scan), style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(Spacing.md))
        SecondaryButton(onClick = onGallery, enabled = !busy) {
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

/**
 * 앱 아이콘과 같은 모양: 파란 바탕, 흰 스캔 프레임 모서리, 와이파이.
 * 앱 아이콘(브랜드 파랑)을 그대로 보여주는 거라 라이트·다크 모두 같은 색을 써요.
 */
@Composable
private fun AppEmblem(modifier: Modifier = Modifier) {
    val shape = MaterialTheme.shapes.extraLarge
    Box(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = Blue.copy(alpha = 0.35f),
                spotColor = Blue.copy(alpha = 0.45f),
            )
            .clip(shape)
            .background(Brush.linearGradient(listOf(Blue, BlueDark))),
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

/** 사용 순서 3단계: 번호 알약을 세로 선으로 이은 흰 카드 */
@Composable
private fun HowItWorks(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .widthIn(max = 360.dp)
            .fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
            Step(1, R.string.home_step_1, R.string.home_step_1_desc, isLast = false)
            Step(2, R.string.home_step_2, R.string.home_step_2_desc, isLast = false)
            Step(3, R.string.home_step_3, R.string.home_step_3_desc, isLast = true)
        }
    }
}

@Composable
private fun Step(
    number: Int,
    @StringRes title: Int,
    @StringRes description: Int,
    isLast: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.height(IntrinsicSize.Min)) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onPrimaryContainer,
                )
            }
            if (!isLast) {
                Box(
                    Modifier
                        .padding(vertical = Spacing.xs)
                        .width(2.dp)
                        .weight(1f)
                        .clip(CircleShape)
                        .background(colors.outlineVariant),
                )
            }
        }
        Column(
            modifier = Modifier
                .padding(start = Spacing.md, bottom = if (isLast) 0.dp else Spacing.lg)
                .weight(1f),
        ) {
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )
            Text(
                text = stringResource(description),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}
