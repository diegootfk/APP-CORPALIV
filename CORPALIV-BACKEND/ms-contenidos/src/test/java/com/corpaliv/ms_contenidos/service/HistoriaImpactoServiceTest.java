package com.corpaliv.ms_contenidos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.corpaliv.ms_contenidos.model.HistoriaImpacto;
import com.corpaliv.ms_contenidos.repository.HistoriaImpactoRepository;

@ExtendWith(MockitoExtension.class)
class HistoriaImpactoServiceTest {

    @Mock
    private HistoriaImpactoRepository historiaRepository;

    @InjectMocks
    private HistoriaImpactoService historiaService;

    @Test
    void crear_cuandoEstaAutorizadaYPublicada_guardaHistoria() {
        // Arrange
        HistoriaImpacto historia = new HistoriaImpacto();
        historia.setTitulo("Historia de Victoria");
        historia.setAutorizada(true);
        historia.setPublicada(true);
        when(historiaRepository.save(historia)).thenReturn(historia);

        // Act
        HistoriaImpacto resultado = historiaService.crear(historia);

        // Assert
        assertEquals("Historia de Victoria", resultado.getTitulo());
        verify(historiaRepository).save(historia);
    }

    @Test
    void crear_cuandoNoEstaPublicadaNiAutorizada_guardaBorrador() {
        // Arrange
        HistoriaImpacto borrador = new HistoriaImpacto();
        borrador.setTitulo("Borrador");
        borrador.setAutorizada(false);
        borrador.setPublicada(false);
        when(historiaRepository.save(borrador)).thenReturn(borrador);

        // Act
        HistoriaImpacto resultado = historiaService.crear(borrador);

        // Assert
        assertEquals("Borrador", resultado.getTitulo());
        verify(historiaRepository).save(borrador);
    }

    @Test
    void crear_cuandoPublicadaSinAutorizacion_lanzaIllegalArgumentException() {
        // Arrange
        HistoriaImpacto historia = new HistoriaImpacto();
        historia.setTitulo("Historia sin permiso");
        historia.setAutorizada(false);
        historia.setPublicada(true);

        // Act
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> historiaService.crear(historia)
        );

        // Assert
        assertEquals("No se puede publicar una historia sin autorización", ex.getMessage());
        verify(historiaRepository, never()).save(any());
    }

    @Test
    void listarTodas_retornaTodasLasHistorias() {
        // Arrange
        when(historiaRepository.findAll()).thenReturn(List.of(new HistoriaImpacto()));

        // Act
        List<HistoriaImpacto> resultado = historiaService.listarTodas();

        // Assert
        assertEquals(1, resultado.size());
        verify(historiaRepository).findAll();
    }

    @Test
    void listarPublicadas_cuandoNoExisten_retornaListaVacia() {
        // Arrange
        when(historiaRepository.findByPublicadaTrueAndAutorizadaTrue()).thenReturn(List.of());

        // Act
        List<HistoriaImpacto> resultado = historiaService.listarPublicadas();

        // Assert
        assertTrue(resultado.isEmpty());
        verify(historiaRepository).findByPublicadaTrueAndAutorizadaTrue();
    }

    @Test
    void buscarPorId_cuandoExiste_retornaHistoria() {
        // Arrange
        HistoriaImpacto historia = new HistoriaImpacto();
        historia.setId(2L);
        historia.setTitulo("Inclusión Real");
        when(historiaRepository.findById(2L)).thenReturn(Optional.of(historia));

        // Act
        HistoriaImpacto resultado = historiaService.buscarPorId(2L);

        // Assert
        assertEquals(2L, resultado.getId());
        assertEquals("Inclusión Real", resultado.getTitulo());
    }

    @Test
    void buscarPorId_cuandoNoExiste_lanzaRuntimeException() {
        // Arrange
        when(historiaRepository.findById(44L)).thenReturn(Optional.empty());

        // Act
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> historiaService.buscarPorId(44L)
        );

        // Assert
        assertEquals("Historia no encontrada: 44", ex.getMessage());
    }

    @Test
    void actualizar_conDatosValidos_actualizaYGuarda() {
        // Arrange
        HistoriaImpacto existente = new HistoriaImpacto();
        existente.setId(1L);

        LocalDateTime fecha = LocalDateTime.of(2026, 11, 15, 10, 0);
        HistoriaImpacto datos = new HistoriaImpacto();
        datos.setTitulo("Título actualizado");
        datos.setResumen("Resumen");
        datos.setContenido("Contenido completo");
        datos.setImagenUrl("img.png");
        datos.setAutorizada(true);
        datos.setAnonimizada(true);
        datos.setPublicada(true);
        datos.setFechaPublicacion(fecha);

        when(historiaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(historiaRepository.save(existente)).thenReturn(existente);

        // Act
        HistoriaImpacto resultado = historiaService.actualizar(1L, datos);

        // Assert
        assertEquals("Título actualizado", resultado.getTitulo());
        assertEquals("Resumen", resultado.getResumen());
        assertEquals("Contenido completo", resultado.getContenido());
        assertEquals("img.png", resultado.getImagenUrl());
        assertTrue(resultado.getAutorizada());
        assertTrue(resultado.getAnonimizada());
        assertTrue(resultado.getPublicada());
        assertEquals(fecha, resultado.getFechaPublicacion());
        verify(historiaRepository).save(existente);
    }

    @Test
    void actualizar_cuandoIntentaPublicarSinAutorizacion_lanzaIllegalArgumentException() {
        // Arrange
        HistoriaImpacto existente = new HistoriaImpacto();
        existente.setId(1L);
        HistoriaImpacto datos = new HistoriaImpacto();
        datos.setTitulo("Sin autorización");
        datos.setAutorizada(null);
        datos.setPublicada(true);

        when(historiaRepository.findById(1L)).thenReturn(Optional.of(existente));

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> historiaService.actualizar(1L, datos)
        );
        verify(historiaRepository, never()).save(any());
    }

    @Test
    void actualizar_cuandoNoExiste_lanzaRuntimeException() {
        // Arrange
        when(historiaRepository.findById(8L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                RuntimeException.class,
                () -> historiaService.actualizar(8L, new HistoriaImpacto())
        );
        verify(historiaRepository, never()).save(any());
    }

    @Test
    void eliminar_cuandoExiste_eliminaHistoria() {
        // Arrange
        HistoriaImpacto existente = new HistoriaImpacto();
        existente.setId(3L);
        when(historiaRepository.findById(3L)).thenReturn(Optional.of(existente));

        // Act
        historiaService.eliminar(3L);

        // Assert
        verify(historiaRepository).delete(existente);
    }

    @Test
    void eliminar_cuandoNoExiste_lanzaRuntimeException() {
        // Arrange
        when(historiaRepository.findById(3L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                RuntimeException.class,
                () -> historiaService.eliminar(3L)
        );
        verify(historiaRepository, never()).delete(any());
    }
}
