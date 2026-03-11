package com.github.xingray.compose.audioplayer.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import java.io.File
import java.net.URI
import java.net.URISyntaxException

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

    actual var errorMessage by mutableStateOf<String?>(null)
        private set

    init {

    }

    actual fun loadFile(localFilePath: String) {

    }

    actual fun loadUrl(audioUrl: String) {

    }

    actual fun play() {

    }

    actual fun pause() {

    }

    actual fun stop() {

    }

    actual fun seekTo(second: Double) {

    }

    /**
     * progress: [0.0~1.0]
     */
    actual fun seekToProgress(progress: Double) {

    }

    actual fun release() {

    }


}