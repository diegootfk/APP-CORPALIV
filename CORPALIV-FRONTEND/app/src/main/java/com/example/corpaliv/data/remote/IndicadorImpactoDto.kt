package com.example.corpaliv.data.remote

data class IndicadorImpactoDto(
    val id: Long,
    val nombre: String,
    val descripcion: String? = null,
    val valor: Double,
    val unidad: String? = null,
    val periodo: Int? = null,
    val fechaActualizacion: String? = null
)
