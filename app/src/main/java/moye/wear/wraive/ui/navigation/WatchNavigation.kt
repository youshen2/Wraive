package moye.wear.wraive.ui.navigation

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.SwipeToDismissBoxDefaults
import androidx.wear.compose.foundation.SwipeToDismissBoxState
import androidx.wear.compose.foundation.edgeSwipeToDismiss
import androidx.wear.compose.foundation.pager.PagerState
import androidx.wear.compose.foundation.rememberSwipeToDismissBoxState
import androidx.wear.compose.material3.SwipeToDismissBox
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.rememberSwipeDismissableNavHostState
import kotlinx.coroutines.launch
import moye.wear.wraive.compat.DeviceCompatibility

internal class WatchSwipeController(val swipeState: SwipeToDismissBoxState) {
    private val blockers = mutableStateListOf<Any>()
    val allowDismiss: Boolean get() = blockers.isEmpty()

    fun setBlocked(token: Any, blocked: Boolean) {
        if (blocked) {
            if (token !in blockers) blockers.add(token)
        } else {
            blockers.remove(token)
        }
    }
}

internal val LocalWatchSwipeController = staticCompositionLocalOf<WatchSwipeController?> { null }
internal val LocalWatchActiveRouteId = staticCompositionLocalOf<String?> { null }

@Composable
internal fun Modifier.watchPagerSwipe(pagerState: PagerState, routeId: String?): Modifier {
    val controller = LocalWatchSwipeController.current
    val activeRouteId = LocalWatchActiveRouteId.current
    val isTopDestination = routeId == null || activeRouteId == routeId
    val token = remember { Any() }
    val scope = rememberCoroutineScope()

    val blockDismiss by remember(pagerState, isTopDestination) {
        derivedStateOf {
            isTopDestination && (
                pagerState.currentPage > 0 ||
                    pagerState.targetPage > 0 ||
                    pagerState.isScrollInProgress
                )
        }
    }

    LaunchedEffect(controller, token, blockDismiss) {
        controller?.setBlocked(token, blockDismiss)
    }
    DisposableEffect(controller, token) {
        onDispose { controller?.setBlocked(token, false) }
    }

    BackHandler(enabled = isTopDestination && pagerState.currentPage > 0) {
        scope.launch {
            pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
        }
    }

    val edgeModifier = if (controller != null && DeviceCompatibility.supportsSwipeToDismiss) {
        edgeSwipeToDismiss(
            swipeToDismissBoxState = controller.swipeState,
            edgeWidth = if (pagerState.currentPage == 0) SwipeToDismissBoxDefaults.EdgeWidth else 0.dp
        )
    } else {
        Modifier
    }

    return this
        .then(if (blockDismiss) Modifier.systemGestureExclusion() else Modifier)
        .then(edgeModifier)
}

@Composable
internal fun WatchNavHost(
    navController: NavHostController,
    startDestination: String,
    builder: NavGraphBuilder.() -> Unit
) {
    val entry by navController.currentBackStackEntryFlow.collectAsState(
        initial = navController.currentBackStackEntry
    )
    val canPop = remember(entry) { navController.previousBackStackEntry != null }
    val swipeSupported = DeviceCompatibility.supportsSwipeToDismiss
    // From API 36 Wear Navigation relies on system predictive gestures; some watches leave
    // horizontal drags to the app instead. Preserve Xiaomi Watch 5 system-back compatibility.
    val platformBackHost = Build.VERSION.SDK_INT >= 36
    val outerSwipeEnabled = swipeSupported && platformBackHost && canPop
    val outerSwipeState = rememberSwipeToDismissBoxState()
    val navSwipeState = rememberSwipeToDismissBoxState()
    val navHostState = rememberSwipeDismissableNavHostState(navSwipeState)
    val activeSwipeState = if (outerSwipeEnabled) outerSwipeState else navSwipeState
    val controller = remember(activeSwipeState) { WatchSwipeController(activeSwipeState) }

    val popBack: () -> Unit = {
        if (navController.previousBackStackEntry != null) {
            navController.popBackStack()
        }
    }

    BackHandler(enabled = canPop && (!swipeSupported || platformBackHost), onBack = popBack)

    CompositionLocalProvider(
        LocalWatchSwipeController provides controller,
        LocalWatchActiveRouteId provides entry?.id
    ) {
        if (outerSwipeEnabled) {
            SwipeToDismissBox(
                state = outerSwipeState,
                onDismissed = popBack,
                userSwipeEnabled = controller.allowDismiss
            ) { isBackground ->
                if (!isBackground) {
                    SwipeDismissableNavHost(
                        navController = navController,
                        startDestination = startDestination,
                        state = navHostState,
                        userSwipeEnabled = false,
                        builder = builder
                    )
                }
            }
        } else {
            SwipeDismissableNavHost(
                navController = navController,
                startDestination = startDestination,
                state = navHostState,
                userSwipeEnabled = swipeSupported && !platformBackHost && controller.allowDismiss,
                builder = builder
            )
        }
    }
}
