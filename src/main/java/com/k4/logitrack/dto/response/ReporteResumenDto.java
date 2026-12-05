package com.k4.logitrack.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Respuesta del dashboard: totales, valor del inventario, stock bajo, movimientos del periodo y
 * las series para las gráficas.
 *
 * Reporte general del dashboard: indicadores, stock por bodega, productos mas movidos y
 * movimientos por mes
 */
public record ReporteResumenDto(
        LocalDate desde,
        LocalDate hasta,
        //Indicadores (tarjetas del dashboard)
        long totalBodegas,
        long totalProductos,
        long totalUnidades,
        BigDecimal valorInventario,
        long productosStockBajo,
        long movimientosEnPeriodo,
        long usuariosPendientes,
        //Graficos
        List<StockBodegaDto> stockPorBodega,
        List<ProductoMasMovidoDto> productosMasMovidos,
        List<MovimientosPorMesDto> movimientosPorMes,
        List<UnidadesPorPlataformaDto> unidadesPorPlataforma
) {
}
