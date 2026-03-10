package com.github.xingray.compose.audioplayer

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform