package com.RobinNotBad.BiliClient.compose.ui

import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.ImageView
import com.RobinNotBad.BiliClient.R
import com.RobinNotBad.BiliClient.activity.video.info.AddFavoriteActivity
import com.RobinNotBad.BiliClient.api.LikeCoinFavApi
import com.RobinNotBad.BiliClient.api.UserInfoApi
import com.RobinNotBad.BiliClient.compose.theme.LocalPlayerUiSettings
import com.RobinNotBad.BiliClient.model.VideoInfo
import com.RobinNotBad.BiliClient.util.CenterThreadPool
import com.RobinNotBad.BiliClient.util.GlideUtil
import com.RobinNotBad.BiliClient.util.MsgUtil
import com.RobinNotBad.BiliClient.util.SharedPreferencesUtil
import com.RobinNotBad.BiliClient.util.StringUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import kotlinx.coroutines.delay

/**
 * 视频详情页 — Compose 实现
 * Material3 风格卡片布局：封面卡片 / 信息卡片 / 三连卡片 / 播放按钮 / 相关推荐
 */
@Composable
fun VideoInfoScreen(
    videoInfo: VideoInfo,
    favLauncher: ActivityResultLauncher<Intent>,
    onPlayClick: () -> Unit,
    onDownloadClick: () -> Unit = {},
    onUpClick: (Long) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // 三连状态
    var liked by remember { mutableStateOf(videoInfo.stats.liked) }
    var coined by remember { mutableStateOf(videoInfo.stats.coined > 0) }
    var favoured by remember { mutableStateOf(videoInfo.stats.favoured) }
    var likeCount by remember { mutableIntStateOf(videoInfo.stats.like) }
    var coinCount by remember { mutableIntStateOf(videoInfo.stats.coin) }
    var favCount by remember { mutableIntStateOf(videoInfo.stats.favorite) }

    // 三连动画
    var isTripleAnimating by remember { mutableStateOf(false) }
    val infiniteTransition = rememberInfiniteTransition(label = "triple")
    val shakeOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(100), repeatMode = RepeatMode.Reverse),
        label = "shake"
    )
    var showTripleSuccess by remember { mutableStateOf(false) }
    val tripleSuccessScale by animateFloatAsState(
        targetValue = if (showTripleSuccess) 1.3f else 1f, tween(300), label = "tripleScale"
    )

    val isLoggedIn = SharedPreferencesUtil.getLong(SharedPreferencesUtil.mid, 0) != 0L
    val oneTripleEnabled = SharedPreferencesUtil.getBoolean("like_one_triple", true)
    val up = videoInfo.staff.firstOrNull()
    var followed by remember(up) { mutableStateOf(up?.followed ?: false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ====================================================================
        // 1. 封面卡片
        // ====================================================================
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column {
                // 封面图
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            ImageView(ctx).apply {
                                scaleType = ImageView.ScaleType.CENTER_CROP
                                Glide.with(ctx)
                                    .load(GlideUtil.url(videoInfo.cover))
                                    .apply(RequestOptions.bitmapTransform(RoundedCorners(4)))
                                    .placeholder(R.mipmap.placeholder)
                                    .into(this)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // 时长角标
                    if (videoInfo.duration.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = videoInfo.duration,
                                color = Color.White, fontSize = 12.sp
                            )
                        }
                    }

                    // 特殊标记（充电专属 / 互动视频 / 全景）
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (videoInfo.upowerExclusive) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFFFFB300)
                            ) {
                                Text("充电", Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    color = Color.White, fontSize = 10.sp)
                            }
                        }
                        if (videoInfo.isSteinGate) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFF00A0D8)
                            ) {
                                Text("互动", Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    color = Color.White, fontSize = 10.sp)
                            }
                        }
                        if (videoInfo.is360) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFF00A0D8)
                            ) {
                                Text("全景", Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    color = Color.White, fontSize = 10.sp)
                            }
                        }
                    }
                }

                // 标题
                Text(
                    text = videoInfo.title,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // ====================================================================
        // 2. UP主信息卡片（头像 + 粉丝 + 关注）
        // ====================================================================
        if (up != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUpClick(up.mid) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 头像
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                ImageView(ctx).apply {
                                    scaleType = ImageView.ScaleType.CENTER_CROP
                                    Glide.with(ctx)
                                        .load(GlideUtil.url(up.avatar))
                                        .apply(RequestOptions.bitmapTransform(
                                            com.bumptech.glide.load.resource.bitmap.RoundedCorners(44)))
                                        .placeholder(R.mipmap.placeholder)
                                        .into(this)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = up.name,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (up.fans > 0) {
                                Text(
                                    text = "${StringUtil.toWan(up.fans.toLong())}粉丝",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            if (up.level > 0) {
                                Surface(
                                    shape = RoundedCornerShape(3.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "Lv${up.level}",
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                    // 关注按钮
                    Surface(
                        onClick = {
                            if (!isLoggedIn) { MsgUtil.showMsg("还没有登录喵~"); return@Surface }
                            val targetFollow = !followed
                            CenterThreadPool.run {
                                try {
                                    val code = UserInfoApi.followUser(up.mid, targetFollow)
                                    if (code == 0) followed = targetFollow
                                } catch (e: Exception) {
                                    MsgUtil.err(e)
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (followed) MaterialTheme.colorScheme.surfaceVariant
                               else MaterialTheme.colorScheme.primary,
                        contentColor = if (followed) MaterialTheme.colorScheme.onSurface
                                       else MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text(
                            text = if (followed) "已关注" else "+ 关注",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // ====================================================================
        // 3. 统计信息卡片（播放/弹幕/时间/BV）
        // ====================================================================
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 3.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatItem(Icons.Filled.PlayArrow,
                        StringUtil.toWan(videoInfo.stats.view.toLong()))
                    StatItem(Icons.Filled.ChatBubble,
                        StringUtil.toWan(videoInfo.stats.danmaku.toLong()))
                    StatItem(Icons.Filled.Schedule, videoInfo.timeDesc)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Link, null, Modifier.size(13.dp),
                        tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(4.dp))
                    Text(videoInfo.bvid, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable {
                            StringUtil.copyText(context, videoInfo.bvid)
                            MsgUtil.showMsg("BV号已复制")
                        })
                }
            }
        }

        // ====================================================================
        // 4. 描述卡片（可折叠）
        // ====================================================================
        if (videoInfo.description.isNotEmpty()) {
            var descExpanded by remember { mutableStateOf(false) }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    text = videoInfo.description,
                    modifier = Modifier
                        .clickable { descExpanded = !descExpanded }
                        .padding(12.dp),
                    fontSize = 13.sp,
                    maxLines = if (descExpanded) 512 else 3,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }

        // ====================================================================
        // 5. 三连按钮卡片
        // ====================================================================
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 3.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TripleButton(
                    Icons.Filled.ThumbUp, Icons.Filled.ThumbUp, likeCount, liked,
                    isTripleAnimating, shakeOffset, tripleSuccessScale,
                    activeColor = Color(0xFF00A0D8),
                    onClick = {
                        if (!isLoggedIn) { MsgUtil.showMsg("还没有登录喵~"); return@TripleButton }
                        CenterThreadPool.run {
                            try {
                                if (LikeCoinFavApi.like(videoInfo.aid, if (liked) 2 else 1) == 0) {
                                    liked = !liked; likeCount = if (liked) likeCount + 1 else likeCount - 1
                                }
                            } catch (e: Exception) { MsgUtil.err(e) }
                        }
                    },
                    onLongClick = if (isLoggedIn && oneTripleEnabled) {{
                        isTripleAnimating = true; showTripleSuccess = false
                        CenterThreadPool.run {
                            try {
                                if (LikeCoinFavApi.triple(videoInfo.aid) == 0) {
                                    liked = true; coined = true; favoured = true
                                    showTripleSuccess = true
                                    likeCount = videoInfo.stats.like + 1
                                    coinCount = videoInfo.stats.coin + 1
                                    favCount = videoInfo.stats.favorite + 1
                                }
                            } catch (e: Exception) { MsgUtil.err("三连失败", e) }
                            isTripleAnimating = false
                        }
                    }} else null,
                    modifier = Modifier.weight(1f), label = "点赞"
                )
                TripleButton(
                    Icons.Filled.MonetizationOn, Icons.Filled.MonetizationOn, coinCount, coined,
                    isTripleAnimating, shakeOffset, tripleSuccessScale,
                    activeColor = Color(0xFFFB7299),
                    onClick = {
                        if (!isLoggedIn) { MsgUtil.showMsg("还没有登录喵~"); return@TripleButton }
                        if (videoInfo.stats.coined >= videoInfo.stats.coin_limit) {
                            MsgUtil.showMsg("投币数量到达上限"); return@TripleButton
                        }
                        CenterThreadPool.run {
                            try {
                                if (LikeCoinFavApi.coin(videoInfo.aid, 1) == 0) {
                                    videoInfo.stats.coined++; coined = true; coinCount++
                                }
                            } catch (e: Exception) { MsgUtil.err(e) }
                        }
                    },
                    modifier = Modifier.weight(1f), label = "投币"
                )
                TripleButton(
                    Icons.Filled.BookmarkBorder, Icons.Filled.Bookmark, favCount, favoured,
                    isTripleAnimating, shakeOffset, tripleSuccessScale,
                    onClick = {
                        if (!isLoggedIn) { MsgUtil.showMsg("还没有登录喵~"); return@TripleButton }
                        val intent = Intent(context, AddFavoriteActivity::class.java).apply {
                            putExtra("aid", videoInfo.aid); putExtra("bvid", videoInfo.bvid)
                        }
                        favLauncher.launch(intent)
                    },
                    modifier = Modifier.weight(1f), label = "收藏"
                )
            }
        }

        // ===== 操作按钮行：播放 + 缓存 =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onPlayClick,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(23.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A0D8))
            ) {
                Icon(Icons.Filled.PlayArrow, null)
                Spacer(Modifier.width(6.dp))
                Text("播放", fontSize = 15.sp)
            }

            OutlinedButton(
                onClick = onDownloadClick,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(23.dp)
            ) {
                Icon(Icons.Filled.Download, null, Modifier.size(20.dp))
                Spacer(Modifier.width(4.dp))
                Text("缓存", fontSize = 15.sp)
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun StatItem(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        Spacer(Modifier.width(3.dp))
        Text(text, fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
    }
}

/**
 * 三连按钮组件 — 支持抖动动画和成功放大效果
 */
@Composable
private fun TripleButton(
    icon: ImageVector,
    activeIcon: ImageVector,
    count: Int,
    isActive: Boolean,
    isTripleAnimating: Boolean,
    shakeOffset: Float,
    tripleSuccessScale: Float,
    activeColor: Color = Color(0xFF00A0D8),
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    label: String = ""
) {
    val currentScale = if (isTripleAnimating) 1f else tripleSuccessScale
    val offsetX = if (isTripleAnimating) shakeOffset else 0f

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .offset(x = offsetX.dp)
                .scale(currentScale)
                .clip(CircleShape)
                .background(
                    if (isActive) activeColor.copy(alpha = 0.1f)
                    else Color.Transparent
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isActive) activeIcon else icon,
                contentDescription = label,
                tint = if (isActive) activeColor
                       else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = StringUtil.toWan(count.toLong()),
            fontSize = 11.sp,
            color = if (isActive) activeColor
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        )
    }
}
