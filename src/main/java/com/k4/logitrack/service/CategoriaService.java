package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.CategoriaRequestDto;
import com.k4.logitrack.dto.response.CategoriaResponseDto;

import java.util.List;

/**
 * Contrato del CRUD de categorías.
 *
 * Contrato de la capa de negocio de Categoria
 */
public interface CategoriaService {
    /** Crea el registro (solo ADMIN). */
    CategoriaResponseDto guardar(CategoriaRequestDto dto);
    /** Actualiza el registro indicado (solo ADMIN). */
    CategoriaResponseDto actualizar(CategoriaRequestDto dto, Long id);
    /** Lista todos los registros. */
    List<CategoriaResponseDto> listar();
    /** Devuelve el registro por id o lanza ResourceNotFoundException. */
    CategoriaResponseDto buscarId(Long id);
    /** Elimina el registro si no tiene datos relacionados (solo ADMIN). */
    void eliminar(Long id);
}
