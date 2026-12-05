package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

/**
 * Datos para crear o editar una bodega: nombre, ubicación, capacidad, ciudad y encargado
 * opcional.
 *
 * Body para crear o actualizar una bodega; la ciudad y el encargado llegan por id
 */
@Schema(description = "Datos para crear o actualizar una bodega")
public record BodegaRequestDto(
        @Schema(description = "Nombre de la bodega", example = "Bodega Central Bucaramanga")
        @NotBlank(message = "El nombre de la bodega es obligatorio")
        @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
        String nombre,

        @Schema(description = "Direccion de la bodega", example = "Calle 45 # 27-30")
        @NotBlank(message = "La direccion es obligatoria")
        @Size(max = 120, message = "La direccion no puede superar 120 caracteres")
        String direccion,

        @Schema(description = "Capacidad maxima en unidades", example = "5000")
        @NotNull(message = "La capacidad es obligatoria")
        @Positive(message = "La capacidad debe ser mayor a cero")
        @Max(value = 1000000, message = "La capacidad no puede superar 1.000.000 de unidades")
        Integer capacidad,

        @Schema(description = "Id de la ciudad donde esta la bodega", example = "1")
        @NotNull(message = "La ciudad es obligatoria")
        @Positive(message = "El id de la ciudad debe ser positivo")
        Long ciudadId,

        @Schema(description = "Id del usuario encargado (opcional)", example = "1", nullable = true)
        @Positive(message = "El id del encargado debe ser positivo")
        Long encargadoId
) {
}
