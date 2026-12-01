
package com.corpaliv.ms_contenidos.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.corpaliv.ms_contenidos.model.Programa;
import com.corpaliv.ms_contenidos.repository.ProgramaRepository;

@Service
public class ProgramaService {

    private final ProgramaRepository programaRepository;

    public ProgramaService(ProgramaRepository programaRepository) {
        this.programaRepository = programaRepository;
    }

    // Crear un programa
    public Programa crear(Programa programa) {
        return programaRepository.save(programa);
    }

    // Listar todos los programas
    public List<Programa> listarTodos() {
        return programaRepository.findAll();
    }

    // Buscar un programa por ID
    public Programa buscarPorId(Long id) {
        return programaRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Programa no encontrado: " + id));
    }

    // Actualizar un programa
    public Programa actualizar(Long id, Programa datos) {

        Programa programa = buscarPorId(id);

        programa.setNombre(datos.getNombre());
        programa.setDescripcion(datos.getDescripcion());
        programa.setImagenUrl(datos.getImagenUrl());
        programa.setActivo(datos.getActivo());

        return programaRepository.save(programa);
    }

    // Eliminar un programa
    public void eliminar(Long id) {
        Programa programa = buscarPorId(id);
        programaRepository.delete(programa);
    }
}
