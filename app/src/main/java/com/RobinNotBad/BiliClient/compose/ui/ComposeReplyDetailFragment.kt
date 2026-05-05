package com.RobinNotBad.BiliClient.compose.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.ImageView
import android.widget.TextClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import com.RobinNotBad.BiliClient.R
import com.RobinNotBad.BiliClient.activity.ImageViewerActivity
import com.RobinNotBad.BiliClient.activity.reply.WriteReplyActivity
import com.RobinNotBad.BiliClient.activity.user.info.UserInfoActivity
import com.RobinNotBad.BiliClient.api.ReplyApi
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme
import com.RobinNotBad.BiliClient.compose.theme.readPlayerUiSettings
import com.RobinNotBad.BiliClient.event.ReplyEvent
import com.RobinNotBad.BiliClient.model.Reply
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

class ComposeReplyDetailFragment : Fragment() {

    private val _rootReply = mutableStateOf<Reply?>(null)
    private val _childReplies = mutableStateListOf<Reply>()
    private val _isLoading = mutableStateOf(true)
    private var oid = 0L
    private var rpid = 0L
    private var upMid = -1L
    private var isManager = false
    private var replyType = ReplyApi.REPLY_TYPE_VIDEO
    private var sort = 0
    private var page = 1
    private var bottom = false

    // 缓存 API 结果供 EventBus 使用
    val replyList = mutableListOf<Reply>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            oid = it.getLong("oid", 0)
            rpid = it.getLong("rpid", 0)
            upMid = it.getLong("up_mid", -1)
            isManager = it.getBoolean("is_manager", false)
            replyType = it.getInt("type", ReplyApi.REPLY_TYPE_VIDEO)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return ComposeView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            setContent {
                BiliClientTheme(uiSettings = readPlayerUiSettings()) {
                    ComposeReplyDetailScreen(
                        rootReply = _rootReply.value,
                        childReplies = _childReplies,
                        isLoading = _isLoading.value,
                        oid = oid,
                        upMid = upMid,
                        isManager = isManager,
                        replyType = replyType,
                        sort = sort,
                        onBack = { activity?.finish() },
                        onSortToggle = { sort = if (sort == 0) 1 else 0; refresh() },
                        onLoadMore = { continueLoading() }
                    )
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadRootReply()
    }

    override fun onStart() { super.onStart(); EventBus.getDefault().register(this) }
    override fun onStop() { super.onStop(); EventBus.getDefault().unregister(this) }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onReplyEvent(event: ReplyEvent) {
        if (event.oid != oid) return
        _childReplies.add(1, event.message!!)
    }

    private fun loadRootReply() {
        _isLoading.value = true
        CenterThreadPool.run {
            try {
                val root = ReplyApi.getRootReply(
                    com.RobinNotBad.BiliClient.model.ContentType.getContentType(replyType), oid, rpid
                ).getOrThrow()
                activity?.runOnUiThread {
                    _rootReply.value = root
                    replyList.clear()
                    replyList.add(root)
                    continueLoading()
                }
            } catch (e: Exception) {
                activity?.runOnUiThread { _isLoading.value = false }
            }
        }
    }

    private fun refresh() {
        page = 1
        bottom = false
        _childReplies.clear()
        _isLoading.value = true
        loadRootReply()
    }

    private fun continueLoading() {
        CenterThreadPool.run {
            try {
                val list = ArrayList<Reply>()
                val result = ReplyApi.getReplies(oid, rpid, page,
                    com.RobinNotBad.BiliClient.model.ContentType.getContentType(replyType), sort, list)
                activity?.runOnUiThread {
                    if (result != -1) {
                        _childReplies.addAll(list)
                        replyList.addAll(list)
                        page++
                        if (result == 1) bottom = true
                    }
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                activity?.runOnUiThread { _isLoading.value = false }
            }
        }
    }

    companion object {
        @JvmStatic fun newInstance(oid: Long, rpid: Long, type: Int, upMid: Long, isManager: Boolean) =
            ComposeReplyDetailFragment().apply {
                arguments = Bundle().apply {
                    putLong("oid", oid)
                    putLong("rpid", rpid)
                    putInt("type", type)
                    putLong("up_mid", upMid)
                    putBoolean("is_manager", isManager)
                }
            }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComposeReplyDetailScreen(
    rootReply: Reply?,
    childReplies: List<Reply>,
    isLoading: Boolean,
    oid: Long,
    upMid: Long,
    isManager: Boolean,
    replyType: Int,
    sort: Int,
    onBack: () -> Unit,
    onSortToggle: () -> Unit,
    onLoadMore: () -> Unit
) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize()) {
        // 统一顶栏：纯黑 #000000 + 白字 + TextClock
        Row(
            modifier = Modifier.fillMaxWidth().background(Color(0xFF000000))
                .padding(start = 4.dp, end = 8.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回", tint = Color(0xFFEBE0E2))
            }
            Text("评论详情", color = Color(0xFFEBE0E2), fontSize = 14.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            AndroidView(factory = { ctx ->
                TextClock(ctx).apply {
                    format24Hour = "HH:mm"; textSize = 12f
                    setTextColor(0xFFEBE0E2.toInt()); paint.isFakeBoldText = true
                }
            }, modifier = Modifier.wrapContentWidth())
        }
        // 排序切换
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onSortToggle) {
                Text(if (sort == 0) "按时间排序" else "按点赞排序", color = Color(0xFF00A0D8), fontSize = 12.sp)
            }
        }
        if (isLoading && rootReply == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rootReply?.let { root ->
                    item(key = "root") {
                        M3ReplyCard(
                            reply = root, oid = oid, upMid = upMid,
                            isManager = isManager, replyType = replyType, isRoot = true
                        )
                    }
                }

                if (childReplies.isNotEmpty()) {
                    item(key = "header") {
                        Text(
                            "共 ${childReplies.size} 条回复",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }

                items(childReplies, key = { "c_${it.rpid}" }) { reply ->
                    M3ReplyCard(
                        reply = reply, oid = oid, upMid = upMid,
                        isManager = isManager, replyType = replyType, isRoot = false
                    )
                }

                if (isLoading) {
                    item(key = "loading") {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun M3ReplyCard(
    reply: Reply,
    oid: Long,
    upMid: Long,
    isManager: Boolean,
    replyType: Int,
    isRoot: Boolean
) {
    val context = LocalContext.current
    var liked by remember { mutableStateOf(reply.liked) }
    var likeCount by remember { mutableStateOf(reply.likeCount) }
    var deleted by remember { mutableStateOf(false) }

    if (deleted) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isRoot) MaterialTheme.colorScheme.surfaceVariant
            else MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar
                Surface(
                    modifier = Modifier.size(32.dp).clickable {
                        context.startActivity(Intent(context, UserInfoActivity::class.java).apply {
                            putExtra("mid", reply.sender.mid)
                        })
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    AndroidView(factory = { ctx ->
                        ImageView(ctx).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            Glide.with(ctx).asDrawable()
                                .load(GlideUtil.url(reply.sender.avatar))
                                .apply(RequestOptions.circleCropTransform())
                                .placeholder(R.mipmap.akari)
                                .diskCacheStrategy(DiskCacheStrategy.NONE)
                                .into(this)
                        }
                    }, modifier = Modifier.fillMaxSize())
                }
                Spacer(Modifier.width(8.dp))

                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (reply.sender.mid == upMid) {
                            Surface(shape = RoundedCornerShape(4.dp), color = Color(0xFFCF4B5F)) {
                                Text("UP", Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            reply.sender.name ?: "",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                    Text(
                        reply.pubTime ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }

                // Level badge
                Surface(shape = RoundedCornerShape(4.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)) {
                    Text("Lv${reply.sender.level}",
                        Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(Modifier.height(8.dp))
            Text((reply.message ?: "").toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface)

            // Images
            if (reply.pictureList != null && reply.pictureList.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        context.startActivity(Intent(context, ImageViewerActivity::class.java).apply {
                            putExtra("imageList", ArrayList(reply.pictureList))
                        })
                    },
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Box {
                        AndroidView(factory = { ctx ->
                            ImageView(ctx).apply {
                                scaleType = ImageView.ScaleType.CENTER_CROP
                                Glide.with(ctx).asDrawable()
                                    .load(GlideUtil.url(reply.pictureList[0]))
                                    .placeholder(R.mipmap.placeholder)
                                    .format(DecodeFormat.PREFER_RGB_565)
                                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                                    .into(this)
                            }
                        }, modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp))
                        Surface(
                            Modifier.align(Alignment.BottomEnd).padding(4.dp),
                            shape = RoundedCornerShape(4.dp), color = Color(0x99000000)
                        ) {
                            Text("${reply.pictureList.size}张", Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Actions row
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Like
                Row(modifier = Modifier.clickable {
                    val mid = SharedPreferencesUtil.getLong(SharedPreferencesUtil.mid, 0)
                    if (mid == 0L) { MsgUtil.showMsg("还没有登录喵~"); return@clickable }
                    CenterThreadPool.run {
                        try {
                            val action = !liked
                            if (ReplyApi.likeReply(oid, reply.rpid, action) == 0) {
                                liked = action
                                likeCount = if (action) likeCount + 1 else likeCount - 1
                            }
                        } catch (_: Exception) {}
                    }
                }.padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(if (liked) R.drawable.icon_reply_like1 else R.drawable.icon_reply_like0),
                        null, Modifier.size(18.dp),
                        tint = if (liked) Color(0xFFFE679A) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Spacer(Modifier.width(4.dp))
                    Text(StringUtil.toWan(likeCount.toLong()),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (liked) Color(0xFFFE679A) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }

                // Delete
                if (isManager || reply.sender.mid == SharedPreferencesUtil.getLong("mid", 0)) {
                    var clickCount by remember { mutableIntStateOf(0) }
                    Row(modifier = Modifier.clickable {
                        clickCount++
                        if (clickCount >= 2) {
                            CenterThreadPool.run {
                                try {
                                    if (ReplyApi.deleteReply(oid, reply.rpid, replyType) == 0) {
                                        deleted = true; MsgUtil.showMsg("删除成功~")
                                    }
                                } catch (_: Exception) {}
                            }
                        } else MsgUtil.showMsg("再次点击删除")
                    }.padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.icon_delete), null, Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }

                Spacer(Modifier.weight(1f))

                // Reply
                TextButton(onClick = {
                    context.startActivity(Intent(context, WriteReplyActivity::class.java).apply {
                        putExtra("oid", oid); putExtra("rpid", reply.rpid)
                        putExtra("parent", reply.rpid); putExtra("replyType", replyType)
                        putExtra("parentSender", reply.sender.name ?: "")
                    })
                }) {
                    Icon(painterResource(R.drawable.icon_reply_btn), null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("回复", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
