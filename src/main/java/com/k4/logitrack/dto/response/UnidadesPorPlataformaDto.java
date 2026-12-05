package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.Plataforma;

//Reporte (grafico de torta): unidades en inventario por plataforma
public record UnidadesPorPlataformaDto(
        Plataforma plataforma,
        Long unidades
) {
}
