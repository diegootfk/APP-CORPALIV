package com.example.corpaliv.data.remote

data class SolicitudRequest(
    val nombre: String,
    val correo: String,
    val telefono: String,
    val modalidades: List<String>,
    val aceptaPrivacidad: Boolean,
    val observaciones: String? = null
)