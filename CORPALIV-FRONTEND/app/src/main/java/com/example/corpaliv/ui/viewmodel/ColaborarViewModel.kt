
package com.example.corpaliv.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.NotificacionesLocales
import com.example.corpaliv.data.local.Solicitud
import com.example.corpaliv.data.local.SolicitudDatabase
import com.example.corpaliv.data.remote.SolicitudRequest
import com.example.corpaliv.data.repository.SolicitudRepository
import kotlinx.coroutines.launch

class ColaborarViewModel(application: Application) : AndroidViewModel(application) {

    private val solicitudDao =
        SolicitudDatabase.obtenerBaseDatos(application).solicitudDao()

    private val repository = SolicitudRepository()

    var nombre by mutableStateOf("")
    var apellidos by mutableStateOf("")
    var rut by mutableStateOf("")
        private set
    var correo by mutableStateOf("")
    var telefono by mutableStateOf("")
    var aporte by mutableStateOf("")
    var fecha by mutableStateOf("")
    var causaSeleccionada by mutableStateOf("")
    var aporteMensual by mutableStateOf(false)
    var metodoPago by mutableStateOf("")

    var aceptaCondiciones by mutableStateOf(false)
    var aceptaPrivacidad by mutableStateOf(false)
    var recibirNovedades by mutableStateOf(false)
    var anonima by mutableStateOf(false)

    var errorNombre by mutableStateOf(false)
    var errorApellidos by mutableStateOf(false)
    var errorRut by mutableStateOf(false)
    var errorCorreo by mutableStateOf(false)
    var errorTelefono by mutableStateOf(false)
    var errorAporte by mutableStateOf(false)
    var errorFecha by mutableStateOf(false)
    var errorCondiciones by mutableStateOf(false)
    var errorPrivacidad by mutableStateOf(false)
    var errorMetodoPago by mutableStateOf(false)

    var mensaje by mutableStateOf("")
    var guardando by mutableStateOf(false)

    var solicitudes by mutableStateOf<List<Solicitud>>(emptyList())
        private set

    init {
        cargarSolicitudes()
    }

    fun seleccionarCausa(causa: String) {
        causaSeleccionada = causa
        mensaje = ""
    }

    fun volverACausas() {
        causaSeleccionada = ""
        mensaje = ""
    }

    fun actualizarRut(valor: String) {
        rut = ValidacionesFormulario.normalizarRut(valor)

        errorRut = false
        mensaje = ""
    }

    fun cargarSolicitudes() {
        viewModelScope.launch {
            try {
                solicitudes = solicitudDao.obtenerTodas()
            } catch (e: Exception) {
                mensaje = "No se pudieron cargar las solicitudes."
            }
        }
    }

    fun validarSolicitud(): Boolean {
        val resultado = ValidacionesFormulario.validarFormularioColaborar(
            causaSeleccionada = causaSeleccionada,
            nombre = nombre,
            apellidos = apellidos,
            rut = rut,
            correo = correo,
            telefono = telefono,
            aporte = aporte,
            fecha = fecha,
            aceptaCondiciones = aceptaCondiciones,
            aceptaPrivacidad = aceptaPrivacidad,
            metodoPago = metodoPago
        )
        errorNombre = resultado.errorNombre
        errorApellidos = resultado.errorApellidos
        errorRut = resultado.errorRut
        errorCorreo = resultado.errorCorreo
        errorTelefono = resultado.errorTelefono
        errorAporte = resultado.errorAporte
        errorFecha = resultado.errorFecha
        errorCondiciones = resultado.errorCondiciones
        errorPrivacidad = resultado.errorPrivacidad
        errorMetodoPago = resultado.errorMetodoPago

        return resultado.esValido
    }

    fun validarYGuardarSolicitud() {
        if (guardando) return

        if (!validarSolicitud()) {
            mensaje = "Completa los campos obligatorios y acepta las condiciones."
            return
        }

        guardando = true
        mensaje = ""

        val nombreLimpio = nombre.trim()
        val apellidosLimpios = apellidos.trim()
        val rutLimpio = rut.replace(".", "").trim()
        val correoLimpio = correo.trim()
        val telefonoLimpio = telefono.trim()
        val aporteMonto = aporte.toInt()
        val fechaSeleccionada = fecha
        val causaActual = causaSeleccionada
        val esMensual = aporteMensual
        val metodoSeleccionado = metodoPago
        val esAnonima = anonima
        val quiereNovedades = recibirNovedades

        viewModelScope.launch {
            try {
                val modalidad = if (esMensual) {
                    "Aporte mensual"
                } else {
                    "Aporte único"
                }

                val solicitudBackend = SolicitudRequest(
                    nombre = "$nombreLimpio $apellidosLimpios".trim(),
                    correo = correoLimpio,
                    telefono = telefonoLimpio,
                    modalidades = listOf(causaActual, modalidad),
                    aceptaPrivacidad = aceptaPrivacidad,
                    observaciones = ("Intención de aporte (sin pasarela de pago; no se realizó ningún cobro). " +
                            "Monto referencial: $${aporteMonto} CLP. " +
                            "Fecha: $fechaSeleccionada. " +
                            "Periodicidad: $modalidad. " +
                            "Medio seleccionado: $metodoSeleccionado. " +
                            "RUT: $rutLimpio. " +
                            "Donación anónima: ${if (esAnonima) "Sí" else "No"}. " +
                            "Recibir novedades: ${if (quiereNovedades) "Sí" else "No"}").take(1000)
                )

                val resultado = repository.crearSolicitud(solicitudBackend)

                resultado.onSuccess { respuesta ->
                    val solicitudLocal = Solicitud(
                        nombre = nombreLimpio,
                        apellidos = apellidosLimpios,
                        rut = rutLimpio,
                        correo = correoLimpio,
                        aporte = aporteMonto,
                        fecha = fechaSeleccionada,
                        recibirNovedades = quiereNovedades,
                        anonima = esAnonima,
                        causa = causaActual,
                        aporteMensual = esMensual,
                        metodoPago = metodoSeleccionado
                    )

                    solicitudDao.insertar(solicitudLocal)
                    solicitudes = solicitudDao.obtenerTodas()

                    limpiarFormulario()
                    val folio = respuesta.id?.let { " (Solicitud #$it)" } ?: ""
                    mensaje = "¡Tu intención de aporte fue registrada correctamente!$folio No se ha procesado ningún cobro."

                    NotificacionesLocales.enviar(
                        context = getApplication(),
                        titulo = "¡Gracias por colaborar! 💚",
                        mensaje = "Tu intención de aporte fue registrada. No se ha procesado ningún pago."
                    )
                }.onFailure { error ->
                    mensaje = error.message
                        ?: "No se pudo enviar la solicitud al servidor."
                }
            } catch (e: Exception) {
                mensaje = e.localizedMessage ?: "Ocurrió un error al registrar la solicitud."
            } finally {
                guardando = false
            }
        }
    }

    private fun limpiarFormulario() {
        nombre = ""
        apellidos = ""
        rut = ""
        correo = ""
        telefono = ""
        aporte = ""
        fecha = ""
        aporteMensual = false
        metodoPago = ""
        aceptaCondiciones = false
        aceptaPrivacidad = false
        recibirNovedades = false
        anonima = false
    }
}
