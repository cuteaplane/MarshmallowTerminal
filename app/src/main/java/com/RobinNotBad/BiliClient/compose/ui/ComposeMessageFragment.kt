package com.RobinNotBad.BiliClient.compose.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import com.RobinNotBad.BiliClient.activity.message.MessageSettingsActivity
import com.RobinNotBad.BiliClient.activity.message.NoticeActivity
import com.RobinNotBad.BiliClient.activity.message.PrivateMsgActivity
import com.RobinNotBad.BiliClient.api.MessageApi
import com.RobinNotBad.BiliClient.api.PrivateMsgApi
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme
import com.RobinNotBad.BiliClient.compose.theme.readPlayerUiSettings
import com.RobinNotBad.BiliClient.model.PrivateMsgSession
import com.RobinNotBad.BiliClient.model.UserInfo
import com.RobinNotBad.BiliClient.util.CenterThreadPool
import org.json.JSONObject
import java.util.*

class ComposeMessageFragment : Fragment() {

    private val _sessions = mutableStateListOf<Pair<PrivateMsgSession, UserInfo?>>()
    private val _stats = mutableStateOf<JSONObject?>(null)
    private val _isLoading = mutableStateOf(true)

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
                    ComposeMessageScreen(
                        sessions = _sessions,
                        stats = _stats.value,
                        isLoading = _isLoading.value
                    )
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadData()
    }

    private fun loadData() {
        _isLoading.value = true
        CenterThreadPool.run {
            try {
                val stats = MessageApi.getUnread()
                val sessionsList = PrivateMsgApi.getSessionsList(20)
                Collections.sort(sessionsList) { o1, o2 ->
                    if (o1.unread > 0 && o2.unread <= 0) -1
                    else if (o1.unread <= 0 && o2.unread > 0) 1
                    else 0
                }
                val uidList = sessionsList.map { it.talkerUid }
                val userMap = PrivateMsgApi.getUsersInfo(ArrayList(uidList))
                val sessionPairs = sessionsList.map { Pair(it, userMap[it.talkerUid]) }
                activity?.runOnUiThread {
                    _stats.value = stats
                    _sessions.clear()
                    _sessions.addAll(sessionPairs)
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                activity?.runOnUiThread {
                    _isLoading.value = false
                }
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(): ComposeMessageFragment {
            return ComposeMessageFragment()
        }
    }
}

@Composable
private fun ComposeMessageScreen(
    sessions: List<Pair<PrivateMsgSession, UserInfo?>>,
    stats: JSONObject?,
    isLoading: Boolean
) {
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.size(36.dp))
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // ===== Notice cards =====
                item(key = "notices") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val replyCount = stats?.optInt("reply", 0) ?: 0
                        val likeCount = stats?.optInt("like", 0) ?: 0
                        val atCount = stats?.optInt("at", 0) ?: 0

                        NoticeCard(
                            title = buildString {
                                append("回复我的")
                                if (replyCount > 0) append("($replyCount)")
                            },
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val intent = Intent(context, NoticeActivity::class.java).apply {
                                    putExtra("type", "reply")
                                }
                                context.startActivity(intent)
                            }
                        )
                        NoticeCard(
                            title = buildString {
                                append("收到的赞")
                                if (likeCount > 0) append("($likeCount)")
                            },
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val intent = Intent(context, NoticeActivity::class.java).apply {
                                    putExtra("type", "like")
                                }
                                context.startActivity(intent)
                            }
                        )
                    }
                }
                item(key = "notices2") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val atCount = stats?.optInt("at", 0) ?: 0
                        NoticeCard(
                            title = buildString {
                                append("@我")
                                if (atCount > 0) append("($atCount)")
                            },
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val intent = Intent(context, NoticeActivity::class.java).apply {
                                    putExtra("type", "at")
                                }
                                context.startActivity(intent)
                            }
                        )
                        NoticeCard(
                            title = "系统通知",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val intent = Intent(context, NoticeActivity::class.java).apply {
                                    putExtra("type", "system")
                                }
                                context.startActivity(intent)
                            }
                        )
                    }
                }

                // ===== Settings button =====
                item(key = "settings") {
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            context.startActivity(Intent(context, MessageSettingsActivity::class.java))
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text("消息设置", modifier = Modifier.padding(12.dp), fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                // ===== Session list =====
                items(sessions, key = { "s_${it.first.talkerUid}" }) { (session, user) ->
                    SessionCard(session = session, user = user)
                }
            }
        }
    }
}

@Composable
private fun NoticeCard(title: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Text(title, modifier = Modifier.padding(12.dp), fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun SessionCard(session: PrivateMsgSession, user: UserInfo?) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth().clickable {
            val intent = Intent(context, PrivateMsgActivity::class.java).apply {
                putExtra("talker_uid", session.talkerUid)
            }
            context.startActivity(intent)
        },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(user?.name ?: "用户${session.talkerUid}",
                    fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface)
                val lastMsg = session.content?.optString("content", "") ?: ""
                Text(lastMsg, fontSize = 12.sp, maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }
            if (session.unread > 0) {
                Surface(shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primary) {
                    Text("${session.unread}", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}
