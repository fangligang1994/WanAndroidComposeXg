package com.xiaogang.wanandroid.model.bean

import androidx.annotation.Keep

/**
 * 
 */
@Keep
data class Banner(
    val url: String,
    val type: Int,
    val title: String,
    val order: Int,
    val isVisible: Int,
    val imagePath: String,
    val id: Int,
    val desc: String,
)