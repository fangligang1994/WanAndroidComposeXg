package com.xiaogang.wanandroid.model.bean

import androidx.annotation.Keep

/**
 * 
 */
@Keep
data class PointRank(
    val username: String,
    val userId: Int,
    val rank: Int,
    val level: Int,
    val coinCount: Int,
)