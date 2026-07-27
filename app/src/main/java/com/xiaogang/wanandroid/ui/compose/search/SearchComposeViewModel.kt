package com.xiaogang.wanandroid.ui.compose.search

import com.xiaogang.wanandroid.common.bus.Bus
import com.xiaogang.wanandroid.common.bus.USER_COLLECT_UPDATED
import com.xiaogang.wanandroid.model.bean.Article
import com.xiaogang.wanandroid.model.bean.HotWord
import com.xiaogang.wanandroid.model.store.UserInfoStore
import com.xiaogang.wanandroid.model.store.isLogin
import com.xiaogang.wanandroid.ui.compose.common.CollectRepository
import com.xiaogang.wanandroid.ui.compose.common.ComposeBaseViewModel
import com.xiaogang.wanandroid.ui.compose.home.HomeLoadMoreStatus


import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SearchUiState(
    val loadMoreStatus: HomeLoadMoreStatus = HomeLoadMoreStatus.Complete,
    val showEmpty: Boolean = false,
    val showReload: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val resultVisible: Boolean = false,
    val articles: List<Article> = emptyList(),
    val histories: List<String> = emptyList(),
    val hotWords: List<HotWord> = emptyList(),
    val input: String = "",
)

sealed interface SearchSignal {
    data object OpenLoginForCollect : SearchSignal
}

class SearchComposeViewModel : ComposeBaseViewModel() {
    private val historyRepository = SearchHistoryRepository()
    private val resultRepository = SearchResultRepository()
    private val collectRepository = CollectRepository()

    private val _screenState = MutableStateFlow(SearchUiState())
    val screenState = _screenState.asStateFlow()

    private val _searchSignals = MutableSharedFlow<SearchSignal>()
    val searchEvents = _searchSignals.asSharedFlow()

    private var currentKeywords = ""
    private var page = 0

    init {
        fetchHistory()
        fetchHotWords()
    }

    private fun fetchHotWords() {
        launchFlow(
            block = {
                val hotWords = historyRepository.fetchHotSearch()
                _screenState.update { it.copy(hotWords = hotWords) }
            },
            showError = false,
        )
    }

    private fun fetchHistory() {
        _screenState.update { it.copy(histories = historyRepository.fetchSearchHistory()) }
    }

    private fun addSearchHistory(searchWords: String) {
        historyRepository.saveSearchHistory(searchWords)
        fetchHistory()
    }

    fun setInput(input: String) {
        _screenState.update { it.copy(input = input) }
    }

    fun clearInput() {
        _screenState.update { it.copy(input = "") }
    }

    fun closeResult() {
        _screenState.update { it.copy(resultVisible = false) }
    }

    fun search(keywords: String = _screenState.value.input) {
        val trimmedKeywords = keywords.trim()
        if (trimmedKeywords.isEmpty()) return
        addSearchHistory(trimmedKeywords)
        launchFlow(
            block = {
                if (currentKeywords != trimmedKeywords) {
                    currentKeywords = trimmedKeywords
                    page = 0
                    _screenState.update {
                        it.copy(
                            input = trimmedKeywords,
                            articles = emptyList(),
                            resultVisible = true,
                        )
                    }
                }
                _screenState.update {
                    it.copy(
                        isRefreshing = true,
                        showReload = false,
                        showEmpty = false,
                        resultVisible = true,
                    )
                }
                val pagination = resultRepository.search(trimmedKeywords, 0)
                page = pagination.curPage
                _screenState.update {
                    it.copy(
                        articles = pagination.datas,
                        isRefreshing = false,
                        showEmpty = pagination.datas.isEmpty(),
                        loadMoreStatus = pagination.toLoadMoreStatus(),
                    )
                }
            },
            error = {
                _screenState.update {
                    it.copy(
                        isRefreshing = false,
                        showReload = it.articles.isEmpty(),
                    )
                }
            },
        )
    }

    fun fetchMore() {
        val state = _screenState.value
        if (
            currentKeywords.isEmpty() ||
            state.isLoadingMore ||
            state.loadMoreStatus == HomeLoadMoreStatus.End
        ) {
            return
        }
        launchFlow(
            block = {
                _screenState.update {
                    it.copy(isLoadingMore = true, loadMoreStatus = HomeLoadMoreStatus.Loading)
                }
                val pagination = resultRepository.search(currentKeywords, page)
                page = pagination.curPage
                _screenState.update {
                    it.copy(
                        articles = it.articles + pagination.datas,
                        isLoadingMore = false,
                        loadMoreStatus = pagination.toLoadMoreStatus(),
                    )
                }
            },
            error = {
                _screenState.update {
                    it.copy(
                        isLoadingMore = false,
                        loadMoreStatus = HomeLoadMoreStatus.Error,
                    )
                }
            },
        )
    }

    fun deleteSearchHistory(words: String) {
        historyRepository.deleteSearchHistory(words)
        fetchHistory()
    }

    fun updateListCollectState() {
        val articles = _screenState.value.articles
        if (articles.isEmpty()) return
        val collectIds = UserInfoStore.fetchUserInfo()?.collectIds.orEmpty()
        _screenState.update {
            it.copy(
                articles = articles.map { article ->
                    article.copy(collect = isLogin() && collectIds.contains(article.id))
                },
            )
        }
    }

    fun updateItemCollectState(target: Pair<Long, Boolean>) {
        _screenState.update { state ->
            state.copy(
                articles = state.articles.map { article ->
                    if (article.id == target.first) article.copy(collect = target.second) else article
                },
            )
        }
    }

    fun handleCollectAction(article: Article) {
        launchFlow(block = {
            if (!isLogin()) {
                _searchSignals.emit(SearchSignal.OpenLoginForCollect)
                return@launchFlow
            }

            val targetCollect = !article.collect
            updateItemCollectState(article.id to targetCollect)
            if (targetCollect) {
                collectRepository.collect(article.id)
                UserInfoStore.addCollectId(article.id)
            } else {
                collectRepository.uncollect(article.id)
                UserInfoStore.removeCollectId(article.id)
            }
            Bus.post(USER_COLLECT_UPDATED, article.id to targetCollect)
        })
    }
}

private fun <T> com.xiaogang.wanandroid.model.bean.Pagination<T>.toLoadMoreStatus(): HomeLoadMoreStatus {
    return if (offset >= total) HomeLoadMoreStatus.End else HomeLoadMoreStatus.Complete
}
