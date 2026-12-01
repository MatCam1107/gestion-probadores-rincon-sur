package com.rinconsur.probadores.repository;

import com.rinconsur.probadores.model.Probador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProbadorRepository extends JpaRepository<Probador, Integer> {
    List<Probador> findAllByOrderBySucursalAscNumeroAsc();
    List<Probador> findBySucursalOrderByNumeroAsc(String sucursal);
    boolean existsBySucursalAndNumero(String sucursal, Integer numero);
}
