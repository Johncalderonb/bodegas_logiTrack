package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Cuerpo de PATCH /api/usuarios/{id}/bodega: id de la bodega a asignar al usuario.
 *
 * Body para cambiar la bodega de un empleado
 */
@Schema(description = "Bodega donde trabajara el usuario")
public record AsignarBodegaDto(
        @Schema(example = "2")
        @NotNull(message = "La bodega es obligatoria")
        @Positive(message = "El id de la bodega debe ser positivo")
        Long bodegaId
) {
}
