package com.example.corpaliv.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.remote.ProgramaDto
import com.example.corpaliv.data.repository.ContenidosRepository
import kotlinx.coroutines.launch

class ProgramasViewModel(
    private val repository: ContenidosRepository = ContenidosRepository()
) : ViewModel() {

    var programas by mutableStateOf<List<ProgramaDto>>(emptyList())
        private set

    var cargando by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    init {
        cargarProgramas()
    }

    fun cargarProgramas() {
        if (cargando) return

        cargando = true
        error = null

        viewModelScope.launch {
            repository.obtenerProgramas()
                .onSuccess { lista ->
                    programas = lista
                }
                .onFailure { throwable ->
                    error = throwable.message ?: "No se pudieron cargar los programas."
                }
            cargando = false
        }
    }
}
