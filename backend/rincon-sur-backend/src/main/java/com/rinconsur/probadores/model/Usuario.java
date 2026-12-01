package com.rinconsur.probadores.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Entidad JPA representativa de los colaboradores y administradores de la tienda.
 * Mapeada a la tabla 'usuarios'.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    public static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";
    public static final String ROL_COLABORADOR = "COLABORADOR";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false)
    private String nombre;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene un formato valido")
    @Column(nullable = false, unique = true)
    private String email;

    /** Contraseña: en respuestas JSON no se incluye (WRITE_ONLY) por seguridad */
    @NotBlank(message = "La contrasena es obligatoria")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String contrasena;

    @NotBlank(message = "El rol es obligatorio")
    @Column(nullable = false)
    private String rol = ROL_COLABORADOR;

    @NotBlank(message = "Las sucursales son obligatorias")
    @Column(nullable = false)
    private String sucursales;

    @Column(nullable = false)
    private Boolean activo = true;

    public Usuario() {}

    public Usuario(Integer id, String nombre, String email, String contrasena, String rol, String sucursales, Boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.contrasena = contrasena;
        this.rol = rol;
        this.sucursales = sucursales;
        this.activo = activo;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getSucursales() { return sucursales; }
    public void setSucursales(String sucursales) { this.sucursales = sucursales; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public boolean esAdministrador() {
        return ROL_ADMINISTRADOR.equalsIgnoreCase(this.rol);
    }
}
