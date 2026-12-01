package com.rinconsur.probadores.controller;

import com.rinconsur.probadores.model.EstadoProbador;
import com.rinconsur.probadores.model.Probador;
import com.rinconsur.probadores.service.ProbadorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/probadores")
public class ProbadorController {

    private final ProbadorService service;

    public ProbadorController(ProbadorService service) {
        this.service = service;
    }

    // GET /api/probadores o GET /api/probadores?sucursal=Plaza%20Norte
    @GetMapping
    public List<Probador> getAll(@RequestParam(required = false) String sucursal) {
        return service.findAll(sucursal);
    }

    // GET /api/probadores/{id}
    @GetMapping("/{id}")
    public Probador getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // POST /api/probadores
    @PostMapping
    public ResponseEntity<Probador> create(@Valid @RequestBody Probador probador) {
        Probador created = service.create(probador);
        return ResponseEntity.created(URI.create("/api/probadores/" + created.getId())).body(created);
    }

    // PUT /api/probadores/{id}
    @PutMapping("/{id}")
    public Probador update(@PathVariable Integer id, @Valid @RequestBody Probador probador) {
        return service.update(id, probador);
    }

    // PATCH /api/probadores/{id}/estado?nuevoEstado=CLAUSURADO&motivo=En%20limpieza
    @PatchMapping("/{id}/estado")
    public Probador cambiarEstado(
            @PathVariable Integer id,
            @RequestParam EstadoProbador nuevoEstado,
            @RequestParam(required = false) String motivo) {
        return service.actualizarEstado(id, nuevoEstado, motivo);
    }

    // DELETE /api/probadores/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}
