package com.rinconsur.probadores.service;

import com.rinconsur.probadores.exception.ConflictException;
import com.rinconsur.probadores.exception.ResourceNotFoundException;
import com.rinconsur.probadores.model.EstadoProbador;
import com.rinconsur.probadores.model.Probador;
import com.rinconsur.probadores.repository.ProbadorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProbadorService {

    private final ProbadorRepository repository;

    public ProbadorService(ProbadorRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Probador> findAll(String sucursal) {
        if (sucursal != null && !sucursal.isBlank() && !sucursal.equalsIgnoreCase("Todas")) {
            return repository.findBySucursalOrderByNumeroAsc(sucursal.trim());
        }
        return repository.findAllByOrderBySucursalAscNumeroAsc();
    }

    @Transactional(readOnly = true)
    public Probador findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Probador no encontrado con id: " + id));
    }

    @Transactional
    public Probador create(Probador probador) {
        probador.setId(null);
        if (repository.existsBySucursalAndNumero(probador.getSucursal(), probador.getNumero())) {
            throw new ConflictException("Ya existe el probador número " + probador.getNumero() + " en la sucursal " + probador.getSucursal());
        }
        return repository.save(probador);
    }

    @Transactional
    public Probador update(Integer id, Probador data) {
        Probador probador = findById(id);
        probador.setSucursal(data.getSucursal());
        probador.setNumero(data.getNumero());
        probador.setEstado(data.getEstado());
        probador.setHoraInicio(data.getHoraInicio());
        probador.setCantidadPrendas(data.getCantidadPrendas());
        probador.setMotivoClausura(data.getMotivoClausura());
        probador.setRutCliente(data.getRutCliente());
        return repository.save(probador);
    }

    @Transactional
    public Probador actualizarEstado(Integer id, EstadoProbador nuevoEstado, String motivoClausura) {
        Probador probador = findById(id);
        probador.setEstado(nuevoEstado);
        probador.setMotivoClausura(motivoClausura);
        if (nuevoEstado == EstadoProbador.LIBRE || nuevoEstado == EstadoProbador.CLAUSURADO) {
            probador.setHoraInicio(null);
            probador.setCantidadPrendas(0);
            probador.setRutCliente(null);
        }
        return repository.save(probador);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }
}
