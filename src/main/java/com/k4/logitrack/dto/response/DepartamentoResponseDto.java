package com.k4.logitrack.dto.response;

//Lo que se devuelve al consultar un departamento
public record DepartamentoResponseDto(
        Long id,
        String nombre
) {
}
