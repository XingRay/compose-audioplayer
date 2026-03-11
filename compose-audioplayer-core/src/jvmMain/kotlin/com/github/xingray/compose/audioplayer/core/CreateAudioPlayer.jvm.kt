package com.github.xingray.compose.audioplayer.core

/**
 * 跨平台音频播放器工厂（简化创建）
 */
/**
 * JVM 端播放器工厂实现
 */
actual fun createAudioPlayer(): AudioPlayer = AudioPlayer()