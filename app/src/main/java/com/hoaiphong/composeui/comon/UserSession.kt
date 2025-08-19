package com.hoaiphong.composeui.comon

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object UserSession {
    private const val PREFS_NAME = "user_prefs"
    private const val KEY_USERNAME = "username"

    private lateinit var prefs: SharedPreferences
    private val _usernameFlow = MutableStateFlow<String?>(null)
    val usernameFlow: StateFlow<String?> get() = _usernameFlow.asStateFlow()

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _usernameFlow.value = prefs.getString(KEY_USERNAME, null)
    }

    fun saveUser(username: String) {
        prefs.edit { putString(KEY_USERNAME, username) }
        // Emit để Flow trigger
        _usernameFlow.value = null
        _usernameFlow.value = username
    }

    fun getSavedUsername(): String? = prefs.getString(KEY_USERNAME, null)

    fun clear() {
        prefs.edit { clear() }
        _usernameFlow.value = null
    }
}
