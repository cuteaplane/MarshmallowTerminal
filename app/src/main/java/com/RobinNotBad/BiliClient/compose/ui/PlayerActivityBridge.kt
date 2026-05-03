package com.RobinNotBad.BiliClient.compose.ui

import android.view.View
import androidx.compose.ui.platform.ComposeView
import com.RobinNotBad.BiliClient.activity.player.PlayerActivity
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme
import com.RobinNotBad.BiliClient.compose.theme.readPlayerUiSettings

fun PlayerActivity.setupComposeControls(composeView: ComposeView) {
    // 在主线程预读 UI 设置，避免在 Compose 组合中直接读 SharedPreferences
    val uiSettings = readPlayerUiSettings()
    composeView.setContent {
        BiliClientTheme(uiSettings = uiSettings) {
            PlayerControlOverlay(
                controller = this@setupComposeControls,
                onToggleControlVisibility = {
                    val top = findViewById<View>(com.RobinNotBad.BiliClient.R.id.top)
                    if (top.visibility == View.GONE) this@setupComposeControls.showcon()
                    else this@setupComposeControls.hideconRunnable().run()
                },
                onBackClick = { this@setupComposeControls.finish() }
            )
        }
    }
}
