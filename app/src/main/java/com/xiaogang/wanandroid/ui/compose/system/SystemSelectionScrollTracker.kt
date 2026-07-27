package com.xiaogang.wanandroid.ui.compose.system

internal class SystemSelectionScrollTracker {
    private var lastSelection: SystemSelection? = null

    fun shouldScrollToTop(parent: Int, child: Int): Boolean {
        val selection = SystemSelection(parent = parent, child = child)
        val previousSelection = lastSelection
        lastSelection = selection
        return previousSelection != null && previousSelection != selection
    }
}

private data class SystemSelection(
    val child: Int,
    val parent: Int,
)
