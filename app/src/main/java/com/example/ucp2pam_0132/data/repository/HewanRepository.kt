package com.example.ucp2pam_0132.data.repository

import com.example.ucp2pam_0132.data.local.TokenManager
import com.example.ucp2pam_0132.data.remote.ApiService
import com.example.ucp2pam_0132.data.remote.dto.HewanDto
import com.example.ucp2pam_0132.data.remote.dto.HewanListResponse
import com.example.ucp2pam_0132.data.remote.dto.HewanRequest
import com.example.ucp2pam_0132.data.remote.dto.HewanResponse
import com.example.ucp2pam_0132.data.remote.dto.DeleteHewanResponse
import kotlinx.coroutines.CancellationException
import retrofit2.Response

class HewanRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    private suspend fun getAuthorizationHeader(): String {
        val token = tokenManager.getToken()
            ?: throw Exception("Token tidak ditemukan. Silakan login kembali.")

        return "Bearer $token"
    }

    suspend fun getAllHewan(): Result<List<HewanDto>> {
        return try {
            val response = apiService.getAllHewan(getAuthorizationHeader())

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body.data)
                } else {
                    Result.failure(Exception("Data hewan kosong"))
                }
            } else {
                Result.failure(
                    Exception(response.errorBody()?.string() ?: response.message())
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHewanById(id: Int): Result<HewanDto> {
        return try {
            val response = apiService.getHewanById(
                getAuthorizationHeader(),
                id
            )

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body.data)
                } else {
                    Result.failure(Exception("Data hewan tidak ditemukan"))
                }
            } else {
                Result.failure(
                    Exception(response.errorBody()?.string() ?: response.message())
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createHewan(
        request: HewanRequest
    ): Result<HewanResponse> {
        return try {
            val response = apiService.createHewan(
                getAuthorizationHeader(),
                request
            )

            handleResponse(response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateHewan(
        id: Int,
        request: HewanRequest
    ): Result<HewanResponse> {
        return try {
            val response = apiService.updateHewan(
                getAuthorizationHeader(),
                id,
                request
            )

            handleResponse(response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteHewan(
        id: Int
    ): Result<DeleteHewanResponse> {
        return try {
            val response = apiService.deleteHewan(
                getAuthorizationHeader(),
                id
            )

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Response hapus data kosong"))
                }
            } else {
                Result.failure(
                    Exception(response.errorBody()?.string() ?: response.message())
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun handleResponse(
        response: Response<HewanResponse>
    ): Result<HewanResponse> {
        return if (response.isSuccessful) {
            response.body()?.let {
                Result.success(it)
            } ?: Result.failure(Exception("Response server kosong"))
        } else {
            Result.failure(
                Exception(response.errorBody()?.string() ?: response.message())
            )
        }
    }
}
