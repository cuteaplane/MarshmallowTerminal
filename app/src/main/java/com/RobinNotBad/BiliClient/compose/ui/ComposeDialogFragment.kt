package com.RobinNotBad.BiliClient.compose.ui

import android.os.Bundle
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme
import com.RobinNotBad.BiliClient.compose.theme.readPlayerUiSettings
import kotlinx.coroutines.delay

class ComposeDialogFragment : Fragment() {

    private var title = ""
    private var content = ""
    private var waitTime = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            title = it.getString("title") ?: ""
            content = it.getString("content") ?: ""
            waitTime = it.getInt("wait_time", -1)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return ComposeView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            setContent {
                BiliClientTheme(uiSettings = readPlayerUiSettings()) {
                    ComposeDialogScreen(
                        title = title,
                        content = content,
                        waitTime = waitTime,
                        onClose = { activity?.finish() }
                    )
                }
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(title: String, content: String, waitTime: Int) =
            ComposeDialogFragment().apply {
                arguments = Bundle().apply {
                    putString("title", title)
                    putString("content", content)
                    putInt("wait_time", waitTime)
                }
            }
    }
}

@Composable
private fun ComposeDialogScreen(
    title: String,
    content: String,
    waitTime: Int,
    onClose: () -> Unit
) {
    var remaining by remember { mutableIntStateOf(waitTime) }
    val enabled = remaining <= 0

    LaunchedEffect(remaining) {
        if (remaining > 0) {
            delay(1000)
            remaining--
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(title, color = Color(0xFFEBE0E2), fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                Text(content, color = Color(0xFFEBE0E2).copy(alpha = 0.7f),
                    fontSize = 13.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onClose,
                    enabled = enabled,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00A0D8),
                        disabledContainerColor = Color(0xFF555555)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (remaining > 0) "知道了(${remaining}s)" else "知道了",
                        color = if (enabled) Color.White else Color.White.copy(alpha = 0.5f),
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
