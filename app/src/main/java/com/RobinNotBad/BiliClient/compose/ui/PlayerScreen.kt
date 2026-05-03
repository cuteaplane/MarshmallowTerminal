package com.RobinNotBad.BiliClient.compose.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.RobinNotBad.BiliClient.compose.theme.LocalPlayerUiSettings
import com.RobinNotBad.BiliClient.compose.theme.PlayerUiSettings

/**
 * 播放器控制栏 — Compose 实现
 * 设计风格：Material3，半透明深色背景，B站主题色点缀
 * 支持终端 UI 自定义设置（按钮可见性、DPI 缩放、边距）
 */
@Composable
fun PlayerControlOverlay(
    controller: PlayerController,
    onToggleControlVisibility: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var controlsVisible by remember { mutableStateOf(true) }
    var showSpeedPanel by remember { mutableStateOf(false) }
    var showSubtitle by remember { mutableStateOf(false) }
    var showMenuPanel by remember { mutableStateOf(false) }

    val uiSettings = LocalPlayerUiSettings.current
    val dpiScale = uiSettings.dpiScale
    val uiConfig = rememberPlayerUiConfig()
    val effectivePadding = uiConfig.contentPadding

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { onToggleControlVisibility() }
            }
    ) {
        // 字幕文字
        AnimatedVisibility(
            visible = showSubtitle && controller.subtitleText.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Text(
                text = controller.subtitleText,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 11.sp,
                modifier = Modifier
                    .background(
                        Color(0xCC666666),
                        RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }

        // 速度指示器（长按加速时显示）
        AnimatedVisibility(
            visible = controlsVisible && controller.isPrepared && !controller.isLiveMode && !controller.isAudioOnlyMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Text(
                text = controller.speedStrs.getOrElse(controller.speedIndex) { "x 1.0" },
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        // 控制栏主界面（顶部 + 底部 + 右侧）
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // 半透明黑色背景
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                )

                // ========== 顶部栏 ==========
                TopControlBar(
                    title = controller.videoTitle,
                    onBackClick = onBackClick,
                    dpiScale = dpiScale,
                    contentPadding = effectivePadding
                )

                // ========== 底部控制栏 ==========
                BottomControlBar(
                    controller = controller,
                    showSpeedPanel = showSpeedPanel,
                    onSpeedPanelToggle = { showSpeedPanel = !showSpeedPanel },
                    uiSettings = uiSettings,
                    dpiScale = dpiScale,
                    contentPadding = effectivePadding,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                // ========== 右侧控制按钮 ==========
                RightControlBar(
                    controller = controller,
                    showMenuPanel = showMenuPanel,
                    onMenuPanelToggle = { showMenuPanel = !showMenuPanel },
                    onSpeedPanelToggle = { showSpeedPanel = !showSpeedPanel },
                    uiSettings = uiSettings,
                    dpiScale = dpiScale,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp)
                )
            }
        }

        // 倍速调节面板
        if (showSpeedPanel) {
            SpeedSelectorPanel(
                currentIndex = controller.speedIndex,
                speedValues = controller.speedValues,
                speedStrs = controller.speedStrs,
                onSpeedSelected = { index ->
                    controller.setSpeed(controller.speedValues[index])
                    showSpeedPanel = false
                },
                onDismiss = { showSpeedPanel = false },
                dpiScale = dpiScale,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// ========== 顶部控制栏 ==========
@Composable
private fun TopControlBar(
    title: String,
    onBackClick: () -> Unit,
    dpiScale: Float,
    contentPadding: PaddingValues
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0x348A8A8A))
            .padding(contentPadding)
            .padding(horizontal = (8 * dpiScale).dp, vertical = (4 * dpiScale).dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "返回",
                tint = Color.White
            )
        }

        Text(
            text = title,
            color = Color.White,
            fontSize = (12 * dpiScale).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

// ========== 底部控制栏 ==========
@Composable
private fun BottomControlBar(
    controller: PlayerController,
    showSpeedPanel: Boolean,
    onSpeedPanelToggle: () -> Unit,
    uiSettings: PlayerUiSettings,
    dpiScale: Float,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0x348A8A8A))
    ) {
        // 进度条
        PlayerSeekBar(
            currentPosition = controller.currentPosition,
            duration = controller.duration,
            isLiveMode = controller.isLiveMode,
            dpiScale = dpiScale
        )

        // 进度时间显示
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = (2 * dpiScale).dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDuration(controller.currentPosition),
                color = Color.White.copy(alpha = 0.8f),
                fontSize = (11 * dpiScale).sp
            )
            if (!controller.isLiveMode) {
                Text(
                    text = formatDuration(controller.duration),
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = (11 * dpiScale).sp
                )
            } else {
                Text(
                    text = "直播中 · ${controller.onlineNumber}人",
                    color = Color(0xFFFB7299),
                    fontSize = (11 * dpiScale).sp
                )
            }
        }

        // 按钮行
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding)
                .padding(horizontal = (8 * dpiScale).dp, vertical = (4 * dpiScale).dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 清晰度（根据设置控制可见性）
            if (uiSettings.showQualityBtn) {
                ControlIconButton(
                    icon = Icons.Filled.Settings,
                    contentDescription = "清晰度",
                    tint = Color.White,
                    onClick = { controller.showQualitySelector() },
                    dpiScale = dpiScale
                )
            }

            // 音量减
            ControlIconButton(
                icon = Icons.Filled.VolumeDown,
                contentDescription = "音量减",
                tint = Color.White,
                onClick = { controller.adjustVolume(-1) },
                dpiScale = dpiScale
            )

            // 播放/暂停（核心按钮，大小突出）
            FilledIconButton(
                onClick = { controller.togglePlayPause() },
                modifier = Modifier.size((48 * dpiScale).dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = Color(0xFF00A0D8)
                )
            ) {
                Icon(
                    imageVector = if (controller.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (controller.isPlaying) "暂停" else "播放",
                    tint = Color.White,
                    modifier = Modifier.size((28 * dpiScale).dp)
                )
            }

            // 音量加
            ControlIconButton(
                icon = Icons.Filled.VolumeUp,
                contentDescription = "音量加",
                tint = Color.White,
                onClick = { controller.adjustVolume(1) },
                dpiScale = dpiScale
            )

            // 分P选择（根据设置控制可见性）
            if (uiSettings.showPageBtn) {
                ControlIconButton(
                    icon = Icons.Filled.LibraryMusic,
                    contentDescription = "分P选择",
                    tint = Color.White,
                    onClick = { controller.showPageSelector() },
                    dpiScale = dpiScale
                )
            }
        }
    }
}

// ========== 右侧控制栏 ==========
@Composable
private fun RightControlBar(
    controller: PlayerController,
    showMenuPanel: Boolean,
    onMenuPanelToggle: () -> Unit,
    onSpeedPanelToggle: () -> Unit,
    uiSettings: PlayerUiSettings,
    dpiScale: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy((8 * dpiScale).dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 弹幕开关（根据设置控制可见性）
        if (uiSettings.showDanmakuBtn) {
            ControlIconButton(
                icon = if (controller.isDanmakuVisible) Icons.Filled.ClosedCaption else Icons.Filled.ClosedCaptionOff,
                contentDescription = "弹幕",
                tint = if (controller.isDanmakuVisible) Color(0xFF00A0D8) else Color.White.copy(alpha = 0.6f),
                onClick = { controller.toggleDanmaku() },
                dpiScale = dpiScale
            )
        }

        // 旋转（根据设置控制可见性）
        if (uiSettings.showRotateBtn) {
            ControlIconButton(
                icon = Icons.Filled.ScreenRotation,
                contentDescription = "旋转",
                tint = Color.White,
                onClick = { controller.toggleRotate() },
                dpiScale = dpiScale
            )
        }

        // 菜单（展开二级菜单）
        ControlIconButton(
            icon = if (showMenuPanel) Icons.Filled.MoreVert else Icons.Filled.MoreHoriz,
            contentDescription = "更多",
            tint = Color.White,
            onClick = onMenuPanelToggle,
            dpiScale = dpiScale
        )

        // 展开的二级菜单
        AnimatedVisibility(
            visible = showMenuPanel,
            enter = fadeIn() + expandHorizontally(expandFrom = Alignment.End),
            exit = fadeOut() + shrinkHorizontally(shrinkTowards = Alignment.End)
        ) {
            Row(
                modifier = Modifier
                    .background(
                        Color(0xCC333333),
                        RoundedCornerShape((8 * dpiScale).dp)
                    )
                    .padding(horizontal = (4 * dpiScale).dp, vertical = (4 * dpiScale).dp),
                horizontalArrangement = Arrangement.spacedBy((4 * dpiScale).dp)
            ) {
                // 发送弹幕
                ControlIconButton(
                    icon = Icons.Filled.Send,
                    contentDescription = "发送弹幕",
                    tint = Color.White,
                    onClick = { controller.showDanmakuSend() },
                    size = (28 * dpiScale).dp,
                    dpiScale = dpiScale
                )
                // 字幕
                ControlIconButton(
                    icon = Icons.Filled.Subtitles,
                    contentDescription = "字幕",
                    tint = Color.White,
                    onClick = { controller.showSubtitleSelector() },
                    size = (28 * dpiScale).dp,
                    dpiScale = dpiScale
                )
                // 循环
                ControlIconButton(
                    icon = Icons.Filled.Repeat,
                    contentDescription = "循环",
                    tint = Color.White,
                    onClick = { controller.toggleLoop() },
                    size = (28 * dpiScale).dp,
                    dpiScale = dpiScale
                )
                // 倍速
                ControlIconButton(
                    icon = Icons.Filled.Speed,
                    contentDescription = "倍速",
                    tint = Color.White,
                    onClick = { onSpeedPanelToggle() },
                    size = (28 * dpiScale).dp,
                    dpiScale = dpiScale
                )
                // 视频分段
                ControlIconButton(
                    icon = Icons.Filled.ContentCut,
                    contentDescription = "分段",
                    tint = Color.White,
                    onClick = { controller.showViewpointSelector() },
                    size = (28 * dpiScale).dp,
                    dpiScale = dpiScale
                )
            }
        }
    }
}

// ========== 可复用小型图标按钮 ==========
@Composable
private fun ControlIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    tint: Color = Color.White,
    onClick: () -> Unit,
    size: Dp = 32.dp,
    dpiScale: Float = 1.0f
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(size)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size * 0.75f)
        )
    }
}

// ========== 进度条 ==========
@Composable
private fun PlayerSeekBar(
    currentPosition: Long,
    duration: Long,
    isLiveMode: Boolean,
    dpiScale: Float
) {
    if (isLiveMode) {
        Spacer(modifier = Modifier.height((20 * dpiScale).dp))
        return
    }

    val progress = if (duration > 0) (currentPosition.toFloat() / duration.toFloat()) else 0f

    Column {
        Slider(
            value = progress,
            onValueChange = { },
            onValueChangeFinished = { },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = (14 * dpiScale).dp),
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF00A0D8),
                activeTrackColor = Color(0xFF00A0D8).copy(alpha = 0.7f),
                inactiveTrackColor = Color.White.copy(alpha = 0.3f)
            ),
            enabled = false
        )
    }
}

// ========== 倍速选择面板 ==========
@Composable
private fun SpeedSelectorPanel(
    currentIndex: Int,
    speedValues: FloatArray,
    speedStrs: Array<String>,
    onSpeedSelected: (Int) -> Unit,
    onDismiss: () -> Unit,
    dpiScale: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color(0x50000000))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .width((280 * dpiScale).dp)
                .padding((16 * dpiScale).dp),
            shape = RoundedCornerShape((16 * dpiScale).dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1E1E1E)
            )
        ) {
            Text(
                text = "倍速调节",
                color = Color.White,
                fontSize = (14 * dpiScale).sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = (16 * dpiScale).dp),
                textAlign = TextAlign.Center
            )

            // 倍速选项网格
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy((8 * dpiScale).dp)
            ) {
                // 两行四列
                speedStrs.toList().chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy((8 * dpiScale).dp)
                    ) {
                        rowItems.forEachIndexed { _, speedStr ->
                            val globalIndex = speedStrs.indexOf(speedStr)
                            val isSelected = globalIndex == currentIndex
                            SpeedChip(
                                text = speedStr,
                                isSelected = isSelected,
                                onClick = { onSpeedSelected(globalIndex) },
                                dpiScale = dpiScale,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    dpiScale: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height((40 * dpiScale).dp),
        shape = RoundedCornerShape((8 * dpiScale).dp),
        color = if (isSelected) Color(0xFF00A0D8) else Color(0xFF333333),
        contentColor = Color.White
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = (13 * dpiScale).sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

// ========== 工具函数 ==========
private fun formatDuration(millis: Long): String {
    if (millis <= 0) return "00:00"
    val totalSeconds = millis / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
