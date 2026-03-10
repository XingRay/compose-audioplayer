package com.github.xingray.compose.audioplayer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.xingray.compose.audioplayer.core.AudioPlayer
import com.github.xingray.compose.audioplayer.core.PlaybackState
import com.github.xingray.compose.audioplayer.core.createAudioPlayer


@Composable
@Preview
fun App(modifier: Modifier = Modifier.fillMaxSize()) {
    MaterialTheme {
        var showContent by remember { mutableStateOf(false) }
        Column(
            modifier = modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AudioPlayerUI()
        }
    }
}

// Common UI 中正常使用（无感知平台差异）
@Composable
fun AudioPlayerUI() {
    val scope = rememberCoroutineScope()
    val audioPlayer = remember { createAudioPlayer(scope) }

    // ========== 1. UI 展示：状态、进度、缓冲、错误 ==========
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 播放状态展示
        Text("当前状态：${audioPlayer.playbackState.name}")

        // 缓冲进度（仅网络音频加载中显示）
        if (audioPlayer.playbackState == PlaybackState.LOADING) {
            LinearProgressIndicator(
                progress = audioPlayer.bufferProgress.toFloat(),
                modifier = Modifier.fillMaxWidth()
            )
//            Text("缓冲进度：${String.format("%.1f%%", audioPlayer.bufferProgress * 100)}")
            Text("缓冲进度：${audioPlayer.bufferProgress}")
        }

        // 进度展示（加载完成后才显示有效数值）
        Text(
            "播放进度：${audioPlayer.currentPlayTime} / ${audioPlayer.audioTotalDuration} 秒",
            modifier = Modifier.padding(vertical = 4.dp)
        )

        // 错误提示（加载/播放失败时显示）
        audioPlayer.errorMessage?.let {
            Text(
                text = "错误：$it",
                color = Color.Red,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }

    // ========== 2. 核心逻辑：加载音频 + 监听加载完成自动播放 ==========
    // ① 仅首次组合时加载音频（避免重复加载）
    LaunchedEffect(Unit) {
        // 加载网络音频（替换为你测试的 URL）
        audioPlayer.loadAndPlayFromUrl("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3")
    }

    // ② 监听状态变化：加载完成（LOADING → PLAYING/READY）后自动播放
    LaunchedEffect(audioPlayer.playbackState) {
        when (audioPlayer.playbackState) {
            // 加载完成的核心判断：
            // - PLAYING：JavaFX 加载完成后会自动播放（正常情况）
            // - READY：加载完成但未播放（特殊情况，手动触发播放）
            PlaybackState.READY -> {
                println("✅ 加载完成（READY），触发播放")
                audioPlayer.play()
            }
            PlaybackState.LOADING -> {
                println("🔄 正在加载音频... 缓冲进度：${audioPlayer.bufferProgress}")
            }
            PlaybackState.ERROR -> {
                println("❌ 加载/播放失败：${audioPlayer.errorMessage}")
            }
            PlaybackState.PLAYING -> {
                println("▶️ 已开始播放，当前进度：${audioPlayer.currentPlayTime}")
            }
            else -> {} // 忽略 IDLE/PAUSED/STOPPED 状态
        }
    }

    // ========== 3. 可选：手动控制按钮（便于调试） ==========
    Row(
        modifier = Modifier.padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = { audioPlayer.play() },
            enabled = audioPlayer.playbackState == PlaybackState.PAUSED || audioPlayer.playbackState == PlaybackState.READY
        ) {
            Text("播放")
        }

        Button(
            onClick = { audioPlayer.pause() },
            enabled = audioPlayer.playbackState == PlaybackState.PLAYING
        ) {
            Text("暂停")
        }

        Button(
            onClick = { audioPlayer.stop() }
        ) {
            Text("停止")
        }
    }
}