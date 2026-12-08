package com.example.travelapp.feature.home.data

import javax.inject.Inject

enum class HomeAction {
    Discover,
    Itinerary,
}

class HomeRepository @Inject constructor() {
    fun actions(): List<HomeAction> = listOf(HomeAction.Discover, HomeAction.Itinerary)
}
