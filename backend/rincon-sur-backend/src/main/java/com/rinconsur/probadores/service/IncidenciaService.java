package com.rinconsur.probadores.service;

import com.rinconsur.probadores.exception.ResourceNotFoundException;
import com.rinconsur.probadores.model.EstadoProbador;
import com.rinconsur.probadores.model.Incidencia;
import com.rinconsur.probadores.model.Probador;
import com.rinconsur.probadores.repository.IncidenciaRepository;
import com.rinconsur.probadores.repository.ProbadorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class IncidenciaService {

    private final IncidenciaRepository repository;
    private final ProbadorRepository probadorRepository;

    public IncidenciaService(IncidenciaRepository repository, ProbadorRepository probadorRepository) {
        this.repository = repository;
        this.probadorRepository = probadorRepository;
    }

    @Transactional(readOnly = true)
    public List<Incidencia> findAll() {
        return repository.findAllByOrderByResueltaAscFechaDesc();
    }

    @Transactional(readOnly = true)
    public Incidencia findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incidencia no encontrada con id: " + id));
    }

    @Transactional
    public Incidencia create(Incidencia incidencia) {
        // Regla: verificar existencia del probador asociado
        Probador probador = probadorRepository.findById(incidencia.getProbadorId())
                .orElseThrow(() -> new ResourceNotFoundException("No se puede registrar incidencia: el probador " + incidencia.getProbadorId() + " no existe"));

        incidencia.setId(null);
        if (incidencia.getFecha() == null) {
            incidencia.setFecha(System.currentTimeMillis());
        }
        if (incidencia.getResuelta() == null) {
            incidencia.setResuelta(false);
        }

        Incidencia guardada = repository.save(incidencia);

        // Regla de negocio: si queda incidencia pendiente y el probador no tiene cliente adentro, pasa a REVISAR
        if (Boolean.FALSE.equals(guardada.getResuelta()) && probador.getHoraInicio() == null) {
            probador.setEstado(EstadoProbador.REVISAR);
            probadorRepository.save(probador);
        }

        return guardada;
    }

    @Transactional
    public Incidencia update(Integer id, Incidencia data) {
        Incidencia incidencia = findById(id);
        incidencia.setDescripcion(data.getDescripcion());
        if (data.getTipo() != null && !data.getTipo().isBlank()) {
            incidencia.setTipo(data.getTipo());
        }
        if (data.getCantidadFaltante() != null) {
            incidencia.setCantidadFaltante(data.getCantidadFaltante());
        }
        if (data.getFotoUri() != null) {
            incidencia.setFotoUri(data.getFotoUri());
        }
        return repository.save(incidencia);
    }

    @Transactional
    public Incidencia resolver(Integer id, String colaborador) {
        Incidencia incidencia = findById(id);
        incidencia.setResuelta(true);
        incidencia.setResueltaPor(colaborador);
        incidencia.setFechaResolucion(System.currentTimeMillis());
        Incidencia actualizada = repository.save(incidencia);

        // Si ya no quedan incidencias pendientes para este probador y está vacío en REVISAR, vuelve a LIBRE
        boolean quedanPendientes = repository.existsByProbadorIdAndResueltaFalse(incidencia.getProbadorId());
        if (!quedanPendientes) {
            probadorRepository.findById(incidencia.getProbadorId()).ifPresent(probador -> {
                if (probador.getHoraInicio() == null && probador.getEstado() == EstadoProbador.REVISAR) {
                    probador.setEstado(EstadoProbador.LIBRE);
                    probadorRepository.save(probador);
                }
            });
        }

        return actualizada;
    }

    @Transactional
    public void delete(Integer id) {
        Incidencia incidencia = findById(id);
        Integer probadorId = incidencia.getProbadorId();
        repository.delete(incidencia);

        // Si era una incidencia no resuelta y ya no quedan más pendientes, liberar el probador si estaba en REVISAR
        boolean quedanPendientes = repository.existsByProbadorIdAndResueltaFalse(probadorId);
        if (!quedanPendientes) {
            probadorRepository.findById(probadorId).ifPresent(probador -> {
                if (probador.getHoraInicio() == null && probador.getEstado() == EstadoProbador.REVISAR) {
                    probador.setEstado(EstadoProbador.LIBRE);
                    probadorRepository.save(probador);
                }
            });
        }
    }
}
