package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.Plataforma;

import java.math.BigDecimal;

//Lo que se devuelve al consultar un producto. stockTotal = suma de todas las bodegas
public record ProductoResponseDto(
        Long id,
        String sku,
        String nombre,
        String descripcion,
        Plataforma plataforma,
        BigDecimal precio,
        CategoriaResponseDto categoria,
        Integer stockTotal
) {
}
