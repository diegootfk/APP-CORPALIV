
package com.corpaliv.ms_contenidos.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.corpaliv.ms_contenidos.model.HistoriaImpacto;
import com.corpaliv.ms_contenidos.repository.HistoriaImpactoRepository;

@Service
public class HistoriaImpactoService {

    private final HistoriaImpactoRepository historiaRepository;

    public HistoriaImpactoService(
            HistoriaImpactoRepository historiaRepository) {
        this.historiaRepository = historiaRepository;
    }

    // Crear una historia de impacto
    public HistoriaImpacto crear(HistoriaImpacto historia) {

        validarPublicacion(historia);

        return historiaRepository.save(historia);
    }

    // Listar todas las historias
    public List<HistoriaImpacto> listarTodas() {
        return historiaRepository.findAll();
    }

    // Listar historias públicas autorizadas
    public List<HistoriaImpacto> listarPublicadas() {
        return historiaRepository
                .findByPublicadaTrueAndAutorizadaTrue();
    }

    // Buscar una historia por ID
    public HistoriaImpacto buscarPorId(Long id) {
        return historiaRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException(
                        "Historia no encontrada: " + id
                    ));
    }

    // Actualizar una historia
    public HistoriaImpacto actualizar(
            Long id, HistoriaImpacto datos) {

        HistoriaImpacto historia = buscarPorId(id);

        historia.setTitulo(datos.getTitulo());
        historia.setResumen(datos.getResumen());
        historia.setContenido(datos.getContenido());
        historia.setImagenUrl(datos.getImagenUrl());
        historia.setAutorizada(datos.getAutorizada());
        historia.setAnonimizada(datos.getAnonimizada());
        historia.setPublicada(datos.getPublicada());
        historia.setFechaPublicacion(datos.getFechaPublicacion());

        validarPublicacion(historia);

        return historiaRepository.save(historia);
    }

    // Eliminar una historia
    public void eliminar(Long id) {
        HistoriaImpacto historia = buscarPorId(id);
        historiaRepository.delete(historia);
    }

    // Validar autorización antes de publicar
    private void validarPublicacion(HistoriaImpacto historia) {

        if (Boolean.TRUE.equals(historia.getPublicada())
                && !Boolean.TRUE.equals(historia.getAutorizada())) {

            throw new IllegalArgumentException(
                "No se puede publicar una historia sin autorización"
            );
        }
    }
}
