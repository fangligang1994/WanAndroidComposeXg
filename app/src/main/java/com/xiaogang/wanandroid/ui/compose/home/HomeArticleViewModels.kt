package com.xiaogang.wanandroid.ui.compose.home

import com.xiaogang.wanandroid.model.bean.Article
import com.xiaogang.wanandroid.model.bean.Category
import com.xiaogang.wanandroid.model.store.UserInfoStore
import com.xiaogang.wanandroid.model.store.isLogin
import com.xiaogang.wanandroid.ui.compose.common.CollectRepository
import com.xiaogang.wanandroid.ui.compose.common.ComposeBaseViewModel




import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HomeArticleUiState(
    val useSimpleItem: Boolean = false,
    val loadMoreStatus: HomeLoadMoreStatus = HomeLoadMoreStatus.Complete,
    val showListReload: Boolean = false,
    val showReload: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val checkedCategory: Int = 0,
    val categories: List<Category> = emptyList(),
    val articles: List<Article> = emptyList(),
)

sealed interface FeedSignal {
    data class OpenLoginForCollect(val articleId: Long) : FeedSignal
}

abstract class BaseHomeArticleViewModel : ComposeBaseViewModel() {
    protected val collectRepository = CollectRepository()

    protected val _screenState = MutableStateFlow(HomeArticleUiState())
    val screenState = _screenState.asStateFlow()

    private val _feedSignals = MutableSharedFlow<FeedSignal>()
    val feedSignals = _feedSignals.asSharedFlow()

    protected fun updateCollectState(id: Long, collect: Boolean) {
        _screenState.update { state ->
            state.copy(
                articles = state.articles.map { article ->
                    if (article.id == id) {
                        article.copy(collect = collect)
                    } else {
                        article
                    }
                },
            )
        }
    }

    abstract fun reloadData()

    abstract fun fetchMore()

    open fun selectCategory(position: Int) = Unit

    fun handleCollectAction(article: Article) {
        launchFlow(block = {
            if (!isLogin()) {
                _feedSignals.emit(FeedSignal.OpenLoginForCollect(article.id))
                return@launchFlow
            }

            val targetCollect = !article.collect
            updateCollectState(article.id, targetCollect)
            if (targetCollect) {
                collectRepository.collect(article.id)
                UserInfoStore.addCollectId(article.id)
            } else {
                collectRepository.uncollect(article.id)
                UserInfoStore.removeCollectId(article.id)
            }
        })
    }
}

class LatestComposeViewModel : BaseHomeArticleViewModel() {
    private val repository = LatestRepository()
    private var page = 0

    init {
        reloadData()
    }

    override fun reloadData() {
        launchFlow(
            block = {
                _screenState.update { it.copy(isRefreshing = true, showReload = false) }
                val pagination = repository.fetchProjectList(0)
                page = pagination.curPage
                _screenState.update {
                    it.copy(
                        articles = pagination.datas,
                        isRefreshing = false,
                        loadMoreStatus = pagination.toLoadMoreStatus(),
                    )
                }
            },
            error = {
                _screenState.update {
                    it.copy(isRefreshing = false, showReload = it.articles.isEmpty())
                }
            },
        )
    }

    override fun fetchMore() {
        if (_screenState.value.isLoadingMore || _screenState.value.loadMoreStatus == HomeLoadMoreStatus.End) return
        launchFlow(
            block = {
                _screenState.update { it.copy(isLoadingMore = true, loadMoreStatus = HomeLoadMoreStatus.Loading) }
                val pagination = repository.fetchProjectList(page)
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
}

class PlazaComposeViewModel : BaseHomeArticleViewModel() {
    private val repository = PlazaRepository()
    private var page = 0

    init {
        _screenState.update { it.copy(useSimpleItem = true) }
        reloadData()
    }

    override fun reloadData() {
        launchFlow(
            block = {
                _screenState.update { it.copy(isRefreshing = true, showReload = false) }
                val pagination = repository.fetchUserArticleList(0)
                page = pagination.curPage
                _screenState.update {
                    it.copy(
                        articles = pagination.datas,
                        isRefreshing = false,
                        loadMoreStatus = pagination.toLoadMoreStatus(),
                    )
                }
            },
            error = {
                _screenState.update {
                    it.copy(isRefreshing = false, showReload = it.articles.isEmpty())
                }
            },
        )
    }

    override fun fetchMore() {
        if (_screenState.value.isLoadingMore || _screenState.value.loadMoreStatus == HomeLoadMoreStatus.End) return
        launchFlow(
            block = {
                _screenState.update { it.copy(isLoadingMore = true, loadMoreStatus = HomeLoadMoreStatus.Loading) }
                val pagination = repository.fetchUserArticleList(page)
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
}

class ProjectComposeViewModel : BaseHomeArticleViewModel() {
    private val repository = ProjectRepository()
    private var page = 2

    init {
        reloadData()
    }

    private fun reloadList(position: Int = _screenState.value.checkedCategory) {
        launchFlow(
            block = {
                _screenState.update {
                    it.copy(
                        checkedCategory = position,
                        articles = if (position != it.checkedCategory) emptyList() else it.articles,
                        isRefreshing = true,
                        showListReload = false,
                    )
                }
                val cid = _screenState.value.categories[position].id
                val pagination = repository.fetchProjectListByCid(1, cid)
                page = pagination.curPage
                _screenState.update {
                    it.copy(
                        articles = pagination.datas,
                        isRefreshing = false,
                        loadMoreStatus = pagination.toLoadMoreStatus(),
                    )
                }
            },
            error = {
                _screenState.update {
                    it.copy(isRefreshing = false, showListReload = it.articles.isEmpty())
                }
            },
        )
    }

    override fun reloadData() {
        launchFlow(
            block = {
                _screenState.update { it.copy(isRefreshing = true, showReload = false) }
                val categories = repository.fetchProjectCategories()
                val checked = 0
                val pagination = repository.fetchProjectListByCid(1, categories[checked].id)
                page = pagination.curPage
                _screenState.update {
                    it.copy(
                        categories = categories,
                        checkedCategory = checked,
                        articles = pagination.datas,
                        isRefreshing = false,
                        loadMoreStatus = pagination.toLoadMoreStatus(),
                    )
                }
            },
            error = {
                _screenState.update {
                    it.copy(isRefreshing = false, showReload = true)
                }
            },
        )
    }

    override fun selectCategory(position: Int) {
        if (position == _screenState.value.checkedCategory) return
        reloadList(position)
    }

    override fun fetchMore() {
        if (_screenState.value.isLoadingMore || _screenState.value.loadMoreStatus == HomeLoadMoreStatus.End) return
        launchFlow(
            block = {
                _screenState.update { it.copy(isLoadingMore = true, loadMoreStatus = HomeLoadMoreStatus.Loading) }
                val cid = _screenState.value.categories[_screenState.value.checkedCategory].id
                val pagination = repository.fetchProjectListByCid(page + 1, cid)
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
}

class WechatComposeViewModel : BaseHomeArticleViewModel() {
    private val repository = WechatRepository()
    private var page = 1

    init {
        _screenState.update { it.copy(useSimpleItem = true) }
        reloadData()
    }

    private fun reloadList(position: Int = _screenState.value.checkedCategory) {
        launchFlow(
            block = {
                _screenState.update {
                    it.copy(
                        checkedCategory = position,
                        articles = if (position != it.checkedCategory) emptyList() else it.articles,
                        isRefreshing = true,
                        showListReload = false,
                    )
                }
                val id = _screenState.value.categories[position].id
                val pagination = repository.fetchWechatArticleList(1, id)
                page = pagination.curPage
                _screenState.update {
                    it.copy(
                        articles = pagination.datas,
                        isRefreshing = false,
                        loadMoreStatus = pagination.toLoadMoreStatus(),
                    )
                }
            },
            error = {
                _screenState.update {
                    it.copy(isRefreshing = false, showListReload = it.articles.isEmpty())
                }
            },
        )
    }

    override fun reloadData() {
        launchFlow(
            block = {
                _screenState.update { it.copy(isRefreshing = true, showReload = false) }
                val categories = repository.fetchWechatCategories()
                val checked = 0
                val pagination = repository.fetchWechatArticleList(1, categories[checked].id)
                page = pagination.curPage
                _screenState.update {
                    it.copy(
                        categories = categories,
                        checkedCategory = checked,
                        articles = pagination.datas,
                        isRefreshing = false,
                        loadMoreStatus = pagination.toLoadMoreStatus(),
                    )
                }
            },
            error = {
                _screenState.update {
                    it.copy(isRefreshing = false, showReload = true)
                }
            },
        )
    }

    override fun selectCategory(position: Int) {
        if (position == _screenState.value.checkedCategory) return
        reloadList(position)
    }

    override fun fetchMore() {
        if (_screenState.value.isLoadingMore || _screenState.value.loadMoreStatus == HomeLoadMoreStatus.End) return
        launchFlow(
            block = {
                _screenState.update { it.copy(isLoadingMore = true, loadMoreStatus = HomeLoadMoreStatus.Loading) }
                val id = _screenState.value.categories[_screenState.value.checkedCategory].id
                val pagination = repository.fetchWechatArticleList(page + 1, id)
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
}

private fun <T> com.xiaogang.wanandroid.model.bean.Pagination<T>.toLoadMoreStatus(): HomeLoadMoreStatus {
    return if (offset >= total) HomeLoadMoreStatus.End else HomeLoadMoreStatus.Complete
}
