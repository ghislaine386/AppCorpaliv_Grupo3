package com.example.appcorpaliv_grupo3.model

data class Registro(
    val id: Long? = null,
    val nombre: String,
    val correo: String,
    val tipoColaboracion: String,
    val mensaje: String,
    val estado: String? = null,
    val fecha: String? = null
)