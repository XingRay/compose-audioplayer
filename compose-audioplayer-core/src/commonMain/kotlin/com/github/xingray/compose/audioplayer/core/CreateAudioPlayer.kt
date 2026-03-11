package com.github.xingray.compose.audioplayer.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * 跨平台音频播放器工厂（简化创建）
 */
expect fun createAudioPlayer(): AudioPlayer

@Composable
fun rememberCreateAudioPlayer(): AudioPlayer {
    return remember { createAudioPlayer() }
}