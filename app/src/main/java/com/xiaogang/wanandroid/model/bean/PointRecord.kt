package com.xiaogang.wanandroid.model.bean

import androidx.annotation.Keep

/**
 * 
 */
@Keep
data class PointRecord(
    val userName: String,
    val userId: Int,
    val type: Int,
    val reason: String,
    val id: Int,
    val desc: String,
    val date: Long,
    val coinCount: Int,
)