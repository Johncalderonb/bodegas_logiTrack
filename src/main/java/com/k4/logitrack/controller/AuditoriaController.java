package com.k4.logitrack.controller;

import com.k4.logitrack.dto.response.AuditoriaResponseDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.model.enums.TipoOperacion;
import com.k4.logitrack.service.AuditoriaService;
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
 * Endpoints /api/auditorias: listado con filtros, detalle e historial de una entidad.
 *
 * Http://localhost:8080/api/auditorias
 */
//Solo lectura: los registros se crean automaticamente con el AuditoriaListener
@RestController
@RequestMapping("/api/auditorias")
@RequiredArgsConstructor
@Tag(name = "Auditoria", description = "Registro automatico de INSERT, UPDATE y DELETE con valores antes/despues")
public class AuditoriaController {
    private final AuditoriaService auditoriaService;

    //http://localhost:8080/api/auditorias?usuario=admin@logitrack.com&tipo=UPDATE&entidad=Producto
    @Operation(summary = "Consultar auditorias",
            description = "Filtros opcionales: usuario (correo), entidad (Bodega, Producto, Movimiento...), tipo y rango de fechas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Auditorias de la mas reciente a la mas antigua"),
            @ApiResponse(responseCode = "400", description = "Tipo o rango de fechas invalido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping
    public ResponseEntity<List<AuditoriaResponseDto>> filtrar(
            @Parameter(description = "Correo del usuario", example = "admin@logitrack.com") @RequestParam(required = false) String usuario,
            @Parameter(description = "Entidad", example = "Producto") @RequestParam(required = false) String entidad,
            @Parameter(description = "INSERT, UPDATE o DELETE") @RequestParam(required = false) TipoOperacion tipo,
            @Parameter(description = "Fecha inicial", example = "2026-12-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final", example = "2026-12-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(auditoriaService.filtrar(usuario, entidad, tipo, desde, hasta));
    }

    @Operation(summary = "Buscar auditoria por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Auditoria encontrada"),
            @ApiResponse(responseCode = "404", description = "El id no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping("/{id}")
    public ResponseEntity<AuditoriaResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(auditoriaService.buscarId(id));
    }

    //http://localhost:8080/api/auditorias/historial/Bodega/3
    @Operation(summary = "Historial de cambios de un registro", description = "Ej: todos los cambios de la Bodega 3.")
    @ApiResponse(responseCode = "200", description = "Cambios del registro, del mas reciente al mas antiguo")
    @GetMapping("/historial/{entidad}/{entidadId}")
    public ResponseEntity<List<AuditoriaResponseDto>> historial(@PathVariable String entidad,
                                                                @PathVariable Long entidadId) {
        return ResponseEntity.ok(auditoriaService.historial(entidad, entidadId));
    }
}
