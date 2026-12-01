package com.rinconsur.probadores.model;

import jakarta.validation.constraints.NotBlank;

/**
 * Record DTO para la petición de autenticación POST /api/usuarios/login
 */
public record LoginRequest(
        @NotBlank(message = "El email es obligatorio") String email,
        @NotBlank(message = "La contrasena es obligatoria") String contrasena
) {}
