package com.github.xingray.compose.audioplayer.core

/**
 * 跨平台音频播放器状态枚举（通用）
 */
enum class PlaybackState {
    IDLE,      // 初始状态/未加载音频
    LOADING,   // 加载中（仅网络音频）
    READY,     // 加载完成（已缓冲）但未播放（新增）
    PLAYING,   // 播放中
    PAUSED,    // 暂停
    STOPPED,   // 停止
    BUFFERING, // 正在下载缓存
    ERROR,      // 播放错误
    CLOSED,      // 播放错误
}