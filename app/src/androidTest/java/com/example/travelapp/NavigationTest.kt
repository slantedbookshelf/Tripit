package com.example.travelapp

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomBarOpensEachScreenAndUpdatesSelection() {
        assertScreen("home", R.string.home_title)
        visit("discover", R.string.discover_placeholder)
        visit("map", R.string.map_placeholder)
        visit("itinerary", R.string.itinerary_placeholder)
        visit("community", R.string.community_placeholder)
        visit("profile", R.string.profile_placeholder)
        visit("home", R.string.home_title)
    }

    @Test
    fun homeShortcutsShareTabNavigationAndBackReturnsHome() {
        compose.onNodeWithText(compose.activity.getString(R.string.home_discover)).performClick()
        assertScreen("discover", R.string.discover_placeholder)
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        assertScreen("home", R.string.home_title)
        compose.onNodeWithText(compose.activity.getString(R.string.home_itinerary)).performClick()
        assertScreen("itinerary", R.string.itinerary_placeholder)
    }

    private fun visit(route: String, @StringRes heading: Int) {
        compose.onNodeWithTag("tab_$route").performClick()
        assertScreen(route, heading)
    }

    private fun assertScreen(route: String, @StringRes heading: Int) {
        compose.onNodeWithTag("tab_$route").assertIsSelected()
        compose.onNodeWithText(compose.activity.getString(heading)).assertExists()
    }
}
