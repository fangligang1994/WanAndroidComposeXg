package com.xiaogang.wanandroid.model.bean

import androidx.annotation.Keep

/**
 * 
 */
@Keep
data class HotWord(
    val visible: Int,
    val name: String,
    val order: Int,
    val link: String,
    val id: Int,
)