package com.example.appcorpaliv_grupo3.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appcorpaliv_grupo3.model.Registro
import com.example.appcorpaliv_grupo3.repository.RegistroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RegistrosViewModel(
    private val repository: RegistroRepository = RegistroRepository()
) : ViewModel() {

    private val _registros = MutableStateFlow<List<Registro>>(emptyList())
    val registros: StateFlow<List<Registro>> = _registros

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun cargar() {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            repository.listar()
                .onSuccess { _registros.value = it }
                .onFailure { _error.value = "No se pudieron cargar los registros" }
            _cargando.value = false
        }
    }

    fun eliminar(id: Long) {
        viewModelScope.launch {
            repository.eliminar(id)
                .onSuccess { cargar() }
                .onFailure { _error.value = "No se pudo eliminar el registro" }
        }
    }

    fun cambiarEstado(id: Long, estado: String) {
        viewModelScope.launch {
            repository.cambiarEstado(id, estado)
                .onSuccess { cargar() }
                .onFailure { _error.value = "No se pudo cambiar el estado" }
        }
    }

    fun actualizar(registro: Registro) {
        val id = registro.id ?: return
        viewModelScope.launch {
            repository.actualizar(id, registro)
                .onSuccess { cargar() }
                .onFailure { _error.value = "No se pudo actualizar el registro" }
        }
    }
}