package com.picxora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.FirebaseApp
import com.picxora.app.data.local.BackendMode
import com.picxora.app.data.local.FirebaseConfig
import com.picxora.app.i18n.LocalStrings
import com.picxora.app.i18n.stringsFor
import com.picxora.app.ui.navigation.PicxoraMainShell
import com.picxora.app.ui.screens.AuthScreen
import com.picxora.app.ui.theme.PicxoraTheme
import com.picxora.app.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as PicxoraApp
        val sessionManager = app.sessionManager

        setContent {
            val language by sessionManager.language.collectAsState()
            val token by sessionManager.token.collectAsState()
            val currentUser by sessionManager.currentUser.collectAsState()
            val baseUrl by sessionManager.baseUrl.collectAsState()
            val backendMode by sessionManager.backendMode.collectAsState()
            val firebaseConfig by sessionManager.firebaseConfig.collectAsState()
            val strings = stringsFor(language)

            val isFirebaseBundled = remember {
                FirebaseApp.getApps(this).isNotEmpty()
            }
            val isFirebaseReady = isFirebaseBundled || firebaseConfig.isComplete()

            val saveBackendSettings: (BackendMode, String, FirebaseConfig) -> Unit =
                { mode, url, fbCfg ->
                    sessionManager.setBackendMode(mode)
                    sessionManager.setBaseUrl(url)
                    sessionManager.saveFirebaseConfig(fbCfg)
                }

            PicxoraTheme {
                CompositionLocalProvider(LocalStrings provides strings) {
                    if (token.isNullOrBlank() || currentUser == null) {
                        val authVm: AuthViewModel = viewModel()
                        val authState by authVm.uiState.collectAsState()
                        AuthScreen(
                            uiState = authState,
                            currentLanguage = language,
                            backendMode = backendMode,
                            currentBaseUrl = baseUrl,
                            firebaseConfig = firebaseConfig,
                            isFirebaseBundled = isFirebaseBundled,
                            isFirebaseReady = isFirebaseReady,
                            onLanguageChange = sessionManager::setLanguage,
                            onBackendSave = saveBackendSettings,
                            onLogin = authVm::login,
                            onRegister = authVm::register,
                            onClearError = authVm::clearError
                        )
                    } else {
                        PicxoraMainShell(
                            currentUser = currentUser!!,
                            currentLanguage = language,
                            backendMode = backendMode,
                            currentBaseUrl = baseUrl,
                            firebaseConfig = firebaseConfig,
                            isFirebaseBundled = isFirebaseBundled,
                            resolveUrl = sessionManager::resolveMediaUrl,
                            onLanguageChange = sessionManager::setLanguage,
                            onBackendSave = saveBackendSettings,
                            onLogout = app::signOutAll
                        )
                    }
                }
            }
        }
    }
}
