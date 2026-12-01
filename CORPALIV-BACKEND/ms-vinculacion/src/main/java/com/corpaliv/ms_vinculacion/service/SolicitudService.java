
package com.corpaliv.ms_vinculacion.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.corpaliv.ms_vinculacion.dto.SolicitudRequest;
import com.corpaliv.ms_vinculacion.exception.RecursoNoEncontradoException;
import com.corpaliv.ms_vinculacion.model.Solicitud;
import com.corpaliv.ms_vinculacion.repository.SolicitudRepository;

@Service
public class SolicitudService {

    private final SolicitudRepository solicitudRepository;

    public SolicitudService(SolicitudRepository solicitudRepository) {
        this.solicitudRepository = solicitudRepository;
    }

    // Crear una solicitud desde DTO
    public Solicitud crearDesdeRequest(SolicitudRequest request) {
        Solicitud solicitud = new Solicitud();
        solicitud.setNombre(request.getNombre() != null ? request.getNombre().trim() : null);
        solicitud.setCorreo(request.getCorreo() != null && !request.getCorreo().isBlank()
                ? request.getCorreo().trim()
                : null);
        solicitud.setTelefono(request.getTelefono() != null && !request.getTelefono().isBlank()
                ? request.getTelefono().trim()
                : null);
        solicitud.setModalidades(request.getModalidades() != null
                ? new ArrayList<>(request.getModalidades())
                : new ArrayList<>());
        solicitud.setAceptaPrivacidad(Boolean.TRUE.equals(request.getAceptaPrivacidad()));
        solicitud.setObservaciones(request.getObservaciones() != null && !request.getObservaciones().isBlank()
                ? request.getObservaciones().trim()
                : null);
        return solicitudRepository.save(solicitud);
    }

    // Crear una solicitud
    public Solicitud crear(Solicitud solicitud) {
        return solicitudRepository.save(solicitud);
    }

    // Listar todas las solicitudes
    public List<Solicitud> listarTodas() {
        return solicitudRepository.findAll();
    }

    // Buscar una solicitud por ID
    public Solicitud buscarPorId(Long id) {
        return solicitudRepository.findById(id)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "No existe una solicitud con el ID: " + id
                    )
                );
    }

    // Actualizar una solicitud
    public Solicitud actualizar(Long id, Solicitud datos) {

        Solicitud solicitud = buscarPorId(id);

        solicitud.setNombre(datos.getNombre());
        solicitud.setCorreo(datos.getCorreo());
        solicitud.setTelefono(datos.getTelefono());
        solicitud.setModalidades(datos.getModalidades());
        solicitud.setAceptaPrivacidad(datos.getAceptaPrivacidad());
        if (datos.getEstado() != null) {
            solicitud.setEstado(datos.getEstado());
        }
        solicitud.setObservaciones(datos.getObservaciones());

        return solicitudRepository.save(solicitud);
    }

    // Eliminar una solicitud
    public void eliminar(Long id) {
        Solicitud solicitud = buscarPorId(id);
        solicitudRepository.delete(solicitud);
    }
}
