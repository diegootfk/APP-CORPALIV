
package com.corpaliv.ms_contenidos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.corpaliv.ms_contenidos.model.HistoriaImpacto;

@Repository
public interface HistoriaImpactoRepository
        extends JpaRepository<HistoriaImpacto, Long> {

    List<HistoriaImpacto> findByPublicadaTrueAndAutorizadaTrue();
}
