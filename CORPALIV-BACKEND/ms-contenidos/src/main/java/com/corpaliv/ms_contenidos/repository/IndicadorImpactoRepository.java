package com.corpaliv.ms_contenidos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.corpaliv.ms_contenidos.model.IndicadorImpacto;

@Repository
public interface IndicadorImpactoRepository
        extends JpaRepository<IndicadorImpacto, Long> {
}
