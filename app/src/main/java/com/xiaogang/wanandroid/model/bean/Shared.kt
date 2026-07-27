package com.xiaogang.wanandroid.model.bean

import androidx.annotation.Keep

/**
 * 
 */
@Keep
data class Shared(
    val shareArticles: Pagination<Article>,
    val coinInfo: PointRank,
)