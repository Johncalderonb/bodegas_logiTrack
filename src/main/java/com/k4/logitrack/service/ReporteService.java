package com.k4.logitrack.service;

import com.k4.logitrack.dto.response.*;

import java.time.LocalDate;
import java.util.List;

//Servicio de Reporte: datos del dashboard (stock por bodega, productos mas movidos, movimientos por mes)
public interface ReporteService {
    //Todo el dashboard en una sola peticion. Si no llegan fechas se toma el mes actual
    ReporteResumenDto resumen(LocalDate desde, LocalDate hasta);

    List<StockBodegaDto> stockPorBodega();

    List<ProductoMasMovidoDto> productosMasMovidos(int top, LocalDate desde, LocalDate hasta);

    List<MovimientosPorMesDto> movimientosPorMes(LocalDate desde, LocalDate hasta);
}
