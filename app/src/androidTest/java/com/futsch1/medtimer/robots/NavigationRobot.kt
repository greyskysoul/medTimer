package com.futsch1.medtimer.robots

import androidx.compose.ui.test.assertIsSelected
import com.futsch1.medtimer.NavTestTags

/**
 * The bottom navigation. Tapping Overview while it is already shown resets its day to today.
 *
 * The tabs are selected by tag: the floating bar and the rail are different containers, so each item
 * carries its own tag instead of living in a shared navigation container to scope them to.
 */
class NavigationRobot(private val ui: ComposeUi) {

    fun toOverview() = ui.scope(NavTestTags.OVERVIEW).clickSelf()

    fun toMedicines() = ui.scope(NavTestTags.MEDICINES).clickSelf()

    fun toAnalysis() = ui.scope(NavTestTags.STATISTICS).clickSelf()

    fun assertOverviewShown() {
        ui.scope(NavTestTags.OVERVIEW).self().assertIsSelected()
    }

    fun assertMedicinesShown() {
        ui.scope(NavTestTags.MEDICINES).self().assertIsSelected()
    }
}
