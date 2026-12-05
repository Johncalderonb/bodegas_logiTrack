package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.ProductoRequestDto;
import com.k4.logitrack.dto.response.ProductoResponseDto;
import com.k4.logitrack.model.enums.Plataforma;

import java.util.List;

//Contrato de la capa de negocio de Producto
public interface ProductoService {
    ProductoResponseDto guardar(ProductoRequestDto dto);
    ProductoResponseDto actualizar(ProductoRequestDto dto, Long id);
    ProductoResponseDto buscarId(Long id);
    ProductoResponseDto buscarSku(String sku);
    void eliminar(Long id);

    //Catalogo con filtros opcionales (nombre, categoria, plataforma)
    List<ProductoResponseDto> listar(String nombre, Long categoriaId, Plataforma plataforma);
}
