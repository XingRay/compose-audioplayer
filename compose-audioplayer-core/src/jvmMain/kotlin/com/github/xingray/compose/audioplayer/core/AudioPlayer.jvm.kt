package com.github.xingray.compose.audioplayer.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import javafx.application.Platform
import javafx.scene.media.Media
import javafx.scene.media.MediaPlayer
import javafx.util.Duration
import java.io.File
import java.net.URI
import java.net.URISyntaxException

/**
 * JVM（桌面端）音频播放器实现（actual）
 * 基于 JavaFX MediaPlayer 实现
 */
actual class AudioPlayer actual constructor() {

    actual var playbackState by mutableStateOf(PlaybackState.IDLE)
        private set

    actual var currentPlayTime by mutableStateOf(0.0)
        private set

    actual var audioTotalDuration by mutableStateOf<Double?>(null)
        private set

    actual var bufferedTime by mutableStateOf(0.0)
        private set

    actual var currentSource by mutableStateOf<String?>(null)
        private set

    // 音量 [0.0~1.0]
    actual var volume by mutableStateOf(1.0)
        private set

    // 左右声道平衡
    actual var balance by mutableStateOf(0.0)
        private set

    // 播放速率
    actual var playRate by mutableStateOf(1.0)
        private set

    // 是否自动播放
    actual var autoPlay by mutableStateOf(false)
        private set

    actual var errorCode by mutableStateOf<Int?>(null)
        private set
    actual var errorMessage by mutableStateOf<String?>(null)
        private set

    // ======================== 内部核心变量 ========================
    private var mediaPlayer: MediaPlayer? = null

    init {
        // 初始化 JavaFX 运行时
        Platform.startup { }
    }

    // ======================== 核心操作方法实现 ========================
    actual fun loadFile(localFilePath: String) {
        val audioFile = File(localFilePath)
        if (!audioFile.exists()) {
            errorMessage = "本地文件不存在：$localFilePath"
            errorCode = -1
            playbackState = PlaybackState.ERROR
            return
        }
        loadMedia(audioFile.toURI().toString(), isLocalFile = true)
    }

    actual fun loadUrl(audioUrl: String) {
        // 校验 URL 格式
        try {
            URI(audioUrl)
        } catch (e: URISyntaxException) {
            errorMessage = "无效的URL格式：${e.message}"
            errorCode = -2
            playbackState = PlaybackState.ERROR
            return
        }
        loadMedia(audioUrl, isLocalFile = false)
    }

    actual fun setPlayerVolume(volume: Double) {
        this.volume = volume
        mediaPlayer?.volume = volume
    }

    actual fun setPlayerBalance(balance: Double) {
        this.balance = balance
        mediaPlayer?.balance = balance
    }

    actual fun setPlayerRate(rate: Double) {
        this.playRate = rate
        mediaPlayer?.rate = rate
    }

    actual fun setPlayerAutoPlay(autoPlay: Boolean) {
        this.autoPlay = autoPlay
        mediaPlayer?.isAutoPlay = autoPlay
    }

    actual fun play() {
        if (playbackState == PlaybackState.ERROR || playbackState == PlaybackState.LOADING) {
            return
        }

        if (mediaPlayer == null) {
            errorMessage = "未加载音频资源"
            errorCode = -3
            return
        }
        mediaPlayer?.play()
    }

    actual fun pause() {
        mediaPlayer?.pause()
    }

    actual fun stop() {
        mediaPlayer?.stop()
    }

    actual fun seekTo(second: Double) {
        if (playbackState == PlaybackState.IDLE ||
            playbackState == PlaybackState.ERROR ||
            playbackState == PlaybackState.LOADING
        ) {

            return
        }

        val maxTimeSecond = audioTotalDuration ?: 0.0
        val targetSeconds = second.coerceIn(0.0, maxTimeSecond)
        val targetDuration = Duration.seconds(targetSeconds)

        mediaPlayer?.seek(targetDuration)
    }

    /**
     * progress: [0.0~1.0]
     */
    actual fun seekToProgress(progress: Double) {
        val maxTimeSecond = audioTotalDuration ?: 0.0
        val targetSeconds = maxTimeSecond * progress.coerceIn(0.0, 1.0)

        mediaPlayer?.seek(Duration.seconds(targetSeconds))
        currentPlayTime = targetSeconds
    }

    actual fun release() {
        Platform.runLater {
            stop()
            mediaPlayer?.dispose()
            mediaPlayer = null
            playbackState = PlaybackState.IDLE
            currentSource = null
            audioTotalDuration = 0.0
            bufferedTime = 0.0
            errorMessage = null
        }
    }

    // ======================== 内部辅助方法（无修改） ========================
    private fun loadMedia(source: String, isLocalFile: Boolean) {
        // 重置状态
        errorMessage = null
        bufferedTime = 0.0
        playbackState = PlaybackState.LOADING

        Platform.runLater {

            // 停止当前播放并释放资源
            stop()

            try {
                // 创建媒体对象
                val media = Media(source)
                mediaPlayer = MediaPlayer(media)
            } catch (e: Exception) {
                Platform.runLater {
                    this@AudioPlayer.playbackState = PlaybackState.ERROR
                    this@AudioPlayer.errorMessage = when {
                        !isLocalFile -> "网络音频加载异常：${e.message}"
                        else -> "本地音频加载异常：${e.message}"
                    }
                    this@AudioPlayer.currentSource = null
                    this@AudioPlayer.audioTotalDuration = null
                }
            }

            // 标记当前资源
            currentSource = source
            playbackState = PlaybackState.LOADING
            val player = mediaPlayer ?: return@runLater
            applyPlayerConfig(player)

            // 监听播放器就绪状态
            player.setOnReady {
                Platform.runLater {
                    playbackState = PlaybackState.READY

                    // 总时长
                    audioTotalDuration = player.totalDuration.toSeconds()
                }
            }

            // 监听播放结束
            player.setOnEndOfMedia {
                Platform.runLater {
                    playbackState = PlaybackState.STOPPED
                    currentPlayTime = 0.0
                }
            }

            // 监听播放错误
            player.setOnError {
                Platform.runLater {
                    this@AudioPlayer.playbackState = PlaybackState.ERROR
                    this@AudioPlayer.errorMessage = when {
                        !isLocalFile -> "网络音频加载失败：${player.error?.message ?: "请检查网络或URL有效性"}"
                        else -> "加载音频失败：${player.error?.message ?: "未知错误"}"
                    }
                }
            }

//                    totalDurationProperty().addListener { _, _, newValue ->
            //总时长
//                    }

            player.currentTimeProperty().addListener { _, _, newTime ->
                Platform.runLater {
                    //进度变化
                    this@AudioPlayer.currentPlayTime = newTime.toSeconds()
                }
            }
//            player.volumeProperty().addListener { _, _, newVolume ->
//                // 音量变化
//                this@AudioPlayer.volume = newVolume.toDouble()
//            }
            player.muteProperty().addListener { _, _, newValue ->
                // 音频焦点
            }
//            player.balanceProperty().addListener { _, _, newBalance ->
//                // 左右声道平衡
//                this@AudioPlayer.balance = newBalance.toDouble()
//            }
//            player.rateProperty().addListener { _, _, newRate ->
//                // 播放速度
//                this@AudioPlayer.playRate = newRate.toDouble()
//            }
//            player.autoPlayProperty().addListener { _, _, newAutoPlay ->
//                // 自动播放
//                this@AudioPlayer.autoPlay = newAutoPlay
//            }
            player.bufferProgressTimeProperty().addListener { _, _, newBufferProgress ->
                Platform.runLater {
                    // 缓存的时长
                    this@AudioPlayer.bufferedTime = newBufferProgress.toSeconds()
                }
            }

            // 监听状态变化
            player.statusProperty().addListener { _, _, newStatus ->
                Platform.runLater {
                    this@AudioPlayer.playbackState = when (newStatus) {
                        MediaPlayer.Status.UNKNOWN -> PlaybackState.LOADING
                        MediaPlayer.Status.READY -> PlaybackState.READY
                        MediaPlayer.Status.PAUSED -> PlaybackState.PAUSED
                        MediaPlayer.Status.PLAYING -> PlaybackState.PLAYING
                        MediaPlayer.Status.STOPPED -> PlaybackState.STOPPED
                        MediaPlayer.Status.STALLED -> PlaybackState.BUFFERING
                        MediaPlayer.Status.HALTED -> PlaybackState.ERROR
                        MediaPlayer.Status.DISPOSED -> PlaybackState.CLOSED
                        else -> PlaybackState.IDLE
                    }
                }
            }
        }
    }

    private fun applyPlayerConfig(player: MediaPlayer) {
        player.volume = this.volume
        player.balance = this.balance
        player.isAutoPlay = this.autoPlay
        player.rate = this.playRate
    }
}
