package com.xiaogang.wanandroid.ui.compose.personal

import com.xiaogang.wanandroid.model.bean.Article
import com.xiaogang.wanandroid.model.room.RoomHelper

/**
 * 
 */
class HistoryRepository {

    suspend fun deleteHistory(article: Article) = RoomHelper.deleteReadHistory(article)
    suspend fun fetchReadHistory() = RoomHelper.queryAllReadHistory()

}
