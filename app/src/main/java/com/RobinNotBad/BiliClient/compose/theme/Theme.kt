package com.RobinNotBad.BiliClient.compose.theme

import android.app.Activity
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.RobinNotBad.BiliClient.util.SharedPreferencesUtil

/**
 * 终端 UI 自定义设置，通过 CompositionLocal 向下传递。
 * 由 [BiliClientTheme] 读取 SharedPreferences 并注入，子组件通过 [LocalPlayerUiSettings] 读取。
 */
data class PlayerUiSettings(
    /** 按钮可见性 — 由 player_ui_show*Btn 控制 */
    val showRotateBtn: Boolean = true,
    val showDanmakuBtn: Boolean = true,
    val showQualityBtn: Boolean = true,
    val showPageBtn: Boolean = true,
    /** 显示在线人数 */
    val showOnline: Boolean = false,
    /** 循环模式 */
    val loopEnabled: Boolean = false,
    /** 显示高能进度条 */
    val showHighEnergy: Boolean = false,
    /** 弹幕设置 */
    val danmakuAllowOverlap: Boolean = true,
    val danmakuMergeDuplicate: Boolean = false,
    val danmakuForceR2L: Boolean = false,
    val danmakuShowSender: Boolean = true,
    val danmakuMaxLine: Int = 10,
    val danmakuSize: Float = 0.7f,
    val danmakuTransparency: Float = 0.5f,
    val danmakuSpeed: Float = 1.0f,
    /** 字幕设置 */
    val subtitleAutoShow: Boolean = true,
    val subtitleAiAllowed: Boolean = false,
    val subtitleDelta: Float = 0.3f,
    /** UI 缩放 */
    val dpiScale: Float = 1.0f,
    val paddingHorizontalPercent: Int = 0,
    val paddingVerticalPercent: Int = 0,
    val isRoundScreen: Boolean = false,
) {
    /** 根据水平边距百分比和圆屏适配，计算 Compose 侧的 PaddingValues */
    fun contentPadding(screenWidthDp: Dp, screenHeightDp: Dp): PaddingValues {
        val hPad = if (isRoundScreen) 5 else paddingHorizontalPercent
        val vPad = if (isRoundScreen) 3 else paddingVerticalPercent
        return PaddingValues(
            horizontal = screenWidthDp * hPad / 100f,
            vertical = screenHeightDp * vPad / 100f
        )
    }
}

val LocalPlayerUiSettings = staticCompositionLocalOf { PlayerUiSettings() }

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF00A0D8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB3E5FC),
    secondary = Color(0xFFFB7299),
    onSecondary = Color.White,
    background = Color(0xFFF5F5F5),
    surface = Color.White,
    onBackground = Color(0xFF1A1A1A),
    onSurface = Color(0xFF1A1A1A),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF00A0D8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF004D73),
    secondary = Color(0xFFFB7299),
    onSecondary = Color.White,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onBackground = Color(0xFFE0E0E0),
    onSurface = Color(0xFFE0E0E0),
)

/**
 * 从 SharedPreferences 读取所有终端 UI 设置。
 * 在 Compose 外部（如 Activity）预读后传进来，避免在 Compose 中直接读写 SP。
 */
fun readPlayerUiSettings(): PlayerUiSettings {
    return PlayerUiSettings(
        showRotateBtn = SharedPreferencesUtil.getBoolean("player_ui_showRotateBtn", true),
        showDanmakuBtn = SharedPreferencesUtil.getBoolean("player_ui_showDanmakuBtn", true),
        showQualityBtn = SharedPreferencesUtil.getBoolean("player_ui_showQualityBtn", true),
        showPageBtn = SharedPreferencesUtil.getBoolean("player_ui_showPageBtn", true),
        showOnline = SharedPreferencesUtil.getBoolean("player_show_online", false),
        loopEnabled = SharedPreferencesUtil.getBoolean("player_loop", false),
        showHighEnergy = SharedPreferencesUtil.getBoolean("player_high_energy", false),
        danmakuAllowOverlap = SharedPreferencesUtil.getBoolean("player_danmaku_allowoverlap", true),
        danmakuMergeDuplicate = SharedPreferencesUtil.getBoolean("player_danmaku_mergeduplicate", false),
        danmakuForceR2L = SharedPreferencesUtil.getBoolean("player_danmaku_forceR2L", false),
        danmakuShowSender = SharedPreferencesUtil.getBoolean("player_danmaku_showsender", true),
        danmakuMaxLine = SharedPreferencesUtil.getInt("player_danmaku_maxline", 10),
        danmakuSize = SharedPreferencesUtil.getFloat("player_danmaku_size", 0.7f),
        danmakuTransparency = SharedPreferencesUtil.getFloat("player_danmaku_transparency", 0.5f),
        danmakuSpeed = SharedPreferencesUtil.getFloat("player_danmaku_speed", 1.0f),
        subtitleAutoShow = SharedPreferencesUtil.getBoolean("player_subtitle_autoshow", true),
        subtitleAiAllowed = SharedPreferencesUtil.getBoolean("player_subtitle_ai_allowed", false),
        subtitleDelta = SharedPreferencesUtil.getFloat("player_subtitle_delta", 0.3f),
        dpiScale = SharedPreferencesUtil.getFloat("dpi", 1.0f),
        paddingHorizontalPercent = SharedPreferencesUtil.getInt("paddingH_percent", 0),
        paddingVerticalPercent = SharedPreferencesUtil.getInt("paddingV_percent", 0),
        isRoundScreen = SharedPreferencesUtil.getBoolean("player_ui_round", false),
    )
}

@Composable
fun BiliClientTheme(
    darkTheme: Boolean = true,
    uiSettings: PlayerUiSettings? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    val actualSettings = uiSettings ?: PlayerUiSettings()

    CompositionLocalProvider(LocalPlayerUiSettings provides actualSettings) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
