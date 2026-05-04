package com.RobinNotBad.BiliClient.compose.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.ImageView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import com.RobinNotBad.BiliClient.R
import com.RobinNotBad.BiliClient.activity.DownloadActivity
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme
import com.RobinNotBad.BiliClient.compose.theme.readPlayerUiSettings
import com.RobinNotBad.BiliClient.util.FileUtil
import com.RobinNotBad.BiliClient.util.GlideUtil
import com.RobinNotBad.BiliClient.util.MsgUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.target.Target
import com.github.chrisbanes.photoview.PhotoView

/**
 * Compose 版图片查看器，Material 3 风格
 * 保留 PhotoView 的缩放手势，外层用 Compose 布局
 */
class ComposeImageViewerFragment : Fragment() {

    private var imageList = ArrayList<String>()
    private var currentPage = 0
    private var longClickTimestamp = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imageList = arguments?.getStringArrayList("imageList") ?: ArrayList()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return ComposeView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            setContent {
                BiliClientTheme(uiSettings = readPlayerUiSettings()) {
                    ComposeImageViewer(
                        imageList = imageList,
                        onBack = { activity?.finish() },
                        onDownload = { url -> downloadImage(url) }
                    )
                }
            }
        }
    }

    private fun downloadImage(url: String) {
        val now = System.currentTimeMillis()
        if (now - longClickTimestamp < 3000) {
            startActivity(Intent(activity, DownloadActivity::class.java).apply {
                putExtra("link", url)
                putExtra("path", FileUtil.getPicturePath().absolutePath)
                putExtra("type", 0)
            })
        } else {
            MsgUtil.showMsg("再次点击下载")
        }
        longClickTimestamp = now
    }

    companion object {
        @JvmStatic
        fun newInstance(imageList: ArrayList<String>): ComposeImageViewerFragment {
            val f = ComposeImageViewerFragment()
            f.arguments = Bundle().apply { putStringArrayList("imageList", imageList) }
            return f
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComposeImageViewer(
    imageList: List<String>,
    onBack: () -> Unit,
    onDownload: (String) -> Unit
) {
    var currentPage by remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF000000))) {
        // PhotoView (pinch-to-zoom)
        AndroidView(
            factory = { ctx ->
                PhotoView(ctx).apply {
                    maximumScale = 6.25f
                    Glide.with(ctx).asDrawable()
                        .load(GlideUtil.url_hq(imageList.getOrElse(currentPage) { "" }))
                        .override(Target.SIZE_ORIGINAL)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)
                        .into(this)
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                Glide.with(view.context).asDrawable()
                    .load(GlideUtil.url_hq(imageList.getOrElse(currentPage) { "" }))
                    .override(Target.SIZE_ORIGINAL)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .into(view)
            }
        )

        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(Color(0xCC000000))
                .padding(start = 4.dp, end = 8.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回", tint = Color(0xFFEBE0E2))
            }
            Text(
                "第${currentPage + 1}/${imageList.size}张",
                color = Color(0xFFEBE0E2), fontSize = 14.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            // Download button
            TextButton(onClick = { onDownload(imageList.getOrElse(currentPage) { "" }) }) {
                Text("下载", color = Color(0xFFEBE0E2), fontSize = 13.sp)
            }
        }

        // Navigation dots
        if (imageList.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                imageList.forEachIndexed { index, _ ->
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                if (index == currentPage) Color(0xFFEBE0E2)
                                else Color(0xFFEBE0E2).copy(alpha = 0.4f)
                            )
                    )
                }
            }
        }

        // Swipe areas
        if (imageList.size > 1) {
            // Left tap area
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .width(60.dp)
                    .clickable { if (currentPage > 0) currentPage-- }
            )
            // Right tap area
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(60.dp)
                    .clickable { if (currentPage < imageList.size - 1) currentPage++ }
            )
        }
    }
}
