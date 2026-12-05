package com.k4.logitrack.dto.response;

/**
 * Categoría devuelta por la API.
 *
 * Lo que se devuelve al consultar una categoria
 */
public record CategoriaResponseDto(
        Long id,
        String nombre,
        String descripcion
) {
}
