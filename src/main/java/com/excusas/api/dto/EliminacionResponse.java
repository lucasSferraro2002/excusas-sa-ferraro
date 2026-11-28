package com.excusas.api.dto;

import java.time.LocalDate;

public record EliminacionResponse(int excusasEliminadas, LocalDate fechaLimite) {
}
