package com.elifsi.evrry.consumer.security

import android.content.Context
import android.content.SharedPreferences
import com.elifsi.evrry.consumer.model.UserProfile
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Client Session Persistence Manager
 * Securely stores authenticated user profile and tokens in device SharedPreferences.
 * Prevents unwanted logouts when the app process is terminated or backgrounded.
 * Platform: Evrry Super App (Consumer Android)
 * Elifsi Technologies Private Limited
 */
object SessionManager {
    private const val PREF_NAME = "evrry_consumer_session"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_HAS_SEEN_ONBOARDING = "has_seen_onboarding"
    private const val KEY_USER_PROFILE = "user_profile_json"
    private const val KEY_AUTH_TOKEN = "auth_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"

    private var prefs: SharedPreferences? = null

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        }
    }

    fun saveSession(user: UserProfile, token: String? = null) {
        prefs?.edit()?.apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_USER_PROFILE, json.encodeToString(user))
            putString(KEY_AUTH_TOKEN, token ?: "jwt_session_${user.id}")
            apply()
        }
    }

    fun getUserProfile(): UserProfile? {
        val raw = prefs?.getString(KEY_USER_PROFILE, null) ?: return null
        return try {
            json.decodeFromString<UserProfile>(raw)
        } catch (_: Exception) {
            null
        }
    }

    fun hasActiveSession(): Boolean {
        val isLoggedIn = prefs?.getBoolean(KEY_IS_LOGGED_IN, false) == true
        return isLoggedIn && getUserProfile() != null
    }

    fun getAuthToken(): String? {
        return prefs?.getString(KEY_AUTH_TOKEN, null)
    }

    fun clearSession() {
        prefs?.edit()?.apply {
            remove(KEY_IS_LOGGED_IN)
            remove(KEY_USER_PROFILE)
            remove(KEY_AUTH_TOKEN)
            remove(KEY_REFRESH_TOKEN)
            apply()
        }
    }

    fun setHasSeenOnboarding(seen: Boolean) {
        prefs?.edit()?.putBoolean(KEY_HAS_SEEN_ONBOARDING, seen)?.apply()
    }

    fun hasSeenOnboarding(): Boolean {
        return prefs?.getBoolean(KEY_HAS_SEEN_ONBOARDING, false) == true
    }
}
