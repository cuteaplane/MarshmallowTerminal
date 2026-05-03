package com.RobinNotBad.BiliClient.compose.ui

import android.content.Intent
import android.widget.TextClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.RobinNotBad.BiliClient.activity.settings.*
import com.RobinNotBad.BiliClient.activity.settings.login.LoginActivity
import com.RobinNotBad.BiliClient.activity.settings.login.SpecialLoginActivity
import com.RobinNotBad.BiliClient.compose.SettingKeys
import com.RobinNotBad.BiliClient.util.MsgUtil
import com.RobinNotBad.BiliClient.util.SharedPreferencesUtil

private data class SettingNavItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val targetClass: Class<*>? = null,
    val onClick: (() -> Unit)? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsMainScreen(
    onBack: () -> Unit = {},
    onNavigateToPlayer: () -> Unit = {},
    onNavigateToPlayerChoose: () -> Unit = {},
    onNavigateToQuality: () -> Unit = {},
    onNavigateToUi: () -> Unit = {},
    onNavigateToMenu: () -> Unit = {},
    onNavigateToPref: () -> Unit = {},
    onNavigateToReplies: () -> Unit = {},
    onNavigateToInfo: () -> Unit = {},
    onNavigateToLab: () -> Unit = {},
    onNavigateToAbout: () -> Unit = {},
) {
    val context = LocalContext.current
    var eggClick by remember { mutableIntStateOf(0) }
    var refreshTutorialClick by remember { mutableIntStateOf(0) }
    val eggList = context.resources.getStringArray(com.RobinNotBad.BiliClient.R.array.eggs)
    val tutorialList = context.resources.getStringArray(com.RobinNotBad.BiliClient.R.array.tutorial_list)

    val isLoggedIn = SharedPreferencesUtil.getLong(SettingKeys.MID, 0) != 0L

    Column(modifier = Modifier.fillMaxSize()) {
        // ===== 顶部标题栏（与推荐页风格一致） =====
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
                text = "设置",
                color = Color(0xFFEBE0E2),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            AndroidView(
                factory = { ctx ->
                    TextClock(ctx).apply {
                        format12Hour = "hh:mm"
                        format24Hour = "HH:mm"
                        textSize = 12f
                        setTextColor(0xFFEBE0E2.toInt())
                        paint.isFakeBoldText = true
                    }
                },
                modifier = Modifier.wrapContentWidth()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // 登录卡片（未登录时显示）
            if (!isLoggedIn) {
                SettingNavCard(
                    title = "登录",
                    description = "点击登录账号",
                    icon = Icons.Default.Visibility,
                    onClick = {
                        val intent = Intent(context, LoginActivity::class.java)
                        context.startActivity(intent)
                    }
                )
            }

            // 查看登录信息（已登录时显示）
            if (isLoggedIn) {
                SettingNavCard(
                    title = "查看登录信息",
                    description = "查看当前账号的登录信息，用于在另外的哔哩终端中特殊登录",
                    icon = Icons.Default.Visibility,
                    onClick = {
                        val intent = Intent(context, SpecialLoginActivity::class.java).apply {
                            putExtra("login", false)
                        }
                        context.startActivity(intent)
                    }
                )
            }

            // ── 播放相关 ──
            SectionTitle("播放")

            SettingNavCard(
                title = "选择播放器",
                description = "切换播放器、视频清晰度",
                icon = Icons.Default.PlayArrow,
                onClick = onNavigateToPlayerChoose
            )

            SettingNavCard(
                title = "默认清晰度",
                description = "设置播放器默认的画质选项",
                icon = Icons.Default.HighQuality,
                onClick = onNavigateToQuality
            )

            SettingNavCard(
                title = "内置播放器设置",
                description = "试试内置播放器的特色功能吧",
                icon = Icons.Default.SmartDisplay,
                onClick = onNavigateToPlayer
            )

            // ── 界面相关 ──
            SectionTitle("界面")

            SettingNavCard(
                title = "界面设置",
                description = "界面大小、边距等",
                icon = Icons.Default.Settings,
                onClick = onNavigateToUi
            )

            // "新 UI" 功能开关 — 使用 Compose 替代部分原生页面
            var newUiEnabled by remember {
                mutableStateOf(SharedPreferencesUtil.getBoolean(SettingKeys.NEW_UI_ENABLE, false))
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.SmartDisplay,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "新 UI",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "使用 Compose 新界面替换部分原生页面",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            maxLines = 1
                        )
                    }
                    Switch(
                        checked = newUiEnabled,
                        onCheckedChange = {
                            newUiEnabled = it
                            SharedPreferencesUtil.putBoolean(SettingKeys.NEW_UI_ENABLE, it)
                        }
                    )
                }
            }

            SettingNavCard(
                title = "菜单设置",
                description = "隐藏菜单内按钮、调整菜单排序",
                icon = Icons.Default.MenuBook,
                onClick = onNavigateToMenu
            )

            // ── 功能相关 ──
            SectionTitle("功能")

            SettingNavCard(
                title = "偏好设置",
                description = "一些特殊适配和特殊需求选项",
                icon = Icons.Default.PlayCircle,
                onClick = onNavigateToPref
            )

            SettingNavCard(
                title = "评论区设置",
                description = "关于评论区的一些设置选项",
                icon = Icons.Default.Reply,
                onClick = onNavigateToReplies
            )

            SettingNavCard(
                title = "详情页设置",
                description = "视频详情页、专栏详情页等相关设置",
                icon = Icons.Default.AudioFile,
                onClick = onNavigateToInfo
            )

            // ── 其他 ──
            SectionTitle("其他")

            SettingNavCard(
                title = "实验室",
                description = "不保证能用或者用于开发调试的功能",
                icon = Icons.Default.Science,
                onClick = onNavigateToLab
            )

            SettingNavCard(
                title = "关于",
                description = "版本号、开发团队、联系方式、开源信息",
                icon = Icons.Default.Info,
                onClick = onNavigateToAbout,
                onLongClick = {
                    val msg = eggList[eggClick.coerceAtMost(eggList.size - 1)]
                    MsgUtil.showText("回声洞", msg)
                    if (eggClick < eggList.size - 1) eggClick++
                }
            )

//            SettingNavCard(
//                title = "公告列表",
//                description = "查看最新公告",
//                icon = Icons.Default.Campaign,
//                onClick = {
//                    context.startActivity(Intent(context, AnnouncementsActivity::class.java))
//                }
//            )
//
//            SettingNavCard(
//                title = "检查更新",
//                description = "检查是否有新版本",
//                icon = Icons.Default.Refresh,
//                onClick = {
//                    MsgUtil.showMsg("正在获取...")
//                    CenterThreadPool.run {
//                        try {
//                            AppInfoApi.checkUpdate(context, true)
//                        } catch (_: Exception) {
//                            CenterThreadPool.runOnUiThread {
//                                MsgUtil.showMsg("连接到哔哩终端接口时发生错误")
//                            }
//                        }
//                    }
//                }
//            )

            SettingNavCard(
                title = "清除教程进度",
                description = "重置所有引导教程提示",
                icon = Icons.Default.Refresh,
                onClick = {
                    if (refreshTutorialClick > 0) {
                        refreshTutorialClick = 0
                        for (i in tutorialList.indices) {
                            SharedPreferencesUtil.removeValue("tutorial_ver_${tutorialList[i]}")
                        }
                        MsgUtil.showMsg("教程进度已清除")
                    } else {
                        refreshTutorialClick++
                        MsgUtil.showMsg("再点一次清除")
                    }
                }
            )

            // 开发者模式测试按钮
            if (SharedPreferencesUtil.getBoolean(SettingKeys.DEVELOPER, false)) {
                SettingNavCard(
                    title = "功能测试",
                    description = "开发者测试页面",
                    icon = Icons.Default.BugReport,
                    onClick = {
                        val intent = Intent(context, com.RobinNotBad.BiliClient.activity.settings.TestActivity::class.java)
                        context.startActivity(intent)
                    }
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 4.dp)
    )
}

@Composable
private fun SettingNavCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                if (description.isNotEmpty()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        maxLines = 1
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
