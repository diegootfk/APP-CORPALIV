package com.example.corpaliv.data.repository

import com.example.corpaliv.data.remote.ContenidosApi
import com.example.corpaliv.data.remote.HistoriaImpactoDto
import com.example.corpaliv.data.remote.IndicadorImpactoDto
import com.example.corpaliv.data.remote.ProgramaDto
import com.example.corpaliv.data.remote.RetrofitClient
import com.example.corpaliv.data.remote.ejecutarLlamada

class ContenidosRepository(
    private val api: ContenidosApi = RetrofitClient.contenidosApi
) {

    suspend fun obtenerProgramas(): Result<List<ProgramaDto>> {
        return ejecutarLlamada { api.obtenerProgramas() }.map { lista ->
            lista.filter { it.activo != false }
        }
    }

    suspend fun obtenerHistoriasImpacto(): Result<List<HistoriaImpactoDto>> {
        return ejecutarLlamada { api.obtenerHistoriasImpacto() }
    }

    suspend fun obtenerIndicadores(): Result<List<IndicadorImpactoDto>> {
        return ejecutarLlamada { api.obtenerIndicadores() }
    }
}
