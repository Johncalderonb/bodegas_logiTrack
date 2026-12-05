package com.k4.logitrack.dto.response;

//Lo que se devuelve al consultar una ciudad (incluye su departamento)
public record CiudadResponseDto(
        Long id,
        String nombre,
        DepartamentoResponseDto departamento
) {
}
