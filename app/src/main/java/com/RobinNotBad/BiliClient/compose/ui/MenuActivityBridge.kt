package com.RobinNotBad.BiliClient.compose.ui

import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import com.RobinNotBad.BiliClient.activity.MenuActivity
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme
import com.RobinNotBad.BiliClient.compose.theme.readPlayerUiSettings

fun MenuActivity.setupComposeMenu(composeView: ComposeView) {
    composeView.setContent {
        BiliClientTheme(uiSettings = readPlayerUiSettings()) {
            ComposeMenuScreen(
                activity = this@setupComposeMenu,
                onItemClick = { name -> killAndJump(name) },
                onBack = { finish() }
            )
        }
    }
}
