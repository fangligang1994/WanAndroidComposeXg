package com.xiaogang.wanandroid.ui.compose.points

import com.xiaogang.wanandroid.model.bean.PointRank
import com.xiaogang.wanandroid.ui.compose.common.ComposeBaseViewModel
import com.xiaogang.wanandroid.ui.compose.home.HomeLoadMoreStatus

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PointsRankUiState(
    val loadMoreStatus: HomeLoadMoreStatus = HomeLoadMoreStatus.Complete,
    val showReload: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val ranks: List<PointRank> = emptyList(),
)

class PointsRankComposeViewModel : ComposeBaseViewModel() {
    private val repository = PointsRankRepository()
    private val _screenState = MutableStateFlow(PointsRankUiState())
    val screenState = _screenState.asStateFlow()

    private var page = INITIAL_PAGE

    init {
        reloadData()
    }

    fun reloadData() {
        launchFlow(
            block = {
                _screenState.update { it.copy(isRefreshing = true, showReload = false) }
                val pagination = repository.fetchPointsRank(INITIAL_PAGE)
                page = pagination.curPage
                _screenState.update {
                    it.copy(
                        ranks = pagination.datas,
                        isRefreshing = false,
                        loadMoreStatus = pagination.toLoadMoreStatus(),
                    )
                }
            },
            error = {
                _screenState.update {
                    it.copy(isRefreshing = false, showReload = it.ranks.isEmpty())
                }
            },
        )
    }

    fun fetchMore() {
        val state = _screenState.value
        if (state.isLoadingMore || state.loadMoreStatus == HomeLoadMoreStatus.End) return
        launchFlow(
            block = {
                _screenState.update { it.copy(isLoadingMore = true, loadMoreStatus = HomeLoadMoreStatus.Loading) }
                val pagination = repository.fetchPointsRank(page + 1)
                page = pagination.curPage
                _screenState.update {
                    it.copy(
                        ranks = it.ranks + pagination.datas,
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

    private companion object {
        const val INITIAL_PAGE = 1
    }
}

private fun <T> com.xiaogang.wanandroid.model.bean.Pagination<T>.toLoadMoreStatus(): HomeLoadMoreStatus {
    return if (offset >= total) HomeLoadMoreStatus.End else HomeLoadMoreStatus.Complete
}
