package com.example.appcorpaliv_grupo3.repository

import com.example.appcorpaliv_grupo3.data.remote.RegistroApiService
import com.example.appcorpaliv_grupo3.data.remote.RetrofitInstance
import com.example.appcorpaliv_grupo3.model.Registro

class RegistroRepository(
    private val api: RegistroApiService = RetrofitInstance.api
) {
    suspend fun crear(registro: Registro): Result<Registro> = try {
        val respuesta = api.crear(registro)
        val cuerpo = respuesta.body()
        if (respuesta.isSuccessful && cuerpo != null) Result.success(cuerpo)
        else Result.failure(Exception("Error ${respuesta.code()}"))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun listar(): Result<List<Registro>> = try {
        Result.success(api.listar())
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun eliminar(id: Long): Result<Unit> = try {
        val respuesta = api.eliminar(id)
        if (respuesta.isSuccessful) Result.success(Unit)
        else Result.failure(Exception("Error ${respuesta.code()}"))
    } catch (e: Exception) {
        Result.failure(e)
    }
}