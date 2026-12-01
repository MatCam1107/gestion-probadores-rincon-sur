package com.rinconsur.probadores.repository;

import com.rinconsur.probadores.model.UsoProbador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsoProbadorRepository extends JpaRepository<UsoProbador, Integer> {
    List<UsoProbador> findAllByOrderByHoraSalidaDesc();
    List<UsoProbador> findByProbadorIdOrderByHoraSalidaDesc(Integer probadorId);
    void deleteByProbadorIdIn(List<Integer> probadorIds);
}
