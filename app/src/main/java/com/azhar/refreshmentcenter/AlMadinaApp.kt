package com.azhar.refreshmentcenter

import android.app.Application
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AlMadinaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize Firebase. The google-services plugin generates default options.
        FirebaseApp.initializeApp(this)
    }
}



