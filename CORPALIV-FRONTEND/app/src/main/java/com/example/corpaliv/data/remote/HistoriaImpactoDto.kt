package com.example.corpaliv.data.remote

data class HistoriaImpactoDto(
    val id: Long,
    val titulo: String,
    val resumen: String? = null,
    val contenido: String? = null,
    val imagenUrl: String? = null,
    val autorizada: Boolean? = false,
    val anonimizada: Boolean? = false,
    val publicada: Boolean? = false,
    val fechaPublicacion: String? = null
)
