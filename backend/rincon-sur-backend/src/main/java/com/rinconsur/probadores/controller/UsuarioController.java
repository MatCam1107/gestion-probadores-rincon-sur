package com.rinconsur.probadores.controller;

import com.rinconsur.probadores.model.LoginRequest;
import com.rinconsur.probadores.model.Usuario;
import com.rinconsur.probadores.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // GET /api/usuarios
    @GetMapping
    public List<Usuario> getAll() {
        return service.findAll();
    }

    // GET /api/usuarios/{id}
    @GetMapping("/{id}")
    public Usuario getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // POST /api/usuarios
    @PostMapping
    public ResponseEntity<Usuario> create(@Valid @RequestBody Usuario usuario) {
        Usuario created = service.create(usuario);
        return ResponseEntity.created(URI.create("/api/usuarios/" + created.getId())).body(created);
    }

    // PUT /api/usuarios/{id}
    @PutMapping("/{id}")
    public Usuario update(@PathVariable Integer id, @Valid @RequestBody Usuario usuario) {
        return service.update(id, usuario);
    }

    // DELETE /api/usuarios/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }

    // POST /api/usuarios/login { "email": "...", "contrasena": "..." }
    @PostMapping("/login")
    public Usuario login(@Valid @RequestBody LoginRequest request) {
        return service.login(request.email(), request.contrasena());
    }
}
