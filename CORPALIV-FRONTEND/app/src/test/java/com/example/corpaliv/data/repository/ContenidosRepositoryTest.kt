package com.example.corpaliv.data.repository

import com.example.corpaliv.data.remote.ContenidosApi
import com.example.corpaliv.data.remote.HistoriaImpactoDto
import com.example.corpaliv.data.remote.IndicadorImpactoDto
import com.example.corpaliv.data.remote.ProgramaDto
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.net.ConnectException
import java.net.SocketTimeoutException

class ContenidosRepositoryTest {

    private class FakeContenidosApi(
        private val respuestaProgramas: suspend () -> Response<List<ProgramaDto>> = {
            Response.success(emptyList())
        },
        private val respuestaHistorias: suspend () -> Response<List<HistoriaImpactoDto>> = {
            Response.success(emptyList())
        },
        private val respuestaIndicadores: suspend () -> Response<List<IndicadorImpactoDto>> = {
            Response.success(emptyList())
        }
    ) : ContenidosApi {
        override suspend fun obtenerProgramas(): Response<List<ProgramaDto>> = respuestaProgramas()
        override suspend fun obtenerHistoriasImpacto(): Response<List<HistoriaImpactoDto>> = respuestaHistorias()
        override suspend fun obtenerIndicadores(): Response<List<IndicadorImpactoDto>> = respuestaIndicadores()
    }

    @Test
    fun obtenerProgramas_filtraProgramasInactivosYMantieneActivos() = runBlocking {
        val api = FakeContenidosApi(
            respuestaProgramas = {
                Response.success(
                    listOf(
                        ProgramaDto(id = 1L, nombre = "Escuela Jan Van Dijk", activo = true),
                        ProgramaDto(id = 2L, nombre = "Programa Archivado", activo = false),
                        ProgramaDto(id = 3L, nombre = "Alba Lab", activo = null)
                    )
                )
            }
        )
        val repository = ContenidosRepository(api)

        val resultado = repository.obtenerProgramas()

        assertTrue(resultado.isSuccess)
        val programas = resultado.getOrThrow()
        assertEquals(2, programas.size)
        assertEquals("Escuela Jan Van Dijk", programas[0].nombre)
        assertEquals("Alba Lab", programas[1].nombre)
    }

    @Test
    fun obtenerHistoriasImpacto_conRespuestaExitosa_retornaLista() = runBlocking {
        val api = FakeContenidosApi(
            respuestaHistorias = {
                Response.success(
                    listOf(HistoriaImpactoDto(id = 1L, titulo = "Victoria", publicada = true))
                )
            }
        )
        val repository = ContenidosRepository(api)

        val resultado = repository.obtenerHistoriasImpacto()

        assertTrue(resultado.isSuccess)
        assertEquals(1, resultado.getOrThrow().size)
        assertEquals("Victoria", resultado.getOrThrow()[0].titulo)
    }

    @Test
    fun obtenerIndicadores_cuandoHayTimeout_retornaFailureConMensajeClaro() = runBlocking {
        val api = FakeContenidosApi(
            respuestaIndicadores = { throw SocketTimeoutException("timeout") }
        )
        val repository = ContenidosRepository(api)

        val resultado = repository.obtenerIndicadores()

        assertTrue(resultado.isFailure)
        assertEquals(
            "Tiempo de espera agotado al conectar con el servidor.",
            resultado.exceptionOrNull()?.message
        )
    }

    @Test
    fun obtenerProgramas_cuandoNoHayConexion_retornaFailureDeConexion() = runBlocking {
        val api = FakeContenidosApi(
            respuestaProgramas = { throw ConnectException("refused") }
        )
        val repository = ContenidosRepository(api)

        val resultado = repository.obtenerProgramas()

        assertTrue(resultado.isFailure)
        assertEquals(
            "No se pudo conectar con el servidor. Verifica que API Gateway esté activo.",
            resultado.exceptionOrNull()?.message
        )
    }

    @Test
    fun obtenerProgramas_cuandoServidorResponde500_retornaFailureHttp() = runBlocking {
        val body = "".toResponseBody("application/json".toMediaType())
        val api = FakeContenidosApi(
            respuestaProgramas = { Response.error(500, body) }
        )
        val repository = ContenidosRepository(api)

        val resultado = repository.obtenerProgramas()

        assertTrue(resultado.isFailure)
        assertEquals("Error del servidor (HTTP 500)", resultado.exceptionOrNull()?.message)
    }
}
