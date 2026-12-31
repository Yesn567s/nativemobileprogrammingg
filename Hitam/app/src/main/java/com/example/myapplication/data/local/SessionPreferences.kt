package com.example.myapplication.data.local

import android.content.Context
import com.example.myapplication.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SessionState(
    val userId: Long? = null,
    val isGuest: Boolean = false,
    val rememberMe: Boolean = true,
    val selectedHub: String = "Jakarta Selatan • Farm Hub 1",
    val selectedCourierArea: String = "Kebayoran Baru, Jakarta • Hub Kebun Barat",
    val customCohereApiKey: String = "",
    val backendBaseUrl: String = DEFAULT_BACKEND_URL
) {
    val isAuthenticatedOrGuest: Boolean
        get() = userId != null || isGuest

    val effectiveCartUserId: Long
        get() = userId ?: 0L

    val activeCohereApiKey: String
        get() = customCohereApiKey.trim().ifEmpty { BuildConfig.COHERE_API_KEY.trim() }

    companion object {
        const val DEFAULT_BACKEND_URL = "http://10.0.2.2:3000/"
    }
}

class SessionPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("agrofresh_session", Context.MODE_PRIVATE)

    private val _session = MutableStateFlow(loadInitialState())
    val session: StateFlow<SessionState> = _session.asStateFlow()

    private fun loadInitialState(): SessionState {
        val remember = prefs.getBoolean(KEY_REMEMBER, true)
        val savedUserId = if (remember && prefs.contains(KEY_USER_ID)) {
            prefs.getLong(KEY_USER_ID, -1L).takeIf { it > 0L }
        } else null
        val savedGuest = remember && prefs.getBoolean(KEY_IS_GUEST, false) && savedUserId == null
        val rawUrl = prefs.getString(KEY_BACKEND_URL, SessionState.DEFAULT_BACKEND_URL)
            ?: SessionState.DEFAULT_BACKEND_URL
        return SessionState(
            userId = savedUserId,
            isGuest = savedGuest,
            rememberMe = remember,
            selectedHub = prefs.getString(KEY_SELECTED_HUB, "Jakarta Selatan • Farm Hub 1")
                ?: "Jakarta Selatan • Farm Hub 1",
            selectedCourierArea = prefs.getString(
                KEY_COURIER_AREA,
                "Kebayoran Baru, Jakarta • Hub Kebun Barat"
            ) ?: "Kebayoran Baru, Jakarta • Hub Kebun Barat",
            customCohereApiKey = prefs.getString(KEY_COHERE_KEY, "") ?: "",
            backendBaseUrl = normalizeBaseUrl(rawUrl)
        )
    }

    fun setLoggedInUser(userId: Long, rememberMe: Boolean) {
        prefs.edit().apply {
            putBoolean(KEY_REMEMBER, rememberMe)
            putBoolean(KEY_IS_GUEST, false)
            if (rememberMe) {
                putLong(KEY_USER_ID, userId)
            } else {
                remove(KEY_USER_ID)
            }
            apply()
        }
        _session.value = _session.value.copy(
            userId = userId,
            isGuest = false,
            rememberMe = rememberMe
        )
    }

    fun enterGuestMode() {
        prefs.edit().apply {
            remove(KEY_USER_ID)
            putBoolean(KEY_IS_GUEST, true)
            apply()
        }
        _session.value = _session.value.copy(
            userId = null,
            isGuest = true
        )
    }

    fun logout() {
        prefs.edit().apply {
            remove(KEY_USER_ID)
            putBoolean(KEY_IS_GUEST, false)
            apply()
        }
        _session.value = _session.value.copy(
            userId = null,
            isGuest = false
        )
    }

    fun updateDeliveryHub(hub: String, courierArea: String) {
        prefs.edit().apply {
            putString(KEY_SELECTED_HUB, hub)
            putString(KEY_COURIER_AREA, courierArea)
            apply()
        }
        _session.value = _session.value.copy(
            selectedHub = hub,
            selectedCourierArea = courierArea
        )
    }

    fun updateCustomCohereKey(apiKey: String) {
        val trimmed = apiKey.trim()
        prefs.edit().putString(KEY_COHERE_KEY, trimmed).apply()
        _session.value = _session.value.copy(customCohereApiKey = trimmed)
    }

    fun updateBackendBaseUrl(url: String) {
        val normalized = normalizeBaseUrl(url)
        prefs.edit().putString(KEY_BACKEND_URL, normalized).apply()
        _session.value = _session.value.copy(backendBaseUrl = normalized)
    }

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_IS_GUEST = "is_guest"
        private const val KEY_REMEMBER = "remember_me"
        private const val KEY_SELECTED_HUB = "selected_hub"
        private const val KEY_COURIER_AREA = "courier_area"
        private const val KEY_COHERE_KEY = "custom_cohere_key"
        private const val KEY_BACKEND_URL = "backend_base_url"

        fun normalizeBaseUrl(raw: String): String {
            val clean = raw.trim().ifEmpty { SessionState.DEFAULT_BACKEND_URL }
            val withScheme = if (clean.startsWith("http://") || clean.startsWith("https://")) {
                clean
            } else {
                "http://$clean"
            }
            return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
        }
    }
}
