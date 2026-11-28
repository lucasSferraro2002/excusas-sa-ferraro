package com.excusas.model;

import java.util.Arrays;
import java.util.Locale;

public enum Motivo {
    QUEDARSE_DORMIDO(ExcusaTrivial::new, false),
    PERDER_TRANSPORTE(ExcusaTrivial::new, false),
    PERDIDA_SUMINISTRO(ExcusaModerada::new, false),
    CUIDADO_FAMILIAR(ExcusaModerada::new, false),
    IRRELEVANTE(ExcusaCompleja::new, true),
    INVEROSIMIL(ExcusaInverosimil::new, true);

    @FunctionalInterface
    private interface FabricaDeExcusa {
        Excusa crear(Empleado empleado, Motivo motivo, String descripcion);
    }

    private final FabricaDeExcusa fabrica;
    private final boolean admiteDescripcion;

    Motivo(FabricaDeExcusa fabrica, boolean admiteDescripcion) {
        this.fabrica = fabrica;
        this.admiteDescripcion = admiteDescripcion;
    }

    /** Si el motivo es abierto: quien carga la excusa escribe lo que dijo el empleado. */
    public boolean admiteDescripcion() { return admiteDescripcion; }

    public static Motivo desde(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new DatoInvalidoException("El motivo es obligatorio. Valores válidos: " + Arrays.toString(values()));
        }
        try {
            return valueOf(texto.trim().toUpperCase(Locale.ROOT).replace(' ', '_'));
        } catch (IllegalArgumentException e) {
            throw new DatoInvalidoException("Motivo inexistente: '" + texto + "'. Valores válidos: " + Arrays.toString(values()));
        }
    }

    public Excusa nuevaExcusa(Empleado empleado) {
        return nuevaExcusa(empleado, "");
    }

    public Excusa nuevaExcusa(Empleado empleado, String descripcion) {
        return fabrica.crear(empleado, this, descripcion);
    }
}
