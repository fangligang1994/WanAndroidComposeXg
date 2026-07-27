package com.xiaogang.wanandroid.ui.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.xiaogang.wanandroid.ui.compose.systembars.applyComposeSystemBars

class MainComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyComposeSystemBars(darkTheme = false)
        setContent {
            AppCompose(onExit = ::finish)
        }
    }
}
