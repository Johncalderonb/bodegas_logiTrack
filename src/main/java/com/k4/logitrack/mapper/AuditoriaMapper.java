package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.response.AuditoriaResponseDto;
import com.k4.logitrack.model.Auditoria;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

/**
 * Convierte Auditoria en AuditoriaResponseDto, leyendo los JSON anterior/nuevo con Jackson
 * (TypeReference a Map).
 *
 * Solo entityToDto: la auditoria la crea el sistema, nunca llega desde un request
 */
@Component
@RequiredArgsConstructor
public class AuditoriaMapper {
    private final ObjectMapper objectMapper;

    public AuditoriaResponseDto entityToDto(Auditoria a) {
        if (a == null) return null;
        return new AuditoriaResponseDto(
                a.getId(),
                a.getTipoOperacion(),
                a.getFechaHora(),
                a.getUsuario(),
                a.getEntidad(),
                a.getEntidadId(),
                aMapa(a.getValoresAnteriores()),
                aMapa(a.getValoresNuevos()));
    }

    //Jackson convierte el texto JSON guardado en la BD de vuelta a un Map
    private Map<String, Object> aMapa(String json) {
        if (json == null) return null;
        return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
    }
}
