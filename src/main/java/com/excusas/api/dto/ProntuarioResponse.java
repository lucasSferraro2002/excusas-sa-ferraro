package com.excusas.api.dto;

import com.excusas.model.Motivo;

import java.time.LocalDateTime;

public record ProntuarioResponse(
        Long id,
        int legajo,
        String empleado,
        Long excusaId,
        Motivo motivo,
        String descripcion,
        LocalDateTime fechaExcusa) {
}
