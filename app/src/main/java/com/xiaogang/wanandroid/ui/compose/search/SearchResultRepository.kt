package com.xiaogang.wanandroid.ui.compose.search

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class SearchResultRepository {

    suspend fun search(keywords: String, page: Int) =
        RetrofitClient.apiService.search(keywords, page).apiData()

}