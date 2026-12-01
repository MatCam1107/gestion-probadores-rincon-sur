package com.rinconsur.probadores.controller;

import com.rinconsur.probadores.model.UsoProbador;
import com.rinconsur.probadores.service.UsoProbadorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/usos")
public class UsoProbadorController {

    private final UsoProbadorService service;

    public UsoProbadorController(UsoProbadorService service) {
        this.service = service;
    }

    // GET /api/usos o GET /api/usos?probadorId=1
    @GetMapping
    public List<UsoProbador> getAll(@RequestParam(required = false) Integer probadorId) {
        if (probadorId != null) {
            return service.findByProbadorId(probadorId);
        }
        return service.findAll();
    }

    // GET /api/usos/{id}
    @GetMapping("/{id}")
    public UsoProbador getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // POST /api/usos
    @PostMapping
    public ResponseEntity<UsoProbador> create(@Valid @RequestBody UsoProbador uso) {
        UsoProbador created = service.create(uso);
        return ResponseEntity.created(URI.create("/api/usos/" + created.getId())).body(created);
    }

    // DELETE /api/usos/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }

    // DELETE /api/usos/probadores [1, 2, 3] (limpieza de historial por colaboradores)
    @DeleteMapping("/probadores")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteByProbadores(@RequestBody List<Integer> probadorIds) {
        service.deleteByProbadores(probadorIds);
    }
}
