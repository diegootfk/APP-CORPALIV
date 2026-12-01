package com.corpaliv.ms_contenidos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.corpaliv.ms_contenidos.model.IndicadorImpacto;
import com.corpaliv.ms_contenidos.repository.IndicadorImpactoRepository;

@ExtendWith(MockitoExtension.class)
class IndicadorImpactoServiceTest {

    @Mock
    private IndicadorImpactoRepository indicadorRepository;

    @InjectMocks
    private IndicadorImpactoService indicadorService;

    @Test
    void crear_conIndicadorValido_guardaYRetornaIndicador() {
        // Arrange
        IndicadorImpacto indicador = new IndicadorImpacto();
        indicador.setNombre("Personas capacitadas");
        indicador.setValor(120.0);
        when(indicadorRepository.save(indicador)).thenReturn(indicador);

        // Act
        IndicadorImpacto resultado = indicadorService.crear(indicador);

        // Assert
        assertEquals("Personas capacitadas", resultado.getNombre());
        assertEquals(120.0, resultado.getValor());
        verify(indicadorRepository).save(indicador);
    }

    @Test
    void listarTodos_cuandoExistenIndicadores_retornaLista() {
        // Arrange
        when(indicadorRepository.findAll()).thenReturn(List.of(new IndicadorImpacto()));

        // Act
        List<IndicadorImpacto> resultado = indicadorService.listarTodos();

        // Assert
        assertEquals(1, resultado.size());
        verify(indicadorRepository).findAll();
    }

    @Test
    void listarTodos_cuandoNoExistenIndicadores_retornaListaVacia() {
        // Arrange
        when(indicadorRepository.findAll()).thenReturn(List.of());

        // Act
        List<IndicadorImpacto> resultado = indicadorService.listarTodos();

        // Assert
        assertTrue(resultado.isEmpty());
    }

    @Test
    void buscarPorId_cuandoExiste_retornaIndicador() {
        // Arrange
        IndicadorImpacto indicador = new IndicadorImpacto();
        indicador.setId(7L);
        indicador.setNombre("Alianzas activas");
        when(indicadorRepository.findById(7L)).thenReturn(Optional.of(indicador));

        // Act
        IndicadorImpacto resultado = indicadorService.buscarPorId(7L);

        // Assert
        assertEquals(7L, resultado.getId());
        assertEquals("Alianzas activas", resultado.getNombre());
    }

    @Test
    void buscarPorId_cuandoNoExiste_lanzaRuntimeException() {
        // Arrange
        when(indicadorRepository.findById(15L)).thenReturn(Optional.empty());

        // Act
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> indicadorService.buscarPorId(15L)
        );

        // Assert
        assertEquals("Indicador no encontrado: 15", ex.getMessage());
    }

    @Test
    void actualizar_cuandoExiste_actualizaCamposYGuarda() {
        // Arrange
        IndicadorImpacto existente = new IndicadorImpacto();
        existente.setId(1L);

        IndicadorImpacto datos = new IndicadorImpacto();
        datos.setNombre("Tasa de inserción");
        datos.setDescripcion("Porcentaje anual");
        datos.setValor(85.5);
        datos.setUnidad("%");
        datos.setPeriodo(2026);

        when(indicadorRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(indicadorRepository.save(existente)).thenReturn(existente);

        // Act
        IndicadorImpacto resultado = indicadorService.actualizar(1L, datos);

        // Assert
        assertEquals("Tasa de inserción", resultado.getNombre());
        assertEquals("Porcentaje anual", resultado.getDescripcion());
        assertEquals(85.5, resultado.getValor());
        assertEquals("%", resultado.getUnidad());
        assertEquals(2026, resultado.getPeriodo());
        verify(indicadorRepository).save(existente);
    }

    @Test
    void actualizar_cuandoNoExiste_lanzaRuntimeException() {
        // Arrange
        when(indicadorRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                RuntimeException.class,
                () -> indicadorService.actualizar(99L, new IndicadorImpacto())
        );
        verify(indicadorRepository, never()).save(any());
    }

    @Test
    void eliminar_cuandoExiste_eliminaIndicador() {
        // Arrange
        IndicadorImpacto existente = new IndicadorImpacto();
        existente.setId(2L);
        when(indicadorRepository.findById(2L)).thenReturn(Optional.of(existente));

        // Act
        indicadorService.eliminar(2L);

        // Assert
        verify(indicadorRepository).delete(existente);
    }

    @Test
    void eliminar_cuandoNoExiste_lanzaRuntimeException() {
        // Arrange
        when(indicadorRepository.findById(2L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                RuntimeException.class,
                () -> indicadorService.eliminar(2L)
        );
        verify(indicadorRepository, never()).delete(any());
    }
}
