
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

import com.corpaliv.ms_contenidos.model.HistoriaImpacto;
import com.corpaliv.ms_contenidos.service.HistoriaImpactoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/historias-impacto")
@CrossOrigin(origins = "*")
public class HistoriaImpactoController {

    private final HistoriaImpactoService historiaService;

    public HistoriaImpactoController(
            HistoriaImpactoService historiaService) {
        this.historiaService = historiaService;
    }

    // Crear una historia
    @PostMapping
    public ResponseEntity<HistoriaImpacto> crear(
            @Valid @RequestBody HistoriaImpacto historia) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(historiaService.crear(historia));
    }

    // Listar todas las historias
    @GetMapping
    public ResponseEntity<List<HistoriaImpacto>> listarTodas() {
        return ResponseEntity.ok(historiaService.listarTodas());
    }

    // Listar historias publicadas y autorizadas
    @GetMapping("/publicadas")
    public ResponseEntity<List<HistoriaImpacto>> listarPublicadas() {
        return ResponseEntity.ok(
                historiaService.listarPublicadas()
        );
    }

    // Buscar una historia por ID
    @GetMapping("/{id}")
    public ResponseEntity<HistoriaImpacto> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                historiaService.buscarPorId(id)
        );
    }

    // Actualizar una historia
    @PutMapping("/{id}")
    public ResponseEntity<HistoriaImpacto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody HistoriaImpacto historia) {

        return ResponseEntity.ok(
                historiaService.actualizar(id, historia)
        );
    }

    // Eliminar una historia
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        historiaService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
