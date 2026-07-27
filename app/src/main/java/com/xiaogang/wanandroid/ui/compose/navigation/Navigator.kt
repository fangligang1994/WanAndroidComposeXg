package com.xiaogang.wanandroid.ui.compose.navigation

class Navigator(
    private val state: NavigationState,
    private val onChanged: () -> Unit,
) {
    val currentTopLevelRoute: AppRoute
        get() = state.currentTopLevelRoute

    val backStack: List<AppRoute>
        get() = state.visibleBackStack()

    fun switchTopLevel(route: AppRoute) {
        state.switchTopLevel(route)
        onChanged()
    }

    fun navigate(route: AppRoute) {
        state.navigate(route)
        onChanged()
    }

    fun replace(route: AppRoute) {
        state.replace(route)
        onChanged()
    }

    fun goBack(): Boolean {
        val handled = state.goBack()
        if (handled) onChanged()
        return handled
    }
}
