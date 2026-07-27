package com.xiaogang.wanandroid.ui.compose.personal

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class CollectionRepository {
    suspend fun fetchCollectionList(page: Int) =
        RetrofitClient.apiService.fetchCollectionList(page).apiData()
}