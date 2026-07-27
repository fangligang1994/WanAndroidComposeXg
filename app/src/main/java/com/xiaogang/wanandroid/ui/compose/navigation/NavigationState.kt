package com.xiaogang.wanandroid.ui.compose.navigation

class NavigationState(
    private val startRoute: AppRoute,
    topLevelRoutes: Set<AppRoute>,
) {
    private val topLevelRoutes = topLevelRoutes.toSet()
    private val backStacks = topLevelRoutes.associateWith { mutableListOf(it) }.toMutableMap()
    private val retainedTopLevelRoutes = mutableListOf(startRoute)

    var currentTopLevelRoute: AppRoute = startRoute
        private set

    fun switchTopLevel(route: AppRoute) {
        require(route in topLevelRoutes) { "Route $route is not a top-level route" }
        if (route !in retainedTopLevelRoutes) {
            retainedTopLevelRoutes.add(route)
        }
        currentTopLevelRoute = route
    }

    fun navigate(route: AppRoute) {
        if (route in topLevelRoutes) {
            switchTopLevel(route)
        } else {
            backStacks.getValue(currentTopLevelRoute).add(route)
        }
    }

    fun replace(route: AppRoute) {
        val stack = backStacks.getValue(currentTopLevelRoute)
        if (stack.size == 1) {
            navigate(route)
        } else {
            stack[stack.lastIndex] = route
        }
    }

    fun goBack(): Boolean {
        val currentStack = backStacks.getValue(currentTopLevelRoute)
        return when {
            currentStack.size > 1 -> {
                currentStack.removeAt(currentStack.lastIndex)
                true
            }
            currentTopLevelRoute != startRoute -> {
                currentTopLevelRoute = startRoute
                true
            }
            else -> false
        }
    }

    fun visibleBackStack(): List<AppRoute> {
        return buildList {
            retainedTopLevelRoutes
                .filterNot { it == currentTopLevelRoute }
                .forEach { route -> addAll(backStacks.getValue(route)) }
            addAll(backStacks.getValue(currentTopLevelRoute))
        }
    }
}
