package com.example.travelapp.core.model

/** Provider-neutral WGS 84 position. Provider coordinate conversion belongs in the adapter. */
data class GeoPoint(val latitude: Double, val longitude: Double) {
    init {
        require(latitude in -90.0..90.0)
        require(longitude in -180.0..180.0)
    }
}
