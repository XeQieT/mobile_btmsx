package com.example.mobile.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.mobile.data.model.UserResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "session")

class SessionManager(
    private val context: Context,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val token = MutableStateFlow<String?>(null)
    val currentUser = MutableStateFlow<UserResponse?>(null)

    suspend fun loadFromStorage() {
        val stored = context.dataStore.data.first()[KEY_TOKEN]
        token.value = stored
    }

    fun setToken(newToken: String?) {
        token.value = newToken
        if (newToken == null) {
            currentUser.value = null
        }
        scope.launch {
            context.dataStore.edit { prefs ->
                if (newToken == null) {
                    prefs.remove(KEY_TOKEN)
                } else {
                    prefs[KEY_TOKEN] = newToken
                }
            }
        }
    }

    fun setUser(user: UserResponse?) {
        currentUser.value = user
    }

    fun clear() {
        setToken(null)
        currentUser.update { null }
    }

    private companion object {
        val KEY_TOKEN = stringPreferencesKey("auth_token")
    }
}

