package com.github.xingray.compose.audioplayer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.xingray.compose.audioplayer.core.PlaybackState
import com.github.xingray.compose.audioplayer.core.rememberCreateAudioPlayer


@Composable
@Preview
fun App(modifier: Modifier = Modifier.fillMaxSize()) {
    MaterialTheme {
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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioPlayerUI() {
    val audioPlayer = rememberCreateAudioPlayer()

    LaunchedEffect(Unit) {
        audioPlayer.loadUrl("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3")
    }

    LaunchedEffect(audioPlayer.playbackState) {
        println("audioPlayer.playbackState ==> ${audioPlayer.playbackState}")
        when (audioPlayer.playbackState) {
            PlaybackState.READY -> {
                println("✅ 加载完成（READY）")
            }

            PlaybackState.LOADING -> {
                println("🔄 正在加载音频... 缓冲进度：${audioPlayer.bufferedTime}")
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

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 播放状态展示
        Text("当前状态：${audioPlayer.playbackState.name}")

        // 缓冲进度（仅网络音频加载中显示）
        LinearProgressIndicator(
            progress = { audioPlayer.audioTotalDuration?.let { audioPlayer.bufferedTime.toFloat() / it.toFloat() } ?: 0.0f },
            modifier = Modifier.fillMaxWidth()
        )

        val sliderState = rememberSliderState(0.0f, 0)
        sliderState.onValueChange = {
            println("sliderState.onValueChange => $it")
            sliderState.value = it
        }
        sliderState.onValueChangeFinished = {
            println("sliderState.onValueChangeFinished => audioPlayer.seekToProgress")
            audioPlayer.seekToProgress(sliderState.value.toDouble())
        }
        if (!sliderState.isDragging) {
            println("sliderState.value => audioPlayer.currentPlayTime:${audioPlayer.currentPlayTime}")
            sliderState.value = audioPlayer.audioTotalDuration?.let { (audioPlayer.currentPlayTime / it).toFloat() } ?: 0.0f
        }

        Slider(
            state = sliderState,
            modifier = Modifier.fillMaxWidth()
        )

//            Text("缓冲进度：${String.format("%.1f%%", audioPlayer.bufferProgress * 100)}")
        Text("缓冲进度：${audioPlayer.bufferedTime}毫秒")

        // 进度展示（加载完成后才显示有效数值）
        Text(
            "播放进度：${audioPlayer.currentPlayTime} / ${audioPlayer.audioTotalDuration} 毫秒",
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
                onClick = { audioPlayer.play() },
                enabled = audioPlayer.playbackState == PlaybackState.STOPPED
            ) {
                Text("播放2")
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

        // 音量
        val volumeState = rememberSliderState(1.0f)
        Row {
            Text("音量：")
            Slider(
                state = volumeState,
            )
            volumeState.onValueChange = {
                volumeState.value = it
                audioPlayer.setPlayerVolume(it.toDouble())
            }
        }


        // 播放速度
        val playRateState = rememberSliderState(1.0f)
        Row {
            Text("速度：")
            Slider(
                state = playRateState,
            )
            playRateState.onValueChange = {
                playRateState.value = it
                audioPlayer.setPlayerRate(it.toDouble())
            }
        }


        // balance
        val balanceState = rememberSliderState(0.5f)
        Row {
            Text("声道：")
            Slider(
                state = balanceState,
            )
            balanceState.onValueChange = {
                balanceState.value = it
                audioPlayer.setPlayerBalance(it.toDouble() * 2 - 1)
            }
        }


        Row {
            Text("自动发播放：")
            Switch(audioPlayer.autoPlay, onCheckedChange = {
                println("audioPlayer.setPlayerAutoPlay => $it")
                audioPlayer.setPlayerAutoPlay(it)
            }, modifier = Modifier.fillMaxWidth())
        }

        Row {
            val textFieldState = rememberTextFieldState("")
            TextField(modifier = Modifier.weight(1.0f), state = textFieldState)
            Button(onClick = {
                audioPlayer.loadUrl(textFieldState.text.toString())
            }) {
                Text("加载")
            }
        }


    }
}