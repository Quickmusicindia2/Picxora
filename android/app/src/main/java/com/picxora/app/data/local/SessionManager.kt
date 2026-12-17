package com.picxora.app.data.local

import android.content.Context
import com.picxora.app.data.model.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी"),
    HINGLISH("hinglish", "Hinglish");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("picxora_prefs", Context.MODE_PRIVATE)

    private val _token = MutableStateFlow(prefs.getString(KEY_TOKEN, null))
    val token: StateFlow<String?> = _token.asStateFlow()

    private val _currentUser = MutableStateFlow(loadStoredUser())
    val currentUser: StateFlow<UserDto?> = _currentUser.asStateFlow()

    private val _language = MutableStateFlow(
        AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, "hi"))
    )
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _baseUrl = MutableStateFlow(
        normalizeUrl(prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL)
    )
    val baseUrl: StateFlow<String> = _baseUrl.asStateFlow()

    fun saveSession(token: String, user: UserDto) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putLong(KEY_USER_ID, user.id)
            .putString(KEY_USERNAME, user.username)
            .putString(KEY_FULL_NAME, user.fullName)
            .putString(KEY_AVATAR_URL, user.avatarUrl)
            .putString(KEY_BIO, user.bio)
            .apply()
        _token.value = token
        _currentUser.value = user
    }

    fun updateUser(user: UserDto) {
        prefs.edit()
            .putLong(KEY_USER_ID, user.id)
            .putString(KEY_USERNAME, user.username)
            .putString(KEY_FULL_NAME, user.fullName)
            .putString(KEY_AVATAR_URL, user.avatarUrl)
            .putString(KEY_BIO, user.bio)
            .apply()
        _currentUser.value = user
    }

    fun setLanguage(lang: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, lang.code).apply()
        _language.value = lang
    }

    fun setBaseUrl(rawUrl: String) {
        val clean = normalizeUrl(rawUrl)
        prefs.edit().putString(KEY_BASE_URL, clean).apply()
        _baseUrl.value = clean
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USERNAME)
            .remove(KEY_FULL_NAME)
            .remove(KEY_AVATAR_URL)
            .remove(KEY_BIO)
            .apply()
        _token.value = null
        _currentUser.value = null
    }

    fun resolveMediaUrl(path: String?): String {
        if (path.isNullOrBlank()) return ""
        if (path.startsWith("http://") || path.startsWith("https://")) return path
        val base = _baseUrl.value.trimEnd('/')
        val rel = if (path.startsWith("/")) path else "/$path"
        return "$base$rel"
    }

    private fun loadStoredUser(): UserDto? {
        val tok = prefs.getString(KEY_TOKEN, null) ?: return null
        if (tok.isBlank()) return null
        val id = prefs.getLong(KEY_USER_ID, -1L)
        val username = prefs.getString(KEY_USERNAME, null) ?: return null
        val fullName = prefs.getString(KEY_FULL_NAME, username) ?: username
        if (id <= 0L) return null
        return UserDto(
            id = id,
            username = username,
            fullName = fullName,
            bio = prefs.getString(KEY_BIO, "") ?: "",
            avatarUrl = prefs.getString(KEY_AVATAR_URL, "") ?: "",
            preferredLang = prefs.getString(KEY_LANGUAGE, "hi") ?: "hi"
        )
    }

    private fun normalizeUrl(url: String): String {
        val trimmed = url.trim().ifBlank { DEFAULT_BASE_URL }
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "http://$trimmed"
        }
        return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
    }

    companion object {
        const val DEFAULT_BASE_URL = "http://10.0.2.2:4000/"
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_AVATAR_URL = "avatar_url"
        private const val KEY_BIO = "bio"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_BASE_URL = "server_base_url"
    }
}
