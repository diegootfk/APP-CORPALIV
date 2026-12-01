package com.corpaliv.ms_vinculacion.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void manejarNoEncontrado_retornaNotFoundConMensaje() {
        // Arrange
        RecursoNoEncontradoException ex = new RecursoNoEncontradoException("No encontrado");

        // Act
        ResponseEntity<Map<String, String>> respuesta = handler.manejarNoEncontrado(ex);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertEquals("No encontrado", respuesta.getBody().get("error"));
    }

    @Test
    void manejarValidacion_conErrorDeCampo_retornaBadRequestConMensajeDelCampo() {
        // Arrange
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors())
                .thenReturn(List.of(new FieldError("solicitud", "nombre", "El nombre es obligatorio")));

        // Act
        ResponseEntity<Map<String, String>> respuesta = handler.manejarValidacion(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertEquals("El nombre es obligatorio", respuesta.getBody().get("error"));
    }

    @Test
    void manejarValidacion_sinErroresDeCampoConErrorGlobal_retornaMensajeGlobal() {
        // Arrange
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of());
        when(bindingResult.getAllErrors())
                .thenReturn(List.of(new ObjectError("solicitud", "Error general de validación")));

        // Act
        ResponseEntity<Map<String, String>> respuesta = handler.manejarValidacion(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertEquals("Error general de validación", respuesta.getBody().get("error"));
    }

    @Test
    void manejarValidacion_sinErrores_retornaMensajePorDefecto() {
        // Arrange
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of());
        when(bindingResult.getAllErrors()).thenReturn(List.of());

        // Act
        ResponseEntity<Map<String, String>> respuesta = handler.manejarValidacion(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertEquals("Datos de solicitud inválidos.", respuesta.getBody().get("error"));
    }

    @Test
    void manejarJsonInvalido_retornaBadRequest() {
        // Arrange
        HttpMessageNotReadableException ex = mock(HttpMessageNotReadableException.class);

        // Act
        ResponseEntity<Map<String, String>> respuesta = handler.manejarJsonInvalido(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertEquals(
                "El JSON enviado no es válido o contiene caracteres/formatos incorrectos (usa UTF-8).",
                respuesta.getBody().get("error")
        );
    }

    @Test
    void manejarTipoInvalido_retornaBadRequest() {
        // Arrange
        MethodArgumentTypeMismatchException ex = mock(MethodArgumentTypeMismatchException.class);

        // Act
        ResponseEntity<Map<String, String>> respuesta = handler.manejarTipoInvalido(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertEquals("Parámetro inválido en la solicitud.", respuesta.getBody().get("error"));
    }

    @Test
    void manejarIntegridad_retornaBadRequest() {
        // Arrange
        DataIntegrityViolationException ex = new DataIntegrityViolationException("constraint");

        // Act
        ResponseEntity<Map<String, String>> respuesta = handler.manejarIntegridad(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertEquals(
                "Los datos enviados incumplen las restricciones de almacenamiento.",
                respuesta.getBody().get("error")
        );
    }
}
