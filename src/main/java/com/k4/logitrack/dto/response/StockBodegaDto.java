package com.k4.logitrack.dto.response;

import java.math.BigDecimal;

/**
 * Reporte por bodega: unidades, productos distintos, valor del inventario y porcentaje de
 * ocupación (calculado en el constructor).
 *
 * Reporte: stock de una bodega (unidades, productos distintos, valor en pesos y % de ocupacion)
 */
public record StockBodegaDto(
        Long bodegaId,
        String bodega,
        String ciudad,
        Integer capacidad,
        Long productosDistintos,
        Long totalUnidades,
        BigDecimal valorInventario,
        double ocupacion
) {
    //Constructor que usa la consulta JPQL (SELECT new ...): calcula el % de la capacidad usada
    public StockBodegaDto(Long bodegaId, String bodega, String ciudad, Integer capacidad,
                          Long productosDistintos, Long totalUnidades, BigDecimal valorInventario) {
        this(bodegaId, bodega, ciudad, capacidad, productosDistintos, totalUnidades, valorInventario,
                (capacidad == null || capacidad == 0) ? 0 : Math.round(totalUnidades * 1000.0 / capacidad) / 10.0);
    }
}
