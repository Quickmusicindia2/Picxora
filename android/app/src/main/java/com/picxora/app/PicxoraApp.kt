package com.picxora.app

import android.app.Application
import com.picxora.app.data.local.SessionManager
import com.picxora.app.data.remote.RetrofitClient

class PicxoraApp : Application() {
    lateinit var sessionManager: SessionManager
        private set

    lateinit var retrofitClient: RetrofitClient
        private set

    override fun onCreate() {
        super.onCreate()
        sessionManager = SessionManager(this)
        retrofitClient = RetrofitClient(sessionManager)
    }
}
