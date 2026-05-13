package com.example.mobile.data.repo

import com.example.mobile.data.SessionManager
import com.example.mobile.data.api.AuthApi
import com.example.mobile.data.model.LoginRequest
import com.example.mobile.data.model.RegisterRequest
import com.example.mobile.data.model.UserResponse

class AuthRepository(
    private val authApi: AuthApi,
    private val sessionManager: SessionManager,
) {
    suspend fun register(name: String, email: String, password: String): UserResponse {
        return authApi.register(RegisterRequest(name = name, email = email, password = password))
    }

    suspend fun login(email: String, password: String) {
        val token = authApi.login(LoginRequest(email = email, password = password))
        sessionManager.setToken(token.accessToken)
        // Подтягиваем пользователя сразу после логина
        sessionManager.setUser(authApi.me())
    }

    suspend fun refreshMe(): UserResponse {
        val me = authApi.me()
        sessionManager.setUser(me)
        return me
    }

    fun logout() {
        sessionManager.clear()
    }
}

