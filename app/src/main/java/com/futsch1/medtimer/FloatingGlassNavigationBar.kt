package com.futsch1.medtimer

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.futsch1.medtimer.core.ui.FloatingNavLayout
import com.futsch1.medtimer.core.ui.R as CoreUiR
import com.futsch1.medtimer.feature.ui.R as FeatureUiR
import com.futsch1.medtimer.liquid.LiquidBottomTab
import com.futsch1.medtimer.liquid.LiquidBottomTabs
import com.futsch1.medtimer.liquid.LocalLiquidBottomTabVisible
import com.kyant.backdrop.Backdrop

internal data class TopLevelNavItem(
    val destinationId: Int,
    val iconRes: Int,
    val labelRes: Int,
    val descriptionRes: Int,
    val testTag: String,
)

// Tab order for the bar and rail. Destination ids come from the nav graph in :feature:ui.
internal val NAV_ITEMS = listOf(
    TopLevelNavItem(
        FeatureUiR.id.overviewTab,
        CoreUiR.drawable.calendar_event,
        CoreUiR.string.tab_overview,
        CoreUiR.string.overview_tab_description,
        NavTestTags.OVERVIEW,
    ),
    TopLevelNavItem(
        FeatureUiR.id.medicinesTab,
        CoreUiR.drawable.capsule,
        CoreUiR.string.tab_medicine,
        CoreUiR.string.medicines_tab_description,
        NavTestTags.MEDICINES,
    ),
    TopLevelNavItem(
        FeatureUiR.id.statisticsTab,
        CoreUiR.drawable.bar_chart,
        CoreUiR.string.analysis,
        CoreUiR.string.statistics_tab_description,
        NavTestTags.STATISTICS,
    ),
)

/**
 * Phone navigation as the real liquid-glass dock: the selected tab is a lens that slides over the
 * page backdrop, with blur/refraction supplied by the Apache-2.0 Backdrop library.
 */
@Composable
internal fun FloatingGlassNavigationBar(
    items: List<TopLevelNavItem>,
    selectedDestinationId: Int,
    onItemClick: (TopLevelNavItem) -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
) {
    val selectedIndex = items.indexOfFirst { it.destinationId == selectedDestinationId }.coerceAtLeast(0)
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    LiquidBottomTabs(
        selectedTabIndex = selectedIndex,
        onTabSelected = { index -> items.getOrNull(index)?.let(onItemClick) },
        backdrop = backdrop,
        tabsCount = items.size,
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(
                start = FloatingNavLayout.HorizontalMargin,
                end = FloatingNavLayout.HorizontalMargin,
                top = FloatingNavLayout.TopMargin,
                bottom = FloatingNavLayout.BottomMargin,
            )
            .fillMaxWidth(),
    ) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            val visible = LocalLiquidBottomTabVisible.current
            val tint = when {
                selected -> MaterialTheme.colorScheme.primary
                isDark -> Color.White
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            LiquidBottomTab(
                selected = selected,
                onClick = { onItemClick(item) },
                modifier = if (visible) Modifier.testTag(item.testTag) else Modifier,
            ) {
                Icon(
                    painter = painterResource(item.iconRes),
                    contentDescription = stringResource(item.descriptionRes),
                    tint = tint,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = stringResource(item.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
