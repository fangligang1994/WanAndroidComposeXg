package com.xiaogang.wanandroid

import android.app.Application
import com.xiaogang.wanandroid.common.core.CoilHelper
import com.xiaogang.wanandroid.util.isMainProcess

/**
 * 
 */
class App : Application() {

    companion object {
        lateinit var instance: App
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        // 主进程初始化
        if (isMainProcess(this)) {
            init()
        }
    }

    private fun init() {
        CoilHelper.init(this)
    }

}
