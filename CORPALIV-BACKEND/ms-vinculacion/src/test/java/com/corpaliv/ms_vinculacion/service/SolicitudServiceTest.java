package com.corpaliv.ms_vinculacion.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.corpaliv.ms_vinculacion.dto.SolicitudRequest;
import com.corpaliv.ms_vinculacion.exception.RecursoNoEncontradoException;
import com.corpaliv.ms_vinculacion.model.EstadoSolicitud;
import com.corpaliv.ms_vinculacion.model.Solicitud;
import com.corpaliv.ms_vinculacion.repository.SolicitudRepository;

@ExtendWith(MockitoExtension.class)
class SolicitudServiceTest {

    @Mock
    private SolicitudRepository solicitudRepository;

    @InjectMocks
    private SolicitudService solicitudService;

    @Test
    void crearDesdeRequest_conDatosValidos_normalizaCamposYGuarda() {
        // Arrange
        SolicitudRequest request = new SolicitudRequest();
        request.setNombre("  Fundación Ejemplo  ");
        request.setCorreo("  contacto@ejemplo.cl  ");
        request.setTelefono("  +56912345678  ");
        request.setModalidades(List.of("Voluntariado", "Alianza"));
        request.setAceptaPrivacidad(true);
        request.setObservaciones("  Interesados en colaborar  ");

        when(solicitudRepository.save(any(Solicitud.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Solicitud resultado = solicitudService.crearDesdeRequest(request);

        // Assert
        ArgumentCaptor<Solicitud> captor = ArgumentCaptor.forClass(Solicitud.class);
        verify(solicitudRepository).save(captor.capture());
        Solicitud guardada = captor.getValue();

        assertEquals("Fundación Ejemplo", guardada.getNombre());
        assertEquals("contacto@ejemplo.cl", guardada.getCorreo());
        assertEquals("+56912345678", guardada.getTelefono());
        assertEquals(List.of("Voluntariado", "Alianza"), guardada.getModalidades());
        assertTrue(guardada.getAceptaPrivacidad());
        assertEquals("Interesados en colaborar", guardada.getObservaciones());
        assertEquals(guardada, resultado);
    }

    @Test
    void crearDesdeRequest_conCamposOpcionalesEnBlancoONulos_asignaValoresPorDefecto() {
        // Arrange
        SolicitudRequest request = new SolicitudRequest();
        request.setNombre(null);
        request.setCorreo("   ");
        request.setTelefono("");
        request.setModalidades(null);
        request.setAceptaPrivacidad(null);
        request.setObservaciones("   ");

        when(solicitudRepository.save(any(Solicitud.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Solicitud resultado = solicitudService.crearDesdeRequest(request);

        // Assert
        assertNull(resultado.getNombre());
        assertNull(resultado.getCorreo());
        assertNull(resultado.getTelefono());
        assertNotNull(resultado.getModalidades());
        assertTrue(resultado.getModalidades().isEmpty());
        assertFalse(resultado.getAceptaPrivacidad());
        assertNull(resultado.getObservaciones());
        verify(solicitudRepository).save(any(Solicitud.class));
    }

    @Test
    void crearDesdeRequest_conOpcionalesNulosYPrivacidadFalsa_asignaNullYFalse() {
        // Arrange
        SolicitudRequest request = new SolicitudRequest();
        request.setNombre("Ana");
        request.setCorreo(null);
        request.setTelefono(null);
        request.setObservaciones(null);
        request.setAceptaPrivacidad(false);

        when(solicitudRepository.save(any(Solicitud.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Solicitud resultado = solicitudService.crearDesdeRequest(request);

        // Assert
        assertEquals("Ana", resultado.getNombre());
        assertNull(resultado.getCorreo());
        assertNull(resultado.getTelefono());
        assertNull(resultado.getObservaciones());
        assertFalse(resultado.getAceptaPrivacidad());
    }

    @Test
    void crear_conSolicitudValida_guardaYRetornaSolicitud() {
        // Arrange
        Solicitud solicitud = new Solicitud();
        solicitud.setNombre("Ana Pérez");
        solicitud.setAceptaPrivacidad(true);
        when(solicitudRepository.save(solicitud)).thenReturn(solicitud);

        // Act
        Solicitud resultado = solicitudService.crear(solicitud);

        // Assert
        assertEquals("Ana Pérez", resultado.getNombre());
        verify(solicitudRepository).save(solicitud);
    }

    @Test
    void listarTodas_cuandoExistenSolicitudes_retornaListaCompleta() {
        // Arrange
        Solicitud primera = new Solicitud();
        primera.setNombre("Empresa Uno");
        Solicitud segunda = new Solicitud();
        segunda.setNombre("Empresa Dos");
        when(solicitudRepository.findAll()).thenReturn(List.of(primera, segunda));

        // Act
        List<Solicitud> resultado = solicitudService.listarTodas();

        // Assert
        assertEquals(2, resultado.size());
        verify(solicitudRepository).findAll();
    }

    @Test
    void listarTodas_cuandoNoExistenSolicitudes_retornaListaVacia() {
        // Arrange
        when(solicitudRepository.findAll()).thenReturn(List.of());

        // Act
        List<Solicitud> resultado = solicitudService.listarTodas();

        // Assert
        assertTrue(resultado.isEmpty());
        verify(solicitudRepository).findAll();
    }

    @Test
    void buscarPorId_cuandoExiste_retornaSolicitud() {
        // Arrange
        Solicitud solicitud = new Solicitud();
        solicitud.setId(1L);
        solicitud.setNombre("Carlos Soto");
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(solicitud));

        // Act
        Solicitud resultado = solicitudService.buscarPorId(1L);

        // Assert
        assertEquals(1L, resultado.getId());
        assertEquals("Carlos Soto", resultado.getNombre());
        verify(solicitudRepository).findById(1L);
    }

    @Test
    void buscarPorId_cuandoNoExiste_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(solicitudRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        RecursoNoEncontradoException excepcion = assertThrows(
                RecursoNoEncontradoException.class,
                () -> solicitudService.buscarPorId(99L)
        );

        // Assert
        assertEquals("No existe una solicitud con el ID: 99", excepcion.getMessage());
    }

    @Test
    void actualizar_cuandoExisteYEstadoNoNulo_actualizaTodosLosCampos() {
        // Arrange
        Solicitud existente = new Solicitud();
        existente.setId(1L);
        existente.setEstado(EstadoSolicitud.RECIBIDA);

        Solicitud nuevosDatos = new Solicitud();
        nuevosDatos.setNombre("Nuevo Nombre");
        nuevosDatos.setCorreo("nuevo@correo.cl");
        nuevosDatos.setTelefono("+56999999999");
        nuevosDatos.setModalidades(List.of("Donación"));
        nuevosDatos.setAceptaPrivacidad(true);
        nuevosDatos.setEstado(EstadoSolicitud.CONTACTADO);
        nuevosDatos.setObservaciones("Actualizado");

        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(solicitudRepository.save(existente)).thenReturn(existente);

        // Act
        Solicitud resultado = solicitudService.actualizar(1L, nuevosDatos);

        // Assert
        assertEquals("Nuevo Nombre", resultado.getNombre());
        assertEquals("nuevo@correo.cl", resultado.getCorreo());
        assertEquals("+56999999999", resultado.getTelefono());
        assertEquals(List.of("Donación"), resultado.getModalidades());
        assertTrue(resultado.getAceptaPrivacidad());
        assertEquals(EstadoSolicitud.CONTACTADO, resultado.getEstado());
        assertEquals("Actualizado", resultado.getObservaciones());
        verify(solicitudRepository).save(existente);
    }

    @Test
    void actualizar_cuandoEstadoEsNulo_conservaEstadoAnterior() {
        // Arrange
        Solicitud existente = new Solicitud();
        existente.setId(2L);
        existente.setEstado(EstadoSolicitud.EN_REVISION);

        Solicitud nuevosDatos = new Solicitud();
        nuevosDatos.setNombre("Nombre Actualizado");
        nuevosDatos.setAceptaPrivacidad(true);
        nuevosDatos.setEstado(null);

        when(solicitudRepository.findById(2L)).thenReturn(Optional.of(existente));
        when(solicitudRepository.save(existente)).thenReturn(existente);

        // Act
        Solicitud resultado = solicitudService.actualizar(2L, nuevosDatos);

        // Assert
        assertEquals(EstadoSolicitud.EN_REVISION, resultado.getEstado());
        assertEquals("Nombre Actualizado", resultado.getNombre());
        verify(solicitudRepository).save(existente);
    }

    @Test
    void actualizar_cuandoNoExiste_lanzaRecursoNoEncontradoException() {
        // Arrange
        Solicitud datos = new Solicitud();
        when(solicitudRepository.findById(50L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> solicitudService.actualizar(50L, datos)
        );
        verify(solicitudRepository, never()).save(any());
    }

    @Test
    void eliminar_cuandoExiste_eliminaSolicitud() {
        // Arrange
        Solicitud existente = new Solicitud();
        existente.setId(3L);
        when(solicitudRepository.findById(3L)).thenReturn(Optional.of(existente));

        // Act
        solicitudService.eliminar(3L);

        // Assert
        verify(solicitudRepository).delete(existente);
    }

    @Test
    void eliminar_cuandoNoExiste_lanzaRecursoNoEncontradoException() {
        // Arrange
        when(solicitudRepository.findById(77L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> solicitudService.eliminar(77L)
        );
        verify(solicitudRepository, never()).delete(any());
    }
}
