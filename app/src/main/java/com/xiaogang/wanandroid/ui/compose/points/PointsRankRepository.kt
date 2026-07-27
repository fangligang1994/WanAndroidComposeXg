package com.xiaogang.wanandroid.ui.compose.points

import com.xiaogang.wanandroid.model.api.RetrofitClient

/**
 * 
 */
class PointsRankRepository {
    suspend fun fetchPointsRank(page: Int) =
        RetrofitClient.apiService.fetchPointsRank(page).apiData()
}