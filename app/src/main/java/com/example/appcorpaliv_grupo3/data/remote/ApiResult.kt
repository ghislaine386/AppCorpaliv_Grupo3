package com.example.appcorpaliv_grupo3.data.remote


enum class TipoError {
    CREDENCIALES,     // 401
    DATOS_INVALIDOS,  // 400
    NO_ENCONTRADO,    // 404
    CONFLICTO,        // 409 (por ejemplo, correo repetido)
    RED,              // sin conexión o servidor apagado
    SERVIDOR          // cualquier otro código
}

/** Resultado de una llamada: o salió bien (Exito) o salió mal (Error). */
sealed class ApiResult<out T> {
    data class Exito<T>(val datos: T) : ApiResult<T>()
    data class Error(val tipo: TipoError, val codigo: Int? = null) : ApiResult<Nothing>()
}