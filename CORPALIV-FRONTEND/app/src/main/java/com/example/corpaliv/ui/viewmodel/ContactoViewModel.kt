package com.example.corpaliv.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.NotificacionesLocales
import com.example.corpaliv.data.local.Contacto
import com.example.corpaliv.data.local.SolicitudDatabase
import com.example.corpaliv.data.remote.SolicitudRequest
import com.example.corpaliv.data.repository.SolicitudRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ContactoViewModel(application: Application) : AndroidViewModel(application) {

    private val contactoDao =
        SolicitudDatabase.obtenerBaseDatos(application).contactoDao()

    private val repository = SolicitudRepository()

    var nombre by mutableStateOf("")
        private set

    var correo by mutableStateOf("")
        private set

    var telefono by mutableStateOf("")
        private set

    var organizacion by mutableStateOf("")
        private set

    var motivo by mutableStateOf("Alianza institucional")
        private set

    var mensaje by mutableStateOf("")
        private set

    var aceptaPrivacidad by mutableStateOf(false)
        private set

    var errorNombre by mutableStateOf(false)
        private set

    var errorCorreo by mutableStateOf(false)
        private set

    var errorTelefono by mutableStateOf(false)
        private set

    var errorOrganizacion by mutableStateOf(false)
        private set

    var errorMensaje by mutableStateOf(false)
        private set

    var errorPrivacidad by mutableStateOf(false)
        private set

    var guardando by mutableStateOf(false)
        private set

    var estado by mutableStateOf("")
        private set

    fun actualizarNombre(valor: String) {
        nombre = valor
        errorNombre = false
    }

    fun actualizarCorreo(valor: String) {
        correo = valor
        errorCorreo = false
    }

    fun actualizarTelefono(valor: String) {
        telefono = valor
        errorTelefono = false
    }

    fun actualizarOrganizacion(valor: String) {
        organizacion = valor
        errorOrganizacion = false
    }

    fun actualizarMotivo(valor: String) {
        motivo = valor
    }

    fun actualizarMensaje(valor: String) {
        mensaje = valor
        errorMensaje = false
    }

    fun actualizarPrivacidad(valor: Boolean) {
        aceptaPrivacidad = valor
        errorPrivacidad = false
    }

    fun validarYGuardar() {
        if (guardando) return

        val validacion = ValidacionesFormulario.validarFormularioContacto(
            nombre = nombre,
            correo = correo,
            telefono = telefono,
            organizacion = organizacion,
            mensaje = mensaje,
            aceptaPrivacidad = aceptaPrivacidad
        )
        errorNombre = validacion.errorNombre
        errorCorreo = validacion.errorCorreo
        errorTelefono = validacion.errorTelefono
        errorOrganizacion = validacion.errorOrganizacion
        errorMensaje = validacion.errorMensaje
        errorPrivacidad = validacion.errorPrivacidad

        if (!validacion.esValido) {
            estado = "Completa correctamente todos los campos obligatorios."
            return
        }

        guardando = true
        estado = ""

        val nombreLimpio = nombre.trim()
        val correoLimpio = correo.trim()
        val telefonoLimpio = telefono.trim()
        val organizacionLimpia = organizacion.trim()
        val motivoSeleccionado = motivo
        val mensajeLimpio = mensaje.trim()

        viewModelScope.launch {
            try {
                val solicitud = SolicitudRequest(
                    nombre = nombreLimpio,
                    correo = correoLimpio,
                    telefono = telefonoLimpio,
                    modalidades = listOf(motivoSeleccionado),
                    aceptaPrivacidad = aceptaPrivacidad,
                    observaciones = ("Organización: $organizacionLimpia. " +
                            "Mensaje: $mensajeLimpio").take(1000)
                )

                val resultado = repository.crearSolicitud(solicitud)

                resultado.onSuccess { respuesta ->
                    val fechaActual = SimpleDateFormat(
                        "dd/MM/yyyy HH:mm",
                        Locale.getDefault()
                    ).format(Date())

                    val contacto = Contacto(
                        nombre = nombreLimpio,
                        correo = correoLimpio,
                        organizacion = organizacionLimpia,
                        motivo = motivoSeleccionado,
                        mensaje = mensajeLimpio,
                        fechaCreacion = fechaActual
                    )

                    contactoDao.insertar(contacto)

                    NotificacionesLocales.enviar(
                        context = getApplication(),
                        titulo = "¡Consulta registrada! 💚",
                        mensaje = "Tu consulta fue enviada correctamente a CORPALIV."
                    )

                    limpiarFormulario()
                    val folio = respuesta.id?.let { " (Solicitud #$it)" } ?: ""
                    estado = "¡Consulta enviada y registrada correctamente!$folio"
                }.onFailure { error ->
                    estado = error.message
                        ?: "No se pudo enviar la consulta al servidor."
                }

            } catch (e: Exception) {
                estado = e.localizedMessage ?: "Ocurrió un error al registrar la consulta."
            } finally {
                guardando = false
            }
        }
    }

    private fun limpiarFormulario() {
        nombre = ""
        correo = ""
        telefono = ""
        organizacion = ""
        motivo = "Alianza institucional"
        mensaje = ""
        aceptaPrivacidad = false
    }
}