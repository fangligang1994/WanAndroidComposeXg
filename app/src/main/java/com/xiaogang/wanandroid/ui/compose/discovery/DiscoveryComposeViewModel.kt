package com.xiaogang.wanandroid.ui.compose.discovery

import com.xiaogang.wanandroid.model.bean.Banner
import com.xiaogang.wanandroid.model.bean.Frequently
import com.xiaogang.wanandroid.model.bean.HotWord
import com.xiaogang.wanandroid.ui.compose.common.ComposeBaseViewModel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DiscoveryUiState(
    val showReload: Boolean = false,
    val isRefreshing: Boolean = false,
    val frequentlyList: List<Frequently> = emptyList(),
    val hotWords: List<HotWord> = emptyList(),
    val banners: List<Banner> = emptyList(),
)

class DiscoveryComposeViewModel : ComposeBaseViewModel() {
    private val repository by lazy { DiscoveryRepository() }

    private val _screenState = MutableStateFlow(DiscoveryUiState())
    val screenState: StateFlow<DiscoveryUiState> = _screenState.asStateFlow()

    init {
        reloadData()
    }

    fun reloadData() {
        launchFlow(
            block = {
                _screenState.update { it.copy(isRefreshing = true, showReload = false) }
                val banners = repository.fetchBanners()
                val hotWords = repository.fetchHotWords()
                val frequentlyList = repository.fetchFrequentlyWebsites()
                _screenState.update {
                    it.copy(
                        banners = banners,
                        hotWords = hotWords,
                        frequentlyList = frequentlyList,
                        isRefreshing = false,
                        showReload = false,
                    )
                }
            },
            error = {
                _screenState.update {
                    it.copy(
                        isRefreshing = false,
                        showReload = it.banners.isEmpty() && it.hotWords.isEmpty() && it.frequentlyList.isEmpty(),
                    )
                }
            },
        )
    }
}
