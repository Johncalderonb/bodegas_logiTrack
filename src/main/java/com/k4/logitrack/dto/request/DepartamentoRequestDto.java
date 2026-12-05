package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear o editar un departamento.
 *
 * Body para crear o actualizar un departamento
 */
@Schema(description = "Datos para crear o actualizar un departamento")
public record DepartamentoRequestDto(
        @Schema(description = "Nombre del departamento", example = "Santander")
        @NotBlank(message = "El nombre del departamento es obligatorio")
        @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
        String nombre
) {
}
