package com.example.presucompra

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PresuCompraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Firebase Firestore offline persistence is enabled by default in Android SDK,
        // but can be explicitly configured here if needed via FirebaseFirestoreSettings.
    }
}
