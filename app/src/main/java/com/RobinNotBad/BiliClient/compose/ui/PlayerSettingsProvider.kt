package com.RobinNotBad.BiliClient.compose.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.RobinNotBad.BiliClient.compose.theme.LocalPlayerUiSettings
import com.RobinNotBad.BiliClient.compose.theme.PlayerUiSettings

/**
 * 从 CompositionLocal 中读取当前的 UI 自定义设置，并计算 DPI 缩放值。
 */
data class ResolvedPlayerUiConfig(
    val settings: PlayerUiSettings,
    /** DPI 缩放因子，默认为 1.0f */
    val dpiScale: Float,
    /** 应用了 paddingPercent 和圆屏适配后的内容边距 */
    val contentPadding: PaddingValues,
    /** 屏幕尺寸，用于百分比边距计算 */
    val screenWidthDp: Dp,
    val screenHeightDp: Dp,
)

@Composable
fun rememberPlayerUiConfig(): ResolvedPlayerUiConfig {
    val uiSettings = LocalPlayerUiSettings.current
    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp.dp
    val screenHeightDp = configuration.screenHeightDp.dp

    val dpiScale = uiSettings.dpiScale
    val contentPadding = remember(
        uiSettings.paddingHorizontalPercent,
        uiSettings.paddingVerticalPercent,
        uiSettings.isRoundScreen,
        screenWidthDp,
        screenHeightDp
    ) {
        uiSettings.contentPadding(screenWidthDp, screenHeightDp)
    }

    return remember(uiSettings, dpiScale) {
        ResolvedPlayerUiConfig(
            settings = uiSettings,
            dpiScale = dpiScale,
            contentPadding = contentPadding,
            screenWidthDp = screenWidthDp,
            screenHeightDp = screenHeightDp
        )
    }
}

/** 应用 DPI 缩放到 dp 尺寸 */
fun Dp.scale(dpiScale: Float): Dp = this * dpiScale
