package com.example.appcorpaliv_grupo3.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


/**
 * Configuración base de Retrofit para los microservicios propios.
 * 10.0.2.2 es el PC visto desde el emulador de Android.
 *
 * Cada microservicio tiene su propio puerto, así que cada uno tiene su Retrofit.
 * La API externa (UF / dólar) va aparte, con su propio servicio y su propia URL https.
 */
object RetrofitInstance {

    // Puertos acordados en el contrato
    private const val BASE_URL_USUARIOS = "http://10.0.2.2:8081/"
    private const val BASE_URL_REGISTROS = "http://10.0.2.2:8082/"

    private fun crearRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    // Microservicio de usuarios (Kevin)
    val retrofitUsuarios: Retrofit by lazy { crearRetrofit(BASE_URL_USUARIOS) }

    // Microservicio de registros (Ghislaine)
    val retrofitRegistros: Retrofit by lazy { crearRetrofit(BASE_URL_REGISTROS) }

    //API de registros (Ghislaine)

    val registroApi: RegistroApiService by lazy { retrofitRegistros.create(RegistroApiService::class.java)}
}