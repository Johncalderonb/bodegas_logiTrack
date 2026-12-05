package com.k4.logitrack.dto.response;

/**
 * Bodega con su ciudad, departamento y encargado.
 *
 * Lo que se devuelve al consultar una bodega (incluye ciudad, departamento y encargado)
 */
public record BodegaResponseDto(
        Long id,
        String nombre,
        String direccion,
        Integer capacidad,
        CiudadResponseDto ciudad,
        Long encargadoId,
        String encargado
) {
}
