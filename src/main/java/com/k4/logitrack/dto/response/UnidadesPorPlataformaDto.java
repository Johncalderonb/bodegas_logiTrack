package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.Plataforma;

/**
 * Proyección JPQL: unidades en inventario agrupadas por plataforma.
 *
 * Reporte (grafico de torta): unidades en inventario por plataforma
 */
public record UnidadesPorPlataformaDto(
        Plataforma plataforma,
        Long unidades
) {
}
