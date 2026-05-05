package com.RobinNotBad.BiliClient.compose.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme
import com.RobinNotBad.BiliClient.compose.theme.readPlayerUiSettings

class ComposeListChooseFragment : Fragment() {

    private var title = "请选择"
    private var items = listOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            title = it.getString("title") ?: "请选择"
            items = it.getStringArrayList("items")?.toList() ?: listOf()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return ComposeView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            setContent {
                BiliClientTheme(uiSettings = readPlayerUiSettings()) {
                    ComposeListChooseScreen(
                        title = title,
                        items = items,
                        onBack = {
                            activity?.setResult(android.app.Activity.RESULT_CANCELED)
                            activity?.finish()
                        },
                        onSelect = { item ->
                            activity?.setResult(android.app.Activity.RESULT_OK, Intent().putExtra("item", item))
                            activity?.finish()
                        }
                    )
                }
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(title: String, items: ArrayList<String>) =
            ComposeListChooseFragment().apply {
                arguments = Bundle().apply {
                    putString("title", title)
                    putStringArrayList("items", items)
                }
            }
    }
}

@Composable
private fun ComposeListChooseScreen(
    title: String,
    items: List<String>,
    onBack: () -> Unit,
    onSelect: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        UnifiedTopBar(title = title, onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            itemsIndexed(items) { _, item ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSelect(item) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                ) {
                    Text(
                        text = item,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        color = Color(0xFFEBE0E2),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
