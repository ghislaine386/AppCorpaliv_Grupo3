package com.example.appcorpaliv_grupo3.data.remote

import com.example.appcorpaliv_grupo3.model.Registro
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface RegistroApiService {
    @POST("registros")
    suspend fun crear(@Body registro: Registro): Response<Registro>

    @GET("registros")
    suspend fun listar(): List<Registro>

    @GET("registros/{id}")
    suspend fun obtener(@Path("id") id: Long): Registro

    @PUT("registros/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body registro: Registro): Response<Registro>

    @PATCH("registros/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Long, @Body body: Map<String, String>): Response<Registro>

    @DELETE("registros/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}