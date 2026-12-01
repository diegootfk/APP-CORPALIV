package com.example.corpaliv.data.remote

import retrofit2.Response
import retrofit2.http.GET

interface ContenidosApi {

    @GET("api/programas")
    suspend fun obtenerProgramas(): Response<List<ProgramaDto>>

    @GET("api/historias-impacto")
    suspend fun obtenerHistoriasImpacto(): Response<List<HistoriaImpactoDto>>

    @GET("api/indicadores")
    suspend fun obtenerIndicadores(): Response<List<IndicadorImpactoDto>>
}
