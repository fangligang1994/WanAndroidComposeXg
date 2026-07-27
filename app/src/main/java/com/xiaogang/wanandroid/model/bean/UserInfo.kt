package com.xiaogang.wanandroid.model.bean

import androidx.annotation.Keep

/**
 * 
 */
@Keep
data class UserInfo(
    val chapterTops: MutableList<Any>,
    val collectIds: MutableList<Long>,
    val username: String,
    val type: Int,
    val token: String,
    val publicName: String,
    val password: String,
    val nickname: String,
    val id: Int,
    val icon: String,
    val email: String,
    val admin: Boolean,
)