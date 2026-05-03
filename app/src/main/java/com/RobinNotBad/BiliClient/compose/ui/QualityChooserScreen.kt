package com.RobinNotBad.BiliClient.compose.ui

import android.widget.TextClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Sd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.RobinNotBad.BiliClient.util.SharedPreferencesUtil

private data class QualityOption(
    val label: String,
    val desc: String,
    val qn: Int,
    val icon: ImageVector
)

private val qualityOptions = listOf(
    QualityOption("360P", "流畅", 16, Icons.Filled.Sd),
    QualityOption("720P", "高清", 64, Icons.Filled.Hd),
    QualityOption("1080P", "全高清", 80, Icons.Filled.HighQuality),
)

@Composable
fun QualityChooserScreen(onBack: () -> Unit) {
    val currentQn = remember { mutableIntStateOf(SharedPreferencesUtil.getInt("play_qn", 80)) }

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF000000))
                .padding(start = 4.dp, end = 8.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回", tint = Color(0xFFEBE0E2))
            }
            Text(
                text = "默认清晰度",
                color = Color(0xFFEBE0E2),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            qualityOptions.forEach { opt ->
                val selected = currentQn.intValue == opt.qn
                Surface(
                    onClick = {
                        currentQn.intValue = opt.qn
                        SharedPreferencesUtil.putInt("play_qn", opt.qn)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) Color(0xFF2A2A3E) else Color(0xFF1E1E1E)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            opt.icon,
                            contentDescription = null,
                            tint = Color(0xFFEBE0E2).copy(alpha = if (selected) 1f else 0.6f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                opt.label,
                                color = Color(0xFFEBE0E2),
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                            Text(
                                opt.desc,
                                color = Color(0xFFEBE0E2).copy(alpha = 0.4f),
                                fontSize = 11.sp
                            )
                        }
                        if (selected) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF00A0D8),
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Icon(
                                Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFFEBE0E2).copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }
        }
    }
}
