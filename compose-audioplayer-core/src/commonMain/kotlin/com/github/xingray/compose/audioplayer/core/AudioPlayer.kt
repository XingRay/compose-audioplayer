package com.github.xingray.compose.audioplayer.core

/**
 * 跨平台音频播放器核心类（expect）
 * 注意：所有属性定义为 var（与 actual 的 mutableStateOf 兼容）
 */
expect class AudioPlayer() {
    // 可监听状态（Compose MutableState）- 定义为 var 以兼容 actual 的 mutableStateOf
    var playbackState: PlaybackState
        private set // 对外只读，内部可写
    var currentPlayTime: Double          // 当前进度（秒）
        private set
    var audioTotalDuration: Double?       // 总时长（秒）
        private set
    var bufferedTime: Double         // 缓冲时长（秒）
        private set
    var currentSource: String?         // 当前播放资源（本地路径/网络URL）
        private set

    // 音量 [0.0~1.0]
    var volume: Double
        private set

    // 左右声道平衡 [-1.0~1.0]  -1.0 全左声道 1.0 全右声道   0.0 平衡
    var balance: Double
        private set

    // 播放速率
    var playRate: Double
        private set

    // 是否自动播放
    var autoPlay: Boolean
        private set

    var errorCode: Int?                 // 错误码
        private set
    var errorMessage: String?          // 错误信息
        private set

    // 核心操作方法
    fun loadFile(localFilePath: String)
    fun loadUrl(audioUrl: String)

    fun setPlayerVolume(volume: Double)

    fun setPlayerBalance(balance: Double)

    fun setPlayerRate(rate: Double)

    fun setPlayerAutoPlay(autoPlay: Boolean)

    fun play()
    fun pause()
    fun stop()

    fun seekTo(second: Double)

    /**
     * progress: [0.0~1.0]
     */
    fun seekToProgress(progress: Double)
    fun release()
}