package com.corpaliv.ms_vinculacion.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.corpaliv.ms_vinculacion.dto.SolicitudRequest;
import com.corpaliv.ms_vinculacion.model.Solicitud;
import com.corpaliv.ms_vinculacion.service.SolicitudService;

@ExtendWith(MockitoExtension.class)
class SolicitudControllerTest {

    @Mock
    private SolicitudService solicitudService;

    @InjectMocks
    private SolicitudController solicitudController;

    @Test
    void crear_conRequestValido_retornaCreatedConSolicitud() {
        // Arrange
        SolicitudRequest request = new SolicitudRequest();
        request.setNombre("Empresa Test");
        Solicitud creada = new Solicitud();
        creada.setId(1L);
        creada.setNombre("Empresa Test");
        when(solicitudService.crearDesdeRequest(request)).thenReturn(creada);

        // Act
        ResponseEntity<Solicitud> respuesta = solicitudController.crear(request);

        // Assert
        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(1L, respuesta.getBody().getId());
        verify(solicitudService).crearDesdeRequest(request);
    }

    @Test
    void listarTodas_retornaOkConLista() {
        // Arrange
        Solicitud solicitud = new Solicitud();
        when(solicitudService.listarTodas()).thenReturn(List.of(solicitud));

        // Act
        ResponseEntity<List<Solicitud>> respuesta = solicitudController.listarTodas();

        // Assert
        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(1, respuesta.getBody().size());
        verify(solicitudService).listarTodas();
    }

    @Test
    void buscarPorId_retornaOkConSolicitud() {
        // Arrange
        Solicitud solicitud = new Solicitud();
        solicitud.setId(5L);
        when(solicitudService.buscarPorId(5L)).thenReturn(solicitud);

        // Act
        ResponseEntity<Solicitud> respuesta = solicitudController.buscarPorId(5L);

        // Assert
        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(5L, respuesta.getBody().getId());
        verify(solicitudService).buscarPorId(5L);
    }

    @Test
    void actualizar_retornaOkConSolicitudActualizada() {
        // Arrange
        Solicitud datos = new Solicitud();
        datos.setNombre("Actualizada");
        when(solicitudService.actualizar(5L, datos)).thenReturn(datos);

        // Act
        ResponseEntity<Solicitud> respuesta = solicitudController.actualizar(5L, datos);

        // Assert
        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals("Actualizada", respuesta.getBody().getNombre());
        verify(solicitudService).actualizar(5L, datos);
    }

    @Test
    void eliminar_retornaNoContent() {
        // Act
        ResponseEntity<Void> respuesta = solicitudController.eliminar(5L);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
        verify(solicitudService).eliminar(5L);
    }
}
