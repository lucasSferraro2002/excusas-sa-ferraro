package com.excusas.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record EncargadoRequest(
        @NotBlank String nombre,
        @NotBlank @Email String email,
        @NotNull @Positive Integer legajo,
        @NotBlank String cargo,
        @NotEmpty List<String> motivos,
        @Positive Integer posicion) {
}
