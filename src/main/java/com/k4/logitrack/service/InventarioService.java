package com.k4.logitrack.service;

import com.k4.logitrack.dto.response.BodegaProductoResponseDto;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.Producto;

import java.util.List;

//Servicio de Inventario: consultar y mover el stock por bodega y producto (tabla BodegaProducto)
public interface InventarioService {

    //Consultas
    List<BodegaProductoResponseDto> inventarioPorBodega(Long bodegaId);
    List<BodegaProductoResponseDto> inventarioPorProducto(Long productoId);
    List<BodegaProductoResponseDto> stockBajo(Integer limite, Long bodegaId);

    //Operaciones que usa MovimientoService (siempre dentro de su transaccion)
    void sumar(Bodega bodega, Producto producto, int cantidad);
    void restar(Bodega bodega, Producto producto, int cantidad);
}
