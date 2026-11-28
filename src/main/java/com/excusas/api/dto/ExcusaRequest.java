package com.excusas.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ExcusaRequest(
        @NotNull Integer legajo,
        @NotBlank String motivo,
        @Size(max = 500) String descripcion) {
}
