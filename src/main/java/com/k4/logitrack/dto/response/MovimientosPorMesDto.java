package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.TipoMovimiento;

//Reporte del dashboard: cantidad de movimientos por mes y tipo
public record MovimientosPorMesDto(
        Integer anio,
        Integer mes,
        TipoMovimiento tipo,
        Long cantidad
) {
}
