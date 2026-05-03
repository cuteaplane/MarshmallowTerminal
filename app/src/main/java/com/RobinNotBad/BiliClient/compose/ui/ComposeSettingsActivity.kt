package com.RobinNotBad.BiliClient.compose.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.RobinNotBad.BiliClient.activity.base.InstanceActivity
import com.RobinNotBad.BiliClient.activity.video.RecommendActivity
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme

class ComposeSettingsActivity : InstanceActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BiliClientTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SettingsNavHost(onExit = { finishWithNav() })
                }
            }
        }
    }

    override fun onBackPressed() = finishWithNav()

    private fun finishWithNav() {
        val intent = Intent(this, RecommendActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}

enum class SettingsPage {
    MAIN, PLAYER_SETTINGS, PLAYER_CHOOSE, QUALITY_CHOOSE, UI_SETTINGS, MENU_SETTINGS, PREF_SETTINGS,
    REPLIES_SETTINGS, INFO_SETTINGS, LAB_SETTINGS, ABOUT
}

@Composable
fun SettingsNavHost(onExit: () -> Unit = {}) {
    var currentPage by remember { mutableStateOf(SettingsPage.MAIN) }
    val context = LocalContext.current
    var pageKey by remember { mutableStateOf(0) }

    val navigateTo: (SettingsPage) -> Unit = { page ->
        currentPage = page
        pageKey++
    }

    val goBack: () -> Unit = {
        currentPage = SettingsPage.MAIN
        pageKey++
    }

    key(pageKey) {
        when (currentPage) {
            SettingsPage.MAIN -> SettingsMainScreen(
            onBack = onExit,
            onNavigateToPlayer = { navigateTo(SettingsPage.PLAYER_SETTINGS) },
            onNavigateToPlayerChoose = { navigateTo(SettingsPage.PLAYER_CHOOSE) },
            onNavigateToQuality = { navigateTo(SettingsPage.QUALITY_CHOOSE) },
            onNavigateToUi = { navigateTo(SettingsPage.UI_SETTINGS) },
            onNavigateToMenu = { navigateTo(SettingsPage.MENU_SETTINGS) },
            onNavigateToPref = { navigateTo(SettingsPage.PREF_SETTINGS) },
            onNavigateToReplies = { navigateTo(SettingsPage.REPLIES_SETTINGS) },
            onNavigateToInfo = { navigateTo(SettingsPage.INFO_SETTINGS) },
            onNavigateToLab = { navigateTo(SettingsPage.LAB_SETTINGS) },
            onNavigateToAbout = { navigateTo(SettingsPage.ABOUT) },
        )
        SettingsPage.PLAYER_SETTINGS -> PlayerSettingsScreen(onBack = goBack)
        SettingsPage.PLAYER_CHOOSE -> SettingsPageScreen("选择播放器",
            playerChooseSections(onQualityClick = { navigateTo(SettingsPage.QUALITY_CHOOSE) }), goBack,
            onRefresh = { pageKey++ })
        SettingsPage.QUALITY_CHOOSE -> QualityChooserScreen(onBack = goBack)
        SettingsPage.UI_SETTINGS -> SettingsPageScreen("界面设置", uiSettingsSections(), goBack)
        SettingsPage.MENU_SETTINGS -> SettingsPageScreen("菜单设置", menuSettingsSections(context), goBack)
        SettingsPage.PREF_SETTINGS -> SettingsPageScreen("偏好设置", prefSettingsSections(), goBack)
        SettingsPage.REPLIES_SETTINGS -> SettingsPageScreen("评论区设置", repliesSettingsSections(), goBack)
        SettingsPage.INFO_SETTINGS -> SettingsPageScreen("详情页设置", infoSettingsSections(), goBack)
        SettingsPage.LAB_SETTINGS -> SettingsPageScreen("实验室", labSettingsSections(), goBack)
        SettingsPage.ABOUT -> SettingsPageScreen("关于", aboutSections(context), goBack)
        }
    }
}
