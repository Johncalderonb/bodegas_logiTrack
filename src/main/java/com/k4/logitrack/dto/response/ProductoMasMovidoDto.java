package com.k4.logitrack.dto.response;

/**
 * Proyección JPQL para el reporte: producto y total de unidades movidas.
 *
 * Reporte: producto y cantidad total movida (entradas + salidas + transferencias)
 */
public record ProductoMasMovidoDto(
        Long productoId,
        String sku,
        String nombre,
        Long cantidadMovida
) {
}
