package com.example.appcorpaliv_grupo3.repository

import com.example.appcorpaliv_grupo3.data.remote.ApiResult
import com.example.appcorpaliv_grupo3.data.remote.TipoError
import com.example.appcorpaliv_grupo3.data.remote.UsuarioApiService
import com.example.appcorpaliv_grupo3.model.LoginRequest
import com.example.appcorpaliv_grupo3.model.Usuario
import retrofit2.Response
import java.io.IOException

/**
 * Intermediario entre los ViewModels y el microservicio de usuarios.
 * Recibe el ApiService por el constructor para poder reemplazarlo por un mock en las pruebas.
 */
class UsuarioRepository(private val api: UsuarioApiService) {

    suspend fun login(correo: String, contrasena: String): ApiResult<Usuario> =
        ejecutar { api.login(LoginRequest(correo, contrasena)) }

    suspend fun listar(): ApiResult<List<Usuario>> = ejecutar { api.listar() }

    suspend fun obtener(id: Long): ApiResult<Usuario> = ejecutar { api.obtener(id) }

    suspend fun crear(usuario: Usuario): ApiResult<Usuario> = ejecutar { api.crear(usuario) }

    suspend fun actualizar(id: Long, usuario: Usuario): ApiResult<Usuario> =
        ejecutar { api.actualizar(id, usuario) }

    suspend fun eliminar(id: Long): ApiResult<Unit> = ejecutar { api.eliminar(id) }

    // Ejecuta la llamada y traduce la respuesta HTTP (o la falta de conexión) a un ApiResult
    private suspend fun <T> ejecutar(llamada: suspend () -> Response<T>): ApiResult<T> =
        try {
            val respuesta = llamada()
            if (respuesta.isSuccessful) {
                @Suppress("UNCHECKED_CAST")
                ApiResult.Exito(respuesta.body() as T)
            } else {
                ApiResult.Error(tipoSegunCodigo(respuesta.code()), respuesta.code())
            }
        } catch (e: IOException) {
            ApiResult.Error(TipoError.RED)
        }

    private fun tipoSegunCodigo(codigo: Int): TipoError = when (codigo) {
        400 -> TipoError.DATOS_INVALIDOS
        401 -> TipoError.CREDENCIALES
        404 -> TipoError.NO_ENCONTRADO
        409 -> TipoError.CONFLICTO
        else -> TipoError.SERVIDOR
    }
}