package com.k4.logitrack.controller;

import com.k4.logitrack.dto.response.BodegaProductoResponseDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.service.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints /api/inventario: stock por bodega, por producto y productos con stock bajo.
 *
 * Http://localhost:8080/api/inventario
 */
//Solo consultas: el inventario cambia unicamente con movimientos
@RestController
@RequestMapping("/api/inventario")
@RequiredArgsConstructor
@Tag(name = "Inventario", description = "Stock por bodega y producto")
public class InventarioController {
    private final InventarioService inventarioService;

    //http://localhost:8080/api/inventario/bodega/1
    @Operation(summary = "Inventario de una bodega", description = "El empleado solo puede consultar su bodega.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Productos y cantidades de la bodega"),
            @ApiResponse(responseCode = "404", description = "La bodega no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping("/bodega/{bodegaId}")
    public ResponseEntity<List<BodegaProductoResponseDto>> porBodega(@PathVariable Long bodegaId) {
        return ResponseEntity.ok(inventarioService.inventarioPorBodega(bodegaId));
    }

    //http://localhost:8080/api/inventario/producto/1
    @Operation(summary = "En que bodegas esta un producto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bodegas y cantidades del producto"),
            @ApiResponse(responseCode = "404", description = "El producto no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<BodegaProductoResponseDto>> porProducto(@PathVariable Long productoId) {
        return ResponseEntity.ok(inventarioService.inventarioPorProducto(productoId));
    }

    //http://localhost:8080/api/inventario/stock-bajo?limite=10&bodegaId=1
    @Operation(summary = "Productos con stock bajo", description = "Por defecto menos de 10 unidades. Filtro opcional por bodega.")
    @ApiResponse(responseCode = "200", description = "Productos por debajo del limite, de menor a mayor cantidad")
    @GetMapping("/stock-bajo")
    public ResponseEntity<List<BodegaProductoResponseDto>> stockBajo(
            @Parameter(description = "Limite (por defecto 10)") @RequestParam(required = false) Integer limite,
            @Parameter(description = "Filtrar por bodega") @RequestParam(required = false) Long bodegaId) {
        return ResponseEntity.ok(inventarioService.stockBajo(limite, bodegaId));
    }
}
