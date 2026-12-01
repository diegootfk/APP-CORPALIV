package com.corpaliv.ms_contenidos.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.corpaliv.ms_contenidos.model.IndicadorImpacto;
import com.corpaliv.ms_contenidos.repository.IndicadorImpactoRepository;

@Service
public class IndicadorImpactoService {

    private final IndicadorImpactoRepository indicadorRepository;

    public IndicadorImpactoService(
            IndicadorImpactoRepository indicadorRepository) {
        this.indicadorRepository = indicadorRepository;
    }

    // Crear indicador
    public IndicadorImpacto crear(IndicadorImpacto indicador) {
        return indicadorRepository.save(indicador);
    }

    // Listar todos los indicadores
    public List<IndicadorImpacto> listarTodos() {
        return indicadorRepository.findAll();
    }

    // Buscar indicador por ID
    public IndicadorImpacto buscarPorId(Long id) {
        return indicadorRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException(
                        "Indicador no encontrado: " + id
                    ));
    }

    // Actualizar indicador
    public IndicadorImpacto actualizar(
            Long id, IndicadorImpacto datos) {

        IndicadorImpacto indicador = buscarPorId(id);

        indicador.setNombre(datos.getNombre());
        indicador.setDescripcion(datos.getDescripcion());
        indicador.setValor(datos.getValor());
        indicador.setUnidad(datos.getUnidad());
        indicador.setPeriodo(datos.getPeriodo());

        return indicadorRepository.save(indicador);
    }

    // Eliminar indicador
    public void eliminar(Long id) {
        IndicadorImpacto indicador = buscarPorId(id);
        indicadorRepository.delete(indicador);
    }
}
