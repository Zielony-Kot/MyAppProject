package com.example.mypets

import android.app.Application
import com.example.mypets.di.AppContainer
import com.example.mypets.notifications.NotificationHelper

/** Klasa aplikacji – tworzy kontener zależności i kanał powiadomień przy starcie. */
class MyPetsApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannel(this)
    }
}
