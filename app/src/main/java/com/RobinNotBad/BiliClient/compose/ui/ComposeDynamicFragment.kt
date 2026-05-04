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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import com.RobinNotBad.BiliClient.activity.dynamic.DynamicInfoActivity
import com.RobinNotBad.BiliClient.api.DynamicApi
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme
import com.RobinNotBad.BiliClient.compose.theme.readPlayerUiSettings
import com.RobinNotBad.BiliClient.model.Dynamic
import com.RobinNotBad.BiliClient.util.CenterThreadPool
import com.RobinNotBad.BiliClient.util.MsgUtil

class ComposeDynamicFragment : Fragment() {

    private val _dynamicList = mutableStateListOf<Dynamic>()
    private val _isRefreshing = mutableStateOf(true)
    private val _hasError = mutableStateOf(false)
    private val _bottom = mutableStateOf(false)

    private var offset = 0L
    private var type = "all"
    private var loaded = false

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
                    ComposeDynamicScreen(
                        dynamicList = _dynamicList,
                        isRefreshing = _isRefreshing.value,
                        hasError = _hasError.value,
                        bottom = _bottom.value,
                        onRefresh = { refresh() },
                        onRetry = { refresh() },
                        onLoadMore = { loadMore() }
                    )
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!loaded) {
            loaded = true
            refresh()
        }
    }

    fun refresh() {
        offset = 0
        _isRefreshing.value = true
        _hasError.value = false
        _bottom.value = false
        loadMore()
    }

    fun setType(type: String) {
        this.type = type
        refresh()
    }

    private fun loadMore() {
        CenterThreadPool.run {
            try {
                val list = ArrayList<Dynamic>()
                val nextOffset = DynamicApi.getDynamicList(list, offset, 0, type)
                offset = nextOffset
                val bottom = nextOffset == -1L
                activity?.runOnUiThread {
                    if (list.isEmpty()) {
                        _bottom.value = true
                    } else {
                        _dynamicList.addAll(list)
                    }
                    _isRefreshing.value = false
                }
            } catch (e: Exception) {
                activity?.runOnUiThread {
                    _isRefreshing.value = false
                    _hasError.value = true
                }
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(): ComposeDynamicFragment {
            return ComposeDynamicFragment()
        }
    }
}

@Composable
private fun ComposeDynamicScreen(
    dynamicList: List<Dynamic>,
    isRefreshing: Boolean,
    hasError: Boolean,
    bottom: Boolean,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val shouldLoadMore = remember {
        derivedStateOf {
            val lastItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastItem != null && lastItem.index >= listState.layoutInfo.totalItemsCount - 2
        }
    }
    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && !isRefreshing && !bottom) {
            onLoadMore()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            isRefreshing && dynamicList.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(36.dp))
                }
            }
            hasError && dynamicList.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("加载失败~", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("点击重试", color = MaterialTheme.colorScheme.primary, fontSize = 14.sp,
                            modifier = Modifier.clickable { onRetry() }.padding(12.dp))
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
                    items(dynamicList, key = { "dyn_${it.dynamicId}" }) { dyn ->
                        DynamicCard(dyn = dyn)
                    }
                    if (isRefreshing) {
                        item(key = "loading") {
                            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                            }
                        }
                    }
                    if (bottom && dynamicList.isNotEmpty()) {
                        item(key = "bottom") {
                            Text("没有更多了", Modifier.fillMaxWidth().padding(16.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DynamicCard(dyn: Dynamic) {
    val context = LocalContext.current
    val preview = buildString {
        if (!dyn.title.isNullOrEmpty()) append(dyn.title).append("\n")
        dyn.content?.let { append(it.toString()) }
    }.take(200) + if (previewStr(dyn).length > 200) "..." else ""

    Card(
        modifier = Modifier.fillMaxWidth().clickable {
            val intent = Intent(context, DynamicInfoActivity::class.java).apply {
                putExtra("id", dyn.dynamicId)
            }
            context.startActivity(intent)
        },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(text = preview, fontSize = 14.sp, maxLines = 5, overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(dyn.userInfo?.name ?: "", fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Spacer(Modifier.weight(1f))
                Text(dyn.pubTime ?: "", fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
            }
        }
    }
}

private fun previewStr(dyn: Dynamic): String = buildString {
    if (!dyn.title.isNullOrEmpty()) append(dyn.title).append("\n")
    dyn.content?.let { append(it.toString()) }
}
