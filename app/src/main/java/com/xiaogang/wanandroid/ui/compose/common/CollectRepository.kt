package com.xiaogang.wanandroid.ui.compose.common

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class CollectRepository {
    suspend fun uncollect(id: Long) = RetrofitClient.apiService.uncollect(id)
    suspend fun collect(id: Long) = RetrofitClient.apiService.collect(id)
}
