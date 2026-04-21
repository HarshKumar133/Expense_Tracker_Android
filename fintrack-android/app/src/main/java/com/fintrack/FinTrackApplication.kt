package com.fintrack

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * FinTrack Application class
 * Initializes Hilt dependency injection
 */
@HiltAndroidApp
class FinTrackApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        // Initialize any app-wide services here
    }
}
