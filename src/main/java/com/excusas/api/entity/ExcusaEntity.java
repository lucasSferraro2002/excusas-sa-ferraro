package com.excusas.api.entity;

import com.excusas.model.EstadoExcusa;
import com.excusas.model.Motivo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "excusas")
public class ExcusaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "empleado_legajo", nullable = false)
    private EmpleadoEntity empleado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Motivo motivo;

    @Column(length = 500)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoExcusa estado;

    @Column(nullable = false)
    private LocalDateTime fecha;

    private String respuestaFinal;

    private Integer encargadoLegajo;

    private String encargadoNombre;

    protected ExcusaEntity() { }

    public ExcusaEntity(EmpleadoEntity empleado, Motivo motivo, String descripcion, EstadoExcusa estado,
                        LocalDateTime fecha, String respuestaFinal, Integer encargadoLegajo, String encargadoNombre) {
        this.empleado = empleado;
        this.motivo = motivo;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fecha = fecha;
        this.respuestaFinal = respuestaFinal;
        this.encargadoLegajo = encargadoLegajo;
        this.encargadoNombre = encargadoNombre;
    }

    public Long getId() { return id; }
    public EmpleadoEntity getEmpleado() { return empleado; }
    public Motivo getMotivo() { return motivo; }
    public String getDescripcion() { return descripcion; }
    public EstadoExcusa getEstado() { return estado; }
    public LocalDateTime getFecha() { return fecha; }
    public String getRespuestaFinal() { return respuestaFinal; }
    public Integer getEncargadoLegajo() { return encargadoLegajo; }
    public String getEncargadoNombre() { return encargadoNombre; }
}
