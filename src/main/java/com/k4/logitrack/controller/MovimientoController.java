package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.MovimientoRequestDto;
import com.k4.logitrack.dto.request.ObservacionRequestDto;
import com.k4.logitrack.dto.response.MovimientoResponseDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.model.enums.TipoMovimiento;
import com.k4.logitrack.service.MovimientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Endpoints /api/movimientos: registrar, listar con filtros, ver, editar observación y anular.
 *
 * Http://localhost:8080/api/movimientos
 */
@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
@Tag(name = "Movimientos", description = "ENTRADA suma, SALIDA resta y TRANSFERENCIA mueve stock entre bodegas")
public class MovimientoController {
    private final MovimientoService movimientoService;

    @Operation(summary = "Registrar movimiento",
            description = "ENTRADA: solo bodegaDestinoId. SALIDA: solo bodegaOrigenId. TRANSFERENCIA: ambas. "
                    + "El usuario se toma del token. Si un producto falla, no se guarda nada.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Movimiento registrado e inventario actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos, stock insuficiente o bodega sin capacidad",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Bodega o producto no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @PostMapping
    public ResponseEntity<MovimientoResponseDto> registrar(@Valid @RequestBody MovimientoRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoService.registrar(dto));
    }

    //http://localhost:8080/api/movimientos?desde=2026-12-01&hasta=2026-12-31&tipo=SALIDA&bodegaId=1
    @Operation(summary = "Historial de movimientos",
            description = "Filtros opcionales: tipo, bodegaId y rango de fechas (yyyy-MM-dd). El empleado solo ve su bodega.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de movimientos, del mas reciente al mas antiguo"),
            @ApiResponse(responseCode = "400", description = "Rango de fechas invalido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping
    public ResponseEntity<List<MovimientoResponseDto>> listar(
            @Parameter(description = "ENTRADA, SALIDA o TRANSFERENCIA") @RequestParam(required = false) TipoMovimiento tipo,
            @Parameter(description = "Bodega como origen o destino") @RequestParam(required = false) Long bodegaId,
            @Parameter(description = "Fecha inicial", example = "2026-12-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final", example = "2026-12-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(movimientoService.listar(tipo, bodegaId, desde, hasta));
    }

    @Operation(summary = "Buscar movimiento por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimiento con sus productos"),
            @ApiResponse(responseCode = "404", description = "El id no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping("/{id}")
    public ResponseEntity<MovimientoResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(movimientoService.buscarId(id));
    }

    //http://localhost:8080/api/movimientos/1/observacion
    @Operation(summary = "Corregir la observacion", description = "Las cantidades no se editan: se anula y se registra de nuevo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Observacion actualizada"),
            @ApiResponse(responseCode = "404", description = "El id no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @PatchMapping("/{id}/observacion")
    public ResponseEntity<MovimientoResponseDto> actualizarObservacion(@PathVariable Long id,
                                                                       @Valid @RequestBody ObservacionRequestDto dto) {
        return ResponseEntity.ok(movimientoService.actualizarObservacion(id, dto.observacion()));
    }

    @Operation(summary = "Anular movimiento (solo ADMIN)",
            description = "Devuelve el inventario a como estaba. No se puede si la mercancia ya salio de la bodega.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Movimiento anulado e inventario revertido"),
            @ApiResponse(responseCode = "400", description = "No hay stock para revertir o el usuario no es ADMIN",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El id no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> anular(@PathVariable Long id) {
        movimientoService.anular(id);
        return ResponseEntity.noContent().build();
    }
}
