package com.example.employeeapp.network

import android.util.Log
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    fun getInstance(): ApiService{
        // DIGUNAKAn untuk logginh
        // debugging melihat apa yagn diterima desponse dari server
        val mHttpLoggingInterceptor = HttpLoggingInterceptor {msg-> Log.d("HTT", msg) }
            .setLevel(HttpLoggingInterceptor.Level.BODY)
        val mOkHttpClient = okhttp3.OkHttpClient
            .Builder()
            .addInterceptor(mHttpLoggingInterceptor)
            .build()
        // build berdasarkan konfig
        val builder = Retrofit.Builder()
            .baseUrl("https:dummy.restapiexample.com/api/v1/")
            // gson digunakan untuk mapping dari json ke object kotlin
            .addConverterFactory(GsonConverterFactory.create())
            .client(mOkHttpClient)
            .build()
        return builder.create(ApiService::class.java)

    }
}