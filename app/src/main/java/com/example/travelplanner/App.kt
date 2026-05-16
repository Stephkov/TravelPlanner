package com.example.travelplanner

import android.app.Application
import com.example.travelplanner.utilities.ImageLoader

class App: Application() {
    override fun onCreate() {
        super.onCreate()
        ImageLoader.init(this)
    }
}