package com.example.appcorpaliv_grupo3.model

// Cuerpo del POST /usuarios/login
data class LoginRequest(
    val correo: String,
    val contrasena: String
)