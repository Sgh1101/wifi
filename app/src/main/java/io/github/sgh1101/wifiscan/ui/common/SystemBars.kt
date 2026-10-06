package io.github.sgh1101.wifiscan.ui.common

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * 상태바·내비게이션바 아이콘 색을 정해요.
 * 배경이 어두우면 [lightStatusIcons] = true (흰 아이콘).
 * 카메라 화면처럼 위쪽은 어둡고 아래쪽은 테마색 탭 막대인 경우에 따로 정할 수 있어요.
 */
@Composable
fun SystemBarIcons(lightStatusIcons: Boolean, lightNavigationIcons: Boolean = lightStatusIcons) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(lightStatusIcons, lightNavigationIcons) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previousStatus = controller?.isAppearanceLightStatusBars
        val previousNavigation = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = !lightStatusIcons
        controller?.isAppearanceLightNavigationBars = !lightNavigationIcons
        onDispose {
            if (controller != null && previousStatus != null && previousNavigation != null) {
                controller.isAppearanceLightStatusBars = previousStatus
                controller.isAppearanceLightNavigationBars = previousNavigation
            }
        }
    }
}
