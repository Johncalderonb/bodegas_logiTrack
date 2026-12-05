package com.k4.logitrack.dto.response;

/**
 * Departamento devuelto por la API.
 *
 * Lo que se devuelve al consultar un departamento
 */
public record DepartamentoResponseDto(
        Long id,
        String nombre
) {
}
