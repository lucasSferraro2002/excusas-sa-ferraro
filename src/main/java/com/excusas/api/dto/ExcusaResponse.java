package com.excusas.api.dto;

import com.excusas.model.EstadoExcusa;
import com.excusas.model.Motivo;

import java.time.LocalDateTime;

public record ExcusaResponse(
        Long id,
        int legajo,
        String empleado,
        Motivo motivo,
        String descripcion,
        EstadoExcusa estado,
        LocalDateTime fecha,
        Integer legajoEncargado,
        String encargado,
        String respuestaFinal) {
}
