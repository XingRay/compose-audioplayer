package com.github.xingray.compose.audioplayer.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import javafx.application.Platform
import javafx.embed.swing.JFXPanel
import javafx.scene.media.Media
import javafx.scene.media.MediaPlayer
import javafx.util.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.net.URI
import java.net.URISyntaxException
import javax.swing.SwingUtilities

/**
 * JVM（桌面端）音频播放器实现（actual）
 * 基于 JavaFX MediaPlayer 实现
 */
actual class AudioPlayer actual constructor(
    private val coroutineScope: CoroutineScope
) {
    // ======================== 可监听状态（与 expect 完全匹配） ========================
    // 移除 override 关键字，保留 actual + var + private set
    actual var playbackState by mutableStateOf(PlaybackState.IDLE)
        private set

    actual var currentPlayTime by mutableStateOf(0L)
        private set

    actual var audioTotalDuration by mutableStateOf(0L)
        private set

    actual var bufferProgress by mutableStateOf(0.0)
        private set

    actual var currentSource by mutableStateOf<String?>(null)
        private set

    actual var errorMessage by mutableStateOf<String?>(null)
        private set

    // ======================== 内部核心变量 ========================
    private var mediaPlayer: MediaPlayer? = null
    private var progressSyncJob: kotlinx.coroutines.Job? = null
    private var bufferSyncJob: kotlinx.coroutines.Job? = null

    init {
        // 初始化 JavaFX 运行时
        Platform.startup { }
    }

    // ======================== 核心操作方法实现 ========================
    actual fun loadAndPlay(localFilePath: String) {
        val audioFile = File(localFilePath)
        if (!audioFile.exists()) {
            errorMessage = "本地文件不存在：$localFilePath"
            playbackState = PlaybackState.ERROR
            return
        }
        loadMedia(audioFile.toURI().toString(), isLocalFile = true)
    }

    actual fun loadAndPlayFromUrl(audioUrl: String) {
        // 校验 URL 格式
        try {
            URI(audioUrl)
        } catch (e: URISyntaxException) {
            errorMessage = "无效的URL格式：${e.message}"
            playbackState = PlaybackState.ERROR
            return
        }
        loadMedia(audioUrl, isLocalFile = false)
    }

    actual fun play() {
        if (playbackState == PlaybackState.ERROR || playbackState == PlaybackState.LOADING) return

        Platform.runLater {
            mediaPlayer?.play()?.also {
                playbackState = PlaybackState.PLAYING
                startProgressSync()
            } ?: run {
                errorMessage = "未加载音频资源"
            }
        }
    }

    actual fun pause() {
        Platform.runLater {
            mediaPlayer?.pause()
            playbackState = PlaybackState.PAUSED
            stopProgressSync()
        }
    }

    actual fun stop() {
        Platform.runLater {
            mediaPlayer?.stop()
            playbackState = PlaybackState.STOPPED
            currentPlayTime = 0L
            stopProgressSync()
            stopBufferSync()
        }
    }

    actual fun seekTo(seconds: Double) {
        if (playbackState == PlaybackState.IDLE ||
            playbackState == PlaybackState.ERROR ||
            playbackState == PlaybackState.LOADING) return

        Platform.runLater {
            val maxSeconds = audioTotalDuration.toDouble()
            val targetSeconds = seconds.coerceIn(0.0, maxSeconds)
            val targetDuration = Duration.seconds(targetSeconds)

            mediaPlayer?.seek(targetDuration)
            currentPlayTime = targetSeconds.toLong()
        }
    }

    actual fun release() {
        Platform.runLater {
            stop()
            mediaPlayer?.dispose()
            mediaPlayer = null
            playbackState = PlaybackState.IDLE
            currentSource = null
            audioTotalDuration = 0L
            bufferProgress = 0.0
            errorMessage = null
        }
    }

    // ======================== 内部辅助方法（无修改） ========================
    private fun loadMedia(source: String, isLocalFile: Boolean) {
        // 重置状态
        errorMessage = null
        bufferProgress = 0.0
        playbackState = PlaybackState.LOADING

        SwingUtilities.invokeLater {
            // 停止当前播放并释放资源
            stop()

            try {
                // 创建 JavaFX 面板（MediaPlayer 必需）
                JFXPanel()

                // 创建媒体对象
                val media = Media(source)
                mediaPlayer = MediaPlayer(media).apply {
                    // 标记当前资源
                    currentSource = source

                    // 监听播放器就绪状态
                    setOnReady {
                        Platform.runLater {
                            // 获取总时长（MediaPlayer 的 totalDuration 是 Duration 类型）
                            audioTotalDuration = this.totalDuration.toSeconds().toLong()
                            playbackState = PlaybackState.PLAYING
                            play()
                            startProgressSync()
                            stopBufferSync()
                        }
                    }

                    // 监听播放结束
                    setOnEndOfMedia {
                        Platform.runLater {
                            playbackState = PlaybackState.STOPPED
                            currentPlayTime = 0L
                            stopProgressSync()
                        }
                    }

                    // 监听播放错误
                    setOnError {
                        Platform.runLater {
                            playbackState = PlaybackState.ERROR
                            errorMessage = when {
                                !isLocalFile -> "网络音频加载失败：${this.error?.message ?: "请检查网络或URL有效性"}"
                                else -> "加载音频失败：${this.error?.message ?: "未知错误"}"
                            }
                            stopProgressSync()
                            stopBufferSync()
                        }
                    }

                    // 监听状态变化
                    statusProperty().addListener { _, _, newStatus ->
                        Platform.runLater {
                            playbackState = when (newStatus) {
                                MediaPlayer.Status.READY -> PlaybackState.READY      // 新增：映射到 READY 状态
                                MediaPlayer.Status.PLAYING -> PlaybackState.PLAYING
                                MediaPlayer.Status.PAUSED -> PlaybackState.PAUSED
                                MediaPlayer.Status.STOPPED -> PlaybackState.STOPPED
                                MediaPlayer.Status.HALTED -> PlaybackState.ERROR
                                MediaPlayer.Status.UNKNOWN -> PlaybackState.LOADING
                                else -> PlaybackState.IDLE

                            }
                        }
                    }

                    // 网络音频：监听缓冲进度
                    if (!isLocalFile) {
                        startBufferSync(this)

                        // 缓冲进度变化监听
                        bufferProgressTimeProperty().addListener { _, _, newValue ->
                            Platform.runLater {
                                val bufferSec = (newValue as Duration).toSeconds()
                                val totalSec = this.totalDuration.toSeconds()
                                if (totalSec > 0) {
                                    bufferProgress = bufferSec / totalSec
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Platform.runLater {
                    playbackState = PlaybackState.ERROR
                    errorMessage = when {
                        !isLocalFile -> "网络音频加载异常：${e.message}"
                        else -> "本地音频加载异常：${e.message}"
                    }
                    currentSource = null
                    audioTotalDuration = 0L
                    stopBufferSync()
                }
            }
        }
    }

    private fun startProgressSync() {
        progressSyncJob?.cancel()

        progressSyncJob = coroutineScope.launch {
            while (playbackState == PlaybackState.PLAYING) {
                delay(500)
                updateCurrentProgress()
            }
        }
    }

    private fun stopProgressSync() {
        progressSyncJob?.cancel()
        progressSyncJob = null
    }

    private fun startBufferSync(player: MediaPlayer) {
        bufferSyncJob?.cancel()

        bufferSyncJob = coroutineScope.launch {
            while (playbackState == PlaybackState.LOADING) {
                delay(300)
                Platform.runLater {
                    val bufferSec = player.bufferProgressTime.toSeconds()
                    val totalSec = player.totalDuration.toSeconds()
                    if (totalSec > 0) {
                        bufferProgress = bufferSec / totalSec
                    }
                }
            }
        }
    }

    private fun stopBufferSync() {
        bufferSyncJob?.cancel()
        bufferSyncJob = null
    }

    private fun updateCurrentProgress() {
        Platform.runLater {
            val currentSec = mediaPlayer?.currentTime?.toSeconds()?.toLong() ?: 0L
            currentPlayTime = currentSec
        }
    }
}
