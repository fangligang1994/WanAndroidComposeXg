package com.xiaogang.wanandroid.ui.compose.personal

import com.xiaogang.wanandroid.common.bus.Bus
import com.xiaogang.wanandroid.common.bus.USER_COLLECT_UPDATED
import com.xiaogang.wanandroid.common.bus.USER_LOGIN_STATE_CHANGED
import com.xiaogang.wanandroid.model.bean.Article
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

data class PersonalArticleUiState(
    val loadMoreStatus: HomeLoadMoreStatus = HomeLoadMoreStatus.Complete,
    val showEmpty: Boolean = false,
    val showReload: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val articles: List<Article> = emptyList(),
)

sealed interface PersonalSignal {
    data object OpenLoginForCollect : PersonalSignal
}

abstract class BasePersonalArticleViewModel : ComposeBaseViewModel() {
    protected val collectRepository = CollectRepository()

    protected val _screenState = MutableStateFlow(PersonalArticleUiState())
    val screenState = _screenState.asStateFlow()

    private val _personalSignals = MutableSharedFlow<PersonalSignal>()
    val personalSignals = _personalSignals.asSharedFlow()

    protected fun removeArticleById(id: Long) {
        _screenState.update { state ->
            val articles = state.articles.filterNot { it.id == id }
            state.copy(articles = articles, showEmpty = articles.isEmpty())
        }
    }

    abstract fun reloadData()

    open fun fetchMore() = Unit

    open fun deleteArticle(article: Article) = Unit

    open fun handleCollectAction(article: Article) {
        launchFlow(block = {
            if (!isLogin()) {
                _personalSignals.emit(PersonalSignal.OpenLoginForCollect)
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

    fun updateListCollectState() {
        val collectIds = UserInfoStore.fetchUserInfo()?.collectIds.orEmpty()
        _screenState.update { state ->
            state.copy(
                articles = state.articles.map { article ->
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
}

class SharedArticlesComposeViewModel : BasePersonalArticleViewModel() {
    private val repository = SharedRepository()
    private var page = INITIAL_PAGE

    init {
        reloadData()
    }

    override fun reloadData() {
        launchFlow(
            block = {
                _screenState.update { it.copy(isRefreshing = true, showReload = false, showEmpty = false) }
                val pagination = repository.fetchSharedArticleList(INITIAL_PAGE).shareArticles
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
                _screenState.update { it.copy(isRefreshing = false, showReload = it.articles.isEmpty()) }
            },
        )
    }

    override fun fetchMore() {
        val state = _screenState.value
        if (state.isLoadingMore || state.loadMoreStatus == HomeLoadMoreStatus.End) return
        launchFlow(
            block = {
                _screenState.update { it.copy(isLoadingMore = true, loadMoreStatus = HomeLoadMoreStatus.Loading) }
                val pagination = repository.fetchSharedArticleList(page + 1).shareArticles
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
                _screenState.update { it.copy(isLoadingMore = false, loadMoreStatus = HomeLoadMoreStatus.Error) }
            },
        )
    }

    override fun deleteArticle(article: Article) {
        removeArticleById(article.id)
        launchFlow(block = { repository.deleteShared(article.id) }, showError = false)
    }

    private companion object {
        const val INITIAL_PAGE = 1
    }
}

class CollectionComposeViewModel : BasePersonalArticleViewModel() {
    private val repository = CollectionRepository()
    private var page = INITIAL_PAGE

    init {
        reloadData()
    }

    private fun removeCollectedArticle(originId: Long) {
        _screenState.update { state ->
            val articles = state.articles.filterNot { it.originId == originId }
            state.copy(articles = articles, showEmpty = articles.isEmpty())
        }
    }

    override fun reloadData() {
        launchFlow(
            block = {
                _screenState.update { it.copy(isRefreshing = true, showReload = false, showEmpty = false) }
                val pagination = repository.fetchCollectionList(INITIAL_PAGE)
                page = pagination.curPage
                val articles = pagination.datas.map { it.copy(collect = true) }
                _screenState.update {
                    it.copy(
                        articles = articles,
                        isRefreshing = false,
                        showEmpty = articles.isEmpty(),
                        loadMoreStatus = pagination.toLoadMoreStatus(),
                    )
                }
            },
            error = {
                _screenState.update { it.copy(isRefreshing = false, showReload = it.articles.isEmpty()) }
            },
        )
    }

    override fun fetchMore() {
        val state = _screenState.value
        if (state.isLoadingMore || state.loadMoreStatus == HomeLoadMoreStatus.End) return
        launchFlow(
            block = {
                _screenState.update { it.copy(isLoadingMore = true, loadMoreStatus = HomeLoadMoreStatus.Loading) }
                val pagination = repository.fetchCollectionList(page)
                page = pagination.curPage
                val articles = pagination.datas.map { it.copy(collect = true) }
                _screenState.update {
                    it.copy(
                        articles = it.articles + articles,
                        isLoadingMore = false,
                        loadMoreStatus = pagination.toLoadMoreStatus(),
                    )
                }
            },
            error = {
                _screenState.update { it.copy(isLoadingMore = false, loadMoreStatus = HomeLoadMoreStatus.Error) }
            },
        )
    }

    override fun handleCollectAction(article: Article) {
        val originId = article.originId
        removeCollectedArticle(originId)
        launchFlow(
            block = {
                collectRepository.uncollect(originId)
                UserInfoStore.removeCollectId(originId)
                Bus.post(USER_COLLECT_UPDATED, originId to false)
            },
            showError = false,
        )
    }

    fun updateCollectState(id: Long, collect: Boolean) {
        if (collect) {
            reloadData()
        } else {
            removeCollectedArticle(id)
        }
    }

    private companion object {
        const val INITIAL_PAGE = 0
    }
}

class HistoryComposeViewModel : BasePersonalArticleViewModel() {
    private val repository = HistoryRepository()

    init {
        reloadData()
    }

    override fun reloadData() {
        launchFlow(block = {
            val collectIds = UserInfoStore.fetchUserInfo()?.collectIds.orEmpty()
            val articles = repository.fetchReadHistory().map { article ->
                article.copy(collect = isLogin() && collectIds.contains(article.id))
            }
            _screenState.update {
                it.copy(
                    articles = articles,
                    showEmpty = articles.isEmpty(),
                    showReload = false,
                )
            }
        })
    }

    override fun deleteArticle(article: Article) {
        removeArticleById(article.id)
        launchFlow(block = { repository.deleteHistory(article) }, showError = false)
    }
}

private fun <T> com.xiaogang.wanandroid.model.bean.Pagination<T>.toLoadMoreStatus(): HomeLoadMoreStatus {
    return if (offset >= total) HomeLoadMoreStatus.End else HomeLoadMoreStatus.Complete
}
