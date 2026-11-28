package com.example.appcorpaliv_grupo3.data.remote

import com.example.appcorpaliv_grupo3.model.LoginRequest
import com.example.appcorpaliv_grupo3.model.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints del microservicio de usuarios (puerto 8081). */
interface UsuarioApiService {

    @POST("usuarios")
    suspend fun crear(@Body usuario: Usuario): Response<Usuario>

    @POST("usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<Usuario>

    @GET("usuarios")
    suspend fun listar(): Response<List<Usuario>>

    @GET("usuarios/{id}")
    suspend fun obtener(@Path("id") id: Long): Response<Usuario>

    @PUT("usuarios/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body usuario: Usuario): Response<Usuario>

    @DELETE("usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}