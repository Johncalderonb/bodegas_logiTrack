package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.ProductoRequestDto;
import com.k4.logitrack.dto.response.ProductoResponseDto;
import com.k4.logitrack.model.enums.Plataforma;

import java.util.List;

/**
 * Contrato del CRUD de productos.
 *
 * Contrato de la capa de negocio de Producto
 */
public interface ProductoService {
    /** Crea el registro (solo ADMIN). */
    ProductoResponseDto guardar(ProductoRequestDto dto);
    /** Actualiza el registro indicado (solo ADMIN). */
    ProductoResponseDto actualizar(ProductoRequestDto dto, Long id);
    /** Devuelve el registro por id o lanza ResourceNotFoundException. */
    ProductoResponseDto buscarId(Long id);
    /** Busca un producto por su SKU. */
    ProductoResponseDto buscarSku(String sku);
    /** Elimina el registro si no tiene datos relacionados (solo ADMIN). */
    void eliminar(Long id);

    /** Catalogo con filtros opcionales (nombre, categoria, plataforma) */
    List<ProductoResponseDto> listar(String nombre, Long categoriaId, Plataforma plataforma);
}
