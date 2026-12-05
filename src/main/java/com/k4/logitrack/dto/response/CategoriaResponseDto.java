package com.k4.logitrack.dto.response;

//Lo que se devuelve al consultar una categoria
public record CategoriaResponseDto(
        Long id,
        String nombre,
        String descripcion
) {
}
