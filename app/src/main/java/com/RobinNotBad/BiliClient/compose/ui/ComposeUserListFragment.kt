package com.RobinNotBad.BiliClient.compose.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import com.RobinNotBad.BiliClient.R
import com.RobinNotBad.BiliClient.activity.article.OpusInfoActivity
import com.RobinNotBad.BiliClient.activity.dynamic.DynamicInfoActivity
import com.RobinNotBad.BiliClient.activity.video.info.VideoInfoActivity
import com.RobinNotBad.BiliClient.api.DynamicApi
import com.RobinNotBad.BiliClient.api.UserInfoApi
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme
import com.RobinNotBad.BiliClient.compose.theme.readPlayerUiSettings
import com.RobinNotBad.BiliClient.model.ArticleCard
import com.RobinNotBad.BiliClient.model.Dynamic
import com.RobinNotBad.BiliClient.model.VideoCard
import com.RobinNotBad.BiliClient.util.CenterThreadPool
import com.RobinNotBad.BiliClient.util.GlideUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions

enum class UserListType { VIDEO, DYNAMIC, ARTICLE }

class ComposeUserListFragment : Fragment() {

    private val _videoCards = mutableStateListOf<VideoCard>()
    private val _dynamicList = mutableStateListOf<Dynamic>()
    private val _articleCards = mutableStateListOf<ArticleCard>()
    private val _isRefreshing = mutableStateOf(true)
    private val _isEmpty = mutableStateOf(false)
    private val _hasError = mutableStateOf(false)

    private var mid = 0L
    private var page = 1
    private var offset = 0L
    private var bottom = false
    private var listType = UserListType.VIDEO
    private var loaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        listType = UserListType.valueOf(
            arguments?.getString("type") ?: "VIDEO"
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mid = arguments?.getLong("mid") ?: 0L
        val uiSettings = readPlayerUiSettings()
        return ComposeView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setContent {
                BiliClientTheme(uiSettings = uiSettings) {
                    ComposeUserListScreen(
                        listType = listType,
                        videoCards = _videoCards,
                        dynamicList = _dynamicList,
                        articleCards = _articleCards,
                        isRefreshing = _isRefreshing.value,
                        isEmpty = _isEmpty.value,
                        hasError = _hasError.value,
                        onRefresh = { loadFirst() },
                        onLoadMore = { continueLoading() }
                    )
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!loaded) {
            loaded = true
            loadFirst()
        }
    }

    private fun loadFirst() {
        _isRefreshing.value = true
        _hasError.value = false
        page = 1
        offset = 0
        bottom = false
        continueLoading()
    }

    private fun continueLoading() {
        val type = listType
        CenterThreadPool.run {
            try {
                when (type) {
                    UserListType.VIDEO -> {
                        val list = ArrayList<VideoCard>()
                        val result = UserInfoApi.getUserVideos(mid, page, "", list)
                        activity?.runOnUiThread {
                            if (result == 1) bottom = true
                            if (list.isEmpty() && page == 1) {
                                _isEmpty.value = true
                            } else {
                                _videoCards.addAll(list)
                                page++
                            }
                            _isRefreshing.value = false
                        }
                    }
                    UserListType.DYNAMIC -> {
                        val list = ArrayList<Dynamic>()
                        val nextOffset = DynamicApi.getDynamicList(list, offset, mid, null)
                        activity?.runOnUiThread {
                            if (nextOffset == -1L) bottom = true
                            else offset = nextOffset
                            if (list.isEmpty() && _dynamicList.isEmpty()) {
                                _isEmpty.value = true
                            } else {
                                _dynamicList.addAll(list)
                            }
                            _isRefreshing.value = false
                        }
                    }
                    UserListType.ARTICLE -> {
                        val list = ArrayList<ArticleCard>()
                        val result = UserInfoApi.getUserArticles(mid, page, list)
                        activity?.runOnUiThread {
                            if (result == 1) bottom = true
                            if (list.isEmpty() && page == 1) {
                                _isEmpty.value = true
                            } else {
                                _articleCards.addAll(list)
                                page++
                            }
                            _isRefreshing.value = false
                        }
                    }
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
        fun newInstance(mid: Long, type: String): ComposeUserListFragment {
            val f = ComposeUserListFragment()
            f.arguments = Bundle().apply {
                putLong("mid", mid)
                putString("type", type)
            }
            return f
        }
    }
}

@Composable
private fun ComposeUserListScreen(
    listType: UserListType,
    videoCards: List<VideoCard>,
    dynamicList: List<Dynamic>,
    articleCards: List<ArticleCard>,
    isRefreshing: Boolean,
    isEmpty: Boolean,
    hasError: Boolean,
    onRefresh: () -> Unit,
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
        if (shouldLoadMore.value && !isRefreshing) {
            onLoadMore()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            isRefreshing && getListCount(listType, videoCards, dynamicList, articleCards) == 0 -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(36.dp))
                }
            }
            hasError && getListCount(listType, videoCards, dynamicList, articleCards) == 0 -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("加载失败~", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("点击重试", color = MaterialTheme.colorScheme.primary, fontSize = 14.sp,
                            modifier = Modifier.clickable(onClick = onRefresh).padding(12.dp))
                    }
                }
            }
            isEmpty -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("暂无内容", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 14.sp)
                }
            }
            else -> {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    when (listType) {
                        UserListType.VIDEO -> {
                            items(videoCards, key = { "v_${it.bvid ?: "av${it.aid}"}" }) { card ->
                                VideoSearchCard(card = card)
                            }
                        }
                        UserListType.DYNAMIC -> {
                            items(dynamicList, key = { "d_${it.dynamicId}" }) { dyn ->
                                DynamicCard(dyn = dyn)
                            }
                        }
                        UserListType.ARTICLE -> {
                            items(articleCards, key = { "a_${it.id}" }) { card ->
                                ArticleSearchCard(card = card)
                            }
                        }
                    }
                    if (isRefreshing) {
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
}

private fun getListCount(
    type: UserListType,
    videoCards: List<VideoCard>,
    dynamicList: List<Dynamic>,
    articleCards: List<ArticleCard>
): Int = when (type) {
    UserListType.VIDEO -> videoCards.size
    UserListType.DYNAMIC -> dynamicList.size
    UserListType.ARTICLE -> articleCards.size
}

@Composable
private fun VideoSearchCard(card: VideoCard) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth().clickable {
            val intent = Intent(context, VideoInfoActivity::class.java).apply {
                putExtra("aid", card.aid); putExtra("bvid", card.bvid); putExtra("type", "video")
            }
            context.startActivity(intent)
        },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Box(Modifier.fillMaxWidth().height(180.dp)
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)) {
                AndroidView(factory = { ctx ->
                    ImageView(ctx).apply {
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        Glide.with(ctx).load(GlideUtil.url(card.cover))
                            .apply(RequestOptions.bitmapTransform(RoundedCorners(4)))
                            .placeholder(R.mipmap.placeholder).into(this)
                    }
                }, modifier = Modifier.fillMaxSize())
            }
            Column(Modifier.padding(10.dp)) {
                Text(card.title, style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccountCircle, null, Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Spacer(Modifier.width(4.dp))
                    Text(card.upName, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f))
                    Text(card.view, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
private fun ArticleSearchCard(card: ArticleCard) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth().clickable {
            val intent = Intent(context, OpusInfoActivity::class.java).apply { putExtra("id", card.id) }
            context.startActivity(intent)
        },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row {
            Box(Modifier.width(120.dp).height(72.dp)
                .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)) {
                AndroidView(factory = { ctx ->
                    ImageView(ctx).apply {
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        Glide.with(ctx).load(GlideUtil.url(card.cover))
                            .apply(RequestOptions.bitmapTransform(RoundedCorners(4)))
                            .placeholder(R.mipmap.placeholder).into(this)
                    }
                }, modifier = Modifier.fillMaxSize())
            }
            Column(Modifier.weight(1f).padding(10.dp)) {
                Text(card.title, style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccountCircle, null, Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Spacer(Modifier.width(4.dp))
                    Text(card.upName, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f))
                    Text(card.view, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
private fun DynamicCard(dyn: Dynamic) {
    val context = LocalContext.current
    val preview = if (dyn.content != null && dyn.content.length > 80) dyn.content.subSequence(0, 80).toString() + "..." 
        else dyn.content?.toString() ?: ""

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
            Text(preview, fontSize = 14.sp, maxLines = 4, overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(24.dp).clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)) {
                    AndroidView(factory = { ctx ->
                        ImageView(ctx).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            val avatarUrl = dyn.userInfo?.avatar ?: ""
                            Glide.with(ctx).asDrawable().load(GlideUtil.url(avatarUrl))
                                .apply(RequestOptions.circleCropTransform())
                                .placeholder(R.mipmap.akari).into(this)
                        }
                    }, modifier = Modifier.fillMaxSize())
                }
                Spacer(Modifier.width(8.dp))
                Text(dyn.userInfo?.name ?: "", fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Spacer(Modifier.weight(1f))
                Text(dyn.pubTime ?: "", fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
            }
        }
    }
}
