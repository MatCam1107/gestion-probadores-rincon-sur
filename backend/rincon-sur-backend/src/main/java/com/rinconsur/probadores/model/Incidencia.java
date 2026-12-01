package com.rinconsur.probadores.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Entidad JPA representativa de una incidencia registrada en un probador.
 * Mapeada a la tabla 'incidencias'.
 */
@Entity
@Table(name = "incidencias")
public class Incidencia {

    public static final String PRENDA_TIENDA = "PRENDA_TIENDA";
    public static final String OBJETO_CLIENTE = "OBJETO_CLIENTE";
    public static final String PRENDAS_FALTANTES = "PRENDAS_FALTANTES";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "El id del probador es obligatorio")
    @Column(name = "probador_id", nullable = false)
    private Integer probadorId;

    @NotBlank(message = "El tipo de incidencia es obligatorio")
    @Column(nullable = false)
    private String tipo;

    @NotBlank(message = "La descripcion es obligatoria")
    @Column(nullable = false, length = 1000)
    private String descripcion;

    @NotNull(message = "La cantidad faltante es obligatoria")
    @PositiveOrZero(message = "La cantidad faltante no puede ser negativa")
    @Column(name = "cantidad_faltante", nullable = false)
    private Integer cantidadFaltante = 0;

    /** URI o URL de la foto de respaldo (tomada con CameraX en Android). */
    @Column(name = "foto_uri", length = 500)
    private String fotoUri;

    @NotNull(message = "La fecha de registro es obligatoria")
    @Column(nullable = false)
    private Long fecha = System.currentTimeMillis();

    @NotBlank(message = "El colaborador que reporta es obligatorio")
    @Column(name = "reportada_por", nullable = false)
    private String reportadaPor;

    @NotNull
    @Column(nullable = false)
    private Boolean resuelta = false;

    @Column(name = "resuelta_por")
    private String resueltaPor;

    @Column(name = "fecha_resolucion")
    private Long fechaResolucion;

    public Incidencia() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getProbadorId() { return probadorId; }
    public void setProbadorId(Integer probadorId) { this.probadorId = probadorId; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Integer getCantidadFaltante() { return cantidadFaltante; }
    public void setCantidadFaltante(Integer cantidadFaltante) { this.cantidadFaltante = cantidadFaltante; }

    public String getFotoUri() { return fotoUri; }
    public void setFotoUri(String fotoUri) { this.fotoUri = fotoUri; }

    public Long getFecha() { return fecha; }
    public void setFecha(Long fecha) { this.fecha = fecha; }

    public String getReportadaPor() { return reportadaPor; }
    public void setReportadaPor(String reportadaPor) { this.reportadaPor = reportadaPor; }

    public Boolean getResuelta() { return resuelta; }
    public void setResuelta(Boolean resuelta) { this.resuelta = resuelta; }

    public String getResueltaPor() { return resueltaPor; }
    public void setResueltaPor(String resueltaPor) { this.resueltaPor = resueltaPor; }

    public Long getFechaResolucion() { return fechaResolucion; }
    public void setFechaResolucion(Long fechaResolucion) { this.fechaResolucion = fechaResolucion; }
}
