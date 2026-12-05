package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.response.AuditoriaResponseDto;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.exception.ResourceNotFoundException;
import com.k4.logitrack.mapper.AuditoriaMapper;
import com.k4.logitrack.model.enums.TipoOperacion;
import com.k4.logitrack.repository.AuditoriaRepository;
import com.k4.logitrack.service.AuditoriaService;
import com.k4.logitrack.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Consulta la auditoría exigiendo rol ADMIN y normaliza el nombre de la entidad (por ejemplo
 * 'inventario' → BodegaProducto).
 */
@Service
@RequiredArgsConstructor
public class AuditoriaServiceImpl implements AuditoriaService {
    private final AuditoriaRepository auditoriaRepository;
    private final AuditoriaMapper auditoriaMapper;
    private final UsuarioActual usuarioActual;

    @Override
    @Transactional(readOnly = true)
    public List<AuditoriaResponseDto> filtrar(String usuario, String entidad, TipoOperacion tipo,
                                              LocalDate desde, LocalDate hasta) {
        usuarioActual.exigirAdmin(); //La auditoria solo la consulta el ADMIN
        if (desde != null && hasta != null && desde.isAfter(hasta))
            throw new BusinessException("La fecha 'desde' no puede ser posterior a 'hasta'");
        LocalDateTime inicio = desde == null ? null : desde.atStartOfDay();
        LocalDateTime fin = hasta == null ? null : hasta.atTime(LocalTime.MAX);
        return auditoriaRepository.filtrar(vacioANull(usuario), normalizarEntidad(entidad), tipo, inicio, fin)
                .stream().map(auditoriaMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AuditoriaResponseDto buscarId(Long id) {
        usuarioActual.exigirAdmin(); //La auditoria solo la consulta el ADMIN
        return auditoriaMapper.entityToDto(auditoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Auditoria", id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditoriaResponseDto> historial(String entidad, Long entidadId) {
        usuarioActual.exigirAdmin(); //La auditoria solo la consulta el ADMIN
        return auditoriaRepository.findByEntidadAndEntidadIdOrderByFechaHoraDesc(normalizarEntidad(entidad), entidadId)
                .stream().map(auditoriaMapper::entityToDto).toList();
    }

    private String vacioANull(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }

    //Acepta "bodega", "BODEGA" o "Bodega": en la BD se guarda el nombre de la clase (Bodega, BodegaProducto...)
    private String normalizarEntidad(String entidad) {
        String e = vacioANull(entidad);
        if (e == null) return null;
        return switch (e.toLowerCase().replace("_", "")) {
            case "bodegaproducto", "inventario" -> "BodegaProducto";
            case "movimientodetalle" -> "MovimientoDetalle";
            default -> Character.toUpperCase(e.charAt(0)) + e.substring(1).toLowerCase();
        };
    }
}
