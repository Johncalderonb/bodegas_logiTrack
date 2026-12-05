package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.BodegaRequestDto;
import com.k4.logitrack.dto.response.BodegaResponseDto;

import java.util.List;

/**
 * Contrato del CRUD de bodegas.
 *
 * Contrato de la capa de negocio de Bodega
 */
public interface BodegaService {
    /** Crea el registro (solo ADMIN). */
    BodegaResponseDto guardar(BodegaRequestDto dto);
    /** Actualiza el registro indicado (solo ADMIN). */
    BodegaResponseDto actualizar(BodegaRequestDto dto, Long id);
    /** Devuelve el registro por id o lanza ResourceNotFoundException. */
    BodegaResponseDto buscarId(Long id);
    /** Elimina el registro si no tiene datos relacionados (solo ADMIN). */
    void eliminar(Long id);

    /** Filtro por sede: si llega ciudadId filtra por ciudad, si llega departamentoId por departamento, si no, todas */
    List<BodegaResponseDto> listar(Long ciudadId, Long departamentoId);
}
