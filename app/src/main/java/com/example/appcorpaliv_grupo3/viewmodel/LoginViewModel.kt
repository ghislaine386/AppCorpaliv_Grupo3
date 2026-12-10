package com.example.appcorpaliv_grupo3.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appcorpaliv_grupo3.data.remote.ApiResult
import com.example.appcorpaliv_grupo3.data.remote.TipoError
import com.example.appcorpaliv_grupo3.model.Usuario
import com.example.appcorpaliv_grupo3.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val correo: String = "",
    val contrasena: String = "",
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    val errorGeneral: String? = null,   // credenciales incorrectas, sin conexión, etc.
    val cargando: Boolean = false,
    val loginExitoso: Boolean = false,  // la pantalla lo usa para navegar y luego lo apaga
    val usuarioActual: Usuario? = null  // quién inició sesión
)

class LoginViewModel(private val repository: UsuarioRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // Regex propia (android.util.Patterns no existe en las pruebas unitarias)
    private val regexCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun onCorreoChange(valor: String) {
        _uiState.update { it.copy(correo = valor, errorCorreo = null, errorGeneral = null) }
    }

    fun onContrasenaChange(valor: String) {
        _uiState.update { it.copy(contrasena = valor, errorContrasena = null, errorGeneral = null) }
    }

    fun iniciarSesion() {
        val actual = _uiState.value
        if (actual.cargando) return

        val errorCorreo = when {
            actual.correo.isBlank() -> "Ingresa tu correo"
            !regexCorreo.matches(actual.correo.trim()) -> "Correo inválido"
            else -> null
        }
        val errorContrasena = if (actual.contrasena.isBlank()) "Ingresa tu contraseña" else null

        if (errorCorreo != null || errorContrasena != null) {
            _uiState.update { it.copy(errorCorreo = errorCorreo, errorContrasena = errorContrasena) }
            return
        }

        _uiState.update { it.copy(cargando = true, errorGeneral = null) }
        viewModelScope.launch {
            when (val resultado = repository.login(actual.correo.trim(), actual.contrasena)) {
                is ApiResult.Exito -> _uiState.update {
                    it.copy(
                        cargando = false,
                        loginExitoso = true,
                        usuarioActual = resultado.datos,
                        contrasena = ""
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(cargando = false, errorGeneral = mensajeDe(resultado))
                }
            }
        }
    }

    // La pantalla lo llama después de navegar, para no volver a navegar al regresar al Login
    fun loginConsumido() {
        _uiState.update { it.copy(loginExitoso = false) }
    }

    fun cerrarSesion() {
        _uiState.value = LoginUiState()
    }

    private fun mensajeDe(error: ApiResult.Error): String = when (error.tipo) {
        TipoError.CREDENCIALES -> "Correo o contraseña incorrectos"
        TipoError.RED -> "No se pudo conectar con el servidor. Revisa tu conexión."
        else -> "Ocurrió un error en el servidor (código ${error.codigo ?: "desconocido"})"
    }
}