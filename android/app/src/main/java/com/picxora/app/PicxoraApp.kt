package com.picxora.app

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.picxora.app.data.local.BackendMode
import com.picxora.app.data.local.SessionManager
import com.picxora.app.data.remote.RetrofitClient
import com.picxora.app.data.repository.FirebasePicxoraRepository
import com.picxora.app.data.repository.PicxoraRepository
import com.picxora.app.data.repository.RemotePicxoraRepository

class PicxoraApp : Application() {
    lateinit var sessionManager: SessionManager
        private set

    lateinit var retrofitClient: RetrofitClient
        private set

    private lateinit var firebaseRepo: FirebasePicxoraRepository
    private lateinit var remoteRepo: RemotePicxoraRepository

    override fun onCreate() {
        super.onCreate()
        sessionManager = SessionManager(this)
        retrofitClient = RetrofitClient(sessionManager)
        firebaseRepo = FirebasePicxoraRepository(this, sessionManager)
        remoteRepo = RemotePicxoraRepository(this, retrofitClient)
    }

    fun repository(): PicxoraRepository =
        if (sessionManager.backendMode.value == BackendMode.FIREBASE) firebaseRepo else remoteRepo

    fun isFirebaseReady(): Boolean =
        FirebaseApp.getApps(this).isNotEmpty() || sessionManager.firebaseConfig.value.isComplete()

    fun signOutAll() {
        if (FirebaseApp.getApps(this).isNotEmpty()) {
            runCatching { FirebaseAuth.getInstance().signOut() }
        }
        sessionManager.clearSession()
    }
}
