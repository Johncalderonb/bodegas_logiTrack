package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear o editar una ciudad y el departamento al que pertenece.
 *
 * Body para crear o actualizar una ciudad; se recibe solo el id del departamento
 */
@Schema(description = "Datos para crear o actualizar una ciudad")
public record CiudadRequestDto(
        @Schema(description = "Nombre de la ciudad", example = "Bucaramanga")
        @NotBlank(message = "El nombre de la ciudad es obligatorio")
        @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
        String nombre,

        @Schema(description = "Id del departamento al que pertenece", example = "1")
        @NotNull(message = "El departamento es obligatorio")
        @Positive(message = "El id del departamento debe ser positivo")
        Long departamentoId
) {
}
