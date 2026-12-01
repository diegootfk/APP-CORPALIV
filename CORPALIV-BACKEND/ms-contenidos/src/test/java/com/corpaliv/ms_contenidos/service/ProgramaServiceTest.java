package com.corpaliv.ms_contenidos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.corpaliv.ms_contenidos.model.Programa;
import com.corpaliv.ms_contenidos.repository.ProgramaRepository;

@ExtendWith(MockitoExtension.class)
class ProgramaServiceTest {

    @Mock
    private ProgramaRepository programaRepository;

    @InjectMocks
    private ProgramaService programaService;

    @Test
    void crear_conProgramaValido_guardaYRetornaPrograma() {
        // Arrange
        Programa programa = new Programa();
        programa.setNombre("Escuela Especial Jan Van Dijk");
        programa.setActivo(true);
        when(programaRepository.save(programa)).thenReturn(programa);

        // Act
        Programa resultado = programaService.crear(programa);

        // Assert
        assertEquals("Escuela Especial Jan Van Dijk", resultado.getNombre());
        verify(programaRepository).save(programa);
    }

    @Test
    void listarTodos_cuandoExistenProgramas_retornaLista() {
        // Arrange
        Programa p1 = new Programa();
        p1.setNombre("Programa A");
        Programa p2 = new Programa();
        p2.setNombre("Programa B");
        when(programaRepository.findAll()).thenReturn(List.of(p1, p2));

        // Act
        List<Programa> resultado = programaService.listarTodos();

        // Assert
        assertEquals(2, resultado.size());
        verify(programaRepository).findAll();
    }

    @Test
    void listarTodos_cuandoNoExistenProgramas_retornaListaVacia() {
        // Arrange
        when(programaRepository.findAll()).thenReturn(List.of());

        // Act
        List<Programa> resultado = programaService.listarTodos();

        // Assert
        assertTrue(resultado.isEmpty());
        verify(programaRepository).findAll();
    }

    @Test
    void buscarPorId_cuandoExiste_retornaPrograma() {
        // Arrange
        Programa programa = new Programa();
        programa.setId(1L);
        programa.setNombre("Alba Lab");
        when(programaRepository.findById(1L)).thenReturn(Optional.of(programa));

        // Act
        Programa resultado = programaService.buscarPorId(1L);

        // Assert
        assertEquals(1L, resultado.getId());
        assertEquals("Alba Lab", resultado.getNombre());
    }

    @Test
    void buscarPorId_cuandoNoExiste_lanzaRuntimeException() {
        // Arrange
        when(programaRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> programaService.buscarPorId(99L)
        );

        // Assert
        assertEquals("Programa no encontrado: 99", ex.getMessage());
    }

    @Test
    void actualizar_cuandoExiste_actualizaCamposYGuarda() {
        // Arrange
        Programa existente = new Programa();
        existente.setId(1L);
        existente.setNombre("Nombre Antiguo");

        Programa nuevosDatos = new Programa();
        nuevosDatos.setNombre("Nombre Nuevo");
        nuevosDatos.setDescripcion("Descripción actualizada");
        nuevosDatos.setImagenUrl("albalab_cumple_un_ano");
        nuevosDatos.setActivo(false);

        when(programaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(programaRepository.save(existente)).thenReturn(existente);

        // Act
        Programa resultado = programaService.actualizar(1L, nuevosDatos);

        // Assert
        assertEquals("Nombre Nuevo", resultado.getNombre());
        assertEquals("Descripción actualizada", resultado.getDescripcion());
        assertEquals("albalab_cumple_un_ano", resultado.getImagenUrl());
        assertEquals(false, resultado.getActivo());
        verify(programaRepository).save(existente);
    }

    @Test
    void actualizar_cuandoNoExiste_lanzaRuntimeException() {
        // Arrange
        when(programaRepository.findById(10L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                RuntimeException.class,
                () -> programaService.actualizar(10L, new Programa())
        );
        verify(programaRepository, never()).save(any());
    }

    @Test
    void eliminar_cuandoExiste_eliminaPrograma() {
        // Arrange
        Programa existente = new Programa();
        existente.setId(4L);
        when(programaRepository.findById(4L)).thenReturn(Optional.of(existente));

        // Act
        programaService.eliminar(4L);

        // Assert
        verify(programaRepository).delete(existente);
    }

    @Test
    void eliminar_cuandoNoExiste_lanzaRuntimeException() {
        // Arrange
        when(programaRepository.findById(4L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                RuntimeException.class,
                () -> programaService.eliminar(4L)
        );
        verify(programaRepository, never()).delete(any());
    }
}
