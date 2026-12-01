package com.example.corpaliv.ui.viewmodel

import java.util.Locale

internal data class ErroresFormularioContacto(
    val errorNombre: Boolean,
    val errorCorreo: Boolean,
    val errorTelefono: Boolean,
    val errorOrganizacion: Boolean,
    val errorMensaje: Boolean,
    val errorPrivacidad: Boolean
) {
    val esValido: Boolean
        get() = !errorNombre &&
            !errorCorreo &&
            !errorTelefono &&
            !errorOrganizacion &&
            !errorMensaje &&
            !errorPrivacidad
}

internal data class ErroresFormularioColaborar(
    val errorCausa: Boolean,
    val errorNombre: Boolean,
    val errorApellidos: Boolean,
    val errorRut: Boolean,
    val errorCorreo: Boolean,
    val errorTelefono: Boolean,
    val errorAporte: Boolean,
    val errorFecha: Boolean,
    val errorCondiciones: Boolean,
    val errorPrivacidad: Boolean,
    val errorMetodoPago: Boolean
) {
    val esValido: Boolean
        get() = !errorCausa &&
            !errorNombre &&
            !errorApellidos &&
            !errorRut &&
            !errorCorreo &&
            !errorTelefono &&
            !errorAporte &&
            !errorFecha &&
            !errorCondiciones &&
            !errorPrivacidad &&
            !errorMetodoPago
}

internal object ValidacionesFormulario {

    private val REGEX_CORREO =
        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")

    fun esCorreoValido(correo: String): Boolean {
        val limpio = correo.trim()
        return limpio.isNotEmpty() && REGEX_CORREO.matches(limpio)
    }

    fun normalizarRut(valor: String): String {
        val mayus = valor.uppercase(Locale.ROOT)
        return mayus.filterIndexed { index, char ->
            char.isDigit() || (char == 'K' && index == mayus.length - 1)
        }.take(9)
    }

    fun esRutValido(valor: String): Boolean {
        val limpio = valor.uppercase(Locale.ROOT)
            .replace(".", "")
            .replace("-", "")
            .replace(" ", "")

        if (limpio.length !in 2..9) return false

        val cuerpo = limpio.dropLast(1)
        val digitoIngresado = limpio.last()

        if (!cuerpo.all { it.isDigit() }) return false
        if (cuerpo.first() == '0') return false
        if (digitoIngresado !in '0'..'9' && digitoIngresado != 'K') {
            return false
        }

        var multiplicador = 2
        var suma = 0

        for (caracter in cuerpo.reversed()) {
            suma += caracter.digitToInt() * multiplicador
            multiplicador = if (multiplicador == 7) 2 else multiplicador + 1
        }

        val resto = 11 - (suma % 11)
        val digitoCalculado = when (resto) {
            11 -> '0'
            10 -> 'K'
            else -> resto.digitToChar()
        }

        return digitoIngresado == digitoCalculado
    }

    fun esAporteValido(aporte: String): Boolean {
        val cantidad = aporte.toIntOrNull()
        return cantidad != null && cantidad > 0
    }

    fun validarFormularioContacto(
        nombre: String,
        correo: String,
        telefono: String,
        organizacion: String,
        mensaje: String,
        aceptaPrivacidad: Boolean
    ): ErroresFormularioContacto {
        return ErroresFormularioContacto(
            errorNombre = nombre.isBlank(),
            errorCorreo = !esCorreoValido(correo),
            errorTelefono = telefono.isBlank(),
            errorOrganizacion = organizacion.isBlank(),
            errorMensaje = mensaje.isBlank(),
            errorPrivacidad = !aceptaPrivacidad
        )
    }

    fun validarFormularioColaborar(
        causaSeleccionada: String,
        nombre: String,
        apellidos: String,
        rut: String,
        correo: String,
        telefono: String,
        aporte: String,
        fecha: String,
        aceptaCondiciones: Boolean,
        aceptaPrivacidad: Boolean,
        metodoPago: String
    ): ErroresFormularioColaborar {
        return ErroresFormularioColaborar(
            errorCausa = causaSeleccionada.isBlank(),
            errorNombre = nombre.isBlank(),
            errorApellidos = apellidos.isBlank(),
            errorRut = !esRutValido(rut),
            errorCorreo = !esCorreoValido(correo),
            errorTelefono = telefono.isBlank(),
            errorAporte = !esAporteValido(aporte),
            errorFecha = fecha.isBlank(),
            errorCondiciones = !aceptaCondiciones,
            errorPrivacidad = !aceptaPrivacidad,
            errorMetodoPago = metodoPago.isBlank()
        )
    }
}
