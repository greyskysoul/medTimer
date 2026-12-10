package com.futsch1.medtimer.core.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Shared geometry for the phone's floating navigation dock (kept outside the Fragment tree). */
object FloatingNavLayout {
    val Height = 64.dp
    val TopMargin = 12.dp
    val BottomMargin = 12.dp
    val HorizontalMargin = 21.dp
}

/**
 * Bottom space the floating dock occupies, including the system navigation inset. Screens hosted
 * in their own ComposeView cannot receive an app-level CompositionLocal, so they compute it here.
 */
@Composable
fun floatingNavBarInset(): Dp =
    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
        FloatingNavLayout.Height +
        FloatingNavLayout.TopMargin +
        FloatingNavLayout.BottomMargin
