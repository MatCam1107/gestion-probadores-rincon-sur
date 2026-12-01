package com.rinconsur.probadores.service;

import com.rinconsur.probadores.exception.ConflictException;
import com.rinconsur.probadores.exception.ResourceNotFoundException;
import com.rinconsur.probadores.exception.UnauthorizedException;
import com.rinconsur.probadores.model.Usuario;
import com.rinconsur.probadores.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Usuario> findAll() {
        return repository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Usuario findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
    }

    @Transactional(readOnly = true)
    public Usuario login(String email, String contrasena) {
        Usuario usuario = repository.findByEmailIgnoreCaseAndContrasena(email.trim(), contrasena)
                .orElseThrow(() -> new UnauthorizedException("Correo o contrasena incorrectos"));

        if (Boolean.FALSE.equals(usuario.getActivo())) {
            throw new UnauthorizedException("Esta cuenta esta desactivada");
        }
        return usuario;
    }

    @Transactional
    public Usuario create(Usuario usuario) {
        String correoLimpio = usuario.getEmail().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(correoLimpio)) {
            throw new ConflictException("Ya existe una cuenta registrada con el correo: " + usuario.getEmail());
        }
        usuario.setId(null);
        usuario.setEmail(correoLimpio);
        usuario.setNombre(usuario.getNombre().trim());
        return repository.save(usuario);
    }

    @Transactional
    public Usuario update(Integer id, Usuario data) {
        Usuario usuario = findById(id);
        String correoLimpio = data.getEmail().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCaseAndIdNot(correoLimpio, id)) {
            throw new ConflictException("Ya existe una cuenta registrada con el correo: " + data.getEmail());
        }
        usuario.setNombre(data.getNombre().trim());
        usuario.setEmail(correoLimpio);
        if (data.getContrasena() != null && !data.getContrasena().isBlank()) {
            usuario.setContrasena(data.getContrasena());
        }
        if (data.getRol() != null && !data.getRol().isBlank()) {
            usuario.setRol(data.getRol());
        }
        usuario.setSucursales(data.getSucursales());
        if (data.getActivo() != null) {
            usuario.setActivo(data.getActivo());
        }
        return repository.save(usuario);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }
}
