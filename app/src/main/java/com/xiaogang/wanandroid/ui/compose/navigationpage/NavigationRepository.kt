package com.xiaogang.wanandroid.ui.compose.navigationpage

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class NavigationRepository {
    suspend fun fetchNavigations() = RetrofitClient.apiService.fetchNavigations().apiData()
}