package com.excusas.api.dto;

import com.excusas.model.Motivo;
import com.excusas.strategy.ModoTrabajo;

import java.util.List;

public record EncargadoResponse(
        int orden,
        int legajo,
        String nombre,
        String email,
        String cargo,
        ModoTrabajo modo,
        List<Motivo> motivos) {
}
