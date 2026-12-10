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

const val ROL_VINCULACION = "VINCULACION"
const val ROL_ADMIN = "ADMIN"

/** Datos del formulario de crear/editar. Si id es null, se está creando un usuario nuevo. */
data class FormularioUsuario(
    val id: Long? = null,
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val rol: String = ROL_VINCULACION,
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    val errorGeneral: String? = null,
    val guardando: Boolean = false
) {
    val esEdicion: Boolean get() = id != null
}

data class UsuariosUiState(
    val usuarios: List<Usuario> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,                    // error al cargar o eliminar
    val mensaje: String? = null,                  // aviso de éxito ("Usuario creado")
    val formulario: FormularioUsuario? = null,    // null = el formulario está cerrado
    val usuarioAEliminar: Usuario? = null         // null = no hay confirmación pendiente
)

class UsuariosViewModel(private val repository: UsuarioRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(UsuariosUiState())
    val uiState: StateFlow<UsuariosUiState> = _uiState.asStateFlow()

    private val regexCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    // ---------- Listar (READ) ----------

    fun cargarUsuarios() {
        _uiState.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val resultado = repository.listar()) {
                is ApiResult.Exito -> _uiState.update {
                    it.copy(cargando = false, usuarios = resultado.datos)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(cargando = false, error = mensajeDe(resultado))
                }
            }
        }
    }

    // ---------- Formulario (CREATE / UPDATE) ----------

    fun abrirFormularioNuevo() {
        _uiState.update { it.copy(formulario = FormularioUsuario()) }
    }

    // La contraseña no viene del servidor, así que en edición hay que escribirla de nuevo
    fun abrirFormularioEditar(usuario: Usuario) {
        _uiState.update {
            it.copy(
                formulario = FormularioUsuario(
                    id = usuario.id,
                    nombre = usuario.nombre,
                    correo = usuario.correo,
                    rol = usuario.rol ?: ROL_VINCULACION
                )
            )
        }
    }

    fun cerrarFormulario() {
        _uiState.update { it.copy(formulario = null) }
    }

    fun onNombreChange(valor: String) =
        modificarFormulario { it.copy(nombre = valor, errorNombre = null, errorGeneral = null) }

    fun onCorreoChange(valor: String) =
        modificarFormulario { it.copy(correo = valor, errorCorreo = null, errorGeneral = null) }

    fun onContrasenaChange(valor: String) =
        modificarFormulario { it.copy(contrasena = valor, errorContrasena = null, errorGeneral = null) }

    fun onRolChange(valor: String) = modificarFormulario { it.copy(rol = valor) }

    fun guardar() {
        val form = _uiState.value.formulario ?: return
        if (form.guardando) return

        // Mismas reglas que el microservicio (nombre >= 3, correo válido, contraseña >= 6)
        val errorNombre =
            if (form.nombre.trim().length < 3) "El nombre debe tener al menos 3 caracteres" else null
        val errorCorreo = when {
            form.correo.isBlank() -> "Ingresa el correo"
            !regexCorreo.matches(form.correo.trim()) -> "Correo inválido"
            else -> null
        }
        val errorContrasena =
            if (form.contrasena.length < 6) "La contraseña debe tener al menos 6 caracteres" else null

        if (errorNombre != null || errorCorreo != null || errorContrasena != null) {
            modificarFormulario {
                it.copy(
                    errorNombre = errorNombre,
                    errorCorreo = errorCorreo,
                    errorContrasena = errorContrasena
                )
            }
            return
        }

        modificarFormulario { it.copy(guardando = true, errorGeneral = null) }
        val id = form.id
        val usuario = Usuario(
            id = id,
            nombre = form.nombre.trim(),
            correo = form.correo.trim(),
            contrasena = form.contrasena,
            rol = form.rol
        )

        viewModelScope.launch {
            val resultado =
                if (id == null) repository.crear(usuario) else repository.actualizar(id, usuario)
            when (resultado) {
                is ApiResult.Exito -> {
                    _uiState.update {
                        it.copy(
                            formulario = null,
                            mensaje = if (id == null) "Usuario creado" else "Usuario actualizado"
                        )
                    }
                    cargarUsuarios()
                }
                is ApiResult.Error -> modificarFormulario {
                    it.copy(guardando = false, errorGeneral = mensajeDe(resultado))
                }
            }
        }
    }

    // ---------- Eliminar (DELETE) ----------

    fun pedirEliminar(usuario: Usuario) {
        _uiState.update { it.copy(usuarioAEliminar = usuario) }
    }

    fun cancelarEliminar() {
        _uiState.update { it.copy(usuarioAEliminar = null) }
    }

    fun confirmarEliminar() {
        val usuario = _uiState.value.usuarioAEliminar ?: return
        val id = usuario.id
        _uiState.update { it.copy(usuarioAEliminar = null) }
        if (id == null) return

        viewModelScope.launch {
            when (val resultado = repository.eliminar(id)) {
                is ApiResult.Exito -> {
                    _uiState.update { it.copy(mensaje = "Usuario eliminado") }
                    cargarUsuarios()
                }
                is ApiResult.Error -> _uiState.update { it.copy(error = mensajeDe(resultado)) }
            }
        }
    }

    // La pantalla lo llama después de mostrar el aviso
    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }

    // ---------- Apoyo ----------

    private fun modificarFormulario(cambio: (FormularioUsuario) -> FormularioUsuario) {
        _uiState.update { estado ->
            estado.formulario?.let { estado.copy(formulario = cambio(it)) } ?: estado
        }
    }

    private fun mensajeDe(error: ApiResult.Error): String = when (error.tipo) {
        TipoError.CONFLICTO -> "Ya existe un usuario con ese correo"
        TipoError.DATOS_INVALIDOS -> "Los datos enviados no son válidos"
        TipoError.NO_ENCONTRADO -> "El usuario ya no existe"
        TipoError.RED -> "No se pudo conectar con el servidor. Revisa tu conexión."
        else -> "Ocurrió un error en el servidor (código ${error.codigo ?: "desconocido"})"
    }
}