package com.k4.logitrack.dto.request;

import com.k4.logitrack.model.enums.TipoMovimiento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Datos para registrar un movimiento: tipo, bodegas origen/destino, observación y lista de
 * detalles (mínimo uno).
 *
 * Body para registrar un movimiento. El usuario NO se envia: se toma del token.
 */
//ENTRADA: solo bodegaDestinoId | SALIDA: solo bodegaOrigenId | TRANSFERENCIA: ambas
@Schema(description = "Datos para registrar un movimiento de inventario")
public record MovimientoRequestDto(
        @Schema(description = "ENTRADA, SALIDA o TRANSFERENCIA", example = "TRANSFERENCIA")
        @NotNull(message = "El tipo de movimiento es obligatorio (ENTRADA, SALIDA o TRANSFERENCIA)")
        TipoMovimiento tipo,

        @Schema(description = "Bodega de donde sale la mercancia (SALIDA y TRANSFERENCIA)", example = "1", nullable = true)
        Long bodegaOrigenId,

        @Schema(description = "Bodega a donde llega la mercancia (ENTRADA y TRANSFERENCIA)", example = "2", nullable = true)
        Long bodegaDestinoId,

        @Schema(description = "Nota opcional", example = "Reabastecimiento para temporada navidena")
        @Size(max = 250, message = "La observacion no puede superar 250 caracteres")
        String observacion,

        @Schema(description = "Productos y cantidades")
        @NotEmpty(message = "El movimiento debe tener al menos un producto")
        @Size(max = 50, message = "Un movimiento admite maximo 50 productos")
        List<@Valid MovimientoDetalleRequestDto> detalles
) {
}
