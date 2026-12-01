package com.example.corpaliv.data.remote

data class ProgramaDto(
    val id: Long,
    val nombre: String,
    val descripcion: String? = null,
    val imagenUrl: String? = null,
    val activo: Boolean? = true,
    val fechaCreacion: String? = null
)
