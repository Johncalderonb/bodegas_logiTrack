package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.ProductoRequestDto;
import com.k4.logitrack.dto.response.ProductoResponseDto;
import com.k4.logitrack.model.Categoria;
import com.k4.logitrack.model.Producto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Convierte entre ProductoRequestDto, Producto y ProductoResponseDto (SKU en mayúsculas, stock 0
 * si no hay inventario).
 */
@Component
@RequiredArgsConstructor
public class ProductoMapper {
    private final CategoriaMapper categoriaMapper;

    //La categoria ya viene buscada desde el service
    public Producto dtoToEntity(ProductoRequestDto dto, Categoria categoria) {
        if (dto == null) return null;
        Producto producto = new Producto();
        llenar(dto, producto, categoria);
        return producto;
    }

    public ProductoResponseDto entityToDto(Producto producto) {
        if (producto == null) return null;
        return new ProductoResponseDto(
                producto.getId(),
                producto.getSku(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPlataforma(),
                producto.getPrecio(),
                categoriaMapper.entityToDto(producto.getCategoria()),
                //@Formula queda null justo despues de guardar un producto nuevo: en ese caso el stock es 0
                producto.getStock() != null ? producto.getStock() : 0);
    }

    public void updateEntityFromDto(ProductoRequestDto dto, Producto producto, Categoria categoria) {
        if (dto == null || producto == null) return;
        llenar(dto, producto, categoria);
    }

    //El SKU se guarda en mayusculas para que "ps5-slim" y "PS5-SLIM" sean el mismo producto
    private void llenar(ProductoRequestDto dto, Producto producto, Categoria categoria) {
        producto.setSku(dto.sku().trim().toUpperCase());
        producto.setNombre(dto.nombre().trim());
        producto.setDescripcion(dto.descripcion());
        producto.setPlataforma(dto.plataforma());
        producto.setPrecio(dto.precio());
        producto.setCategoria(categoria);
    }
}
