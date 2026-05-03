package com.RobinNotBad.BiliClient.compose.ui

import android.content.Intent
import android.os.Process
import android.widget.TextClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.RobinNotBad.BiliClient.BiliTerminal
import com.RobinNotBad.BiliClient.R
import com.RobinNotBad.BiliClient.activity.MenuActivity
import com.RobinNotBad.BiliClient.activity.base.InstanceActivity
import com.RobinNotBad.BiliClient.activity.settings.login.LoginActivity
import com.RobinNotBad.BiliClient.util.SharedPreferencesUtil

private val menuIcons = mapOf(
    "recommend" to Icons.Filled.Home,
    "popular" to Icons.Filled.Whatshot,
    "precious" to Icons.Filled.Star,
    "ranking" to Icons.Filled.EmojiEvents,
    "live" to Icons.Filled.Videocam,
    "timeline" to Icons.Filled.Timeline,
    "search" to Icons.Filled.Search,
    "dynamic" to Icons.Filled.DynamicFeed,
    "myspace" to Icons.Filled.Person,
    "message" to Icons.Filled.Message,
    "local" to Icons.Filled.Folder,
    "settings" to Icons.Filled.Settings,
    "login" to Icons.Filled.Login,
    "exit" to Icons.Filled.ExitToApp,
)

@Composable
fun ComposeMenuScreen(
    activity: MenuActivity,
    onItemClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val btnNames = MenuActivity.btnNames

    var btnList by remember {
        mutableStateOf(buildBtnList())
    }

    var dynamicNum by remember { mutableIntStateOf(SharedPreferencesUtil.getInt(SharedPreferencesUtil.DYNAMIC_UPDATE_NUM, 0)) }
    var messageNum by remember { mutableIntStateOf(SharedPreferencesUtil.getInt(SharedPreferencesUtil.MESSAGE_UPDATE_NUM, 0)) }

    // 每次显示时刷新未读数字
    LaunchedEffect(Unit) {
        dynamicNum = SharedPreferencesUtil.getInt(SharedPreferencesUtil.DYNAMIC_UPDATE_NUM, 0)
        messageNum = SharedPreferencesUtil.getInt(SharedPreferencesUtil.MESSAGE_UPDATE_NUM, 0)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // ===== 顶部标题栏 =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF000000))
                .clickable(onClick = onBack)
                .padding(start = 4.dp, end = 8.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.ArrowDropDown,
                contentDescription = "收起",
                tint = Color(0xFFEBE0E2),
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "菜单",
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

        // ===== 菜单按钮列表 =====
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            btnList.forEach { name ->
                MenuButton(
                    icon = menuIcons[name] ?: Icons.Filled.Circle,
                    text = when (name) {
                        "exit" -> "退出"
                        "login" -> "登录"
                        "dynamic" -> {
                            val base = btnNames[name]?.first ?: "动态"
                            if (dynamicNum > 0) "$base ($dynamicNum)" else base
                        }
                        "message" -> {
                            val base = btnNames[name]?.first ?: "消息"
                            if (messageNum > 0) "$base ($messageNum)" else base
                        }
                        else -> btnNames[name]?.first ?: name
                    },
                    onClick = { onItemClick(name) }
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MenuButton(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xCC262626),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color(0xFFEBE0E2).copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = text,
                color = Color(0xFFEBE0E2),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun buildBtnList(): List<String> {
    val btnNames = MenuActivity.btnNames
    val list = mutableListOf<String>()

    val sortConf = SharedPreferencesUtil.getString(SharedPreferencesUtil.MENU_SORT, "")
    val sortedNames = if (sortConf.isNotBlank()) {
        val split = sortConf.split(";")
        if (split.size == btnNames.size && split.all { btnNames.containsKey(it) }) split.toList()
        else getDefaultSortList()
    } else {
        getDefaultSortList()
    }

    list.addAll(sortedNames)

    // 未登录调整
    if (SharedPreferencesUtil.getLong(SharedPreferencesUtil.mid, 0) == 0L) {
        list.add(0, "login")
        list.removeAll(listOf("dynamic", "message", "myspace"))
    }

    // 隐藏菜单
    if (!SharedPreferencesUtil.getBoolean("menu_popular", true)) list.remove("popular")
    if (!SharedPreferencesUtil.getBoolean("menu_precious", false)) list.remove("precious")
    if (!SharedPreferencesUtil.getBoolean("menu_ranking", false)) list.remove("ranking")
    if (!SharedPreferencesUtil.getBoolean("menu_live", false)) list.remove("live")
    if (!SharedPreferencesUtil.getBoolean("menu_timeline", false)) list.remove("timeline")

    list.add("exit")
    return list
}

private fun getDefaultSortList(): List<String> = listOf(
    "recommend", "popular", "precious", "ranking", "live", "timeline",
    "search", "dynamic", "myspace", "message", "local", "settings"
)
