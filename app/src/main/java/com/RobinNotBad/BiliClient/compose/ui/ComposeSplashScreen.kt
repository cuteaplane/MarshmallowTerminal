package com.RobinNotBad.BiliClient.compose.ui

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

fun setupSplashContent(activity: ComponentActivity, text: String, onEnd: Runnable) {
    activity.setContent {
        ComposeSplashScreen(splashText = text, onAnimationEnd = { onEnd.run() })
    }
}

@Composable
fun ComposeSplashScreen(splashText: String, onAnimationEnd: () -> Unit) {
    val text = remember { splashText }
    val length = text.length
    var visibleChars by remember { mutableIntStateOf(0) }
    val showCursor = remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (visibleChars < length) { delay(100); visibleChars++ }
        onAnimationEnd()
    }
    LaunchedEffect(Unit) {
        while (true) { delay(500); showCursor.value = !showCursor.value }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF000000)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = buildString {
                append(text.substring(0, visibleChars.coerceAtMost(length)))
                if (visibleChars <= length && showCursor.value) append("_")
            },
            color = Color(0xFFEBE0E2), fontSize = 18.sp, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center, lineHeight = 28.sp,
            modifier = Modifier.padding(32.dp)
        )
    }
}
