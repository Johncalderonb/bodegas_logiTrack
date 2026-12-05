package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.CiudadRequestDto;
import com.k4.logitrack.dto.response.CiudadResponseDto;

import java.util.List;

/**
 * Contrato del CRUD de ciudades.
 *
 * Contrato de la capa de negocio de Ciudad
 */
public interface CiudadService {
    /** Crea el registro (solo ADMIN). */
    CiudadResponseDto guardar(CiudadRequestDto dto);
    /** Actualiza el registro indicado (solo ADMIN). */
    CiudadResponseDto actualizar(CiudadRequestDto dto, Long id);
    /** Lista todos los registros. */
    List<CiudadResponseDto> listar();
    /** Devuelve el registro por id o lanza ResourceNotFoundException. */
    CiudadResponseDto buscarId(Long id);
    /** Elimina el registro si no tiene datos relacionados (solo ADMIN). */
    void eliminar(Long id);

    /** Filtro por sede: ciudades de un departamento */
    List<CiudadResponseDto> listarPorDepartamento(Long departamentoId);
}
