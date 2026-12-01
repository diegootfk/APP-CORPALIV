
package com.corpaliv.ms_vinculacion.controller;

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

import com.corpaliv.ms_vinculacion.dto.SolicitudRequest;
import com.corpaliv.ms_vinculacion.model.Solicitud;
import com.corpaliv.ms_vinculacion.service.SolicitudService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/solicitudes")
@CrossOrigin(origins = "*")
public class SolicitudController {

    private final SolicitudService solicitudService;

    public SolicitudController(SolicitudService solicitudService) {
        this.solicitudService = solicitudService;
    }

    // CREAR SOLICITUD
    @PostMapping
    public ResponseEntity<Solicitud> crear(
            @Valid @RequestBody SolicitudRequest request) {

        Solicitud nueva = solicitudService.crearDesdeRequest(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    // LISTAR TODAS LAS SOLICITUDES
    @GetMapping
    public ResponseEntity<List<Solicitud>> listarTodas() {

        return ResponseEntity.ok(solicitudService.listarTodas());
    }

    // BUSCAR SOLICITUD POR ID
    @GetMapping("/{id}")
    public ResponseEntity<Solicitud> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(solicitudService.buscarPorId(id));
    }

    // ACTUALIZAR SOLICITUD
    @PutMapping("/{id}")
    public ResponseEntity<Solicitud> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Solicitud datos) {

        Solicitud actualizada = solicitudService.actualizar(id, datos);

        return ResponseEntity.ok(actualizada);
    }

    // ELIMINAR SOLICITUD
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        solicitudService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
