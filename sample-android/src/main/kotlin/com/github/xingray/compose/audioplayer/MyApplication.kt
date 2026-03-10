package com.github.xingray.compose.audioplayer

import android.app.Application
import android.util.Log
import cn.nanosecond.easyuse.app.context.ContextHolder

private const val TAG = "MyApplication"

class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "MyApplication#onCreate()")

        ContextHolder.context = this.applicationContext
    }
}