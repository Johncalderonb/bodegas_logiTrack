package com.k4.logitrack.controller;

import com.k4.logitrack.dto.response.MovimientosPorMesDto;
import com.k4.logitrack.dto.response.ProductoMasMovidoDto;
import com.k4.logitrack.dto.response.ReporteResumenDto;
import com.k4.logitrack.dto.response.StockBodegaDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Endpoints /api/reportes: resumen del dashboard y reportes individuales.
 *
 * /api/reportes: resumen general, stock por bodega, productos mas movidos, movimientos por mes
 * (dashboard)
 */
@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Tag(name = "Reportes", description = "Dashboard del administrador")
public class ReporteController {
    private final ReporteService reporteService;

    //http://localhost:8080/api/reportes/resumen?desde=2026-11-01&hasta=2026-11-30
    @Operation(summary = "Resumen del dashboard (ADMIN)",
            description = "Indicadores, stock por bodega, top 5 productos mas movidos, movimientos de los ultimos 6 meses "
                    + "y unidades por plataforma. Sin fechas toma el mes actual (filtro por mes del dashboard).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Datos del dashboard"),
            @ApiResponse(responseCode = "400", description = "Rango de fechas invalido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping("/resumen")
    public ResponseEntity<ReporteResumenDto> resumen(
            @Parameter(example = "2026-11-01") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(example = "2026-11-30") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(reporteService.resumen(desde, hasta));
    }

    @Operation(summary = "Stock por bodega (ADMIN)", description = "Unidades, productos distintos, valor en pesos y % de ocupacion.")
    @ApiResponse(responseCode = "200", description = "Stock de cada bodega")
    @GetMapping("/stock-bodegas")
    public ResponseEntity<List<StockBodegaDto>> stockPorBodega() {
        return ResponseEntity.ok(reporteService.stockPorBodega());
    }

    //http://localhost:8080/api/reportes/productos-mas-movidos?top=5
    @Operation(summary = "Productos mas movidos (ADMIN)", description = "Suma de unidades en todos los movimientos. Fechas opcionales.")
    @ApiResponse(responseCode = "200", description = "Ranking de productos")
    @GetMapping("/productos-mas-movidos")
    public ResponseEntity<List<ProductoMasMovidoDto>> productosMasMovidos(
            @Parameter(description = "Cantidad de productos (1 a 50)") @RequestParam(defaultValue = "5") int top,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(reporteService.productosMasMovidos(top, desde, hasta));
    }

    @Operation(summary = "Movimientos por mes y tipo (ADMIN)", description = "Por defecto los ultimos 12 meses.")
    @ApiResponse(responseCode = "200", description = "Cantidad de movimientos por mes y tipo")
    @GetMapping("/movimientos-por-mes")
    public ResponseEntity<List<MovimientosPorMesDto>> movimientosPorMes(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(reporteService.movimientosPorMes(desde, hasta));
    }
}
