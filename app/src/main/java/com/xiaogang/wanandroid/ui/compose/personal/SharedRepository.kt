package com.xiaogang.wanandroid.ui.compose.personal

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class SharedRepository {
    suspend fun deleteShared(id: Long) = RetrofitClient.apiService.deleteShare(id).apiData()

    suspend fun fetchSharedArticleList(page: Int) =
        RetrofitClient.apiService.fetchSharedArticleList(page).apiData()

}
