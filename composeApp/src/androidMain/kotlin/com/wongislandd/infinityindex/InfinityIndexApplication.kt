package com.wongislandd.infinityindex

import android.app.Application
import com.wongislandd.infinityindex.infra.di.initializeKoin
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.crashlytics.crashlytics
import com.google.firebase.FirebaseApp
import org.koin.core.component.KoinComponent

class InfinityIndexApplication : Application(), KoinComponent {

    override fun onCreate() {
        super.onCreate()
        initializeKoin(this)
        initializeFirebase()
    }

    private fun initializeFirebase() {
        FirebaseApp.initializeApp(this) ?: return
        Firebase.crashlytics.setCrashlyticsCollectionEnabled(true)
    }
}