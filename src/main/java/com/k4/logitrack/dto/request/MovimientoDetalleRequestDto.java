package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Una línea del movimiento: productoId y cantidad positiva.
 *
 * Un producto y la cantidad que se mueve
 */
@Schema(description = "Producto y cantidad del movimiento")
public record MovimientoDetalleRequestDto(
        @Schema(description = "Id del producto", example = "1")
        @NotNull(message = "El producto es obligatorio")
        @Positive(message = "El id del producto debe ser positivo")
        Long productoId,

        @Schema(description = "Unidades a mover", example = "10")
        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a cero")
        @Max(value = 100000, message = "La cantidad no puede superar 100.000 unidades por producto")
        Integer cantidad
) {
}
