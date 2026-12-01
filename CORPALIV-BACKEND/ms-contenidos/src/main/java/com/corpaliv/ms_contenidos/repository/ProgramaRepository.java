
package com.corpaliv.ms_contenidos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.corpaliv.ms_contenidos.model.Programa;

@Repository
public interface ProgramaRepository extends JpaRepository<Programa, Long> {
}
