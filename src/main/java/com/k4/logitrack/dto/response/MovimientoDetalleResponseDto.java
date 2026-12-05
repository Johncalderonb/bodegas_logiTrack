package com.k4.logitrack.dto.response;

/**
 * Línea de un movimiento con datos del producto y la cantidad.
 *
 * Linea del movimiento: producto y cantidad
 */
public record MovimientoDetalleResponseDto(
        Long id,
        Long productoId,
        String sku,
        String producto,
        Integer cantidad
) {
}
