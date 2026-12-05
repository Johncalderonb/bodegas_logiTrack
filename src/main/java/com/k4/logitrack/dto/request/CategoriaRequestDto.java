package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear o editar una categoría.
 *
 * Body para crear o actualizar una categoria
 */
@Schema(description = "Datos para crear o actualizar una categoria")
public record CategoriaRequestDto(
        @Schema(description = "Nombre de la categoria", example = "Consolas")
        @NotBlank(message = "El nombre de la categoria es obligatorio")
        @Size(min = 3, max = 50, message = "El nombre debe tener entre 3 y 50 caracteres")
        String nombre,

        @Schema(description = "Descripcion opcional", example = "Consolas de sobremesa y portatiles")
        @Size(max = 200, message = "La descripcion no puede superar 200 caracteres")
        String descripcion
) {
}
