package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.response.BodegaProductoResponseDto;
import com.k4.logitrack.model.BodegaProducto;
import org.springframework.stereotype.Component;

/**
 * Convierte las filas de inventario (BodegaProducto) en BodegaProductoResponseDto.
 *
 * Convierte BodegaProducto (inventario) a su DTO. No hay request: el inventario solo cambia con
 * movimientos
 */
@Component
public class BodegaProductoMapper {

    //Menos de 10 unidades se considera stock bajo
    public static final int LIMITE_STOCK_BAJO = 10;

    public BodegaProductoResponseDto entityToDto(BodegaProducto bp) {
        if (bp == null) return null;
        return new BodegaProductoResponseDto(
                bp.getId(),
                bp.getBodega().getId(),
                bp.getBodega().getNombre(),
                bp.getProducto().getId(),
                bp.getProducto().getSku(),
                bp.getProducto().getNombre(),
                bp.getProducto().getPlataforma(),
                bp.getCantidad(),
                bp.getCantidad() < LIMITE_STOCK_BAJO);
    }
}
