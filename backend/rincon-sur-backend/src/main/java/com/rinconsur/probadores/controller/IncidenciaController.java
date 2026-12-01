package com.rinconsur.probadores.controller;

import com.rinconsur.probadores.model.Incidencia;
import com.rinconsur.probadores.service.IncidenciaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/incidencias")
public class IncidenciaController {

    private final IncidenciaService service;

    public IncidenciaController(IncidenciaService service) {
        this.service = service;
    }

    // GET /api/incidencias
    @GetMapping
    public List<Incidencia> getAll() {
        return service.findAll();
    }

    // GET /api/incidencias/{id}
    @GetMapping("/{id}")
    public Incidencia getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // POST /api/incidencias
    @PostMapping
    public ResponseEntity<Incidencia> create(@Valid @RequestBody Incidencia incidencia) {
        Incidencia created = service.create(incidencia);
        return ResponseEntity.created(URI.create("/api/incidencias/" + created.getId())).body(created);
    }

    // PUT /api/incidencias/{id}
    @PutMapping("/{id}")
    public Incidencia update(@PathVariable Integer id, @Valid @RequestBody Incidencia incidencia) {
        return service.update(id, incidencia);
    }

    // PATCH /api/incidencias/{id}/resolver?colaborador=Ana%20Rojas
    @PatchMapping("/{id}/resolver")
    public Incidencia resolver(@PathVariable Integer id, @RequestParam String colaborador) {
        return service.resolver(id, colaborador);
    }

    // DELETE /api/incidencias/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}
