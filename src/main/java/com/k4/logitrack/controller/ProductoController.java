package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.ProductoRequestDto;
import com.k4.logitrack.dto.response.ProductoResponseDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.model.enums.Plataforma;
import com.k4.logitrack.service.ProductoService;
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
 * Endpoints /api/productos: CRUD, búsqueda por SKU y filtros.
 *
 * Http://localhost:8080/api/productos
 */
@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Catalogo de consolas, videojuegos y accesorios")
public class ProductoController {
    private final ProductoService productoService;

    @Operation(summary = "Crear producto", description = "Se crea una sola vez (SKU unico). El stock entra con movimientos de ENTRADA.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o SKU repetido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La categoria no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @PostMapping
    public ResponseEntity<ProductoResponseDto> crear(@Valid @RequestBody ProductoRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.guardar(dto));
    }

    //http://localhost:8080/api/productos?plataforma=NINTENDO&categoriaId=2&nombre=mario
    @Operation(summary = "Listar productos", description = "Filtros opcionales: nombre, categoriaId y plataforma.")
    @ApiResponse(responseCode = "200", description = "Lista de productos con su stock total")
    @GetMapping
    public ResponseEntity<List<ProductoResponseDto>> listar(
            @Parameter(description = "Parte del nombre") @RequestParam(required = false) String nombre,
            @Parameter(description = "Id de la categoria") @RequestParam(required = false) Long categoriaId,
            @Parameter(description = "PLAYSTATION, NINTENDO, XBOX o MULTIPLATAFORMA") @RequestParam(required = false) Plataforma plataforma) {
        return ResponseEntity.ok(productoService.listar(nombre, categoriaId, plataforma));
    }

    @Operation(summary = "Buscar producto por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "El id no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.buscarId(id));
    }

    //http://localhost:8080/api/productos/sku/PS5-SLIM-1TB
    @Operation(summary = "Buscar producto por SKU")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "El SKU no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @GetMapping("/sku/{sku}")
    public ResponseEntity<ProductoResponseDto> buscarSku(@PathVariable String sku) {
        return ResponseEntity.ok(productoService.buscarSku(sku));
    }

    @Operation(summary = "Actualizar producto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o SKU repetido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El producto o la categoria no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponseDto> actualizar(@Valid @RequestBody ProductoRequestDto dto,
                                                          @PathVariable Long id) {
        return ResponseEntity.ok(productoService.actualizar(dto, id));
    }

    @Operation(summary = "Eliminar producto", description = "No deja eliminar un producto con inventario o movimientos.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado"),
            @ApiResponse(responseCode = "400", description = "El producto tiene inventario o movimientos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El id no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
