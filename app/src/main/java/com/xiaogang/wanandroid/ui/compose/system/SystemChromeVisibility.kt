package com.xiaogang.wanandroid.ui.compose.system

internal fun SystemUiState.shouldShowCategoryTabs(): Boolean {
    return categories.isNotEmpty()
}
