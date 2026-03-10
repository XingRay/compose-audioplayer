package com.github.xingray.compose.audioplayer.core

import kotlinx.coroutines.CoroutineScope

actual class AudioPlayer actual constructor(coroutineScope: CoroutineScope) {
    actual var playbackState: PlaybackState
        get() = TODO("Not yet implemented")
        set(value) {}
    actual var currentPlayTime: Long
        get() = TODO("Not yet implemented")
        set(value) {}
    actual var audioTotalDuration: Long
        get() = TODO("Not yet implemented")
        set(value) {}
    actual var bufferProgress: Double
        get() = TODO("Not yet implemented")
        set(value) {}
    actual var currentSource: String?
        get() = TODO("Not yet implemented")
        set(value) {}
    actual var errorMessage: String?
        get() = TODO("Not yet implemented")
        set(value) {}

    actual fun loadAndPlay(localFilePath: String) {
    }

    actual fun loadAndPlayFromUrl(audioUrl: String) {
    }

    actual fun play() {
    }

    actual fun pause() {
    }

    actual fun stop() {
    }

    actual fun seekTo(seconds: Double) {
    }

    actual fun release() {
    }
}