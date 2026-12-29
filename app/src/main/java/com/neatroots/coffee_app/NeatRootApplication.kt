package com.neatroots.coffee_app

import android.app.Application
import com.neatroots.coffee_app.di.AppContainer

class NeatRootApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.initialize(this)
    }
}
