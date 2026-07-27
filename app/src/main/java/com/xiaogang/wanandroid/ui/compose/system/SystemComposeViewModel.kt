package com.xiaogang.wanandroid.ui.compose.system

import com.xiaogang.wanandroid.model.bean.Article
import com.xiaogang.wanandroid.model.bean.Category
import com.xiaogang.wanandroid.model.bean.Pagination
import com.xiaogang.wanandroid.model.store.UserInfoStore
import com.xiaogang.wanandroid.model.store.isLogin
import com.xiaogang.wanandroid.ui.compose.common.CollectRepository
import com.xiaogang.wanandroid.ui.compose.common.ComposeBaseViewModel
import com.xiaogang.wanandroid.ui.compose.home.HomeLoadMoreStatus


import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SystemUiState(
    val loadMoreStatus: HomeLoadMoreStatus = HomeLoadMoreStatus.Complete,
    val showListReload: Boolean = false,
    val showReload: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoading: Boolean = false,
    val articles: List<Article> = emptyList(),
    val selectedChildren: Map<Int, Int> = emptyMap(),
    val selectedParent: Int = 0,
    val categories: List<Category> = emptyList(),
) {
    val children: List<Category>
        get() = categories.getOrNull(selectedParent)?.children.orEmpty()

    val selectedChild: Int
        get() = selectedChildren[selectedParent] ?: 0
}

sealed interface SystemSignal {
    data object OpenLoginForCollect : SystemSignal
}

private data class SystemParentCache(
    val loadMoreStatus: HomeLoadMoreStatus = HomeLoadMoreStatus.Complete,
    val showListReload: Boolean = false,
    val loaded: Boolean = false,
    val page: Int = 0,
    val articles: List<Article> = emptyList(),
    val selectedChild: Int = 0,
)

class SystemComposeViewModel : ComposeBaseViewModel() {
    private val systemRepository = SystemRepository()
    private val pagerRepository = SystemPagerRepository()
    private val collectRepository = CollectRepository()

    private val _screenState = MutableStateFlow(SystemUiState(isLoading = true))
    val screenState = _screenState.asStateFlow()

    private val _systemSignals = MutableSharedFlow<SystemSignal>()
    val systemEvents = _systemSignals.asSharedFlow()

    private val parentCaches = mutableMapOf<Int, SystemParentCache>()
    private var categoryJob: Job? = null
    private var articleRefreshJob: Job? = null

    init {
        reloadCategories()
    }

    private fun displayParentCache(parentIndex: Int, cache: SystemParentCache) {
        _screenState.update {
            it.copy(
                selectedParent = parentIndex,
                selectedChildren = it.selectedChildren + (parentIndex to cache.selectedChild),
                articles = cache.articles,
                isRefreshing = false,
                isLoadingMore = false,
                showListReload = cache.showListReload,
                loadMoreStatus = cache.loadMoreStatus,
            )
        }
    }

    private fun updateCollectState(id: Long, collect: Boolean) {
        parentCaches.replaceAll { _, cache ->
            cache.copy(
                articles = cache.articles.map { article ->
                    if (article.id == id) article.copy(collect = collect) else article
                },
            )
        }
        _screenState.update { state ->
            state.copy(
                articles = state.articles.map { article ->
                    if (article.id == id) article.copy(collect = collect) else article
                },
            )
        }
    }

    private fun currentChildId(state: SystemUiState): Int? {
        return state.children.getOrNull(state.selectedChild)?.id
    }

    fun reloadCategories() {
        categoryJob?.cancel()
        categoryJob = launchFlow(
            block = {
                _screenState.update { it.copy(isLoading = it.categories.isEmpty(), showReload = false) }
                val categories = systemRepository.fetchArticleCategories()
                    .filter { it.children.isNotEmpty() }
                _screenState.update {
                    it.copy(
                        categories = categories,
                        selectedParent = it.selectedParent.coerceAtMost((categories.size - 1).coerceAtLeast(0)),
                        isLoading = false,
                        showReload = false,
                    )
                }
                reloadArticles(clearList = true)
            },
            error = {
                _screenState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        showReload = it.categories.isEmpty(),
                    )
                }
            },
        )
    }

    fun selectParent(index: Int) {
        val state = _screenState.value
        if (index == state.selectedParent || index !in state.categories.indices) return
        val cache = parentCaches[index] ?: SystemParentCache()
        displayParentCache(index, cache)
        if (!cache.loaded) {
            reloadArticles(clearList = true)
        }
    }

    fun selectChild(index: Int) {
        val state = _screenState.value
        if (index == state.selectedChild || index !in state.children.indices) return
        parentCaches[state.selectedParent] = SystemParentCache(selectedChild = index)
        _screenState.update {
            it.copy(
                selectedChildren = it.selectedChildren + (it.selectedParent to index),
                articles = emptyList(),
                showListReload = false,
                loadMoreStatus = HomeLoadMoreStatus.Complete,
            )
        }
        reloadArticles(clearList = true)
    }

    fun selectCategory(parentIndex: Int, childIndex: Int) {
        val state = _screenState.value
        val parent = state.categories.getOrNull(parentIndex) ?: return
        if (childIndex !in parent.children.indices) return
        if (parentIndex == state.selectedParent && childIndex == state.selectedChild) return
        val oldCache = parentCaches[parentIndex] ?: SystemParentCache()
        val newCache = if (oldCache.selectedChild == childIndex) {
            oldCache
        } else {
            SystemParentCache(selectedChild = childIndex)
        }
        parentCaches[parentIndex] = newCache
        displayParentCache(parentIndex, newCache)
        if (!newCache.loaded) {
            reloadArticles(clearList = true)
        }
    }

    fun reloadArticles(clearList: Boolean = false) {
        val state = _screenState.value
        val parentIndex = state.selectedParent
        val selectedChild = state.selectedChild
        val cid = currentChildId(state) ?: return
        articleRefreshJob?.cancel()
        articleRefreshJob = launchFlow(
            block = {
                _screenState.update {
                    it.copy(
                        articles = if (clearList) emptyList() else it.articles,
                        isRefreshing = true,
                        showListReload = false,
                    )
                }
                val pagination = pagerRepository.fetchArticleListByCid(0, cid)
                val cache = SystemParentCache(
                    selectedChild = selectedChild,
                    articles = pagination.datas,
                    page = pagination.curPage,
                    loaded = true,
                    loadMoreStatus = pagination.toLoadMoreStatus(),
                )
                parentCaches[parentIndex] = cache
                _screenState.update {
                    if (it.selectedParent == parentIndex && it.selectedChild == selectedChild) {
                        it.copy(
                            articles = cache.articles,
                            isRefreshing = false,
                            showListReload = false,
                            loadMoreStatus = cache.loadMoreStatus,
                        )
                    } else {
                        it
                    }
                }
            },
            error = {
                val cache = SystemParentCache(
                    selectedChild = selectedChild,
                    loaded = true,
                    showListReload = parentCaches[parentIndex].orEmptyArticles() && _screenState.value.categories.isNotEmpty(),
                )
                parentCaches[parentIndex] = cache
                _screenState.update {
                    if (it.selectedParent == parentIndex && it.selectedChild == selectedChild) {
                        it.copy(
                            isRefreshing = false,
                            showListReload = cache.showListReload,
                        )
                    } else {
                        it
                    }
                }
            },
        )
    }

    fun fetchMore() {
        val state = _screenState.value
        val parentIndex = state.selectedParent
        val selectedChild = state.selectedChild
        val cache = parentCaches[parentIndex] ?: SystemParentCache(selectedChild = selectedChild)
        val cid = currentChildId(state) ?: return
        if (state.isLoadingMore || state.loadMoreStatus == HomeLoadMoreStatus.End) return
        launchFlow(
            block = {
                _screenState.update { it.copy(isLoadingMore = true, loadMoreStatus = HomeLoadMoreStatus.Loading) }
                val pagination = pagerRepository.fetchArticleListByCid(cache.page, cid)
                val newCache = cache.copy(
                    articles = cache.articles + pagination.datas,
                    page = pagination.curPage,
                    loaded = true,
                    showListReload = false,
                    loadMoreStatus = pagination.toLoadMoreStatus(),
                )
                parentCaches[parentIndex] = newCache
                _screenState.update {
                    if (it.selectedParent == parentIndex && it.selectedChild == selectedChild) {
                        it.copy(
                            articles = newCache.articles,
                            isLoadingMore = false,
                            loadMoreStatus = newCache.loadMoreStatus,
                        )
                    } else {
                        it
                    }
                }
            },
            error = {
                val newCache = cache.copy(
                    loaded = true,
                    showListReload = false,
                    loadMoreStatus = HomeLoadMoreStatus.Error,
                )
                parentCaches[parentIndex] = newCache
                _screenState.update {
                    if (it.selectedParent == parentIndex && it.selectedChild == selectedChild) {
                        it.copy(
                            isLoadingMore = false,
                            loadMoreStatus = HomeLoadMoreStatus.Error,
                        )
                    } else {
                        it
                    }
                }
            },
        )
    }

    fun handleCollectAction(article: Article) {
        launchFlow(block = {
            if (!isLogin()) {
                _systemSignals.emit(SystemSignal.OpenLoginForCollect)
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

private fun <T> Pagination<T>.toLoadMoreStatus(): HomeLoadMoreStatus {
    return if (offset >= total) HomeLoadMoreStatus.End else HomeLoadMoreStatus.Complete
}

private fun SystemParentCache?.orEmptyArticles(): Boolean {
    return this == null || articles.isEmpty()
}
