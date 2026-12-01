package com.example.corpaliv.data.repository

import com.example.corpaliv.data.remote.RetrofitClient
import com.example.corpaliv.data.remote.SolicitudApi
import com.example.corpaliv.data.remote.SolicitudRequest
import com.example.corpaliv.data.remote.SolicitudResponse
import com.example.corpaliv.data.remote.ejecutarLlamada

class SolicitudRepository(
    private val api: SolicitudApi = RetrofitClient.solicitudApi
) {

    suspend fun crearSolicitud(solicitud: SolicitudRequest): Result<SolicitudResponse> {
        return ejecutarLlamada { api.crearSolicitud(solicitud) }
    }
}
