package com.example.mobile.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.mobile.data.AppContainer
import com.example.mobile.ui.screens.AuthScreen

@Composable
fun AppRoot(
    container: AppContainer,
    hasToken: Boolean,
) {
    val user by container.sessionManager.currentUser.collectAsState()

    LaunchedEffect(hasToken) {
        if (hasToken && user == null) {
            try {
                container.authRepository.refreshMe()
            } catch (_: Throwable) {
                // Токен может быть протухшим/невалидным
                container.authRepository.logout()
            }
        }
    }

    if (!hasToken) {
        AuthScreen(container = container)
        return
    }

    if (user == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    MainScaffold(container = container)
}

