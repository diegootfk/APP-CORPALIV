package com.example.corpaliv.data.repository

import com.example.corpaliv.data.remote.SolicitudApi
import com.example.corpaliv.data.remote.SolicitudRequest
import com.example.corpaliv.data.remote.SolicitudResponse
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.net.ConnectException

class SolicitudRepositoryTest {

    private class FakeSolicitudApi(
        private val respuesta: suspend (SolicitudRequest) -> Response<SolicitudResponse>
    ) : SolicitudApi {
        override suspend fun crearSolicitud(solicitud: SolicitudRequest): Response<SolicitudResponse> =
            respuesta(solicitud)
    }

    @Test
    fun crearSolicitud_conRespuestaExitosa_retornaSolicitudConId() = runBlocking {
        val api = FakeSolicitudApi { req ->
            Response.success(SolicitudResponse(id = 10L, nombre = req.nombre, estado = "RECIBIDA"))
        }
        val repository = SolicitudRepository(api)
        val request = SolicitudRequest(
            nombre = "Ana Pérez",
            correo = "ana@correo.cl",
            telefono = "+56912345678",
            modalidades = listOf("Educación inclusiva"),
            aceptaPrivacidad = true,
            observaciones = "Prueba unitaria"
        )

        val resultado = repository.crearSolicitud(request)

        assertTrue(resultado.isSuccess)
        assertEquals(10L, resultado.getOrThrow().id)
        assertEquals("Ana Pérez", resultado.getOrThrow().nombre)
    }

    @Test
    fun crearSolicitud_conErrorHttp400_retornaFailure() = runBlocking {
        val body = "Solicitud inválida".toResponseBody("text/plain".toMediaType())
        val api = FakeSolicitudApi { Response.error(400, body) }
        val repository = SolicitudRepository(api)
        val request = SolicitudRequest(
            nombre = "",
            correo = "invalido",
            telefono = "",
            modalidades = emptyList(),
            aceptaPrivacidad = false
        )

        val resultado = repository.crearSolicitud(request)

        assertTrue(resultado.isFailure)
        assertEquals(
            "Error del servidor (400): Solicitud inválida",
            resultado.exceptionOrNull()?.message
        )
    }

    @Test
    fun crearSolicitud_sinConexion_retornaMensajeDeErrorDeRed() = runBlocking {
        val api = FakeSolicitudApi { throw ConnectException("offline") }
        val repository = SolicitudRepository(api)
        val request = SolicitudRequest(
            nombre = "Juan",
            correo = "juan@correo.cl",
            telefono = "912345678",
            modalidades = listOf("Alianza"),
            aceptaPrivacidad = true
        )

        val resultado = repository.crearSolicitud(request)

        assertTrue(resultado.isFailure)
        assertEquals(
            "No se pudo conectar con el servidor. Verifica que API Gateway esté activo.",
            resultado.exceptionOrNull()?.message
        )
    }
}
