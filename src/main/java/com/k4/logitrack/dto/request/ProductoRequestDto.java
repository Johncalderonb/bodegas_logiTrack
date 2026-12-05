package com.k4.logitrack.dto.request;

import com.k4.logitrack.model.enums.Plataforma;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Datos para crear o editar un producto: SKU, nombre, descripción, plataforma, categoría y
 * precio.
 *
 * Body para crear o actualizar un producto. No lleva stock: las cantidades entran por Movimientos
 * (ENTRADA)
 */
@Schema(description = "Datos para crear o actualizar un producto")
public record ProductoRequestDto(
        @Schema(description = "Codigo unico del producto", example = "PS5-SLIM-1TB")
        @NotBlank(message = "El SKU es obligatorio")
        @Size(min = 3, max = 30, message = "El SKU debe tener entre 3 y 30 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "El SKU solo admite letras, numeros y guiones")
        String sku,

        @Schema(description = "Nombre del producto", example = "PlayStation 5 Slim 1TB")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
        String nombre,

        @Schema(description = "Descripcion opcional", example = "Consola Sony edicion Slim con lector de discos")
        @Size(max = 250, message = "La descripcion no puede superar 250 caracteres")
        String descripcion,

        @Schema(description = "Plataforma", example = "PLAYSTATION")
        @NotNull(message = "La plataforma es obligatoria (PLAYSTATION, NINTENDO, XBOX o MULTIPLATAFORMA)")
        Plataforma plataforma,

        @Schema(description = "Precio de venta", example = "2899000")
        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor a cero")
        @Digits(integer = 10, fraction = 2, message = "El precio admite hasta 10 enteros y 2 decimales")
        BigDecimal precio,

        @Schema(description = "Id de la categoria", example = "1")
        @NotNull(message = "La categoria es obligatoria")
        @Positive(message = "El id de la categoria debe ser positivo")
        Long categoriaId
) {
}
