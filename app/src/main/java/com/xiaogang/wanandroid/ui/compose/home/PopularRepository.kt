package com.xiaogang.wanandroid.ui.compose.home

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class PopularRepository {
    suspend fun fetchArticleList(page: Int) = RetrofitClient.apiService.fetchArticleList(page).apiData()
    suspend fun fetchTopArticleList() = RetrofitClient.apiService.fetchTopArticleList().apiData()
}
