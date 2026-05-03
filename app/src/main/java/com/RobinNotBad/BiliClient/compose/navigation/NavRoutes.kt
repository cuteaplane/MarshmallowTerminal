package com.RobinNotBad.BiliClient.compose.navigation

/**
 * Compose Navigation 路由定义
 * 逐步替换旧的 Intent-based 跳转
 */
object NavRoutes {
    const val SETTINGS = "settings"
    const val SETTINGS_PLAYER = "settings_player"
    const val VIDEO_DETAIL = "video_detail/{aid}"
    const val USER_INFO = "user_info/{mid}"
    const val SEARCH = "search"
    const val DYNAMIC = "dynamic"
}
