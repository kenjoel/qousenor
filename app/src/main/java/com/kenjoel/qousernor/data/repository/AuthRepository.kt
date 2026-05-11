package com.kenjoel.qousernor.data.repository

import com.kenjoel.qousernor.data.datastore.UserPreferences
import com.kenjoel.qousernor.data.remote.AuthApi
import com.kenjoel.qousernor.data.remote.dto.GoogleAuthRequest
import com.kenjoel.qousernor.data.remote.dto.LoginRequest
import com.kenjoel.qousernor.data.remote.dto.RegisterRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: AuthApi,
    private val prefs: UserPreferences,
) {
    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        val response = api.login(LoginRequest(email, password))
        prefs.saveToken(response.accessToken)
    }

    suspend fun register(name: String, email: String, password: String): Result<Unit> = runCatching {
        val response = api.register(RegisterRequest(name, email, password))
        prefs.saveToken(response.accessToken)
    }

    suspend fun googleSignIn(idToken: String): Result<Unit> = runCatching {
        val response = api.googleAuth(GoogleAuthRequest(idToken))
        prefs.saveToken(response.accessToken)
    }

    suspend fun logout() {
        prefs.clearToken()
    }
}

