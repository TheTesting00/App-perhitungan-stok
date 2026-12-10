package com.gudangnexus.app

import android.app.Application
import com.google.firebase.FirebaseApp

class GudangApp : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }
    }
}
