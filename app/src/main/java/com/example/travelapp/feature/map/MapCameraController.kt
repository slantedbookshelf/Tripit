package com.example.travelapp.feature.map

import com.example.travelapp.core.model.GeoPoint

/** The UI-side map adapter owns SDK lifecycle and converts coordinates at its boundary. */
interface MapCameraController {
    fun centerOn(point: GeoPoint)
}
