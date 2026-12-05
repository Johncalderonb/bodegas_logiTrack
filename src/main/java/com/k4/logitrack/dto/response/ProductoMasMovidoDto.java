package com.k4.logitrack.dto.response;

//Reporte: producto y cantidad total movida (entradas + salidas + transferencias)
public record ProductoMasMovidoDto(
        Long productoId,
        String sku,
        String nombre,
        Long cantidadMovida
) {
}
