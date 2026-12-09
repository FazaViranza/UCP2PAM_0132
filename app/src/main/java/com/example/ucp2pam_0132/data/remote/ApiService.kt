package com.example.ucp2pam_0132.data.remote

import com.example.ucp2pam_0132.data.remote.dto.DeleteHewanResponse
import com.example.ucp2pam_0132.data.remote.dto.HewanListResponse
import com.example.ucp2pam_0132.data.remote.dto.HewanRequest
import com.example.ucp2pam_0132.data.remote.dto.HewanResponse
import com.example.ucp2pam_0132.data.remote.dto.LoginRequest
import com.example.ucp2pam_0132.data.remote.dto.LoginResponse
import com.example.ucp2pam_0132.data.remote.dto.RegisterRequest
import com.example.ucp2pam_0132.data.remote.dto.RegisterResponse

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    // AUTHENTICATION

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>


    // HEWAN

    @POST("hewan")
    suspend fun createHewan(
        @Header("Authorization") token: String,
        @Body request: HewanRequest
    ): Response<HewanResponse>

    @GET("hewan")
    suspend fun getAllHewan(
        @Header("Authorization") token: String
    ): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<HewanResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<DeleteHewanResponse>
}