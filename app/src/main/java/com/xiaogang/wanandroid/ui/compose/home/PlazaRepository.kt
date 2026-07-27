package com.xiaogang.wanandroid.ui.compose.home

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class PlazaRepository {
    suspend fun fetchUserArticleList(page: Int) =
        RetrofitClient.apiService.fetchUserArticleList(page).apiData()
}