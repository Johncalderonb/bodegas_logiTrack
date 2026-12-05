package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo de PATCH /api/movimientos/{id}/observacion: nuevo texto de la observación.
 *
 * Body para corregir solo la observacion de un movimiento
 */
@Schema(description = "Nueva observacion del movimiento")
public record ObservacionRequestDto(
        @Schema(example = "Factura proveedor #4581")
        @NotBlank(message = "La observacion no puede estar vacia")
        @Size(max = 250, message = "La observacion no puede superar 250 caracteres")
        String observacion
) {
}
