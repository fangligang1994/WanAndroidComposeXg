package com.xiaogang.wanandroid.model.store

import com.xiaogang.wanandroid.App
import com.xiaogang.wanandroid.common.core.MoshiHelper
import com.xiaogang.wanandroid.common.core.getSpValue
import com.xiaogang.wanandroid.common.core.putSpValue


/**
 * 
 */
object SearchHistoryStore {

    private const val SP_SEARCH_HISTORY = "sp_search_history"
    private const val KEY_SEARCH_HISTORY = "searchHistory"

    fun saveSearchHistory(words: String) {
        val history = fetchSearchHistory()
        if (history.contains(words)) {
            history.remove(words)
        }
        history.add(0, words)
        val listStr = MoshiHelper.toJson(history)
        putSpValue(SP_SEARCH_HISTORY, App.instance, KEY_SEARCH_HISTORY, listStr)
    }

    fun deleteSearchHistory(words: String) {
        val history = fetchSearchHistory()
        history.remove(words)
        val listStr = MoshiHelper.toJson(history)
        putSpValue(SP_SEARCH_HISTORY, App.instance, KEY_SEARCH_HISTORY, listStr)
    }

    fun fetchSearchHistory(): MutableList<String> {
        val listStr = getSpValue(SP_SEARCH_HISTORY, App.instance, KEY_SEARCH_HISTORY, "")
        return if (listStr.isEmpty()) {
            mutableListOf()
        } else {
            MoshiHelper.fromJson<MutableList<String>>(listStr) ?: mutableListOf()
        }
    }
}
