package com.excusas.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CambioModoRequest(@NotNull Integer legajo, @NotBlank String modo) {
}
