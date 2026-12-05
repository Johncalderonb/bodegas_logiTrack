package com.k4.logitrack.service;

import com.k4.logitrack.dto.response.BodegaProductoResponseDto;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.Producto;

import java.util.List;

/**
 * Contrato de consulta del stock y de las operaciones internas sumar/restar que usan los
 * movimientos.
 *
 * Servicio de Inventario: consultar y mover el stock por bodega y producto (tabla BodegaProducto)
 */
public interface InventarioService {

    /** Consultas */
    List<BodegaProductoResponseDto> inventarioPorBodega(Long bodegaId);
    /** Cantidades de un producto en cada bodega. */
    List<BodegaProductoResponseDto> inventarioPorProducto(Long productoId);
    /** Filas con cantidad menor al límite, opcionalmente de una sola bodega. */
    List<BodegaProductoResponseDto> stockBajo(Integer limite, Long bodegaId);

    /** Operaciones que usa MovimientoService (siempre dentro de su transaccion) */
    void sumar(Bodega bodega, Producto producto, int cantidad);
    /** Resta unidades validando que haya stock suficiente. Debe ejecutarse dentro de una transacción. */
    void restar(Bodega bodega, Producto producto, int cantidad);
}
