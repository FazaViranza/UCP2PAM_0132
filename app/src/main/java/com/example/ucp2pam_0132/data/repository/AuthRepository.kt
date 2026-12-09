package com.example.ucp2pam_0132.data.repository

import com.example.ucp2pam_0132.data.local.TokenManager
import com.example.ucp2pam_0132.data.remote.ApiService
import com.example.ucp2pam_0132.data.remote.dto.LoginRequest
import com.example.ucp2pam_0132.data.remote.dto.LoginResponse
import com.example.ucp2pam_0132.data.remote.dto.RegisterRequest
import com.example.ucp2pam_0132.data.remote.dto.RegisterResponse
import kotlinx.coroutines.CancellationException

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    suspend fun register(
        request: RegisterRequest
    ): Result<RegisterResponse> {
        return try {
            val response = apiService.register(request)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Response register kosong"))
                }
            } else {
                Result.failure(
                    Exception(
                        response.errorBody()?.string()
                            ?: response.message()
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(
        request: LoginRequest
    ): Result<LoginResponse> {
        return try {
            val response = apiService.login(request)

            if (response.isSuccessful) {
                val body = response.body()

                if (body != null) {
                    tokenManager.saveToken(body.token)
                    Result.success(body)
                } else {
                    Result.failure(Exception("Response login kosong"))
                }
            } else {
                Result.failure(
                    Exception(
                        response.errorBody()?.string()
                            ?: response.message()
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        tokenManager.clearToken()
    }

    suspend fun getToken(): String? {
        return tokenManager.getToken()
    }
}
