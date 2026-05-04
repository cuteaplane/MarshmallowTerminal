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
import com.RobinNotBad.BiliClient.activity.live.LiveInfoActivity
import com.RobinNotBad.BiliClient.activity.article.OpusInfoActivity
import com.RobinNotBad.BiliClient.activity.user.info.UserInfoActivity
import com.RobinNotBad.BiliClient.activity.video.info.VideoInfoActivity
import com.RobinNotBad.BiliClient.api.LiveApi
import com.RobinNotBad.BiliClient.api.SearchApi
import com.RobinNotBad.BiliClient.compose.theme.BiliClientTheme
import com.RobinNotBad.BiliClient.compose.theme.readPlayerUiSettings
import com.RobinNotBad.BiliClient.model.ArticleCard
import com.RobinNotBad.BiliClient.model.LiveRoom
import com.RobinNotBad.BiliClient.model.UserInfo
import com.RobinNotBad.BiliClient.model.VideoCard
import com.RobinNotBad.BiliClient.util.CenterThreadPool
import com.RobinNotBad.BiliClient.util.GlideUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import org.json.JSONArray
import org.json.JSONObject

enum class SearchType(val apiType: String) {
    VIDEO("video"),
    ARTICLE("article"),
    USER("bili_user"),
    LIVE("live")
}

class ComposeSearchFragment : Fragment() {

    private val _videoCards = mutableStateListOf<VideoCard>()
    private val _articleCards = mutableStateListOf<ArticleCard>()
    private val _userList = mutableStateListOf<UserInfo>()
    private val _liveRooms = mutableStateListOf<LiveRoom>()
    private val _isRefreshing = mutableStateOf(false)
    private val _isEmpty = mutableStateOf(false)
    private val _hasError = mutableStateOf(false)

    private var keyword = ""
    private var page = 1
    private var bottom = false
    private var searchType = SearchType.VIDEO
    private var refreshable = false
    private var lastRefreshTimestamp = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        searchType = SearchType.valueOf(
            arguments?.getString("type") ?: "VIDEO"
        )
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
                    ComposeSearchScreen(
                        searchType = searchType,
                        videoCards = _videoCards,
                        articleCards = _articleCards,
                        userList = _userList,
                        liveRooms = _liveRooms,
                        isRefreshing = _isRefreshing.value,
                        isEmpty = _isEmpty.value,
                        hasError = _hasError.value,
                        onLoadMore = { continueLoading() }
                    )
                }
            }
        }
    }

    fun update(keyword: String) {
        this.keyword = keyword
        this.page = 1
        this.bottom = false
        this.refreshable = true
        _isEmpty.value = false
        _hasError.value = false
        when (searchType) {
            SearchType.VIDEO -> _videoCards.clear()
            SearchType.ARTICLE -> _articleCards.clear()
            SearchType.USER -> _userList.clear()
            SearchType.LIVE -> _liveRooms.clear()
        }
    }

    fun refresh() {
        if (!refreshable) return
        refreshable = false
        val now = System.currentTimeMillis()
        if (now - lastRefreshTimestamp < 500) return
        lastRefreshTimestamp = now
        _isRefreshing.value = true
        continueLoading()
    }

    private fun continueLoading() {
        val type = searchType
        CenterThreadPool.run {
            try {
                when (type) {
                    SearchType.VIDEO -> {
                        val result = SearchApi.search(keyword, page)
                        if (result != null) {
                            val list = ArrayList<VideoCard>()
                            SearchApi.getVideosFromSearchResult(result, list, page == 1)
                            activity?.runOnUiThread {
                                if (list.isEmpty()) bottom = true
                                else {
                                    _videoCards.addAll(list)
                                    page++
                                }
                                _isEmpty.value = _videoCards.isEmpty()
                                _isRefreshing.value = false
                            }
                        } else {
                            activity?.runOnUiThread {
                                bottom = true
                                _isEmpty.value = _videoCards.isEmpty()
                                _isRefreshing.value = false
                            }
                        }
                    }
                    SearchType.ARTICLE -> {
                        val result = SearchApi.searchType(keyword, page, "article")
                        if (result is JSONArray) {
                            val list = ArrayList<ArticleCard>()
                            SearchApi.getArticlesFromSearchResult(result, list)
                            activity?.runOnUiThread {
                                if (list.isEmpty()) bottom = true
                                else {
                                    _articleCards.addAll(list)
                                    page++
                                }
                                _isEmpty.value = _articleCards.isEmpty()
                                _isRefreshing.value = false
                            }
                        } else {
                            activity?.runOnUiThread {
                                bottom = true
                                _isEmpty.value = _articleCards.isEmpty()
                                _isRefreshing.value = false
                            }
                        }
                    }
                    SearchType.USER -> {
                        val result = SearchApi.searchType(keyword, page, "bili_user")
                        if (result is JSONArray) {
                            val list = mutableListOf<UserInfo>()
                            SearchApi.getUsersFromSearchResult(result, list)
                            activity?.runOnUiThread {
                                if (list.isEmpty()) bottom = true
                                else {
                                    _userList.addAll(list)
                                    page++
                                }
                                _isEmpty.value = _userList.isEmpty()
                                _isRefreshing.value = false
                            }
                        } else {
                            activity?.runOnUiThread {
                                bottom = true
                                _isEmpty.value = _userList.isEmpty()
                                _isRefreshing.value = false
                            }
                        }
                    }
                    SearchType.LIVE -> {
                        val result = SearchApi.searchType(keyword, page, "live")
                        val jsonArray = when (result) {
                            is JSONObject -> result.optJSONArray("live_room")
                            is JSONArray -> result
                            else -> null
                        }
                        if (jsonArray != null) {
                            val list = LiveApi.analyzeLiveRooms(jsonArray)
                            activity?.runOnUiThread {
                                if (list.isEmpty()) bottom = true
                                else {
                                    _liveRooms.addAll(list)
                                    page++
                                }
                                _isEmpty.value = _liveRooms.isEmpty()
                                _isRefreshing.value = false
                            }
                        } else {
                            activity?.runOnUiThread {
                                bottom = true
                                _isEmpty.value = _liveRooms.isEmpty()
                                _isRefreshing.value = false
                            }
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
        fun newInstance(type: String): ComposeSearchFragment {
            val f = ComposeSearchFragment()
            f.arguments = Bundle().apply { putString("type", type) }
            return f
        }
    }
}

@Composable
private fun ComposeSearchScreen(
    searchType: SearchType,
    videoCards: List<VideoCard>,
    articleCards: List<ArticleCard>,
    userList: List<UserInfo>,
    liveRooms: List<LiveRoom>,
    isRefreshing: Boolean,
    isEmpty: Boolean,
    hasError: Boolean,
    onLoadMore: () -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    // Detect scroll to bottom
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
            isRefreshing && getCount(searchType, videoCards, articleCards, userList, liveRooms) == 0 -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(36.dp))
                }
            }
            hasError && getCount(searchType, videoCards, articleCards, userList, liveRooms) == 0 -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("加载失败~", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 16.sp)
                    }
                }
            }
            isEmpty -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("暂无结果", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 14.sp)
                }
            }
            else -> {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    when (searchType) {
                        SearchType.VIDEO -> {
                            items(videoCards, key = { "v_${it.bvid ?: "av${it.aid}"}" }) { card ->
                                VideoSearchCard(card = card)
                            }
                        }
                        SearchType.ARTICLE -> {
                            items(articleCards, key = { "a_${it.id}" }) { card ->
                                ArticleSearchCard(card = card)
                            }
                        }
                        SearchType.USER -> {
                            items(userList, key = { "u_${it.mid}" }) { user ->
                                UserSearchCard(user = user)
                            }
                        }
                        SearchType.LIVE -> {
                            items(liveRooms, key = { "l_${it.roomid}" }) { room ->
                                LiveSearchCard(room = room)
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

private fun getCount(
    type: SearchType,
    videoCards: List<VideoCard>,
    articleCards: List<ArticleCard>,
    userList: List<UserInfo>,
    liveRooms: List<LiveRoom>
): Int = when (type) {
    SearchType.VIDEO -> videoCards.size
    SearchType.ARTICLE -> articleCards.size
    SearchType.USER -> userList.size
    SearchType.LIVE -> liveRooms.size
}

@Composable
private fun VideoSearchCard(card: VideoCard) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val intent = Intent(context, VideoInfoActivity::class.java).apply {
                    putExtra("aid", card.aid)
                    putExtra("bvid", card.bvid)
                    putExtra("type", "video")
                }
                context.startActivity(intent)
            },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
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
                                .placeholder(R.mipmap.placeholder)
                                .into(this)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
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
                    Icon(Icons.Filled.AccountCircle, null, Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Spacer(Modifier.width(4.dp))
                    Text(card.upName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 1,
                        modifier = Modifier.weight(1f))
                    Text(card.view,
                        style = MaterialTheme.typography.bodySmall,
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
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val intent = Intent(context, OpusInfoActivity::class.java).apply {
                    putExtra("id", card.id)
                }
                context.startActivity(intent)
            },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(72.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AndroidView(
                    factory = { ctx ->
                        ImageView(ctx).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            Glide.with(ctx)
                                .load(GlideUtil.url(card.cover))
                                .apply(RequestOptions.bitmapTransform(RoundedCorners(4)))
                                .placeholder(R.mipmap.placeholder)
                                .into(this)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(Modifier.weight(1f).padding(10.dp)) {
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccountCircle, null, Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Spacer(Modifier.width(4.dp))
                    Text(card.upName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f))
                    Text(card.view,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
private fun UserSearchCard(user: UserInfo) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val intent = Intent(context, UserInfoActivity::class.java).apply {
                    putExtra("mid", user.mid)
                }
                context.startActivity(intent)
            },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AndroidView(
                    factory = { ctx ->
                        ImageView(ctx).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            Glide.with(ctx).asDrawable()
                                .load(GlideUtil.url(user.avatar))
                                .apply(RequestOptions.circleCropTransform())
                                .placeholder(R.mipmap.akari)
                                .into(this)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = user.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "粉丝 ${formatCount(user.fans)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
            // Level tag
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            ) {
                Text(
                    text = "Lv${user.level}",
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun LiveSearchCard(room: LiveRoom) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val intent = Intent(context, LiveInfoActivity::class.java).apply {
                    putExtra("roomid", room.roomid)
                }
                context.startActivity(intent)
            },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AndroidView(
                    factory = { ctx ->
                        ImageView(ctx).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            val coverUrl = GlideUtil.url(
                                if (room.user_cover_flag == 1) room.user_cover else room.system_cover
                            )
                            Glide.with(ctx)
                                .load(coverUrl)
                                .apply(RequestOptions.bitmapTransform(RoundedCorners(4)))
                                .placeholder(R.mipmap.placeholder)
                                .into(this)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                // Online count badge
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
                    shape = RoundedCornerShape(4.dp),
                    color = ComposeColor(0xCC000000)
                ) {
                    Text(
                        text = formatCount(room.online) + "人在看",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 11.sp,
                        color = ComposeColor.White
                    )
                }
            }
            Column(Modifier.padding(10.dp)) {
                Text(
                    text = room.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccountCircle, null, Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Spacer(Modifier.width(4.dp))
                    Text(room.uname,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Spacer(Modifier.weight(1f))
                    Text("${room.area_name ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                }
            }
        }
    }
}

private fun formatCount(count: Int): String {
    return when {
        count >= 10000 -> "${count / 10000}.${(count % 10000) / 1000}万"
        else -> count.toString()
    }
}
