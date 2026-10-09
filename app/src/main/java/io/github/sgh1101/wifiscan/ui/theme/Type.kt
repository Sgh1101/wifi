package io.github.sgh1101.wifiscan.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.sgh1101.wifiscan.R

/** Pretendard(SIL OFL). 라이선스 전문은 assets/licenses/Pretendard-OFL.txt 에 있어요. */
val Pretendard = FontFamily(
    Font(R.font.pretendard_regular, FontWeight.Normal),
    Font(R.font.pretendard_semibold, FontWeight.SemiBold),
    Font(R.font.pretendard_bold, FontWeight.Bold),
)

private val Base = Typography()

private fun TextStyle.app(
    weight: FontWeight? = null,
    size: Int? = null,
    line: Int? = null,
    tracking: Double? = null,
): TextStyle = copy(
    fontFamily = Pretendard,
    fontWeight = weight ?: fontWeight,
    fontSize = size?.sp ?: fontSize,
    lineHeight = line?.sp ?: lineHeight,
    letterSpacing = tracking?.sp ?: letterSpacing,
)

// 한글은 영문보다 줄 간격을 넉넉하게, 제목은 살짝 조여서 단정하게 보이게 해요.
val AppTypography = Typography(
    displayLarge = Base.displayLarge.app(),
    displayMedium = Base.displayMedium.app(),
    displaySmall = Base.displaySmall.app(),
    headlineLarge = Base.headlineLarge.app(FontWeight.Bold, tracking = -0.5),
    headlineMedium = Base.headlineMedium.app(FontWeight.Bold, line = 38, tracking = -0.4),
    headlineSmall = Base.headlineSmall.app(FontWeight.Bold, line = 34, tracking = -0.3),
    titleLarge = Base.titleLarge.app(FontWeight.Bold, line = 30, tracking = -0.2),
    titleMedium = Base.titleMedium.app(FontWeight.SemiBold, line = 26, tracking = -0.1),
    titleSmall = Base.titleSmall.app(FontWeight.SemiBold, line = 22),
    bodyLarge = Base.bodyLarge.app(line = 26, tracking = -0.1),
    bodyMedium = Base.bodyMedium.app(line = 22, tracking = -0.05),
    bodySmall = Base.bodySmall.app(line = 18),
    labelLarge = Base.labelLarge.app(FontWeight.SemiBold, size = 16, tracking = -0.1),
    labelMedium = Base.labelMedium.app(FontWeight.SemiBold),
    labelSmall = Base.labelSmall.app(FontWeight.SemiBold),
)

/** 비밀번호용 고정폭 글꼴: 0/O, 1/l 을 구분하기 쉬워요. */
val PasswordTextStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 18.sp,
    letterSpacing = 1.sp,
)
