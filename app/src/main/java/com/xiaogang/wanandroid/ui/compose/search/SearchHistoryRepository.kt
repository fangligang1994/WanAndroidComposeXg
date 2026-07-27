package com.xiaogang.wanandroid.ui.compose.search

import com.xiaogang.wanandroid.model.api.RetrofitClient
import com.xiaogang.wanandroid.model.store.SearchHistoryStore

/**
 * 
 */
class SearchHistoryRepository {

    fun fetchSearchHistory() = SearchHistoryStore.fetchSearchHistory()

    fun deleteSearchHistory(searchWords: String) {
        SearchHistoryStore.deleteSearchHistory(searchWords)
    }

    fun saveSearchHistory(searchWords: String) {
        SearchHistoryStore.saveSearchHistory(searchWords)
    }

    suspend fun fetchHotSearch() = RetrofitClient.apiService.fetchHotWords().apiData()

}
