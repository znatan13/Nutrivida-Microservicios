package com.nutrivida.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ReservaRequest(
    @NotNull Long servicioId,
    @NotBlank String servicioNombre,
    @NotNull Long trabajadorId,
    @NotBlank String trabajadorNombre,
    @NotNull LocalDateTime fechaHora
) {}
