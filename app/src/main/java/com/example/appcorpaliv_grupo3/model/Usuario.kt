package com.example.appcorpaliv_grupo3.model

data class Usuario(
    val id: Long? = null,
    val nombre: String,
    val correo: String,
    val contrasena: String? = null,
    val rol: String? = null
)