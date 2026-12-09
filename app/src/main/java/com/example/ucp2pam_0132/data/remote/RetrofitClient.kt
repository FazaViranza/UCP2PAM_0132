package com.example.ucp2pam_0132.data.remote

import android.content.Context

import com.example.ucp2pam_0132.R

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

import java.util.concurrent.TimeUnit

object RetrofitClient {

    @Volatile
    private var apiService: ApiService? = null

    fun getApiService(context: Context): ApiService {

        return apiService ?: synchronized(this) {

            apiService ?: createApiService(context).also {
                apiService = it
            }

        }
    }

    private fun createApiService(context: Context): ApiService {

        val baseUrl = context.getString(R.string.api_base_url)

        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}