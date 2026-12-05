package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.ProductoRequestDto;
import com.k4.logitrack.dto.response.ProductoResponseDto;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.exception.ResourceNotFoundException;
import com.k4.logitrack.mapper.ProductoMapper;
import com.k4.logitrack.model.Categoria;
import com.k4.logitrack.model.Producto;
import com.k4.logitrack.model.enums.Plataforma;
import com.k4.logitrack.repository.BodegaProductoRepository;
import com.k4.logitrack.repository.CategoriaRepository;
import com.k4.logitrack.repository.MovimientoDetalleRepository;
import com.k4.logitrack.repository.ProductoRepository;
import com.k4.logitrack.service.ProductoService;
import com.k4.logitrack.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CRUD de productos con SKU único en mayúsculas. No borra productos con stock o movimientos.
 */
@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {
    private final UsuarioActual usuarioActual;
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final BodegaProductoRepository bodegaProductoRepository;
    private final MovimientoDetalleRepository movimientoDetalleRepository;
    private final ProductoMapper productoMapper;

    @Override
    @Transactional
    public ProductoResponseDto guardar(ProductoRequestDto dto) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        //El producto se crea una sola vez: el SKU no se repite
        String sku = dto.sku().trim().toUpperCase();
        if (productoRepository.existsBySku(sku))
            throw new BusinessException("Ya existe un producto con el SKU " + sku);
        Producto producto = productoMapper.dtoToEntity(dto, buscarCategoria(dto.categoriaId()));
        return productoMapper.entityToDto(productoRepository.save(producto));
    }

    @Override
    @Transactional
    public ProductoResponseDto actualizar(ProductoRequestDto dto, Long id) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        Producto producto = buscarEntidad(id);
        String sku = dto.sku().trim().toUpperCase();
        productoRepository.findBySku(sku)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new BusinessException("Ya existe un producto con el SKU " + sku);
                });
        productoMapper.updateEntityFromDto(dto, producto, buscarCategoria(dto.categoriaId()));
        return productoMapper.entityToDto(productoRepository.save(producto));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponseDto> listar(String nombre, Long categoriaId, Plataforma plataforma) {
        String filtroNombre = (nombre == null || nombre.isBlank()) ? null : nombre.trim();
        return productoRepository.filtrar(filtroNombre, categoriaId, plataforma).stream()
                .map(productoMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponseDto buscarId(Long id) {
        return productoMapper.entityToDto(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponseDto buscarSku(String sku) {
        Producto producto = productoRepository.findBySku(sku.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Producto con SKU " + sku + " no encontrado"));
        return productoMapper.entityToDto(producto);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        Producto producto = buscarEntidad(id);
        if (bodegaProductoRepository.existsByProductoIdAndCantidadGreaterThan(id, 0))
            throw new BusinessException("No se puede eliminar: el producto tiene inventario en bodegas");
        if (movimientoDetalleRepository.existsByProductoId(id))
            throw new BusinessException("No se puede eliminar: el producto tiene historial de movimientos");
        bodegaProductoRepository.deleteByProductoId(id);
        productoRepository.delete(producto);
    }

    //Metodos de apoyo: buscan o lanzan 404
    private Producto buscarEntidad(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", id));
    }
}
