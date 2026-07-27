package com.xiaogang.wanandroid.model.bean

import androidx.annotation.Keep

/**
 * 
 */
@Keep
data class Navigation(
    val articles: MutableList<Article>,
    val name: String,
    val cid: Int,
)