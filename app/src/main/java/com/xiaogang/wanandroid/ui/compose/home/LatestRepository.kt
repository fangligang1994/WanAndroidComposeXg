package com.xiaogang.wanandroid.ui.compose.home

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class LatestRepository {
    suspend fun fetchProjectList(page: Int) = RetrofitClient.apiService.fetchProjectList(page).apiData()
}