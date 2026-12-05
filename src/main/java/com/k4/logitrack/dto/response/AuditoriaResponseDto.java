package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.TipoOperacion;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Registro de auditoría devuelto por la API, con valores anterior y nuevo ya convertidos de JSON
 * a mapa.
 *
 * Registro de auditoria. Los valores se devuelven como objeto JSON (no como texto) para leerlos
 * facil
 */
public record AuditoriaResponseDto(
        Long id,
        TipoOperacion tipoOperacion,
        LocalDateTime fechaHora,
        String usuario,
        String entidad,
        Long entidadId,
        Map<String, Object> valoresAnteriores,
        Map<String, Object> valoresNuevos
) {
}
