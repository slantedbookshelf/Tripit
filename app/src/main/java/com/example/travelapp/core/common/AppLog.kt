package com.example.travelapp.core.common

import android.util.Log
import com.example.travelapp.BuildConfig

internal object AppLog {
    fun debug(message: String) {
        if (BuildConfig.DEBUG) Log.d("TravelApp", message)
    }
}
