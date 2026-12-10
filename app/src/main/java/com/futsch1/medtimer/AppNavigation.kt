package com.futsch1.medtimer

import android.graphics.Rect
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidViewBinding
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.fragment.NavHostFragment
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import com.futsch1.medtimer.core.ui.FloatingNavLayout
import com.futsch1.medtimer.databinding.ContentMainBinding
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

/**
 * Brings the focused View back into view once the content has shrunk above the keyboard. Below API 30 the
 * keyboard insets arrive in one step, and a NestedScrollView then keeps a scroll position that leaves the
 * focused field underneath the keyboard. From API 30 on it already stays in view; this is then a no-op.
 */
@Composable
private fun KeepFocusedViewAboveKeyboard() {
    val view = LocalView.current
    val imeVisible = WindowInsets.isImeVisible
    LaunchedEffect(imeVisible) {
        if (imeVisible) {
            // Wait for the layout that applies the keyboard padding.
            withFrameNanos {}
            view.rootView.findFocus()
                ?.let { it.requestRectangleOnScreen(Rect(0, 0, it.width, it.height)) }
        }
    }
}

/**
 * Nav items are addressed by tag in both layouts: the floating bar and the rail render their own
 * items, so each item stays addressable by its own tag.
 */
object NavTestTags {
    const val OVERVIEW = "nav_overview"
    const val MEDICINES = "nav_medicines"
    const val STATISTICS = "nav_statistics"
}

/**
 * Maps the window to a navigation layout: a side rail once the window is at least Medium width
 * (>= 600dp), a bottom bar below that. This intentionally keys on width only, overriding
 * NavigationSuiteScaffold's default (which falls back to a bottom bar when the height is compact —
 * i.e. a landscape phone — the opposite of what we want here).
 */
fun navSuiteType(windowAdaptiveInfo: WindowAdaptiveInfo): NavigationSuiteType =
    if (windowAdaptiveInfo.windowSizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND)) {
        NavigationSuiteType.NavigationRail
    } else {
        NavigationSuiteType.NavigationBar
    }

private val TOP_LEVEL_IDS = NAV_ITEMS.map { it.destinationId }.toSet()

/** Resolves a destination to a top-level id; child destinations return 0. */
internal fun topLevelDestinationId(destination: NavDestination): Int =
    destination.hierarchy.firstOrNull { it.id in TOP_LEVEL_IDS }?.id ?: 0

/**
 * Top-level navigation as an adaptive bar/rail. Each destination renders its own top app bar, so the
 * shell holds nothing but the Fragment NavHost; [onContentBound] hands it back to the activity for
 * wiring. Selection follows the NavController's current destination.
 *
 * Phones get the floating glass pill; wider windows keep the Navigation Rail. Both host the same
 * [NavHostContent], so the Fragment navigation graph is mounted once either way.
 */
@Composable
fun AppNavigationScaffold(
    onContentBound: (NavHostFragment) -> Unit,
    onNavItemClick: (NavController, Int) -> Unit,
) {
    var navController by remember { mutableStateOf<NavController?>(null) }
    // Start on the overview id: the destination listener only reports later changes, and the
    // overview needs its edge-to-edge, content-behind-dock layout from the first frame.
    var currentDestinationId by remember { mutableIntStateOf(NAV_ITEMS.first().destinationId) }

    val navigationSuiteType = navSuiteType(currentWindowAdaptiveInfoV2())

    // The keyboard inset shrinks the Fragment content above the keyboard so scroll containers can
    // bring the focused field into view. It applies only while this window has focus, so a keyboard
    // for a dialog window does not shrink the screen behind the dialog.
    val keyboard =
        if (LocalWindowInfo.current.isWindowFocused) WindowInsets.ime else WindowInsets(0)

    if (navigationSuiteType == NavigationSuiteType.NavigationBar) {
        val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val reservedForBar = FloatingNavLayout.Height +
            FloatingNavLayout.TopMargin +
            FloatingNavLayout.BottomMargin +
            navigationBarInset
        val colorScheme = MaterialTheme.colorScheme
        val backdrop = rememberLayerBackdrop()
        val overviewId = NAV_ITEMS.first().destinationId
        Box(Modifier.fillMaxSize()) {
            // The dock samples this layer, so the background and the Fragment content behind it
            // are blurred/refracted instead of being painted as a separate footer strip.
            Box(
                Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    .background(colorScheme.surfaceContainerLow),
            ) {
                NavHostContent(
                    navController = navController,
                    onNavControllerReady = { navController = it },
                    onDestinationChanged = { currentDestinationId = it },
                    onContentBound = onContentBound,
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(
                            WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                        )
                        .windowInsetsPadding(keyboard)
                        .padding(bottom = if (currentDestinationId == overviewId) 0.dp else reservedForBar),
                )
            }
            FloatingGlassNavigationBar(
                items = NAV_ITEMS,
                selectedDestinationId = currentDestinationId,
                onItemClick = { item -> navController?.let { onNavItemClick(it, item.destinationId) } },
                backdrop = backdrop,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    } else {
        NavigationSuiteScaffold(
            navigationSuiteItems = {
                NAV_ITEMS.forEach { navItem ->
                    item(
                        selected = currentDestinationId == navItem.destinationId,
                        onClick = { navController?.let { onNavItemClick(it, navItem.destinationId) } },
                        icon = {
                            Icon(
                                painterResource(navItem.iconRes),
                                contentDescription = stringResource(navItem.descriptionRes),
                            )
                        },
                        label = { Text(stringResource(navItem.labelRes)) },
                        modifier = Modifier.testTag(navItem.testTag),
                    )
                }
            },
            layoutType = navigationSuiteType,
        ) {
            // NavigationSuiteScaffold already consumes the space its rail occupies, so padding the
            // full system bars here resolves to exactly the sides the content still has to avoid.
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.systemBars.union(keyboard)),
            ) {
                NavHostContent(
                    navController = navController,
                    onNavControllerReady = { navController = it },
                    onDestinationChanged = { currentDestinationId = it },
                    onContentBound = onContentBound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }
        }
    }
}

/** The Fragment NavHost plus the keyboard-reveal effect; shared by the bar and rail layouts. */
@Composable
private fun NavHostContent(
    navController: NavController?,
    onNavControllerReady: (NavController) -> Unit,
    onDestinationChanged: (Int) -> Unit,
    onContentBound: (NavHostFragment) -> Unit,
    modifier: Modifier = Modifier,
) {
    KeepFocusedViewAboveKeyboard()
    AndroidViewBinding(ContentMainBinding::inflate, modifier = modifier) {
        // The update block runs on every recomposition; set up exactly once.
        if (navController == null) {
            val fragment = root.getFragment<NavHostFragment>()
            val controller = fragment.navController
            controller.addOnDestinationChangedListener { _, destination, _ ->
                topLevelDestinationId(destination).takeIf { it != 0 }?.let(onDestinationChanged)
            }
            onNavControllerReady(controller)
            onContentBound(fragment)
        }
    }
}
