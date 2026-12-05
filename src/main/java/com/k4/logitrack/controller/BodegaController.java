package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.BodegaRequestDto;
import com.k4.logitrack.dto.response.BodegaResponseDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.service.BodegaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints /api/bodegas: CRUD y filtros por ciudad o departamento.
 *
 * Http://localhost:8080/api/bodegas
 */
@RestController
@RequestMapping("/api/bodegas")
@RequiredArgsConstructor
@Tag(name = "Bodegas", description = "Bodegas de cada sede")
public class BodegaController {
    private final BodegaService bodegaService;

    @Operation(summary = "Crear bodega")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Bodega creada"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o nombre repetido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La ciudad o el encargado no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @PostMapping
    public ResponseEntity<BodegaResponseDto> crear(@Valid @RequestBody BodegaRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bodegaService.guardar(dto));
    }

    //http://localhost:8080/api/bodegas?departamentoId=1   o   ?ciudadId=2
    @Operation(summary = "Listar bodegas", description = "Filtro opcional por sede: ciudadId o departamentoId.")
    @ApiResponse(responseCode = "200", description = "Lista de bodegas")
    @GetMapping
    public ResponseEntity<List<BodegaResponseDto>> listar(
            @Parameter(description = "Filtrar por ciudad") @RequestParam(required = false) Long ciudadId,
            @Parameter(description = "Filtrar por departamento") @RequestParam(required = false) Long departamentoId) {
        return ResponseEntity.ok(bodegaService.listar(ciudadId, departamentoId));
    }

    @Operation(summary = "Buscar bodega por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bodega encontrada"),
            @ApiResponse(responseCode = "404", description = "El id no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping("/{id}")
    public ResponseEntity<BodegaResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(bodegaService.buscarId(id));
    }

    @Operation(summary = "Actualizar bodega")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bodega actualizada"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o nombre repetido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La bodega, ciudad o encargado no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @PutMapping("/{id}")
    public ResponseEntity<BodegaResponseDto> actualizar(@Valid @RequestBody BodegaRequestDto dto,
                                                        @PathVariable Long id) {
        return ResponseEntity.ok(bodegaService.actualizar(dto, id));
    }

    @Operation(summary = "Eliminar bodega",
            description = "No deja eliminar una bodega con inventario, movimientos o empleados asignados.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Bodega eliminada"),
            @ApiResponse(responseCode = "400", description = "La bodega tiene inventario, movimientos o empleados",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El id no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        bodegaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
