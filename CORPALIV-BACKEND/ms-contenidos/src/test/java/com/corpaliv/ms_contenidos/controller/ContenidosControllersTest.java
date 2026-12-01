package com.corpaliv.ms_contenidos.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

import com.corpaliv.ms_contenidos.model.HistoriaImpacto;
import com.corpaliv.ms_contenidos.model.IndicadorImpacto;
import com.corpaliv.ms_contenidos.model.Programa;
import com.corpaliv.ms_contenidos.service.HistoriaImpactoService;
import com.corpaliv.ms_contenidos.service.IndicadorImpactoService;
import com.corpaliv.ms_contenidos.service.ProgramaService;

@ExtendWith(MockitoExtension.class)
class ContenidosControllersTest {

    @Mock
    private ProgramaService programaService;

    @Mock
    private HistoriaImpactoService historiaService;

    @Mock
    private IndicadorImpactoService indicadorService;

    @InjectMocks
    private ProgramaController programaController;

    @InjectMocks
    private HistoriaImpactoController historiaController;

    @InjectMocks
    private IndicadorImpactoController indicadorController;

    @Test
    void programaController_crudBasico_retornaCodigosHttpEsperados() {
        // Arrange
        Programa programa = new Programa();
        programa.setId(1L);
        when(programaService.crear(programa)).thenReturn(programa);
        when(programaService.listarTodos()).thenReturn(List.of(programa));
        when(programaService.buscarPorId(1L)).thenReturn(programa);
        when(programaService.actualizar(1L, programa)).thenReturn(programa);

        // Act & Assert
        assertEquals(HttpStatus.CREATED, programaController.crear(programa).getStatusCode());
        assertEquals(HttpStatus.OK, programaController.listarTodos().getStatusCode());
        assertEquals(HttpStatus.OK, programaController.buscarPorId(1L).getStatusCode());
        assertEquals(HttpStatus.OK, programaController.actualizar(1L, programa).getStatusCode());

        ResponseEntity<Void> eliminado = programaController.eliminar(1L);
        assertEquals(HttpStatus.NO_CONTENT, eliminado.getStatusCode());
        verify(programaService).eliminar(1L);
    }

    @Test
    void historiaController_crudYPublicadas_retornaCodigosHttpEsperados() {
        // Arrange
        HistoriaImpacto historia = new HistoriaImpacto();
        historia.setId(1L);
        when(historiaService.crear(historia)).thenReturn(historia);
        when(historiaService.listarTodas()).thenReturn(List.of(historia));
        when(historiaService.listarPublicadas()).thenReturn(List.of(historia));
        when(historiaService.buscarPorId(1L)).thenReturn(historia);
        when(historiaService.actualizar(1L, historia)).thenReturn(historia);

        // Act & Assert
        assertEquals(HttpStatus.CREATED, historiaController.crear(historia).getStatusCode());
        assertEquals(HttpStatus.OK, historiaController.listarTodas().getStatusCode());
        assertEquals(HttpStatus.OK, historiaController.listarPublicadas().getStatusCode());
        assertEquals(HttpStatus.OK, historiaController.buscarPorId(1L).getStatusCode());
        assertEquals(HttpStatus.OK, historiaController.actualizar(1L, historia).getStatusCode());

        ResponseEntity<Void> eliminado = historiaController.eliminar(1L);
        assertEquals(HttpStatus.NO_CONTENT, eliminado.getStatusCode());
        verify(historiaService).eliminar(1L);
    }

    @Test
    void indicadorController_crudBasico_retornaCodigosHttpEsperados() {
        // Arrange
        IndicadorImpacto indicador = new IndicadorImpacto();
        indicador.setId(1L);
        when(indicadorService.crear(indicador)).thenReturn(indicador);
        when(indicadorService.listarTodos()).thenReturn(List.of(indicador));
        when(indicadorService.buscarPorId(1L)).thenReturn(indicador);
        when(indicadorService.actualizar(1L, indicador)).thenReturn(indicador);

        // Act & Assert
        assertEquals(HttpStatus.CREATED, indicadorController.crear(indicador).getStatusCode());
        assertEquals(HttpStatus.OK, indicadorController.listarTodos().getStatusCode());
        assertEquals(HttpStatus.OK, indicadorController.buscarPorId(1L).getStatusCode());
        assertEquals(HttpStatus.OK, indicadorController.actualizar(1L, indicador).getStatusCode());

        ResponseEntity<Void> eliminado = indicadorController.eliminar(1L);
        assertEquals(HttpStatus.NO_CONTENT, eliminado.getStatusCode());
        verify(indicadorService).eliminar(1L);
    }
}
