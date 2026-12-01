package com.rinconsur.probadores.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Entidad JPA representativa del probador en sala.
 * Mapeada a la tabla 'probadores'.
 */
@Entity
@Table(name = "probadores")
public class Probador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "La sucursal es obligatoria")
    @Column(nullable = false)
    private String sucursal;

    @NotNull(message = "El numero de probador es obligatorio")
    @Positive(message = "El numero de probador debe ser mayor a cero")
    @Column(nullable = false)
    private Integer numero;

    @NotNull(message = "El estado es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoProbador estado = EstadoProbador.LIBRE;

    @Column(name = "hora_inicio")
    private Long horaInicio;

    @NotNull(message = "La cantidad de prendas es obligatoria")
    @PositiveOrZero(message = "La cantidad de prendas no puede ser negativa")
    @Column(name = "cantidad_prendas", nullable = false)
    private Integer cantidadPrendas = 0;

    @Column(name = "motivo_clausura")
    private String motivoClausura;

    @Column(name = "rut_cliente")
    private String rutCliente;

    public Probador() {}

    public Probador(Integer id, String sucursal, Integer numero, EstadoProbador estado, Long horaInicio, Integer cantidadPrendas, String motivoClausura, String rutCliente) {
        this.id = id;
        this.sucursal = sucursal;
        this.numero = numero;
        this.estado = estado;
        this.horaInicio = horaInicio;
        this.cantidadPrendas = cantidadPrendas;
        this.motivoClausura = motivoClausura;
        this.rutCliente = rutCliente;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getSucursal() { return sucursal; }
    public void setSucursal(String sucursal) { this.sucursal = sucursal; }

    public Integer getNumero() { return numero; }
    public void setNumero(Integer numero) { this.numero = numero; }

    public EstadoProbador getEstado() { return estado; }
    public void setEstado(EstadoProbador estado) { this.estado = estado; }

    public Long getHoraInicio() { return horaInicio; }
    public void setHoraInicio(Long horaInicio) { this.horaInicio = horaInicio; }

    public Integer getCantidadPrendas() { return cantidadPrendas; }
    public void setCantidadPrendas(Integer cantidadPrendas) { this.cantidadPrendas = cantidadPrendas; }

    public String getMotivoClausura() { return motivoClausura; }
    public void setMotivoClausura(String motivoClausura) { this.motivoClausura = motivoClausura; }

    public String getRutCliente() { return rutCliente; }
    public void setRutCliente(String rutCliente) { this.rutCliente = rutCliente; }
}
