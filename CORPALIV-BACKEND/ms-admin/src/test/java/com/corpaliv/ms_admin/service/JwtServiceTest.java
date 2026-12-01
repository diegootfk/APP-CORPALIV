package com.corpaliv.ms_admin.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRET_PRUEBA = "CORPALIV-CLAVE-SECRETA-2026-PRUEBAS-UNITARIAS";
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET_PRUEBA, 60_000L);
    }

    @Test
    void generarToken_yExtraerCorreo_retornaCorreoOriginal() {
        // Arrange
        String correo = "admin@corpaliv.cl";

        // Act
        String token = jwtService.generarToken(correo);
        String correoExtraido = jwtService.extraerCorreo(token);

        // Assert
        assertNotNull(token);
        assertEquals(correo, correoExtraido);
    }

    @Test
    void validarToken_conTokenValidoYCorreoCorrecto_retornaTrue() {
        // Arrange
        String correo = "usuario@corpaliv.cl";
        String token = jwtService.generarToken(correo);

        // Act
        boolean valido = jwtService.validarToken(token, correo);

        // Assert
        assertTrue(valido);
    }

    @Test
    void validarToken_conCorreoDistinto_retornaFalse() {
        // Arrange
        String token = jwtService.generarToken("usuario1@corpaliv.cl");

        // Act
        boolean valido = jwtService.validarToken(token, "usuario2@corpaliv.cl");

        // Assert
        assertFalse(valido);
    }

    @Test
    void validarToken_conTokenMalformado_retornaFalse() {
        // Act
        boolean valido = jwtService.validarToken("token.invalido.firma", "admin@corpaliv.cl");

        // Assert
        assertFalse(valido);
    }

    @Test
    void validarToken_conTokenExpirado_retornaFalse() {
        // Arrange
        JwtService jwtExpirado = new JwtService(SECRET_PRUEBA, -1_000L);
        String tokenExpirado = jwtExpirado.generarToken("admin@corpaliv.cl");

        // Act
        boolean valido = jwtService.validarToken(tokenExpirado, "admin@corpaliv.cl");

        // Assert
        assertFalse(valido);
    }
}
