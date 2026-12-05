package com.k4.logitrack.service;

import com.k4.logitrack.dto.response.AuditoriaResponseDto;
import com.k4.logitrack.model.enums.TipoOperacion;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrato de consulta de la auditoría (solo ADMIN).
 *
 * Contrato de consultas de auditoria (solo lectura: los registros los crea el AuditoriaListener)
 */
public interface AuditoriaService {
    //Filtros opcionales: usuario (correo), entidad, tipo de operacion y rango de fechas
    List<AuditoriaResponseDto> filtrar(String usuario, String entidad, TipoOperacion tipo,
                                       LocalDate desde, LocalDate hasta);

    /** Devuelve un registro de auditoría por id. */
    AuditoriaResponseDto buscarId(Long id);

    /** Historial completo de un registro: ej. todos los cambios de la Bodega 3 */
    List<AuditoriaResponseDto> historial(String entidad, Long entidadId);
}
