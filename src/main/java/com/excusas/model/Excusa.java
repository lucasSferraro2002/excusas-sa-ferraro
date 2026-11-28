package com.excusas.model;

import java.time.LocalDateTime;
import java.util.Set;

public abstract class Excusa {
    public static final String MENSAJE_RECHAZO = "Excusa rechazada: necesitamos pruebas contundentes";

    private final Empleado empleado;
    private final Motivo motivo;
    private final String descripcion;
    private final LocalDateTime fecha = LocalDateTime.now();
    private boolean aceptada;
    private Empleado aceptadaPor;
    private String respuestaFinal;

    protected Excusa(Empleado empleado, Motivo motivo, String descripcion) {
        if (!motivosValidos().contains(motivo)) {
            throw new IllegalArgumentException(motivo + " no es un motivo de " + getClass().getSimpleName());
        }
        this.empleado = empleado;
        this.motivo = motivo;
        this.descripcion = descripcion == null ? "" : descripcion;
    }

    protected abstract Set<Motivo> motivosValidos();

    public abstract NivelExcusa getNivel();

    public void aceptar(Empleado aceptadaPor) {
        this.aceptada = true;
        this.aceptadaPor = aceptadaPor;
    }

    public void rechazarPorFaltaDePruebas() { this.aceptada = false; this.respuestaFinal = MENSAJE_RECHAZO; }

    public Empleado getEmpleado() { return empleado; }
    public Motivo getMotivo() { return motivo; }
    public String getDescripcion() { return descripcion; }
    public LocalDateTime getFecha() { return fecha; }
    public Empleado getAceptadaPor() { return aceptadaPor; }
    public boolean isAceptada() { return aceptada; }

    public EstadoExcusa getEstado() {
        if (aceptada) return EstadoExcusa.ACEPTADA;
        return respuestaFinal == null ? EstadoExcusa.PENDIENTE : EstadoExcusa.RECHAZADA;
    }
    public String getRespuestaFinal() { return respuestaFinal; }
}
