package com.example.travelapp.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.travelapp.R
import com.example.travelapp.feature.community.CommunityScreen
import com.example.travelapp.feature.discover.DiscoverScreen
import com.example.travelapp.feature.home.HomeScreen
import com.example.travelapp.feature.itinerary.ItineraryScreen
import com.example.travelapp.feature.map.MapScreen
import com.example.travelapp.feature.profile.ProfileScreen

private enum class Tab(val route: String, val label: Int, val icon: Int) {
    Home("home", R.string.tab_home, R.drawable.ic_home),
    Discover("discover", R.string.tab_discover, R.drawable.ic_discover),
    Map("map", R.string.tab_map, R.drawable.ic_map),
    Itinerary("itinerary", R.string.tab_itinerary, R.drawable.ic_itinerary),
    Community("community", R.string.tab_community, R.drawable.ic_community),
    Profile("profile", R.string.tab_profile, R.drawable.ic_profile),
}

@Composable
fun TravelApp() {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    val selected = entry?.destination?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        modifier = Modifier.testTag("tab_${tab.route}"),
                        selected = selected,
                        onClick = { if (!selected) navController.openTab(tab) },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(stringResource(tab.label)) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Tab.Home.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(Tab.Home.route) {
                HomeScreen(
                    onDiscover = { navController.openTab(Tab.Discover) },
                    onItinerary = { navController.openTab(Tab.Itinerary) },
                )
            }
            composable(Tab.Discover.route) { DiscoverScreen() }
            composable(Tab.Map.route) { MapScreen() }
            composable(Tab.Itinerary.route) { ItineraryScreen() }
            composable(Tab.Community.route) { CommunityScreen() }
            composable(Tab.Profile.route) { ProfileScreen() }
        }
    }
}

private fun NavController.openTab(tab: Tab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
