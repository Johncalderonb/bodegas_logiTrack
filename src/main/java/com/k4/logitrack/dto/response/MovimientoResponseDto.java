package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.TipoMovimiento;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Movimiento completo: tipo, fecha, bodegas, usuario, observación y detalles.
 *
 * Lo que se devuelve al consultar un movimiento
 */
public record MovimientoResponseDto(
        Long id,
        LocalDateTime fecha,
        TipoMovimiento tipo,
        String usuario,
        String usuarioCorreo,
        Long bodegaOrigenId,
        String bodegaOrigen,
        Long bodegaDestinoId,
        String bodegaDestino,
        String observacion,
        Integer totalUnidades,
        List<MovimientoDetalleResponseDto> detalles
) {
}
