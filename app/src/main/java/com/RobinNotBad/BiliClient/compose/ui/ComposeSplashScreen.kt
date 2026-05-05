package com.RobinNotBad.BiliClient.compose.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay
import android.app.Activity
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner

/**
 * Java 可调用的 Compose 开屏桥接
 */
fun setupComposeSplash(composeView: ComposeView, text: String, onEnd: Runnable, activity: Activity) {
    composeView.apply {
        layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
        (activity as? LifecycleOwner)?.let { setViewTreeLifecycleOwner(it) }
        (activity as? SavedStateRegistryOwner)?.let { setViewTreeSavedStateRegistryOwner(it) }
        setContent {
            ComposeSplashScreen(splashText = text, onAnimationEnd = { onEnd.run() })
        }
    }
}

/**
 * Compose 开屏打字机动画
 */
@Composable
fun ComposeSplashScreen(splashText: String, onAnimationEnd: () -> Unit) {
    val text = remember { splashText }
    val length = text.length

    var visibleChars by remember { mutableIntStateOf(0) }
    val showCursor = remember { mutableStateOf(true) }

    // 打字动画：每 100ms 出一个字
    LaunchedEffect(Unit) {
        while (visibleChars < length) {
            delay(100)
            visibleChars++
        }
        onAnimationEnd()
    }

    // 光标闪烁
    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            showCursor.value = !showCursor.value
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF000000)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = buildString {
                    append(text.substring(0, visibleChars.coerceAtMost(length)))
                    if (visibleChars <= length && showCursor.value) append("_")
                },
                color = Color(0xFFEBE0E2),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 28.sp
            )
        }
    }
}
