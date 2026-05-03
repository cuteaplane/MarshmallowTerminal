package com.RobinNotBad.BiliClient.compose

/**
 * 所有设置项的 SharedPreferences key 常量统一管理
 * 迁移自 SharedPreferencesUtil 和各 Activity 中的硬编码字符串
 */
object SettingKeys {
    // === 播放器选择 ===
    const val PLAYER = "player"                     // "null" / "terminalPlayer" / "mtvPlayer" / "aliangPlayer"
    const val PLAY_QN = "play_qn"                   // 清晰度：16=360P, 64=720P, 80=1080P

    // === 内置播放器设置 (player_*) ===
    const val PLAYER_LONGCLICK = "player_longclick"
    const val PLAYER_DOUBLETAP_SEEK = "player_doubletap_seek"
    const val PLAYER_DOUBLETAP_SEEK_SECONDS = "player_doubletap_seek_seconds"
    const val PLAYER_LOOP = "player_loop"
    const val PLAYER_BACKGROUND = "player_background"
    const val PLAYER_AUTOLANDSCAPE = "player_autolandscape"
    const val PLAYER_FROM_LAST = "player_from_last"
    const val PLAYER_SHOW_ONLINE = "player_show_online"
    const val PLAYER_AUDIO_ONLY = "player_audio_only"
    const val PLAYER_SCALE = "player_scale"
    const val PLAYER_DOUBLEMOVE = "player_doublemove"
    const val PLAYER_DISPLAY = "player_display"                 // false=TextureView, true=SurfaceView
    const val PLAYER_CODEC = "player_codec"                     // true=硬件解码, false=软件解码
    const val PLAYER_AUDIO = "player_audio"                     // false=OpenSles, true=AudioTrack
    const val PLAYER_HIGH_ENERGY = "player_high_energy"
    const val PLAYER_DANMAKU_ALLOWOVERLAP = "player_danmaku_allowoverlap"
    const val PLAYER_DANMAKU_MERGEDUPLICATE = "player_danmaku_mergeduplicate"
    const val PLAYER_DANMAKU_FORCE_R2L = "player_danmaku_forceR2L"
    const val PLAYER_DANMAKU_SHOWSENDER = "player_danmaku_showsender"
    const val PLAYER_DANMAKU_MAXLINE = "player_danmaku_maxline"
    const val PLAYER_DANMAKU_SIZE = "player_danmaku_size"
    const val PLAYER_DANMAKU_TRANSPARENCY = "player_danmaku_transparency"
    const val PLAYER_DANMAKU_SPEED = "player_danmaku_speed"
    const val PLAYER_SUBTITLE_AUTOSHOW = "player_subtitle_autoshow"
    const val PLAYER_SUBTITLE_AI_ALLOWED = "player_subtitle_ai_allowed"
    const val PLAYER_SUBTITLE_DELTA = "player_subtitle_delta"
    const val PLAYER_UI_SHOW_ROTATE_BTN = "player_ui_showRotateBtn"
    const val PLAYER_UI_SHOW_DANMAKU_BTN = "player_ui_showDanmakuBtn"
    const val PLAYER_UI_SHOW_QUALITY_BTN = "player_ui_showQualityBtn"
    const val PLAYER_UI_SHOW_PAGE_BTN = "player_ui_showPageBtn"
    const val PLAYER_INTERACTION_CHOICE_SIZE = "player_interaction_choice_size"

    // === 用户 ===
    const val MID = "mid"
    const val COOKIES = "cookies"
    const val CSRF = "csrf"
    const val ACCESS_KEY = "access_key"
    const val REFRESH_TOKEN = "refresh_token"

    // === 通用功能 ===
    const val COPY_ENABLE = "copy_enable"
    const val CREATIVE_ENABLE = "creative_enable"
    const val SEARCH_SUGGESTIONS_ENABLE = "search_suggestions_enable"
    const val LINK_ENABLE = "link_enable"
    const val ASYNC_INFLATE_ENABLE = "async_inflate_enable"
    const val LOAD_TRANSITION = "load_transition"
    const val SNACKBAR_ENABLE = "snackbar_enable"
    const val STRICT_URL_MATCH = "strict_url_match"

    // === 显示 ===
    const val NO_VIP_COLOR = "no_vip_color"
    const val NO_MEDAL = "no_medal"
    const val REPLY_MARQUEE_NAME = "reply_marquee_name"
    const val MARQUEE_ENABLE = "marquee_enable"

    // === 弹幕 ===
    const val NEW_DANMAKU_API = "new_danmaku_api"

    // === 动态/消息/更新 ===
    const val DYNAMIC_UPDATE_CHECK_ENABLE = "dynamic_update_check_enable"
    const val DYNAMIC_UPDATE_NUM = "dynamic_update_num"
    const val MESSAGE_UPDATE_CHECK_ENABLE = "message_update_check_enable"
    const val MESSAGE_UPDATE_NUM = "message_update_num"
    const val PRIVATE_MSG_UNREAD_BADGE_ENABLE = "private_msg_unread_badge_enable"
    const val PRIVATE_MSG_AUTO_READ_ENABLE = "private_msg_auto_read_enable"
    const val RECENT_UP_DISPLAY_ENABLE = "recent_up_display_enable"

    // === 其他 ===
    const val FOLLOW_GROUP_MODE = "follow_group_mode"
    const val NIGHT_REMINDER_ENABLE = "night_reminder_enable"
    const val SEARCH_DEFAULT_CONTENT_ENABLE = "search_default_content_enable"
    const val PLAYER_MEDIA_SESSION_ENABLE = "player_media_session_enable"
    const val DEVELOPER = "developer"
    const val MENU_SORT = "menu_sort"
    const val RCMD_API_NEW_PARAM = "rcmd_api_new_param"
    const val BACK_DISABLE = "back_disable"
    const val SAVE_BAN_GALLERY = "save_ban_gallery"
    const val IMAGE_REQUEST_JPG = "image_request_jpg"
    const val IMAGE_NO_LOAD_ONSCROLL = "image_no_load_onscroll"
    const val SETUP = "setup"
    const val LAST_VERSION = "last_version"

    // === 菜单可见性 ===
    const val MENU_POPULAR = "menu_popular"
    const val MENU_LIVE = "menu_live"
    const val MENU_PRECIOUS = "menu_precious"
    const val MENU_RANKING = "menu_ranking"
    const val MENU_TIMELINE = "menu_timeline"

    // === 详情页设置 ===
    const val FAV_SINGLE = "fav_single"
    const val FAV_NOTICE = "fav_notice"
    const val COVER_PLAY_ENABLE = "cover_play_enable"
    const val TAGS_ENABLE = "tags_enable"
    const val RELATED_ENABLE = "related_enable"
    const val LIVE_BY_GUEST = "live_by_guest"
    const val LIKE_ONE_TRIPLE = "like_one_triple"

    // === 实验室 ===
    const val DEV_DOWNLOAD_OLD = "dev_download_old"
    const val SAVE_PATH_VIDEO = "save_path_video"
    const val SAVE_PATH_PICTURES = "save_path_pictures"
    const val UI_SPLASHTEXT = "ui_splashtext"
    const val DEV_PLAYER_ROTATE_SOFTWARE = "dev_player_rotate_software"
    const val PLAYER_SHOW_VIEWPOINTS = "player_show_viewpoints"
    const val PLAYER_INTERACTION_DEBUG = "player_interaction_debug"
    const val DEV_LOGV = "dev_logv"
    const val DEV_LOGD = "dev_logd"
    const val DEV_LOGI = "dev_logi"
    const val DEV_JSONERR_DETAILED = "dev_jsonerr_detailed"
    const val DEV_RECYCLERERR_DETAILED = "dev_recyclererr_detailed"

    // === UI 缩放 ===
    const val DPI = "dpi"
    const val PADDING_H_PERCENT = "paddingH_percent"
    const val PADDING_V_PERCENT = "paddingV_percent"
    const val DENSITY = "density"
    const val PLAYER_UI_ROUND = "player_ui_round"
    const val UI_ROTATORY_ENABLE = "ui_rotatory_enable"
    const val UI_ROTATORY_RECYCLER = "ui_rotatory_recycler"
    const val UI_ROTATORY_SCROLL = "ui_rotatory_scroll"

    // === 收藏/历史 ===
    const val COVER_PLAY_ENABLED = "cover_play_enabled"
    const val SEARCH_HISTORY = "search_history"
    const val TUTORIAL_VERSION = "tutorial_version"

    // === 新 UI 功能开关 ===
    const val NEW_UI_ENABLE = "new_ui_enable"
}
