package com.example.corpaliv.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface SolicitudApi {

    @POST("api/solicitudes")
    suspend fun crearSolicitud(
        @Body solicitud: SolicitudRequest
    ): Response<SolicitudResponse>
}
