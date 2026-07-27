package com.xiaogang.wanandroid.ui.compose.discovery

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class DiscoveryRepository {
    suspend fun fetchFrequentlyWebsites() =
        RetrofitClient.apiService.fetchFrequentlyWebsites().apiData()
    suspend fun fetchHotWords() = RetrofitClient.apiService.fetchHotWords().apiData()
    suspend fun fetchBanners() = RetrofitClient.apiService.fetchBanners().apiData()
}
