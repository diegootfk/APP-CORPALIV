package com.example.corpaliv.ui.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesFormularioTest {

    @Test
    fun esCorreoValido_conFormatoCorrecto_retornaTrue() {
        assertTrue(ValidacionesFormulario.esCorreoValido("contacto@corpaliv.cl"))
        assertTrue(ValidacionesFormulario.esCorreoValido("  persona.ejemplo+1@correo.com  "))
    }

    @Test
    fun esCorreoValido_conFormatoInvalidoOVacio_retornaFalse() {
        assertFalse(ValidacionesFormulario.esCorreoValido(""))
        assertFalse(ValidacionesFormulario.esCorreoValido("   "))
        assertFalse(ValidacionesFormulario.esCorreoValido("correo-sin-arroba.cl"))
        assertFalse(ValidacionesFormulario.esCorreoValido("usuario@dominio"))
        assertFalse(ValidacionesFormulario.esCorreoValido("@dominio.cl"))
    }

    @Test
    fun normalizarRut_limpiaCaracteresNoPermitidosYConservaDigitoK() {
        assertEquals("123456785", ValidacionesFormulario.normalizarRut("12.345.678-5"))
        assertEquals("11111112K", ValidacionesFormulario.normalizarRut("11.111.112-k"))
        assertEquals("123456789", ValidacionesFormulario.normalizarRut("1234567890"))
    }

    @Test
    fun esRutValido_conRutsChilenosValidos_retornaTrue() {
        assertTrue(ValidacionesFormulario.esRutValido("123456785"))
        assertTrue(ValidacionesFormulario.esRutValido("11.111.112-k"))
        assertTrue(ValidacionesFormulario.esRutValido("12.345.675-0"))
    }

    @Test
    fun esRutValido_conRutsInvalidos_retornaFalse() {
        assertFalse(ValidacionesFormulario.esRutValido(""))
        assertFalse(ValidacionesFormulario.esRutValido("1"))
        assertFalse(ValidacionesFormulario.esRutValido("012345678"))
        assertFalse(ValidacionesFormulario.esRutValido("123456780"))
        assertFalse(ValidacionesFormulario.esRutValido("12345678A"))
    }

    @Test
    fun esAporteValido_compruebaMontoNumericoPositivo() {
        assertTrue(ValidacionesFormulario.esAporteValido("5000"))
        assertFalse(ValidacionesFormulario.esAporteValido("0"))
        assertFalse(ValidacionesFormulario.esAporteValido("-1000"))
        assertFalse(ValidacionesFormulario.esAporteValido("abc"))
        assertFalse(ValidacionesFormulario.esAporteValido(""))
    }

    @Test
    fun validarFormularioContacto_conTodosLosCamposValidos_esValido() {
        val resultado = ValidacionesFormulario.validarFormularioContacto(
            nombre = "María González",
            correo = "maria@empresa.cl",
            telefono = "+56912345678",
            organizacion = "Fundación Aliada",
            mensaje = "Nos gustaría coordinar una reunión.",
            aceptaPrivacidad = true
        )

        assertTrue(resultado.esValido)
        assertFalse(resultado.errorNombre)
        assertFalse(resultado.errorCorreo)
        assertFalse(resultado.errorTelefono)
        assertFalse(resultado.errorOrganizacion)
        assertFalse(resultado.errorMensaje)
        assertFalse(resultado.errorPrivacidad)
    }

    @Test
    fun validarFormularioContacto_conCamposObligatoriosFaltantes_marcaErrores() {
        val resultado = ValidacionesFormulario.validarFormularioContacto(
            nombre = "  ",
            correo = "correo-invalido",
            telefono = "",
            organizacion = "",
            mensaje = " ",
            aceptaPrivacidad = false
        )

        assertFalse(resultado.esValido)
        assertTrue(resultado.errorNombre)
        assertTrue(resultado.errorCorreo)
        assertTrue(resultado.errorTelefono)
        assertTrue(resultado.errorOrganizacion)
        assertTrue(resultado.errorMensaje)
        assertTrue(resultado.errorPrivacidad)
    }

    @Test
    fun validarFormularioColaborar_conDatosCompletosYValidos_esValido() {
        val resultado = ValidacionesFormulario.validarFormularioColaborar(
            causaSeleccionada = "Educación inclusiva",
            nombre = "Carlos",
            apellidos = "Muñoz",
            rut = "123456785",
            correo = "carlos@correo.cl",
            telefono = "912345678",
            aporte = "10000",
            fecha = "01/12/2026",
            aceptaCondiciones = true,
            aceptaPrivacidad = true,
            metodoPago = "Transferencia"
        )

        assertTrue(resultado.esValido)
        assertFalse(resultado.errorCausa)
        assertFalse(resultado.errorRut)
        assertFalse(resultado.errorAporte)
    }

    @Test
    fun validarFormularioColaborar_conDatosInvalidos_retornaErroresEspecificos() {
        val resultado = ValidacionesFormulario.validarFormularioColaborar(
            causaSeleccionada = "",
            nombre = "",
            apellidos = "  ",
            rut = "123456780",
            correo = "mal-correo",
            telefono = "",
            aporte = "0",
            fecha = "",
            aceptaCondiciones = false,
            aceptaPrivacidad = false,
            metodoPago = ""
        )

        assertFalse(resultado.esValido)
        assertTrue(resultado.errorCausa)
        assertTrue(resultado.errorNombre)
        assertTrue(resultado.errorApellidos)
        assertTrue(resultado.errorRut)
        assertTrue(resultado.errorCorreo)
        assertTrue(resultado.errorTelefono)
        assertTrue(resultado.errorAporte)
        assertTrue(resultado.errorFecha)
        assertTrue(resultado.errorCondiciones)
        assertTrue(resultado.errorPrivacidad)
        assertTrue(resultado.errorMetodoPago)
    }
}
