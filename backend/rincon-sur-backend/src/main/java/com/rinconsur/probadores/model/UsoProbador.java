package com.rinconsur.probadores.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Entidad JPA representativa del histórico de uso de cada probador.
 * Mapeada a la tabla 'usos_probador'.
 */
@Entity
@Table(name = "usos_probador")
public class UsoProbador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "El id del probador es obligatorio")
    @Column(name = "probador_id", nullable = false)
    private Integer probadorId;

    @NotNull(message = "La hora de ingreso es obligatoria")
    @Column(name = "hora_ingreso", nullable = false)
    private Long horaIngreso;

    @NotNull(message = "La hora de salida es obligatoria")
    @Column(name = "hora_salida", nullable = false)
    private Long horaSalida;

    @NotNull(message = "Las prendas de entrada son obligatorias")
    @PositiveOrZero(message = "Las prendas de entrada no pueden ser negativas")
    @Column(name = "prendas_entrada", nullable = false)
    private Integer prendasEntrada;

    @NotNull(message = "Las prendas de salida son obligatorias")
    @PositiveOrZero(message = "Las prendas de salida no pueden ser negativas")
    @Column(name = "prendas_salida", nullable = false)
    private Integer prendasSalida;

    /** RUT del cliente para trazabilidad y seguridad contra pérdidas */
    @Column(name = "rut_cliente")
    private String rutCliente = "";

    public UsoProbador() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getProbadorId() { return probadorId; }
    public void setProbadorId(Integer probadorId) { this.probadorId = probadorId; }

    public Long getHoraIngreso() { return horaIngreso; }
    public void setHoraIngreso(Long horaIngreso) { this.horaIngreso = horaIngreso; }

    public Long getHoraSalida() { return horaSalida; }
    public void setHoraSalida(Long horaSalida) { this.horaSalida = horaSalida; }

    public Integer getPrendasEntrada() { return prendasEntrada; }
    public void setPrendasEntrada(Integer prendasEntrada) { this.prendasEntrada = prendasEntrada; }

    public Integer getPrendasSalida() { return prendasSalida; }
    public void setPrendasSalida(Integer prendasSalida) { this.prendasSalida = prendasSalida; }

    public String getRutCliente() { return rutCliente; }
    public void setRutCliente(String rutCliente) { this.rutCliente = rutCliente; }

    public int duracionMinutos() {
        return (int) Math.max(1, (horaSalida - horaIngreso) / 60000L);
    }

    public boolean tieneFaltante() {
        return prendasSalida < prendasEntrada;
    }

    public boolean excedioTiempo() {
        return duracionMinutos() > 15;
    }
}
