package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.DepartamentoRequestDto;
import com.k4.logitrack.dto.response.DepartamentoResponseDto;

import java.util.List;

/**
 * Contrato del CRUD de departamentos.
 *
 * Contrato de la capa de negocio de Departamento
 */
public interface DepartamentoService {
    /** Crea el registro (solo ADMIN). */
    DepartamentoResponseDto guardar(DepartamentoRequestDto dto);
    /** Actualiza el registro indicado (solo ADMIN). */
    DepartamentoResponseDto actualizar(DepartamentoRequestDto dto, Long id);
    /** Lista todos los registros. */
    List<DepartamentoResponseDto> listar();
    /** Devuelve el registro por id o lanza ResourceNotFoundException. */
    DepartamentoResponseDto buscarId(Long id);
    /** Elimina el registro si no tiene datos relacionados (solo ADMIN). */
    void eliminar(Long id);
}
