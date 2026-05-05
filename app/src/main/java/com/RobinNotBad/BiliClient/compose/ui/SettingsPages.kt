package com.RobinNotBad.BiliClient.compose.ui

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.RobinNotBad.BiliClient.BiliTerminal
import com.RobinNotBad.BiliClient.R
import com.RobinNotBad.BiliClient.compose.SettingKeys
import com.RobinNotBad.BiliClient.util.MsgUtil
import com.RobinNotBad.BiliClient.util.SharedPreferencesUtil
import com.RobinNotBad.BiliClient.util.StringUtil
import com.RobinNotBad.BiliClient.util.ToolsUtil

/**
 * 通用设置页面 — 数据驱动渲染
 */
@Composable
fun SettingsPageScreen(
    title: String,
    sections: List<SettingsSection>,
    onBack: () -> Unit,
    onRefresh: (() -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxSize()) {
        UnifiedTopBar(title = title, onBack = onBack, showArrowBack = true)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            sections.forEach { section ->
                SectionTitle(section.title)

                if (section.title == "彩蛋") {
                    section.items.filterIsInstance<SettingsItem.Action>().forEachIndexed { idx, actionItem ->
                        var eggCount by remember { mutableIntStateOf(0) }
                        val wrappedOnClick = {
                            eggCount++
                            if (eggCount >= 7) {
                                eggCount = 0
                                actionItem.onClick() // 实际触发原 onClick（含 egg 展示逻辑）
                            }
                        }
                        ActionItem(actionItem.copy(onClick = wrappedOnClick))
                    }
                } else {
                    section.items.forEach { item ->
                        if (item is SettingsItem.Action && onRefresh != null) {
                            ActionItem(item.copy(onClick = { item.onClick(); onRefresh() }))
                        } else {
                            SettingsItem(item)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

data class SettingsSection(val title: String, val items: List<SettingsItem>)

sealed class SettingsItem {
    abstract val key: String
    abstract val label: String
    abstract val desc: String

    data class Switch(override val key: String, override val label: String, override val desc: String = "", val default: Boolean = false) : SettingsItem()
    data class InputFloat(override val key: String, override val label: String, override val desc: String = "", val default: Float = 0f, val min: Float = 0f, val max: Float = Float.MAX_VALUE) : SettingsItem()
    data class InputInt(override val key: String, override val label: String, override val desc: String = "", val default: Int = 0, val min: Int = 0, val max: Int = Int.MAX_VALUE) : SettingsItem()
    data class InputString(override val key: String, override val label: String, override val desc: String = "", val default: String = "") : SettingsItem()
    data class Action(override val key: String = "", override val label: String, override val desc: String = "", val icon: ImageVector? = null, val drawableRes: Int? = null, val isSelected: Boolean = false, val onClick: () -> Unit = {}) : SettingsItem()
    data class Info(override val key: String = "", override val label: String, override val desc: String = "", val value: String = "") : SettingsItem()
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold,
        color = Color(0xFF00A0D8),
        modifier = Modifier.padding(start = 4.dp, top = 14.dp, bottom = 4.dp)
    )
}

private val cardShape = RoundedCornerShape(20.dp)

@Composable
private fun SettingsItem(item: SettingsItem) {
    when (item) {
        is SettingsItem.Switch -> SwitchItem(item)
        is SettingsItem.InputFloat -> FloatInputItem(item)
        is SettingsItem.InputInt -> IntInputItem(item)
        is SettingsItem.InputString -> StringInputItem(item)
        is SettingsItem.Action -> ActionItem(item)
        is SettingsItem.Info -> InfoItem(item)
    }
}

@Composable
private fun SwitchItem(item: SettingsItem.Switch) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(item.label, color = Color(0xFFEBE0E2), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                var checked by remember { mutableStateOf(SharedPreferencesUtil.getBoolean(item.key, item.default)) }
                Switch(
                    checked = checked,
                    onCheckedChange = { checked = it; SharedPreferencesUtil.putBoolean(item.key, it) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00A0D8), checkedTrackColor = Color(0xFF00A0D8).copy(alpha = 0.3f))
                )
            }
            if (item.desc.isNotEmpty()) {
                Spacer(Modifier.height(5.dp))
                Text(item.desc, color = Color(0xFFEBE0E2).copy(alpha = 0.4f), fontSize = 11.sp, lineHeight = 14.sp)
            }
        }
    }
}

@Composable
private fun FloatInputItem(item: SettingsItem.InputFloat) {
    var value by remember { mutableStateOf(SharedPreferencesUtil.getFloat(item.key, item.default).toString()) }
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.label, color = Color(0xFFEBE0E2), fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f))
                OutlinedTextField(
                    value = value,
                    onValueChange = { s ->
                        value = s
                        val v = s.toFloatOrNull()
                        if (v != null && v >= item.min && v <= item.max) {
                            SharedPreferencesUtil.putFloat(item.key, v)
                        }
                    },
                    modifier = Modifier.width(56.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = LocalTextStyle.current.copy(color = Color(0xFFEBE0E2), fontSize = 13.sp)
                )
            }
            if (item.desc.isNotEmpty()) {
                Spacer(Modifier.height(5.dp))
                Text(item.desc, color = Color(0xFFEBE0E2).copy(alpha = 0.4f), fontSize = 11.sp, lineHeight = 14.sp)
            }
        }
    }
}

@Composable
private fun IntInputItem(item: SettingsItem.InputInt) {
    var value by remember { mutableStateOf(SharedPreferencesUtil.getInt(item.key, item.default).toString()) }
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.label, color = Color(0xFFEBE0E2), fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f))
                OutlinedTextField(
                    value = value,
                    onValueChange = { s ->
                        value = s
                        val v = s.toIntOrNull()
                        if (v != null && v >= item.min && v <= item.max) {
                            SharedPreferencesUtil.putInt(item.key, v)
                        }
                    },
                    modifier = Modifier.width(56.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = LocalTextStyle.current.copy(color = Color(0xFFEBE0E2), fontSize = 13.sp)
                )
            }
            if (item.desc.isNotEmpty()) {
                Spacer(Modifier.height(5.dp))
                Text(item.desc, color = Color(0xFFEBE0E2).copy(alpha = 0.4f), fontSize = 11.sp, lineHeight = 14.sp)
            }
        }
    }
}

@Composable
private fun StringInputItem(item: SettingsItem.InputString) {
    var value by remember { mutableStateOf(SharedPreferencesUtil.getString(item.key, item.default)) }
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)) {
            Text(item.label, color = Color(0xFFEBE0E2), fontSize = 14.sp, fontWeight = FontWeight.Medium)
            if (item.desc.isNotEmpty()) {
                Spacer(Modifier.height(5.dp))
                Text(item.desc, color = Color(0xFFEBE0E2).copy(alpha = 0.4f), fontSize = 11.sp, lineHeight = 14.sp)
            }
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = value,
                onValueChange = { value = it; SharedPreferencesUtil.putString(item.key, it) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(color = Color(0xFFEBE0E2), fontSize = 13.sp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActionItem(item: SettingsItem.Action) {
    val context = LocalContext.current
    Surface(
        onClick = { item.onClick() },
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        shape = cardShape,
        color = if (item.isSelected) Color(0xFF2A2A3E) else Color(0xFF1E1E1E)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (item.drawableRes != null) {
                Image(
                    painter = painterResource(id = item.drawableRes),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(10.dp))
            } else {
                item.icon?.let {
                    Icon(it, null, tint = Color(0xFFEBE0E2).copy(alpha = if (item.isSelected) 1f else 0.6f), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    item.label,
                    color = Color(0xFFEBE0E2),
                    fontSize = 14.sp,
                    fontWeight = if (item.isSelected) FontWeight.Bold else FontWeight.Medium
                )
                if (item.desc.isNotEmpty()) Text(item.desc, color = Color(0xFFEBE0E2).copy(alpha = 0.4f), fontSize = 11.sp, lineHeight = 14.sp)
            }
            if (item.isSelected) {
                Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF00A0D8), modifier = Modifier.size(20.dp))
            } else {
                Icon(Icons.Filled.ChevronRight, null, tint = Color(0xFFEBE0E2).copy(alpha = 0.3f))
            }
        }
    }
}

@Composable
private fun InfoItem(item: SettingsItem.Info) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)) {
            Text(item.label, color = Color(0xFFEBE0E2), fontSize = 14.sp, fontWeight = FontWeight.Medium)
            if (item.value.isNotEmpty()) {
                Spacer(Modifier.height(3.dp))
                Text(item.value, color = Color(0xFFEBE0E2).copy(alpha = 0.6f), fontSize = 12.sp)
            }
            if (item.desc.isNotEmpty()) {
                Spacer(Modifier.height(3.dp))
                Text(item.desc, color = Color(0xFFEBE0E2).copy(alpha = 0.4f), fontSize = 11.sp, lineHeight = 14.sp)
            }
        }
    }
}

// ========== 各页面配置 ==========

fun uiSettingsSections(): List<SettingsSection> = listOf(SettingsSection("", listOf(
    SettingsItem.Switch(SettingKeys.PLAYER_UI_ROUND, "圆屏适配", "开启后自动设置边距，关闭恢复默认"),
    SettingsItem.InputFloat(SettingKeys.DPI, "界面大小 (DPI 缩放)", "范围 0.25 ~ 5.0", 1.0f, 0.25f, 5.0f),
    SettingsItem.InputInt(SettingKeys.PADDING_H_PERCENT, "横向边距", "百分比 0~30", 0, 0, 30),
    SettingsItem.InputInt(SettingKeys.PADDING_V_PERCENT, "纵向边距", "百分比 0~30", 0, 0, 30),
    SettingsItem.InputInt(SettingKeys.DENSITY, "设置 Density", "最小值 72，-1=系统默认", -1, -1, 1000),
    SettingsItem.Action("", "恢复默认", "重置所有界面设置", icon = Icons.Filled.Restore) {
        SharedPreferencesUtil.putBoolean(SettingKeys.PLAYER_UI_ROUND, false)
        SharedPreferencesUtil.putFloat(SettingKeys.DPI, 1.0f)
        SharedPreferencesUtil.putInt(SettingKeys.PADDING_H_PERCENT, 0)
        SharedPreferencesUtil.putInt(SettingKeys.PADDING_V_PERCENT, 0)
        SharedPreferencesUtil.putInt(SettingKeys.DENSITY, -1)
        MsgUtil.showMsg("已恢复默认")
    }
)))

fun menuSettingsSections(context: android.content.Context): List<SettingsSection> = listOf(SettingsSection("菜单可见性", listOf(
    SettingsItem.Switch("menu_popular", "显示「热门」", "在菜单中显示热门按钮", true),
    SettingsItem.Switch("menu_live", "显示「直播」", "在菜单中显示直播按钮"),
    SettingsItem.Switch("menu_precious", "显示「入站必刷」", "在菜单中显示入站必刷按钮"),
    SettingsItem.Switch("menu_ranking", "显示「全站排行榜」", "在菜单中显示全站排行榜按钮"),
    SettingsItem.Switch("menu_timeline", "显示「时间线」", "在菜单中显示时间线按钮"),
    SettingsItem.Action("", "调整排序", "进入排序设置页面", icon = Icons.Filled.SwapVert) {
        val intent = Intent(context, com.RobinNotBad.BiliClient.activity.settings.SortSettingActivity::class.java)
        context.startActivity(intent)
    }
)))

fun prefSettingsSections(): List<SettingsSection> = listOf(
    SettingsSection("功能", listOf(
        SettingsItem.Switch(SettingKeys.COPY_ENABLE, "长按复制", "长按文字可复制", true),
        SettingsItem.Switch(SettingKeys.CREATIVE_ENABLE, "创作中心", "显示创作中心入口", true),
        SettingsItem.Switch(SettingKeys.SEARCH_SUGGESTIONS_ENABLE, "搜索建议", "输入时显示搜索建议", true),
        SettingsItem.Switch(SettingKeys.SEARCH_DEFAULT_CONTENT_ENABLE, "默认搜索内容", "搜索框默认显示推荐内容"),
        SettingsItem.Switch(SettingKeys.LINK_ENABLE, "识别链接", "自动识别文本中的链接", true),
        SettingsItem.Switch(SettingKeys.DYNAMIC_UPDATE_CHECK_ENABLE, "新动态数量检查", "在菜单中显示未读动态数", true),
        SettingsItem.Switch(SettingKeys.MESSAGE_UPDATE_CHECK_ENABLE, "消息数量检查", "在菜单中显示未读消息数", true),
        SettingsItem.Switch(SettingKeys.RECENT_UP_DISPLAY_ENABLE, "最近更新的UP主", "显示最近更新的UP主列表", true),
        SettingsItem.Switch(SettingKeys.PRIVATE_MSG_AUTO_READ_ENABLE, "私信自动已读", "打开私信后自动标记为已读", true),
        SettingsItem.Switch(SettingKeys.FOLLOW_GROUP_MODE, "我的关注列表分组", "按分组显示关注列表"),
        SettingsItem.Switch(SettingKeys.NIGHT_REMINDER_ENABLE, "夜深了", "深夜时提醒注意休息", true),
    )),
    SettingsSection("优化", listOf(
        SettingsItem.Switch(SettingKeys.BACK_DISABLE, "禁用返回键", "按返回键不退出，需从菜单退出"),
        SettingsItem.Switch(SettingKeys.SAVE_BAN_GALLERY, "禁止视频在相册中显示", "下载视频不显示在图库中", true),
        SettingsItem.Switch(SettingKeys.IMAGE_REQUEST_JPG, "请求JPG格式图片", "可能减少加载时间"),
    )),
    SettingsSection("视觉", listOf(
        SettingsItem.Switch(SettingKeys.LOAD_TRANSITION, "加载渐入渐出动画", "页面加载时显示淡入效果", true),
        SettingsItem.Switch(SettingKeys.IMAGE_NO_LOAD_ONSCROLL, "翻动时不加载图片", "滚动时暂停图片加载以提升流畅度"),
        SettingsItem.Switch(SettingKeys.ASYNC_INFLATE_ENABLE, "异步加载布局", "异步加载页面布局", true),
        SettingsItem.Switch(SettingKeys.SNACKBAR_ENABLE, "新提示信息显示方式", "使用SnackBar替代Toast", true),
    )),
    SettingsSection("表冠", listOf(
        SettingsItem.Switch(SettingKeys.UI_ROTATORY_ENABLE, "启用表冠适配", "适配旋钮/表冠操作"),
        SettingsItem.InputFloat(SettingKeys.UI_ROTATORY_RECYCLER, "表冠适配灵敏度（Recycler）", "列表滚动灵敏度"),
        SettingsItem.InputFloat(SettingKeys.UI_ROTATORY_SCROLL, "表冠适配灵敏度（Scroll）", "滚动视图灵敏度"),
    ))
)

fun repliesSettingsSections(): List<SettingsSection> = listOf(SettingsSection("", listOf(
    SettingsItem.Switch(SettingKeys.NO_VIP_COLOR, "众生平等", "隐藏评论区的粉色昵称"),
    SettingsItem.Switch(SettingKeys.NO_MEDAL, "粉丝铭牌消失术", "隐藏粉丝勋章显示"),
    SettingsItem.Switch(SettingKeys.REPLY_MARQUEE_NAME, "昵称不换行显示", "长昵称滚动显示，不换行", true),
)))

fun infoSettingsSections(): List<SettingsSection> = listOf(SettingsSection("", listOf(
    SettingsItem.Switch(SettingKeys.FAV_SINGLE, "收藏夹单选", "收藏时只显示一个收藏夹选项"),
    SettingsItem.Switch(SettingKeys.FAV_NOTICE, "收藏成功提示", "收藏成功时显示提示", true),
    SettingsItem.Switch(SettingKeys.COVER_PLAY_ENABLE, "点击封面播放", "点击视频封面直接播放", true),
    SettingsItem.Switch(SettingKeys.TAGS_ENABLE, "显示视频标签", "在视频详情页显示标签", true),
    SettingsItem.Switch(SettingKeys.RELATED_ENABLE, "视频相关推荐", "在详情页显示相关推荐", true),
    SettingsItem.Switch(SettingKeys.LIVE_BY_GUEST, "以游客方式观看直播", "不以登录身份进入直播间"),
    SettingsItem.Switch(SettingKeys.LIKE_ONE_TRIPLE, "一键三连", "长按点赞触发一键三连", true),
)))

fun labSettingsSections(): List<SettingsSection> = listOf(
    SettingsSection("可用性", listOf(
        SettingsItem.Switch(SettingKeys.NEW_DANMAKU_API, "新版弹幕获取方式", "使用WebSocket获取实时弹幕", true),
        SettingsItem.Switch(SettingKeys.PRIVATE_MSG_UNREAD_BADGE_ENABLE, "私信未读标记", "在菜单显示未读私信标记"),
    )),
    SettingsSection("下载", listOf(
        SettingsItem.Switch(SettingKeys.DEV_DOWNLOAD_OLD, "使用旧版下载器", "遇到下载问题时尝试开启"),
        SettingsItem.InputString(SettingKeys.SAVE_PATH_VIDEO, "缓存路径", "视频文件保存位置"),
        SettingsItem.InputString(SettingKeys.SAVE_PATH_PICTURES, "图片下载路径", "图片文件保存位置"),
    )),
    SettingsSection("UI", listOf(
        SettingsItem.InputString(SettingKeys.UI_SPLASHTEXT, "开屏文字", "启动页显示的自定义文字"),
        SettingsItem.Switch(SettingKeys.MARQUEE_ENABLE, "文字跑马灯", "长文本跑马灯滚动效果", true),
    )),
    SettingsSection("播放器", listOf(
        SettingsItem.Switch(SettingKeys.DEV_PLAYER_ROTATE_SOFTWARE, "播放器旋屏兼容方案", "软件方式处理播放器旋转"),
        SettingsItem.Switch(SettingKeys.PLAYER_SHOW_VIEWPOINTS, "显示视频分段", "在播放器中显示视频分段标记"),
        SettingsItem.Switch(SettingKeys.PLAYER_MEDIA_SESSION_ENABLE, "系统媒体控件", "在通知栏显示播放控制"),
        SettingsItem.Switch(SettingKeys.PLAYER_INTERACTION_DEBUG, "互动视频调试", "互动视频的调试模式"),
    )),
    SettingsSection("调试", listOf(
        SettingsItem.Switch("dev_logv", "允许Logu.v", "详细日志输出", BiliTerminal.isDebugBuild()),
        SettingsItem.Switch("dev_logd", "允许Logu.d", "调试日志输出", BiliTerminal.isDebugBuild()),
        SettingsItem.Switch("dev_logi", "允许Logu.i", "信息日志输出", BiliTerminal.isDebugBuild()),
        SettingsItem.Switch("dev_jsonerr_detailed", "详细显示数据解析报错", "显示JSON解析错误的详细信息", BiliTerminal.isDebugBuild()),
        SettingsItem.Switch("dev_recyclererr_detailed", "详细显示列表报错", "显示RecyclerView错误的详细信息", BiliTerminal.isDebugBuild()),
    ))
)

@Composable
fun aboutSections(context: android.content.Context): List<SettingsSection> {
    val pkgInfo = try {
        context.packageManager.getPackageInfo(context.packageName, 0)
    } catch (_: Exception) { null }
    var devClick by remember { mutableIntStateOf(0) }

    return listOf(SettingsSection("", listOf(
        SettingsItem.Info("", "哔哩终端 (BiliClient)",
            "一个轻量的第三方哔哩哔哩客户端\n专为 Android 手表/手机优化",
            "v${pkgInfo?.versionName ?: "?"}  build ${pkgInfo?.longVersionCode ?: "?"}"),
        SettingsItem.Action("", "版本号", desc = "点 7 次启用开发者模式", icon = Icons.Filled.Build) {
            devClick++
            if (devClick >= 7) {
                SharedPreferencesUtil.putBoolean("developer", true)
                MsgUtil.showMsg("已启用开发者模式！")
                devClick = 0
            }
        },
        SettingsItem.Action("", "更新日志", "查看版本更新内容", icon = Icons.Filled.Article) {
            MsgUtil.showText("更新日志", ToolsUtil.getUpdateLog(context))
        },
        SettingsItem.Action("", "开源许可", "查看开源组件许可信息", icon = Icons.Filled.Code) {
            val licenses = context.resources.getStringArray(com.RobinNotBad.BiliClient.R.array.icon_license)
            MsgUtil.showText("开源许可", licenses.joinToString("\n"))
        },
    )), SettingsSection("开发团队", listOf(
        SettingsItem.Action("", "Robin", "主程", icon = Icons.Filled.Person) {
            context.startActivity(Intent(context, com.RobinNotBad.BiliClient.activity.user.info.UserInfoActivity::class.java).putExtra("mid", 646521226L))
        },
        SettingsItem.Action("", "DuDu", "协助开发", icon = Icons.Filled.Person) {
            context.startActivity(Intent(context, com.RobinNotBad.BiliClient.activity.user.info.UserInfoActivity::class.java).putExtra("mid", 517053179L))
        },
        SettingsItem.Action("", "DaDa", "协助开发", icon = Icons.Filled.Person) {
            context.startActivity(Intent(context, com.RobinNotBad.BiliClient.activity.user.info.UserInfoActivity::class.java).putExtra("mid", 432128342L))
        },
        SettingsItem.Action("", "Moye", "UI设计", icon = Icons.Filled.Person) {
            context.startActivity(Intent(context, com.RobinNotBad.BiliClient.activity.user.info.UserInfoActivity::class.java).putExtra("mid", 394675616L))
        },
        SettingsItem.Action("", "Silent", "测试", icon = Icons.Filled.Person) {
            context.startActivity(Intent(context, com.RobinNotBad.BiliClient.activity.user.info.UserInfoActivity::class.java).putExtra("mid", 40140732L))
        },
        SettingsItem.Action("", "HuanLi", "贡献代码", icon = Icons.Filled.Person) {
            context.startActivity(Intent(context, com.RobinNotBad.BiliClient.activity.user.info.UserInfoActivity::class.java).putExtra("mid", 673815151L))
        },
        SettingsItem.Action("", "Jank", "贡献代码", icon = Icons.Filled.Person) {
            context.startActivity(Intent(context, com.RobinNotBad.BiliClient.activity.user.info.UserInfoActivity::class.java).putExtra("mid", 661403494L))
        },
    )), SettingsSection("彩蛋", listOf(
        SettingsItem.Action("", "作者的话", "点 7 次触发", icon = Icons.Filled.FavoriteBorder) {
            MsgUtil.showText("作者的话", context.getString(R.string.egg_about_author_words))
        },
        SettingsItem.Action("", "给叔叔", "点 7 次触发", icon = Icons.Filled.HeartBroken) {
            MsgUtil.showText("给叔叔", context.getString(R.string.egg_about_to_uncle))
        },
    )))
}

fun playerChooseSections(onQualityClick: () -> Unit = {}): List<SettingsSection> {
    val playerCurr = SharedPreferencesUtil.getString("player", "null")
    return listOf(SettingsSection("选择播放器", listOf(
        SettingsItem.Action("player_null", "内置播放器", "哔哩终端默认播放器",
            drawableRes = com.RobinNotBad.BiliClient.R.mipmap.icon,
            isSelected = playerCurr == "null" || playerCurr == "") {
            SharedPreferencesUtil.putString("player", "null")
        },
        SettingsItem.Action("player_aliang", "凉腕播放器", "专为智能手表优化的第三方播放器",
            drawableRes = com.RobinNotBad.BiliClient.R.mipmap.aliangplayer,
            isSelected = playerCurr == "aliangPlayer") {
            SharedPreferencesUtil.putString("player", "aliangPlayer")
        },
    )), SettingsSection("清晰度", listOf(
        SettingsItem.Action("", "默认清晰度", "当前：${qualityLabel()}", icon = Icons.Filled.HighQuality) {
            onQualityClick()
        },
    )))
}

private fun qualityLabel(): String = when (SharedPreferencesUtil.getInt("play_qn", 80)) {
    16 -> "360P"
    64 -> "720P"
    else -> "1080P"
}
