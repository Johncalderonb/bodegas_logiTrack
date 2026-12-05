package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.CiudadRequestDto;
import com.k4.logitrack.dto.response.CiudadResponseDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.service.CiudadService;
import io.swagger.v3.oas.annotations.Operation;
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
 * Endpoints /api/ciudades: CRUD y ciudades de un departamento.
 *
 * Http://localhost:8080/api/ciudades
 */
@RestController
@RequestMapping("/api/ciudades")
@RequiredArgsConstructor
@Tag(name = "Ciudades", description = "Ciudades de cada departamento (sedes)")
public class CiudadController {
    private final CiudadService ciudadService;

    @Operation(summary = "Crear ciudad")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ciudad creada"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o ciudad repetida en el departamento",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El departamento no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @PostMapping
    public ResponseEntity<CiudadResponseDto> crear(@Valid @RequestBody CiudadRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ciudadService.guardar(dto));
    }

    @Operation(summary = "Listar ciudades")
    @ApiResponse(responseCode = "200", description = "Lista de ciudades")
    @GetMapping
    public ResponseEntity<List<CiudadResponseDto>> listar() {
        return ResponseEntity.ok(ciudadService.listar());
    }

    @Operation(summary = "Buscar ciudad por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ciudad encontrada"),
            @ApiResponse(responseCode = "404", description = "El id no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping("/{id}")
    public ResponseEntity<CiudadResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(ciudadService.buscarId(id));
    }

    //http://localhost:8080/api/ciudades/departamento/1
    @Operation(summary = "Listar ciudades de un departamento")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ciudades del departamento"),
            @ApiResponse(responseCode = "404", description = "El departamento no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping("/departamento/{departamentoId}")
    public ResponseEntity<List<CiudadResponseDto>> listarPorDepartamento(@PathVariable Long departamentoId) {
        return ResponseEntity.ok(ciudadService.listarPorDepartamento(departamentoId));
    }

    @Operation(summary = "Actualizar ciudad")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ciudad actualizada"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o ciudad repetida",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La ciudad o el departamento no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @PutMapping("/{id}")
    public ResponseEntity<CiudadResponseDto> actualizar(@Valid @RequestBody CiudadRequestDto dto,
                                                        @PathVariable Long id) {
        return ResponseEntity.ok(ciudadService.actualizar(dto, id));
    }

    @Operation(summary = "Eliminar ciudad", description = "No deja eliminar una ciudad que tenga bodegas.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Ciudad eliminada"),
            @ApiResponse(responseCode = "400", description = "La ciudad tiene bodegas",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El id no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ciudadService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
