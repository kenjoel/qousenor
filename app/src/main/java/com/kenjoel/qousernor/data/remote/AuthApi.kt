package com.kenjoel.qousernor.data.remote

import com.kenjoel.qousernor.data.remote.dto.AuthResponse
import com.kenjoel.qousernor.data.remote.dto.GoogleAuthRequest
import com.kenjoel.qousernor.data.remote.dto.LoginRequest
import com.kenjoel.qousernor.data.remote.dto.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("api/auth/google")
    suspend fun googleAuth(@Body request: GoogleAuthRequest): AuthResponse
}

