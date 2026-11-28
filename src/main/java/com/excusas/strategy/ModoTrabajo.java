package com.excusas.strategy;

import com.excusas.model.DatoInvalidoException;

import java.util.Arrays;
import java.util.Locale;

public enum ModoTrabajo {
    NORMAL, VAGO, PRODUCTIVO;

    public static ModoTrabajo desde(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new DatoInvalidoException("El modo es obligatorio. Valores válidos: " + Arrays.toString(values()));
        }
        try {
            return valueOf(texto.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new DatoInvalidoException("Modo inexistente: '" + texto + "'. Valores válidos: " + Arrays.toString(values()));
        }
    }
}
