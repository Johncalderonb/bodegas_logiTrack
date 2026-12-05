package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.Plataforma;

//Respuesta del inventario: bodega, producto y cantidad
public record BodegaProductoResponseDto(
        Long id,
        Long bodegaId,
        String bodega,
        Long productoId,
        String sku,
        String producto,
        Plataforma plataforma,
        Integer cantidad,
        boolean stockBajo
) {
}
