package com.xiaogang.wanandroid.ui.compose.home

import com.xiaogang.wanandroid.model.bean.Article
import com.xiaogang.wanandroid.model.store.UserInfoStore
import com.xiaogang.wanandroid.model.store.isLogin
import com.xiaogang.wanandroid.ui.compose.common.CollectRepository
import com.xiaogang.wanandroid.ui.compose.common.ComposeBaseViewModel

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PopularUiState(
    val loadMoreStatus: HomeLoadMoreStatus = HomeLoadMoreStatus.Complete,
    val showReload: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val articles: List<Article> = emptyList(),
)

sealed interface PopularSignal {
    data class OpenLoginForCollect(val articleId: Long) : PopularSignal
}

class PopularComposeViewModel : ComposeBaseViewModel() {
    private val popularRepository = PopularRepository()
    private val collectRepository = CollectRepository()

    private val _screenState = MutableStateFlow(PopularUiState())
    val screenState = _screenState.asStateFlow()

    private val _feedSignals = MutableSharedFlow<PopularSignal>()
    val feedSignals = _feedSignals.asSharedFlow()

    private var page = INITIAL_PAGE

    init {
        reloadData()
    }

    private fun setArticleCollect(id: Long, collect: Boolean) {
        _screenState.update { state ->
            state.copy(
                articles = state.articles.map { article ->
                    if (article.id == id) article.copy(collect = collect) else article
                },
            )
        }
    }

    fun reloadData() {
        _screenState.update { it.copy(isRefreshing = true, showReload = false) }
        launchFlow(
            block = {
                val topArticles = popularRepository.fetchTopArticleList().onEach { it.top = true }
                val pagination = popularRepository.fetchArticleList(INITIAL_PAGE)
                page = pagination.curPage
                _screenState.update {
                    it.copy(
                        articles = topArticles + pagination.datas,
                        isRefreshing = false,
                        showReload = false,
                        loadMoreStatus = pagination.toHomeLoadMoreStatus(),
                    )
                }
            },
            error = {
                _screenState.update { state ->
                    state.copy(
                        isRefreshing = false,
                        showReload = state.articles.isEmpty(),
                    )
                }
            },
        )
    }

    fun fetchMore() {
        val state = _screenState.value
        if (state.isLoadingMore || state.loadMoreStatus == HomeLoadMoreStatus.End || state.articles.isEmpty()) return
        _screenState.update { it.copy(isLoadingMore = true, loadMoreStatus = HomeLoadMoreStatus.Loading) }
        launchFlow(
            block = {
                val pagination = popularRepository.fetchArticleList(page)
                page = pagination.curPage
                _screenState.update {
                    it.copy(
                        articles = it.articles + pagination.datas,
                        isLoadingMore = false,
                        loadMoreStatus = pagination.toHomeLoadMoreStatus(),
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

    fun handleCollectAction(article: Article) {
        launchFlow(
            block = {
                if (!isLogin()) {
                    _feedSignals.emit(PopularSignal.OpenLoginForCollect(article.id))
                    return@launchFlow
                }
                setArticleCollect(article.id, !article.collect)
                if (article.collect) {
                    collectRepository.uncollect(article.id)
                    UserInfoStore.removeCollectId(article.id)
                    setArticleCollect(article.id, false)
                } else {
                    collectRepository.collect(article.id)
                    UserInfoStore.addCollectId(article.id)
                    setArticleCollect(article.id, true)
                }
            },
            error = {
                setArticleCollect(article.id, article.collect)
            },
        )
    }

    fun updateCollectStateFromLogin() {
        val collectIds = UserInfoStore.fetchUserInfo()?.collectIds.orEmpty()
        _screenState.update { state ->
            state.copy(
                articles = state.articles.map { article ->
                    article.copy(collect = isLogin() && article.id in collectIds)
                },
            )
        }
    }

    companion object {
        private const val INITIAL_PAGE = 0
    }
}

private fun <T> com.xiaogang.wanandroid.model.bean.Pagination<T>.toHomeLoadMoreStatus(): HomeLoadMoreStatus {
    return if (offset >= total) HomeLoadMoreStatus.End else HomeLoadMoreStatus.Complete
}
