package com.xiaogang.wanandroid.ui.compose.navigationpage

import com.xiaogang.wanandroid.model.bean.Navigation
import com.xiaogang.wanandroid.ui.compose.common.ComposeBaseViewModel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NavigationUiState(
    val showReload: Boolean = false,
    val isRefreshing: Boolean = false,
    val navigations: List<Navigation> = emptyList(),
)

class NavigationComposeViewModel : ComposeBaseViewModel() {
    private val repository by lazy { NavigationRepository() }

    private val _screenState = MutableStateFlow(NavigationUiState(isRefreshing = true))
    val screenState = _screenState.asStateFlow()

    init {
        reloadData()
    }

    fun reloadData() {
        launchFlow(
            block = {
                _screenState.update { it.copy(isRefreshing = true, showReload = false) }
                val navigations = repository.fetchNavigations()
                _screenState.update {
                    it.copy(
                        navigations = navigations,
                        isRefreshing = false,
                        showReload = false,
                    )
                }
            },
            error = {
                _screenState.update {
                    it.copy(
                        isRefreshing = false,
                        showReload = it.navigations.isEmpty(),
                    )
                }
            },
        )
    }
}
