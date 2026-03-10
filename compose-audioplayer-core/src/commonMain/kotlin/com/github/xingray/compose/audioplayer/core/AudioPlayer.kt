package com.github.xingray.compose.audioplayer.core

import kotlinx.coroutines.CoroutineScope

/**
 * 跨平台音频播放器核心类（expect）
 * 注意：所有属性定义为 var（与 actual 的 mutableStateOf 兼容）
 */
expect class AudioPlayer(
    coroutineScope: CoroutineScope
) {
    // 可监听状态（Compose MutableState）- 定义为 var 以兼容 actual 的 mutableStateOf
    var playbackState: PlaybackState
        private set // 对外只读，内部可写
    var currentPlayTime: Long          // 当前进度（秒）
        private set
    var audioTotalDuration: Long       // 总时长（秒）
        private set
    var bufferProgress: Double         // 缓冲进度（0.0~1.0）
        private set
    var currentSource: String?         // 当前播放资源（本地路径/网络URL）
        private set
    var errorMessage: String?          // 错误信息
        private set

    // 核心操作方法
    fun loadAndPlay(localFilePath: String)
    fun loadAndPlayFromUrl(audioUrl: String)
    fun play()
    fun pause()
    fun stop()
    fun seekTo(seconds: Double)
    fun release()
}