package com.example.appcorpaliv_grupo3.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    val api: RegistroApiService by lazy {
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8082/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RegistroApiService::class.java)
    }
}