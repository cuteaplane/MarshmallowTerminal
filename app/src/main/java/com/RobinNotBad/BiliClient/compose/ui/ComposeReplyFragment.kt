package com.RobinNotBad.BiliClient.compose.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextUtils
import android.text.style.RelativeSizeSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import com.RobinNotBad.BiliClient.R
import com.RobinNotBad.BiliClient.activity.ImageViewerActivity
import com.RobinNotBad.BiliClient.activity.reply.ReplyInfoActivity
import com.RobinNotBad.BiliClient.activity.reply.WriteReplyActivity
import com.RobinNotBad.BiliClient.activity.user.info.UserInfoActivity
import com.RobinNotBad.BiliClient.api.ReplyApi
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme
import com.RobinNotBad.BiliClient.compose.theme.readPlayerUiSettings
import com.RobinNotBad.BiliClient.event.ReplyEvent
import com.RobinNotBad.BiliClient.model.Reply
import com.RobinNotBad.BiliClient.model.UserInfo
import com.RobinNotBad.BiliClient.ui.widget.RadiusBackgroundSpan
import com.RobinNotBad.BiliClient.util.CenterThreadPool
import com.RobinNotBad.BiliClient.util.GlideUtil
import com.RobinNotBad.BiliClient.util.MsgUtil
import com.RobinNotBad.BiliClient.util.SharedPreferencesUtil
import com.RobinNotBad.BiliClient.util.StringUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DecodeFormat
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

class ComposeReplyFragment : Fragment() {

    private val _replyList = mutableStateListOf<Reply>()
    private val _isRefreshing = mutableStateOf(true)
    private val _hasError = mutableStateOf(false)
    private val _count = mutableStateOf(0L)
    private val _sort = mutableStateOf(3) // 3=热度排序, 2=时间排序

    private var aid = 0L
    private var mid = -1L
    private var type = 1
    private var dontload = false
    private var seek = -1L
    private var isManager = false
    private var pagination = ""
    private var loaded = false
    private var replyType = ReplyApi.REPLY_TYPE_VIDEO

    fun setReplyType(type: Int) {
        replyType = type
    }

    fun setRefreshing(refreshing: Boolean) {
        _isRefreshing.value = refreshing
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            aid = it.getLong("aid", 0)
            mid = it.getLong("mid", -1)
            type = it.getInt("type", 0)
            replyType = type
            dontload = it.getBoolean("dontload", false)
            seek = it.getLong("seek", -1)
            _count.value = it.getInt("count", 0).toLong()
        }
    }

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
                    ComposeReplyScreen(
                        replyList = _replyList,
                        isRefreshing = _isRefreshing.value,
                        hasError = _hasError.value,
                        count = _count.value,
                        sort = _sort.value,
                        upMid = mid,
                        isManager = isManager,
                        oid = aid,
                        replyType = replyType,
                        isDetail = false,
                        onRefresh = { refresh(aid) },
                        onRetry = { refresh(aid) },
                        onSortToggle = {
                            _sort.value = if (_sort.value == 2) 3 else 2
                            refresh(aid)
                        },
                        onLoadMore = { continueLoading() }
                    )
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!dontload) refresh(aid)
    }

    override fun onStart() {
        super.onStart()
        EventBus.getDefault().register(this)
    }

    override fun onStop() {
        super.onStop()
        EventBus.getDefault().unregister(this)
    }

    @Suppress("UNUSED")
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onReplyEvent(event: ReplyEvent) {
        if (event.oid != aid) return
        val reply = event.message ?: return
        if (reply.root == 0L) {
            val pos = maxOf(0, _replyList.size / 3)
            _replyList.add(pos, reply)
            _count.value = _count.value + 1
        } else if (event.pos in _replyList.indices) {
            val parent = _replyList[event.pos]
            parent.childMsgList.add(reply)
            parent.childCount++
            // 触发重组: 替换同一个对象
            val idx = event.pos
            _replyList[idx] = _replyList[idx]
        }
    }

    fun setManager(source: Any?) {
        val myMid = SharedPreferencesUtil.getLong(SharedPreferencesUtil.mid, 0)
        if (myMid == 0L) return
        try {
            if (source is List<*>) {
                for (item in source) {
                    if (item is UserInfo && item.mid == myMid) {
                        isManager = true
                        break
                    }
                }
            } else if (source is UserInfo) {
                isManager = source.mid == myMid
            }
        } catch (_: Exception) {
        }
    }

    fun refresh(aid: Long) {
        this.aid = aid
        pagination = ""
        _isRefreshing.value = true
        _hasError.value = false

        CenterThreadPool.run {
            try {
                val list = mutableListOf<Reply>()
                val pageState = ReplyApi.getRepliesLazy(aid, seek, "", type, _sort.value, list)
                val result = pageState.first
                pagination = pageState.second ?: ""
                val activity = activity
                if (activity != null && isAdded) {
                    activity.runOnUiThread {
                        if (!isAdded) return@runOnUiThread
                        _replyList.clear()
                        _replyList.addAll(list)
                        _isRefreshing.value = false
                    }
                }
            } catch (e: Exception) {
                val activity = activity
                if (activity != null && isAdded) {
                    activity.runOnUiThread {
                        _isRefreshing.value = false
                        _hasError.value = true
                    }
                }
            }
        }
    }

    private fun continueLoading() {
        CenterThreadPool.run {
            try {
                val list = mutableListOf<Reply>()
                val pageState = ReplyApi.getRepliesLazy(aid, 0, pagination, type, _sort.value, list)
                val result = pageState.first
                pagination = pageState.second ?: ""
                val activity = activity
                if (activity != null && isAdded) {
                    activity.runOnUiThread {
                        if (!isAdded) return@runOnUiThread
                        _replyList.addAll(list)
                        _isRefreshing.value = false
                    }
                }
            } catch (e: Exception) {
                val activity = activity
                if (activity != null && isAdded) {
                    activity.runOnUiThread {
                        _isRefreshing.value = false
                    }
                }
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(aid: Long, type: Int): ComposeReplyFragment {
            val f = ComposeReplyFragment()
            f.arguments = Bundle().apply {
                putLong("aid", aid)
                putInt("type", type)
            }
            return f
        }

        @JvmStatic
        fun newInstance(aid: Long, type: Int, dontload: Boolean): ComposeReplyFragment {
            val f = ComposeReplyFragment()
            f.arguments = Bundle().apply {
                putLong("aid", aid)
                putInt("type", type)
                putBoolean("dontload", dontload)
            }
            return f
        }

        @JvmStatic
        fun newInstance(aid: Long, type: Int, count: Int, seekRpid: Long, upMid: Long): ComposeReplyFragment {
            val f = ComposeReplyFragment()
            f.arguments = Bundle().apply {
                putLong("aid", aid)
                putInt("type", type)
                putInt("count", count)
                putLong("seek", seekRpid)
                putLong("mid", upMid)
            }
            return f
        }
    }
}

@Composable
private fun ComposeReplyScreen(
    replyList: List<Reply>,
    isRefreshing: Boolean,
    hasError: Boolean,
    count: Long,
    sort: Int,
    upMid: Long,
    isManager: Boolean,
    oid: Long,
    replyType: Int,
    isDetail: Boolean,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onSortToggle: () -> Unit,
    onLoadMore: () -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    // 检测滚动到底部
    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastVisibleItem != null && lastVisibleItem.index >= listState.layoutInfo.totalItemsCount - 2
        }
    }
    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && !isRefreshing && replyList.isNotEmpty()) {
            onLoadMore()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        when {
            replyList.isEmpty() && isRefreshing -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(36.dp))
                }
            }
            hasError && replyList.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("加载失败~", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("点击重试", color = MaterialTheme.colorScheme.primary, fontSize = 14.sp,
                            modifier = Modifier.clickable(onClick = onRetry).padding(12.dp))
                    }
                }
            }
            else -> {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Action bar (写评论 + 排序 + 评论数)
                    item(key = "reply_action") {
                        ReplyActionBar(
                            count = count,
                            sort = sort,
                            isDetail = isDetail,
                            onWriteReply = {
                                val intent = Intent(context, WriteReplyActivity::class.java).apply {
                                    putExtra("oid", oid)
                                    putExtra("rpid", 0L)
                                    putExtra("parent", 0L)
                                    putExtra("parentSender", "")
                                    putExtra("replyType", replyType)
                                }
                                context.startActivity(intent)
                            },
                            onSortToggle = onSortToggle
                        )
                    }

                    // Reply cards
                    items(replyList, key = { "reply_${it.rpid}" }) { reply ->
                        ReplyCard(
                            reply = reply,
                            oid = oid,
                            upMid = upMid,
                            isManager = isManager,
                            replyType = replyType,
                            isDetail = isDetail
                        )
                    }

                    // Loading indicator at bottom
                    if (isRefreshing && replyList.isNotEmpty()) {
                        item(key = "loading_bottom") {
                            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReplyActionBar(
    count: Long,
    sort: Int,
    isDetail: Boolean,
    onWriteReply: () -> Unit,
    onSortToggle: () -> Unit
) {
    val sorts = arrayOf("未知排序", "未知排序", "时间排序", "热度排序")

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onWriteReply,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ComposeColor(0xFF1E1E1E)
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text("写评论", color = ComposeColor(0xFFEBE0E2).copy(alpha = 0.7f), fontSize = 13.sp)
        }

        if (!isDetail) {
            Button(
                onClick = onSortToggle,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ComposeColor(0xFF1E1E1E)
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(sorts[sort], color = ComposeColor(0xFFEBE0E2).copy(alpha = 0.7f), fontSize = 13.sp)
            }
        }
    }

    if (!isDetail) {
        Text(
            text = "共${count}条评论",
            modifier = Modifier.padding(start = 4.dp, top = 2.dp),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
    }
}

// ===== Material 3 暗色设计常量 =====
private val CardBg = ComposeColor(0xFF1E1E1E)
private val TextPrimary = ComposeColor(0xFFEBE0E2)
private val TextSecondary = ComposeColor(0xFFEBE0E2).copy(alpha = 0.5f)
private val Accent = ComposeColor(0xFF00A0D8)
private val UpRed = ComposeColor(0xFFCF4B5F)
private val PinkLike = ComposeColor(0xFFFE679A)
private val MedalBg = ComposeColor(0x8C9EBAE8)
private val CardShape = RoundedCornerShape(20.dp)

@Composable
private fun ReplyCard(
    reply: Reply,
    oid: Long,
    upMid: Long,
    isManager: Boolean,
    replyType: Int,
    isDetail: Boolean
) {
    val context = LocalContext.current
    var liked by remember { mutableStateOf(reply.liked) }
    var likeCount by remember { mutableStateOf(reply.likeCount) }
    var deleted by remember { mutableStateOf(false) }
    var deleteClicks by remember { mutableIntStateOf(0) }

    if (deleted || reply.sender == null) return

    Card(
        modifier = Modifier.fillMaxWidth().clickable {
            if (!isDetail) context.startActivity(Intent(context, ReplyInfoActivity::class.java).apply {
                putExtra("rpid", reply.rpid); putExtra("oid", oid); putExtra("type", replyType)
                putExtra("up_mid", upMid); putExtra("is_manager", isManager)
            })
        },
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
            Spacer(Modifier.height(4.dp))
            // ===== Avatar + Username + PubDate =====
            Row(verticalAlignment = Alignment.Top) {
                // Avatar
                Box(Modifier.size(32.dp).clip(CircleShape).clickable {
                    context.startActivity(Intent(context, UserInfoActivity::class.java).apply {
                        putExtra("mid", reply.sender.mid)
                    })
                }) {
                    AndroidView(factory = { ctx ->
                        ImageView(ctx).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            Glide.with(ctx).asDrawable().load(GlideUtil.url(reply.sender.avatar))
                                .apply(RequestOptions.circleCropTransform())
                                .placeholder(R.mipmap.akari).diskCacheStrategy(DiskCacheStrategy.NONE).into(this)
                        }
                    }, modifier = Modifier.fillMaxSize())
                }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    // Username with Material 3 chips
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (reply.sender.mid == upMid) {
                            Surface(shape = RoundedCornerShape(4.dp), color = UpRed) {
                                Text("UP", Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ComposeColor.White)
                            }
                            Spacer(Modifier.width(4.dp))
                        }
                        // VIP color name
                        val vipColor = try {
                            if (reply.sender.vip_nickname_color.isNotEmpty()
                                && !SharedPreferencesUtil.getBoolean(SharedPreferencesUtil.NO_VIP_COLOR, false))
                                ComposeColor(android.graphics.Color.parseColor(reply.sender.vip_nickname_color))
                            else TextPrimary
                        } catch (_: Exception) { TextPrimary }
                        Text(reply.sender.name, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                            color = vipColor, maxLines = 1)
                        // Level chip
                        Spacer(Modifier.width(4.dp))
                        Surface(shape = RoundedCornerShape(4.dp), color = Accent.copy(alpha = 0.2f)) {
                            Text("Lv${reply.sender.level}${if (reply.sender.is_senior_member == 1) "+" else ""}",
                                Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                fontSize = 10.sp, color = Accent)
                        }
                        // Medal chip
                        if (reply.sender.medal_name.isNotEmpty()) {
                            Spacer(Modifier.width(4.dp))
                            Surface(shape = RoundedCornerShape(4.dp), color = MedalBg) {
                                Text("${reply.sender.medal_name} Lv${reply.sender.medal_level}",
                                    Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    fontSize = 10.sp, color = ComposeColor.White)
                            }
                        }
                    }
                    Text(reply.pubTime ?: "", fontSize = 11.sp, color = TextSecondary)
                }
            }

            Spacer(Modifier.height(4.dp))
            // ===== Content =====
            Text((reply.message ?: "").toString(), fontSize = 13.sp, color = TextPrimary)

            // ===== Images =====
            if (reply.pictureList != null && reply.pictureList.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable {
                    context.startActivity(Intent(context, ImageViewerActivity::class.java).apply {
                        putExtra("imageList", ArrayList(reply.pictureList))
                    })
                }) {
                    AndroidView(factory = { ctx ->
                        ImageView(ctx).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP; adjustViewBounds = true
                            Glide.with(ctx).asDrawable().load(GlideUtil.url(reply.pictureList[0]))
                                .placeholder(R.mipmap.placeholder).format(DecodeFormat.PREFER_RGB_565)
                                .diskCacheStrategy(DiskCacheStrategy.NONE).into(this)
                        }
                    }, modifier = Modifier.fillMaxWidth().wrapContentHeight())
                    Surface(Modifier.align(Alignment.BottomEnd).padding(2.dp), RoundedCornerShape(4.dp), ComposeColor(0x99000000)) {
                        Text("${reply.pictureList.size}张", Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            fontSize = 11.sp, color = ComposeColor.White)
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            // ===== Actions: Like / Delete / Reply =====
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                // Like
                Row(Modifier.clickable {
                    if (SharedPreferencesUtil.getLong(SharedPreferencesUtil.mid, 0) == 0L) { MsgUtil.showMsg("还没有登录喵~"); return@clickable }
                    CenterThreadPool.run { try {
                        val act = !liked
                        if (ReplyApi.likeReply(oid, reply.rpid, act) == 0) { liked = act; likeCount = if (act) likeCount + 1 else likeCount - 1 }
                    } catch (_: Exception) {} }
                }.padding(end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(if (liked) R.drawable.icon_reply_like1 else R.drawable.icon_reply_like0),
                        null, Modifier.size(18.dp), tint = if (liked) PinkLike else TextSecondary)
                    Spacer(Modifier.width(2.dp))
                    Text(StringUtil.toWan(likeCount.toLong()), fontSize = 12.sp, color = if (liked) PinkLike else TextSecondary)
                }
                // Delete
                if (isManager || reply.sender.mid == SharedPreferencesUtil.getLong("mid", 0)) {
                    Row(Modifier.clickable {
                        deleteClicks++
                        if (deleteClicks >= 2) CenterThreadPool.run { try {
                            if (ReplyApi.deleteReply(oid, reply.rpid, replyType) == 0) { deleted = true; MsgUtil.showMsg("删除成功~") }
                        } catch (_: Exception) {} }
                        else MsgUtil.showMsg("再次点击删除")
                    }.padding(end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.icon_delete), null, Modifier.size(16.dp), tint = TextSecondary)
                        Text("删除", fontSize = 12.sp, color = TextSecondary)
                    }
                }
                Spacer(Modifier.weight(1f))
                // Reply
                Row(Modifier.clickable {
                    context.startActivity(Intent(context, WriteReplyActivity::class.java).apply {
                        putExtra("oid", oid); putExtra("rpid", reply.rpid); putExtra("parent", reply.rpid)
                        putExtra("replyType", replyType); putExtra("parentSender", reply.sender.name ?: "")
                    })
                }, verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.icon_reply_btn), null, Modifier.size(16.dp), tint = TextSecondary)
                    Spacer(Modifier.width(2.dp))
                    Text("回复", fontSize = 12.sp, color = TextSecondary)
                }
            }

            // ===== UP主觉得很赞 =====
            if (reply.upLiked) {
                Surface(Modifier.padding(top = 4.dp), RoundedCornerShape(8.dp), CardBg.copy(alpha = 0.5f)) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.icon_reply_like0), null, Modifier.size(12.dp), tint = PinkLike)
                        Spacer(Modifier.width(4.dp))
                        Text("UP主觉得很赞", fontSize = 11.sp, color = PinkLike)
                    }
                }
            }

            // ===== Child replies preview =====
            if (reply.childCount > 0 && !isDetail) {
                Surface(
                    Modifier.fillMaxWidth().padding(top = 4.dp).clickable {
                        context.startActivity(Intent(context, ReplyInfoActivity::class.java).apply {
                            putExtra("rpid", reply.rpid); putExtra("oid", oid); putExtra("type", replyType)
                            putExtra("up_mid", upMid); putExtra("is_manager", isManager)
                        })
                    },
                    RoundedCornerShape(8.dp), CardBg.copy(alpha = 0.5f)
                ) {
                    Column(Modifier.padding(8.dp)) {
                        reply.childMsgList?.take(3)?.forEach { child ->
                            Row {
                                if (child.sender.mid == upMid) {
                                    Surface(shape = RoundedCornerShape(4.dp), color = UpRed, modifier = Modifier.wrapContentHeight()) {
                                        Text("UP", Modifier.padding(horizontal = 3.dp, vertical = 1.dp),
                                            fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ComposeColor.White)
                                    }
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(
                                    buildAnnotatedString {
                                        append(child.sender.name)
                                        append("：")
                                        append((child.message ?: "").toString())
                                    },
                                    fontSize = 12.sp, color = TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            if (reply.upReplied) "UP主在内 共${reply.childCount}条回复" else "共${reply.childCount}条回复",
                            fontSize = 13.sp, color = PinkLike, modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
    // Divider
    Box(Modifier.fillMaxWidth().padding(horizontal = 4.dp).height(1.dp).background(TextSecondary.copy(alpha = 0.2f)))
}

/**
 * Build username TextView with all badges (UP, level, medal, VIP color)
 * Uses SpannableStringBuilder for exact visual replication of ReplyAdapter
 */
private fun buildUsernameView(context: Context, sender: UserInfo, upMid: Long): TextView {
    return TextView(context).apply {
        setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13f)
        setTextColor(Color.WHITE)
        if (SharedPreferencesUtil.getBoolean(SharedPreferencesUtil.REPLY_MARQUEE_NAME, true)) {
            setSingleLine(true)
            maxLines = 1
        } else {
            setSingleLine(false)
            maxLines = 3
        }
        updateUsernameView(this, sender, upMid)
    }
}

@SuppressLint("SetTextI18n")
private fun updateUsernameView(view: TextView, sender: UserInfo, upMid: Long) {
    val context = view.context
    val nameStr = SpannableStringBuilder()

    // VIP nickname color
    if (!TextUtils.isEmpty(sender.vip_nickname_color)
        && !SharedPreferencesUtil.getBoolean(SharedPreferencesUtil.NO_VIP_COLOR, false)
    ) {
        try {
            view.setTextColor(Color.parseColor(sender.vip_nickname_color))
        } catch (_: Exception) {
            view.setTextColor(Color.WHITE)
        }
    }

    // UP badge
    if (sender.mid == upMid) {
        nameStr.append(" UP ")
        nameStr.append(sender.name)
        nameStr.setSpan(
            RadiusBackgroundSpan(2,
                context.resources.getDimension(R.dimen.round_small).toInt(),
                Color.WHITE, Color.rgb(207, 75, 95)),
            0, 4, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        nameStr.setSpan(RelativeSizeSpan(0.8f), 0, 4, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    } else {
        nameStr.append(sender.name)
    }

    // Level badge
    var lastLen = nameStr.length
    nameStr.append(" ").append(sender.level.toString())
    if (sender.is_senior_member == 1) nameStr.append("+")
    nameStr.setSpan(
        StringUtil.getLevelBadge(context, sender),
        lastLen + 1, nameStr.length,
        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
    )

    // Fan medal
    if (!TextUtils.isEmpty(sender.medal_name)) {
        lastLen = nameStr.length
        nameStr.append("  ").append(sender.medal_name).append("Lv").append(sender.medal_level.toString()).append(" ")
        nameStr.setSpan(
            RadiusBackgroundSpan(2,
                context.resources.getDimension(R.dimen.round_small).toInt(),
                Color.WHITE,
                Color.argb(140, 158, 186, 232)),
            lastLen + 1, nameStr.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        nameStr.setSpan(RelativeSizeSpan(0.8f), lastLen + 1, nameStr.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }

    view.text = nameStr
}
