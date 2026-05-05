package com.RobinNotBad.BiliClient.compose.ui

import android.widget.TextClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

/**
 * 统一顶栏组件
 * - 背景纯黑 #000000
 * - 左侧返回/菜单箭头
 * - 中间标题 14sp 白色粗体
 * - 右侧 24h TextClock 粗体
 */
@Composable
fun UnifiedTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    showArrowBack: Boolean = true
) {
    Row(
        modifier = modifier.fillMaxWidth().background(Color(0xFF000000))
            .padding(start = 4.dp, end = 8.dp, top = 3.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
            Icon(
                if (showArrowBack) Icons.AutoMirrored.Filled.ArrowBack else Icons.Filled.ArrowDropDown,
                contentDescription = if (showArrowBack) "返回" else "菜单",
                tint = Color(0xFFEBE0E2)
            )
        }
        Text(
            text = title, color = Color(0xFFEBE0E2), fontSize = 14.sp,
            fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)
        )
        AndroidView(
            factory = { ctx ->
                TextClock(ctx).apply {
                    format24Hour = "HH:mm"; textSize = 12f
                    setTextColor(0xFFEBE0E2.toInt()); paint.isFakeBoldText = true
                }
            },
            modifier = Modifier.wrapContentWidth()
        )
    }
}
