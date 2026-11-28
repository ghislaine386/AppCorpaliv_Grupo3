package com.example.appcorpaliv_grupo3.viewmodel


import androidx.lifecycle.ViewModel
import com.example.appcorpaliv_grupo3.model.ContactoErrores
import com.example.appcorpaliv_grupo3.model.ContactoUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import androidx.lifecycle.viewModelScope
import com.example.appcorpaliv_grupo3.model.Registro
import com.example.appcorpaliv_grupo3.repository.RegistroRepository
import kotlinx.coroutines.launch

class ContactoViewModel(
    private val repository: RegistroRepository = RegistroRepository()
) : ViewModel() {

    //estado interno que solo el viewmodel modifica
    private val _estado = MutableStateFlow(ContactoUiState())
    //estado expuesto a la pantalla (solo lectura)
    val estado: StateFlow<ContactoUiState> = _estado

    private val _enviando = MutableStateFlow(false)
    val enviando: StateFlow<Boolean> = _enviando

    private val _errorEnvio = MutableStateFlow<String?>(null)
    val errorEnvio: StateFlow<String?> = _errorEnvio

    fun onNombreChange(valor: String) {
        _estado.update { it.copy(nombre = valor, errores = it.errores.copy(nombre = null)) }

    }

    fun onCorreoChange(valor: String) {
        _estado.update { it.copy(correo = valor, errores = it.errores.copy(correo = null)) }
    }

    fun onTipoColaboracionChange(valor: String){
        _estado.update { it.copy(tipoColaboracion = valor, errores = it.errores.copy(tipoColaboracion = null)) }
    }

    fun onMensageChange(valor: String){
        _estado.update { it.copy(mensaje = valor, errores = it.errores.copy(mensaje = null)) }
    }

    fun onAceptaTerminos(valor: Boolean) {
        _estado.update { it.copy(aceptaTerminos = valor , errores = it.errores.copy(terminos = null)) }
    }

    fun validarFormulario(): Boolean {
        val actual = _estado.value
        val regexCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

        val errores = ContactoErrores(
            nombre = if (actual.nombre.trim().length < 3) "Ingresa tu nombre o institución (mínimo 3 letras)" else null,
            correo = if (!regexCorreo.matches(actual.correo.trim())) "Ingresa un correo válido" else null,
            tipoColaboracion = if (actual.tipoColaboracion.isBlank()) "Elige un tipo de colaboración" else null,
            mensaje = if (actual.mensaje.trim().length < 10 || actual.mensaje.trim().length > 255) "El mensaje debe tener entre 10 y 255 caracteres" else null,
            terminos = if (!actual.aceptaTerminos) "Debes aceptar los términos para continuar" else null
        )

        _estado.update { it.copy(errores = errores) }
        return errores == ContactoErrores()
    }

    fun enviarRegistro(onExito: () -> Unit) {
        val actual = _estado.value
        val registro = Registro(
            nombre = actual.nombre.trim(),
            correo = actual.correo.trim(),
            tipoColaboracion = actual.tipoColaboracion,
            mensaje = actual.mensaje.trim()
        )
        viewModelScope.launch {
            _enviando.value = true
            _errorEnvio.value = null
            repository.crear(registro)
                .onSuccess {
                    _enviando.value = false
                    onExito()
                }
                .onFailure { error ->
                    android.util.Log.e("Envio", "Fallo al enviar el registro", error)
                    _enviando.value = false
                    _errorEnvio.value = "No se pudo enviar el registro. Revisa tu conexión e inténtalo de nuevo."
                }
        }
    }

    // Deja el formulario de contacto vacío (nombre, correo, mensaje, etc.).
    // Se usa al volver al inicio, para que el próximo usuario no vea datos anteriores.
    fun limpiarFormulario() {
        _estado.value = ContactoUiState()
        _errorEnvio.value = null
    }

}