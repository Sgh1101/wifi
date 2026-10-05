package io.github.sgh1101.wifiscan.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Base = Typography()

val AppTypography = Typography(
    headlineSmall = Base.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = Base.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
)

/** 비밀번호용 고정폭 글꼴: 0/O, 1/l 을 구분하기 쉬워요. */
val PasswordTextStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 18.sp,
    letterSpacing = 1.sp,
)
