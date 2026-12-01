package com.example.corpaliv.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.remote.HistoriaImpactoDto
import com.example.corpaliv.data.remote.IndicadorImpactoDto
import com.example.corpaliv.data.repository.ContenidosRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

class ImpactoSocialViewModel(
    private val repository: ContenidosRepository = ContenidosRepository()
) : ViewModel() {

    var historias by mutableStateOf<List<HistoriaImpactoDto>>(emptyList())
        private set

    var indicadores by mutableStateOf<List<IndicadorImpactoDto>>(emptyList())
        private set

    var cargandoHistorias by mutableStateOf(false)
        private set

    var cargandoIndicadores by mutableStateOf(false)
        private set

    var errorHistorias by mutableStateOf<String?>(null)
        private set

    var errorIndicadores by mutableStateOf<String?>(null)
        private set

    init {
        cargarImpactoSocial()
    }

    fun cargarImpactoSocial() {
        cargarHistorias()
        cargarIndicadores()
    }

    fun cargarHistorias() {
        if (cargandoHistorias) return
        cargandoHistorias = true
        errorHistorias = null

        viewModelScope.launch {
            repository.obtenerHistoriasImpacto()
                .onSuccess { lista -> historias = lista }
                .onFailure { throwable ->
                    errorHistorias = throwable.message
                        ?: "No se pudieron cargar las historias de impacto."
                }
            cargandoHistorias = false
        }
    }

    fun cargarIndicadores() {
        if (cargandoIndicadores) return
        cargandoIndicadores = true
        errorIndicadores = null

        viewModelScope.launch {
            repository.obtenerIndicadores()
                .onSuccess { lista -> indicadores = lista }
                .onFailure { throwable ->
                    errorIndicadores = throwable.message
                        ?: "No se pudieron cargar los indicadores de impacto."
                }
            cargandoIndicadores = false
        }
    }
}
