package com.xiaogang.wanandroid.model.bean

import androidx.annotation.Keep

/**
 * 
 */
@Keep
data class Frequently(
    val visible: Int,
    val order: Int,
    val link: String,
    val name: String,
    val id: Int,
    val icon: String,
)