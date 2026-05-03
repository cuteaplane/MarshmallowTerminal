package com.RobinNotBad.BiliClient.compose.ui

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import com.RobinNotBad.BiliClient.activity.user.info.UserInfoActivity
import com.RobinNotBad.BiliClient.activity.video.info.VideoInfoFragment
import com.RobinNotBad.BiliClient.api.HistoryApi
import com.RobinNotBad.BiliClient.api.PlayerApi
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme
import com.RobinNotBad.BiliClient.compose.theme.readPlayerUiSettings
import com.RobinNotBad.BiliClient.model.VideoInfo
import com.RobinNotBad.BiliClient.util.CenterThreadPool
import com.RobinNotBad.BiliClient.util.MsgUtil
import com.RobinNotBad.BiliClient.util.TerminalContext

/**
 * 创建 Compose 版视频详情页视图。
 * 在 VideoInfoFragment.onCreateView 中由 Java 侧调用。
 */
fun createComposeVideoInfoView(
    fragment: VideoInfoFragment,
    container: ViewGroup?,
    aid: Long,
    bvid: String?,
    favLauncher: ActivityResultLauncher<Intent>,
    onPlayClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onFinish: () -> Unit
): View {
    val composeView = ComposeView(fragment.requireContext()).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        setContent {
            BiliClientTheme(uiSettings = readPlayerUiSettings()) {
                VideoInfoPage(
                    fragment = fragment,
                    aid = aid,
                    bvid = bvid,
                    favLauncher = favLauncher,
                    onPlayClick = onPlayClick,
                    onDownloadClick = onDownloadClick,
                    onFinish = onFinish
                )
            }
        }
    }
    return composeView
}

/**
 * Compose 视频详情页顶层，通过 TerminalContext 获取数据。
 */
@Composable
private fun VideoInfoPage(
    fragment: VideoInfoFragment,
    aid: Long,
    bvid: String?,
    favLauncher: ActivityResultLauncher<Intent>,
    onPlayClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onFinish: () -> Unit
) {
    val liveData = remember { TerminalContext.getInstance().getVideoInfoByAidOrBvId(aid, bvid) }
    var info by remember { mutableStateOf<VideoInfo?>(null) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(liveData) {
        liveData.observe(fragment.viewLifecycleOwner) { result ->
            result.onSuccess { videoInfo ->
                info = videoInfo
                loaded = true
                CenterThreadPool.run {
                    try {
                        val pd = videoInfo.toPlayerData(0)
                        PlayerApi.getVideo(pd, false)
                        if (pd != null) {
                            HistoryApi.reportHistory(videoInfo.aid, pd.cidHistory, (pd.progress / 1000).toLong())
                        }
                    } catch (e: Exception) {
                        MsgUtil.err(e)
                    }
                }
            }
        }
    }

    val videoInfo = info
    if (!loaded || videoInfo == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(Modifier.size(36.dp))
        }
    } else {
        VideoInfoScreen(
            videoInfo = videoInfo,
            favLauncher = favLauncher,
            onPlayClick = onPlayClick,
            onDownloadClick = onDownloadClick,
            onUpClick = { uid ->
                val intent = Intent(
                    fragment.requireContext(),
                    UserInfoActivity::class.java
                ).apply { putExtra("mid", uid) }
                fragment.startActivity(intent)
            },
            onBackClick = onFinish
        )
    }
}
