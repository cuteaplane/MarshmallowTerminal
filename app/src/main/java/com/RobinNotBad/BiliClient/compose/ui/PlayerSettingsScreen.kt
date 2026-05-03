package com.RobinNotBad.BiliClient.compose.ui

import android.widget.TextClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.RobinNotBad.BiliClient.compose.SettingKeys
import com.RobinNotBad.BiliClient.util.SharedPreferencesUtil

/**
 * Compose 版本的内置播放器设置页面
 * 对应旧的 SettingTerminalPlayerActivity（纯数据驱动）
 */
@Composable
fun PlayerSettingsScreen(
    onBack: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // ===== 顶部标题栏（统一风格） =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF000000))
                .padding(start = 4.dp, end = 8.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    tint = Color(0xFFEBE0E2)
                )
            }
            Text(
                text = "内置播放器设置",
                color = Color(0xFFEBE0E2),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            AndroidView(
                factory = { ctx ->
                    TextClock(ctx).apply {
                        format24Hour = "HH:mm"
                        textSize = 12f
                        setTextColor(0xFFEBE0E2.toInt())
                        paint.isFakeBoldText = true
                    }
                },
                modifier = Modifier.wrapContentWidth()
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            // ── 基础播放 ──
            item { GroupTitle("基础播放") }

            item { SwitchSetting(
                title = "长按倍速",
                key = SettingKeys.PLAYER_LONGCLICK,
                default = true
            ) }
            item { SwitchSetting(
                title = "双击快进快退",
                key = SettingKeys.PLAYER_DOUBLETAP_SEEK,
                default = false
            ) }
            item { IntSetting(
                title = "快进快退秒数",
                key = SettingKeys.PLAYER_DOUBLETAP_SEEK_SECONDS,
                default = 10
            ) }
            item { SwitchSetting(
                title = "洗脑循环",
                key = SettingKeys.PLAYER_LOOP,
                default = false
            ) }
            item { SwitchSetting(
                title = "熄屏继续播放",
                key = SettingKeys.PLAYER_BACKGROUND,
                default = false
            ) }
            item { SwitchSetting(
                title = "默认横屏",
                key = SettingKeys.PLAYER_AUTOLANDSCAPE,
                default = false
            ) }
            item { SwitchSetting(
                title = "从历史位置播放",
                desc = "如果打开，再次观看同一个视频时会直接从上次结束的位置开始播放",
                key = SettingKeys.PLAYER_FROM_LAST,
                default = true
            ) }
            item { SwitchSetting(
                title = "显示实时人数",
                desc = "在播放器上显示同时观看这个视频的人数",
                key = SettingKeys.PLAYER_SHOW_ONLINE,
                default = false
            ) }
            item { SwitchSetting(
                title = "听视频模式",
                desc = "打开后视频将不会显示画面，适合后台听音频",
                key = SettingKeys.PLAYER_AUDIO_ONLY,
                default = false
            ) }
            item { SwitchSetting(
                title = "视频可缩放",
                desc = "可以通过双指手势缩放视频画面",
                key = SettingKeys.PLAYER_SCALE,
                default = true
            ) }
            item { SwitchSetting(
                title = "缩放时可移动",
                desc = "缩放后可以移动视频画面查看不同区域",
                key = SettingKeys.PLAYER_DOUBLEMOVE,
                default = true
            ) }

            // ── 解码与显示 ──
            item { Divider() }
            item { GroupTitle("解码与显示") }

            item { ChooseSetting(
                title = "显示方式",
                desc = "选择视频画面的渲染方式",
                key = SettingKeys.PLAYER_DISPLAY,
                default = false,
                optionLabels = listOf("TextureView", "SurfaceView")
            ) }
            item { ChooseSetting(
                title = "解码方式",
                desc = "硬件解码更省电，软件解码兼容性更好",
                key = SettingKeys.PLAYER_CODEC,
                default = true,
                optionLabels = listOf("硬件解码", "软件解码")
            ) }
            item { ChooseSetting(
                title = "音频输出",
                desc = "OpenSL ES 延迟更低，AudioTrack 兼容性更好",
                key = SettingKeys.PLAYER_AUDIO,
                default = false,
                optionLabels = listOf("OpenSles", "AudioTrack")
            ) }

            // ── 弹幕 ──
            item { Divider() }
            item { GroupTitle("弹幕") }

            item { SwitchSetting(
                title = "显示高能进度条",
                desc = "在进度条上显示弹幕密集区域",
                key = SettingKeys.PLAYER_HIGH_ENERGY,
                default = false
            ) }
            item { SwitchSetting(
                title = "弹幕允许重叠",
                key = SettingKeys.PLAYER_DANMAKU_ALLOWOVERLAP,
                default = true
            ) }
            item { SwitchSetting(
                title = "合并重复弹幕",
                key = SettingKeys.PLAYER_DANMAKU_MERGEDUPLICATE,
                default = false
            ) }
            item { SwitchSetting(
                title = "强制为滚动弹幕",
                desc = "将所有弹幕强制显示为滚动弹幕",
                key = SettingKeys.PLAYER_DANMAKU_FORCE_R2L,
                default = false
            ) }
            item { SwitchSetting(
                title = "显示直播弹幕发送者",
                desc = "在直播弹幕中显示发送者昵称",
                key = SettingKeys.PLAYER_DANMAKU_SHOWSENDER,
                default = true
            ) }
            item { IntSetting(
                title = "弹幕最大行数",
                key = SettingKeys.PLAYER_DANMAKU_MAXLINE,
                default = 10
            ) }
            item { FloatSetting(
                title = "弹幕字号大小",
                key = SettingKeys.PLAYER_DANMAKU_SIZE,
                default = 0.7f
            ) }
            item { FloatSetting(
                title = "弹幕不透明度",
                key = SettingKeys.PLAYER_DANMAKU_TRANSPARENCY,
                default = 0.5f
            ) }
            item { FloatSetting(
                title = "弹幕速度",
                key = SettingKeys.PLAYER_DANMAKU_SPEED,
                default = 1.0f
            ) }

            // ── 字幕 ──
            item { Divider() }
            item { GroupTitle("字幕") }

            item { SwitchSetting(
                title = "自动弹出字幕选择",
                desc = "视频有字幕时自动弹出选择面板",
                key = SettingKeys.PLAYER_SUBTITLE_AUTOSHOW,
                default = true
            ) }
            item { SwitchSetting(
                title = "允许仅AI字幕",
                desc = "允许仅AI生成的字幕作为字幕选项",
                key = SettingKeys.PLAYER_SUBTITLE_AI_ALLOWED,
                default = false
            ) }
            item { FloatSetting(
                title = "字幕校准（秒）",
                desc = "将字幕提前/退后一段时间，从而与视频对齐",
                key = SettingKeys.PLAYER_SUBTITLE_DELTA,
                default = 0.3f
            ) }

            // ── UI ──
            item { Divider() }
            item { GroupTitle("播放器 UI") }

            item { SwitchSetting(
                title = "显示旋转按钮",
                key = SettingKeys.PLAYER_UI_SHOW_ROTATE_BTN,
                default = true
            ) }
            item { SwitchSetting(
                title = "显示弹幕按钮",
                key = SettingKeys.PLAYER_UI_SHOW_DANMAKU_BTN,
                default = true
            ) }
            item { SwitchSetting(
                title = "显示清晰度按钮",
                key = SettingKeys.PLAYER_UI_SHOW_QUALITY_BTN,
                default = true
            ) }
            item { SwitchSetting(
                title = "显示分P按钮",
                key = SettingKeys.PLAYER_UI_SHOW_PAGE_BTN,
                default = true
            ) }
            item { FloatSetting(
                title = "互动选项字体大小",
                key = SettingKeys.PLAYER_INTERACTION_CHOICE_SIZE,
                default = 17.0f
            ) }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

// ===== 可复用设置组件 =====

@Composable
fun GroupTitle(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF00A0D8),
        modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 2.dp)
    )
}

@Composable
fun Divider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 8.dp),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    )
}

@Composable
fun SwitchSetting(
    title: String,
    key: String,
    default: Boolean,
    desc: String = ""
) {
    var checked by remember { mutableStateOf(SharedPreferencesUtil.getBoolean(key, default)) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = Color(0xFFEBE0E2),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = checked,
                    onCheckedChange = { checked = it; SharedPreferencesUtil.putBoolean(key, it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF00A0D8),
                        checkedTrackColor = Color(0xFF00A0D8).copy(alpha = 0.3f)
                    )
                )
            }
            if (desc.isNotEmpty()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = desc,
                    color = Color(0xFFEBE0E2).copy(alpha = 0.4f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun ChooseSetting(
    title: String,
    desc: String,
    key: String,
    default: Boolean,
    optionLabels: List<String>
) {
    var selected by remember { mutableStateOf(SharedPreferencesUtil.getBoolean(key, default)) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            if (desc.isNotEmpty()) {
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                optionLabels.forEachIndexed { index, label ->
                    val isSelected = (index == 0) == selected   // index0 = false, index1 = true
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                selected = index == 1
                                SharedPreferencesUtil.putBoolean(key, index == 1)
                            }
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IntSetting(
    title: String,
    key: String,
    default: Int,
    desc: String = ""
) {
    var value by remember { mutableStateOf(SharedPreferencesUtil.getInt(key, default)) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                if (desc.isNotEmpty()) {
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            OutlinedTextField(
                value = value.toString(),
                onValueChange = { text ->
                    text.toIntOrNull()?.let {
                        value = it
                        SharedPreferencesUtil.putInt(key, it)
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.width(80.dp),
                textStyle = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun FloatSetting(
    title: String,
    key: String,
    default: Float,
    desc: String = ""
) {
    var value by remember { mutableStateOf(SharedPreferencesUtil.getFloat(key, default)) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                if (desc.isNotEmpty()) {
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            OutlinedTextField(
                value = value.toString(),
                onValueChange = { text ->
                    text.toFloatOrNull()?.let {
                        value = it
                        SharedPreferencesUtil.putFloat(key, it)
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.width(100.dp),
                textStyle = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
