package com.RobinNotBad.BiliClient.compose.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import com.RobinNotBad.BiliClient.R
import com.RobinNotBad.BiliClient.activity.MenuActivity
import com.RobinNotBad.BiliClient.activity.video.info.VideoInfoActivity
import com.RobinNotBad.BiliClient.api.RecommendApi
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme
import com.RobinNotBad.BiliClient.compose.theme.readPlayerUiSettings
import com.RobinNotBad.BiliClient.model.VideoCard
import com.RobinNotBad.BiliClient.util.CenterThreadPool
import com.RobinNotBad.BiliClient.util.GlideUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions

/**
 * Compose 版推荐页 Fragment
 */
class RecommendFragment : Fragment() {

    private val _videoCards = mutableStateListOf<VideoCard>()
    private val _isRefreshing = mutableStateOf(true)
    private val _hasError = mutableStateOf(false)
    private val _bottom = mutableStateOf(false)

    // 后台状态副本
    private var loadLock = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val uiSettings = readPlayerUiSettings()
        return ComposeView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setContent {
                BiliClientTheme(uiSettings = uiSettings) {
                    RecommendPage(
                        videoCards = _videoCards,
                        isRefreshing = _isRefreshing.value,
                        hasError = _hasError.value,
                        bottom = _bottom.value,
                        onMenuClick = {
                            val intent = Intent(requireContext(), MenuActivity::class.java)
                            startActivity(intent)
                        },
                        onRetry = { load() }
                    )
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        load()
    }

    private fun load() {
        if (loadLock) return
        if (!isAdded) return
        loadLock = true
        _isRefreshing.value = true
        _hasError.value = false

        CenterThreadPool.run {
            try {
                val list = mutableListOf<VideoCard>()
                RecommendApi.getRecommend(list)
                val activity = activity
                if (activity != null && isAdded) {
                    activity.runOnUiThread {
                        _videoCards.clear()
                        _videoCards.addAll(list)
                        _isRefreshing.value = false
                        _bottom.value = list.isEmpty()
                        loadLock = false
                    }
                }
            } catch (e: Exception) {
                val activity = activity
                if (activity != null && isAdded) {
                    activity.runOnUiThread {
                        _isRefreshing.value = false
                        _hasError.value = true
                        loadLock = false
                    }
                }
            }
        }
    }
}

@Composable
private fun RecommendPage(
    videoCards: List<VideoCard>,
    isRefreshing: Boolean,
    hasError: Boolean,
    bottom: Boolean,
    onMenuClick: () -> Unit,
    onRetry: () -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    Column(modifier = Modifier.fillMaxSize()) {
        // ===== 顶部标题栏（与传统页面风格一致） =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF000000))
                .clickable(onClick = onMenuClick)
                .padding(start = 4.dp, end = 8.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.ArrowDropDown,
                contentDescription = "菜单",
                tint = Color(0xFFEBE0E2),
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "推荐",
                color = Color(0xFFEBE0E2),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            // 右侧时钟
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

        // ===== 内容区 =====
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                videoCards.isEmpty() && isRefreshing -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.size(36.dp))
                    }
                }
                hasError && videoCards.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "啥都木有~",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                fontSize = 16.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "点击重试",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .clickable(onClick = onRetry)
                                    .padding(12.dp)
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(videoCards, key = { "${it.bvid ?: "bv${it.aid}"}_${it.cid}" }) { card ->
                            VideoCardItem(
                                card = card,
                                onClick = {
                                    val intent = Intent(context, VideoInfoActivity::class.java).apply {
                                        putExtra("aid", card.aid)
                                        putExtra("bvid", card.bvid)
                                        putExtra("type", "video")
                                    }
                                    context.startActivity(intent)
                                }
                            )
                        }

                        if (isRefreshing && videoCards.isNotEmpty()) {
                            item {
                                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                                }
                            }
                        }
                        if (bottom && videoCards.isNotEmpty()) {
                            item {
                                Text(
                                    "没有更多了",
                                    Modifier.fillMaxWidth().padding(16.dp),
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            if (isRefreshing && videoCards.isNotEmpty()) {
                LinearProgressIndicator(
                    Modifier.fillMaxWidth().align(Alignment.TopCenter),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                )
            }
        }
    }
}

@Composable
private fun VideoCardItem(card: VideoCard, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column {
            // 封面图
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AndroidView(
                    factory = { ctx ->
                        ImageView(ctx).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            Glide.with(ctx)
                                .load(GlideUtil.url(card.cover))
                                .apply(RequestOptions.bitmapTransform(RoundedCorners(4)))
                                .placeholder(com.RobinNotBad.BiliClient.R.mipmap.placeholder)
                                .into(this)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 底部信息
            Column(Modifier.padding(10.dp)) {
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = card.upName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = card.view,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}
