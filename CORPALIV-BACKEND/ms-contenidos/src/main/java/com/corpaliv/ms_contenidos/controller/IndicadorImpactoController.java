
package com.corpaliv.ms_contenidos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corpaliv.ms_contenidos.model.IndicadorImpacto;
import com.corpaliv.ms_contenidos.service.IndicadorImpactoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/indicadores")
@CrossOrigin(origins = "*")
public class IndicadorImpactoController {

    private final IndicadorImpactoService indicadorService;

    public IndicadorImpactoController(
            IndicadorImpactoService indicadorService) {
        this.indicadorService = indicadorService;
    }

    // Crear indicador
    @PostMapping
    public ResponseEntity<IndicadorImpacto> crear(
            @Valid @RequestBody IndicadorImpacto indicador) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(indicadorService.crear(indicador));
    }

    // Listar indicadores
    @GetMapping
    public ResponseEntity<List<IndicadorImpacto>> listarTodos() {
        return ResponseEntity.ok(
                indicadorService.listarTodos()
        );
    }

    // Buscar indicador por ID
    @GetMapping("/{id}")
    public ResponseEntity<IndicadorImpacto> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                indicadorService.buscarPorId(id)
        );
    }

    // Actualizar indicador
    @PutMapping("/{id}")
    public ResponseEntity<IndicadorImpacto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody IndicadorImpacto indicador) {

        return ResponseEntity.ok(
                indicadorService.actualizar(id, indicador)
        );
    }

    // Eliminar indicador
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        indicadorService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
