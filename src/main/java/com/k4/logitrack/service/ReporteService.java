package com.k4.logitrack.service;

import com.k4.logitrack.dto.response.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrato de los reportes del dashboard.
 *
 * Servicio de Reporte: datos del dashboard (stock por bodega, productos mas movidos, movimientos
 * por mes)
 */
public interface ReporteService {
    /** Todo el dashboard en una sola peticion. Si no llegan fechas se toma el mes actual */
    ReporteResumenDto resumen(LocalDate desde, LocalDate hasta);

    /** Unidades, valor y ocupación de cada bodega. */
    List<StockBodegaDto> stockPorBodega();

    /** Top N de productos con más unidades movidas en el periodo. */
    List<ProductoMasMovidoDto> productosMasMovidos(int top, LocalDate desde, LocalDate hasta);

    /** Cantidad de movimientos por mes en el periodo. */
    List<MovimientosPorMesDto> movimientosPorMes(LocalDate desde, LocalDate hasta);
}
