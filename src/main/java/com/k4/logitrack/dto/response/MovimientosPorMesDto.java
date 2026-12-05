package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.TipoMovimiento;

/**
 * Proyección JPQL para el reporte: año, mes y cantidad de movimientos.
 *
 * Reporte del dashboard: cantidad de movimientos por mes y tipo
 */
public record MovimientosPorMesDto(
        Integer anio,
        Integer mes,
        TipoMovimiento tipo,
        Long cantidad
) {
}
