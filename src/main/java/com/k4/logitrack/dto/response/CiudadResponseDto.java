package com.k4.logitrack.dto.response;

/**
 * Ciudad con el nombre e id de su departamento.
 *
 * Lo que se devuelve al consultar una ciudad (incluye su departamento)
 */
public record CiudadResponseDto(
        Long id,
        String nombre,
        DepartamentoResponseDto departamento
) {
}
