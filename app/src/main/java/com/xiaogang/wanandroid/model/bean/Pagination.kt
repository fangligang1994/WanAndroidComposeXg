package com.xiaogang.wanandroid.model.bean

import androidx.annotation.Keep

/**
 * 
 */
@Keep
data class Pagination<T>(
    val datas: MutableList<T>,
    val over: Boolean,
    val curPage: Int,
    val pageCount: Int,
    val total: Int,
    val size: Int,
    val offset: Int,
)