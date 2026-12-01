package com.example.corpaliv.data.remote

data class SolicitudResponse(
    val id: Long? = null,
    val nombre: String? = null,
    val correo: String? = null,
    val telefono: String? = null,
    val modalidades: List<String>? = null,
    val aceptaPrivacidad: Boolean? = null,
    val estado: String? = null,
    val fechaCreacion: String? = null,
    val observaciones: String? = null
)
