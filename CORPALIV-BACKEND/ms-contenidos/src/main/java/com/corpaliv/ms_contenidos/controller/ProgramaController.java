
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

import com.corpaliv.ms_contenidos.model.Programa;
import com.corpaliv.ms_contenidos.service.ProgramaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/programas")
@CrossOrigin(origins = "*")
public class ProgramaController {

    private final ProgramaService programaService;

    public ProgramaController(ProgramaService programaService) {
        this.programaService = programaService;
    }

    // Crear un programa
    @PostMapping
    public ResponseEntity<Programa> crear(@Valid @RequestBody Programa programa) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(programaService.crear(programa));
    }

    // Listar todos los programas
    @GetMapping
    public ResponseEntity<List<Programa>> listarTodos() {
        return ResponseEntity.ok(programaService.listarTodos());
    }

    // Buscar un programa por ID
    @GetMapping("/{id}")
    public ResponseEntity<Programa> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(programaService.buscarPorId(id));
    }

    // Actualizar un programa
    @PutMapping("/{id}")
    public ResponseEntity<Programa> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Programa programa) {

        return ResponseEntity.ok(programaService.actualizar(id, programa));
    }

    // Eliminar un programa
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        programaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
