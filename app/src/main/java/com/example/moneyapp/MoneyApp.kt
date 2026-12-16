package com.example.moneyapp

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.initialize
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MoneyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Firebase.initialize(this)
        installAppCheck()
    }
}