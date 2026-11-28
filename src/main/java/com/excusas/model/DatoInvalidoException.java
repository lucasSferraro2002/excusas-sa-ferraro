package com.excusas.model;

public class DatoInvalidoException extends IllegalArgumentException {
    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
