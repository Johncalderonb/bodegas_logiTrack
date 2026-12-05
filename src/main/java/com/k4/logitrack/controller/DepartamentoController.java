package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.DepartamentoRequestDto;
import com.k4.logitrack.dto.response.DepartamentoResponseDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.service.DepartamentoService;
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
 * Endpoints /api/departamentos: CRUD de departamentos.
 *
 * Http://localhost:8080/api/departamentos
 */
@RestController
@RequestMapping("/api/departamentos")
@RequiredArgsConstructor
@Tag(name = "Departamentos", description = "Departamentos donde estan las sedes")
public class DepartamentoController {
    private final DepartamentoService departamentoService;

    @Operation(summary = "Crear departamento")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Departamento creado"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o nombre repetido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @PostMapping
    public ResponseEntity<DepartamentoResponseDto> crear(@Valid @RequestBody DepartamentoRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(departamentoService.guardar(dto));
    }

    @Operation(summary = "Listar departamentos")
    @ApiResponse(responseCode = "200", description = "Lista de departamentos")
    @GetMapping
    public ResponseEntity<List<DepartamentoResponseDto>> listar() {
        return ResponseEntity.ok(departamentoService.listar());
    }

    //http://localhost:8080/api/departamentos/1
    @Operation(summary = "Buscar departamento por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Departamento encontrado"),
            @ApiResponse(responseCode = "404", description = "El id no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping("/{id}")
    public ResponseEntity<DepartamentoResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(departamentoService.buscarId(id));
    }

    @Operation(summary = "Actualizar departamento")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Departamento actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o nombre repetido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El id no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @PutMapping("/{id}")
    public ResponseEntity<DepartamentoResponseDto> actualizar(@Valid @RequestBody DepartamentoRequestDto dto,
                                                              @PathVariable Long id) {
        return ResponseEntity.ok(departamentoService.actualizar(dto, id));
    }

    @Operation(summary = "Eliminar departamento", description = "No deja eliminar un departamento que tenga ciudades.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Departamento eliminado"),
            @ApiResponse(responseCode = "400", description = "El departamento tiene ciudades",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El id no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        departamentoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
