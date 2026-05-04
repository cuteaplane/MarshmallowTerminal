package com.RobinNotBad.BiliClient.compose.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import com.RobinNotBad.BiliClient.R
import com.RobinNotBad.BiliClient.activity.EmoteActivity
import com.RobinNotBad.BiliClient.api.EmoteApi
import com.RobinNotBad.BiliClient.api.ReplyApi
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme
import com.RobinNotBad.BiliClient.compose.theme.readPlayerUiSettings
import com.RobinNotBad.BiliClient.event.ReplyEvent
import com.RobinNotBad.BiliClient.model.Reply
import com.RobinNotBad.BiliClient.util.CenterThreadPool
import com.RobinNotBad.BiliClient.util.MsgUtil
import com.RobinNotBad.BiliClient.util.SharedPreferencesUtil
import org.greenrobot.eventbus.EventBus

/**
 * Compose 版写评论/回复页面，Material 3 暗色风格
 */
class ComposeWriteReplyFragment : Fragment() {

    private var oid = 0L; private var rpid = 0L; private var parent = 0L
    private var replyType = ReplyApi.REPLY_TYPE_VIDEO
    private var parentSender = ""; private var pos = -1
    private var sent = false
    private lateinit var emoteLauncher: ActivityResultLauncher<Intent>
    private var editText = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            oid = it.getLong("oid", 0); rpid = it.getLong("rpid", 0)
            parent = it.getLong("parent", 0); replyType = it.getInt("replyType", ReplyApi.REPLY_TYPE_VIDEO)
            parentSender = it.getString("parentSender") ?: ""; pos = it.getInt("pos", -1)
            editText = if (parentSender.isNotEmpty()) "回复 @$parentSender :" else ""
        }
        emoteLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == FragmentActivity.RESULT_OK) {
                result.data?.getStringExtra("text")?.let { editText += it }
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return ComposeView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            setContent {
                BiliClientTheme(uiSettings = readPlayerUiSettings()) {
                    ComposeWriteReplyScreen(
                        initialText = editText,
                        onBack = { activity?.finish() },
                        onEmote = { emoteLauncher.launch(Intent(activity, EmoteActivity::class.java).apply {
                            putExtra("from", EmoteApi.BUSINESS_REPLY)
                        })},
                        onSend = { text -> sendReply(text) }
                    )
                }
            }
        }
    }

    private fun sendReply(text: String) {
        if (SharedPreferencesUtil.getLong(SharedPreferencesUtil.mid, 0) == 0L) {
            MsgUtil.showMsg("还没有登录喵~"); activity?.finish(); return
        }
        if (!SharedPreferencesUtil.getBoolean(SharedPreferencesUtil.cookie_refresh, true)) {
            MsgUtil.showDialog("无法发送", "Cookie 已失效，需重新登录", -1); return
        }
        if (sent) { MsgUtil.showMsg("正在发送中"); return }
        sent = true
        CenterThreadPool.run {
            try {
                val result = ReplyApi.sendReply(oid, rpid, parent, text, replyType)
                val code = result.first; val reply = result.second
                if (code == 0) {
                    activity?.runOnUiThread { MsgUtil.showMsg("发送成功>w<") }
                    reply.forceDelete = true; reply.pubTime = "刚刚"
                    EventBus.getDefault().post(ReplyEvent(1, reply, pos, oid))
                    activity?.finish()
                } else {
                    val msg = when (code) {
                        -101 -> "没有登录or登录信息有误？"
                        -102 -> "账号被封禁！"
                        -509 -> "请求过于频繁！"
                        12015 -> "需要评论验证码...？"
                        12016 -> "包含敏感内容！"
                        12025 -> "字数过多啦QAQ"
                        12035 -> "被拉黑了..."
                        12051 -> "重复评论，请勿刷屏！"
                        else -> "评论发送失败：$code"
                    }
                    activity?.runOnUiThread { MsgUtil.showMsg(msg) }
                    sent = false
                }
            } catch (e: Exception) {
                activity?.runOnUiThread { MsgUtil.err(e) }; sent = false
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(oid: Long, rpid: Long, parent: Long, replyType: Int, parentSender: String, pos: Int) =
            ComposeWriteReplyFragment().apply {
                arguments = Bundle().apply {
                    putLong("oid", oid); putLong("rpid", rpid); putLong("parent", parent)
                    putInt("replyType", replyType); putString("parentSender", parentSender); putInt("pos", pos)
                }
            }
    }
}

@Composable
private fun ComposeWriteReplyScreen(
    initialText: String,
    onBack: () -> Unit,
    onEmote: () -> Unit,
    onSend: (String) -> Unit
) {
    val cardBg = Color(0xFF1E1E1E)
    val textColor = Color(0xFFEBE0E2)
    var text by remember { mutableStateOf(initialText) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth().background(Color(0xFF000000))
                .padding(start = 4.dp, end = 8.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回", tint = textColor)
            }
            Text("写评论", color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
        }
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp).clip(RoundedCornerShape(20.dp))
                .background(cardBg).padding(12.dp)
        ) {
            OutlinedTextField(
                value = text, onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth().height(200.dp),
                placeholder = { Text("输入评论内容...", color = textColor.copy(alpha = 0.3f), fontSize = 14.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = textColor, unfocusedTextColor = textColor,
                    focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = Color(0xFF00A0D8), unfocusedBorderColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onEmote, modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = textColor)
            ) { Text("表情", fontSize = 13.sp) }
            Button(
                onClick = { if (text.isNotBlank()) onSend(text) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A0D8))
            ) { Text("发送", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold) }
        }
    }
}
