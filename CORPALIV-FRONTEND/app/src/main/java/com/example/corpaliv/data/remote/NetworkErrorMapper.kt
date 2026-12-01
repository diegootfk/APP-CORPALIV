package com.example.corpaliv.data.remote

import org.json.JSONObject
import retrofit2.Response
import java.net.ConnectException
import java.net.SocketTimeoutException

internal inline fun <T> ejecutarLlamada(llamada: () -> Response<T>): Result<T> {
    return try {
        val respuesta = llamada()
        if (respuesta.isSuccessful) {
            val cuerpo = respuesta.body()
            if (cuerpo != null) {
                Result.success(cuerpo)
            } else {
                Result.failure(
                    Exception("El servidor respondió HTTP ${respuesta.code()} sin datos.")
                )
            }
        } else {
            val detalle = extraerMensajeError(
                respuesta.code(),
                respuesta.errorBody()?.string()
            )
            Result.failure(Exception(detalle))
        }
    } catch (e: SocketTimeoutException) {
        Result.failure(
            Exception("Tiempo de espera agotado al conectar con el servidor.")
        )
    } catch (e: ConnectException) {
        Result.failure(
            Exception("No se pudo conectar con el servidor. Verifica que API Gateway esté activo.")
        )
    } catch (e: Exception) {
        Result.failure(
            Exception(e.localizedMessage ?: "Error inesperado de comunicación.")
        )
    }
}

private fun extraerMensajeError(codigo: Int, cuerpoError: String?): String {
    if (!cuerpoError.isNullOrBlank()) {
        try {
            val json = JSONObject(cuerpoError)
            val mensaje = json.optString("error")
                .ifBlank { json.optString("message") }
            if (mensaje.isNotBlank()) {
                return "Error $codigo: $mensaje"
            }
        } catch (_: Exception) {
            return "Error del servidor ($codigo): $cuerpoError"
        }
    }
    return "Error del servidor (HTTP $codigo)"
}
