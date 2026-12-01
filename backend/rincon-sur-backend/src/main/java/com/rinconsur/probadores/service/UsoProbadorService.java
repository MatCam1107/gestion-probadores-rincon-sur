package com.rinconsur.probadores.service;

import com.rinconsur.probadores.exception.ResourceNotFoundException;
import com.rinconsur.probadores.model.UsoProbador;
import com.rinconsur.probadores.repository.ProbadorRepository;
import com.rinconsur.probadores.repository.UsoProbadorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsoProbadorService {

    private final UsoProbadorRepository repository;
    private final ProbadorRepository probadorRepository;

    public UsoProbadorService(UsoProbadorRepository repository, ProbadorRepository probadorRepository) {
        this.repository = repository;
        this.probadorRepository = probadorRepository;
    }

    @Transactional(readOnly = true)
    public List<UsoProbador> findAll() {
        return repository.findAllByOrderByHoraSalidaDesc();
    }

    @Transactional(readOnly = true)
    public UsoProbador findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro de uso no encontrado con id: " + id));
    }

    @Transactional(readOnly = true)
    public List<UsoProbador> findByProbadorId(Integer probadorId) {
        return repository.findByProbadorIdOrderByHoraSalidaDesc(probadorId);
    }

    @Transactional
    public UsoProbador create(UsoProbador uso) {
        // Regla: verificar existencia del probador
        if (!probadorRepository.existsById(uso.getProbadorId())) {
            throw new ResourceNotFoundException("No se puede registrar uso: el probador " + uso.getProbadorId() + " no existe");
        }
        uso.setId(null);
        if (uso.getRutCliente() == null) {
            uso.setRutCliente("");
        }
        return repository.save(uso);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }

    @Transactional
    public void deleteByProbadores(List<Integer> probadorIds) {
        if (probadorIds != null && !probadorIds.isEmpty()) {
            repository.deleteByProbadorIdIn(probadorIds);
        }
    }
}
