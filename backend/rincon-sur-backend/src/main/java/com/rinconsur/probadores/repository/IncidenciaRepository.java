package com.rinconsur.probadores.repository;

import com.rinconsur.probadores.model.Incidencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidenciaRepository extends JpaRepository<Incidencia, Integer> {
    List<Incidencia> findAllByOrderByResueltaAscFechaDesc();
    List<Incidencia> findByProbadorIdOrderByFechaDesc(Integer probadorId);
    boolean existsByProbadorIdAndResueltaFalse(Integer probadorId);
}
