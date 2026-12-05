package com.k4.logitrack.dto.response;

//Linea del movimiento: producto y cantidad
public record MovimientoDetalleResponseDto(
        Long id,
        Long productoId,
        String sku,
        String producto,
        Integer cantidad
) {
}
