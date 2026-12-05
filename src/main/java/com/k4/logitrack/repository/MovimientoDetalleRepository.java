package com.k4.logitrack.repository;

import com.k4.logitrack.dto.response.ProductoMasMovidoDto;
import com.k4.logitrack.model.MovimientoDetalle;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Ranking de productos más movidos (paginado para el top N).
 */
@Repository
public interface MovimientoDetalleRepository extends JpaRepository<MovimientoDetalle, Long> {

    //Historial de un producto (todas las entradas, salidas y transferencias)
    List<MovimientoDetalle> findByProductoIdOrderByMovimientoFechaDesc(Long productoId);

    //No se elimina un producto que ya tenga historial de movimientos
    boolean existsByProductoId(Long productoId);

    //Reporte: productos mas movidos (Pageable limita el top, ej. PageRequest.of(0, 5))
    @Query("""
            SELECT new com.k4.logitrack.dto.response.ProductoMasMovidoDto(
                p.id, p.sku, p.nombre, SUM(d.cantidad))
            FROM MovimientoDetalle d JOIN d.producto p
            GROUP BY p.id, p.sku, p.nombre
            ORDER BY SUM(d.cantidad) DESC
            """)
    List<ProductoMasMovidoDto> productosMasMovidos(Pageable pageable);

    //Mismo reporte filtrado por rango de fechas (filtro por mes del dashboard)
    @Query("""
            SELECT new com.k4.logitrack.dto.response.ProductoMasMovidoDto(
                p.id, p.sku, p.nombre, SUM(d.cantidad))
            FROM MovimientoDetalle d JOIN d.producto p
            WHERE d.movimiento.fecha BETWEEN :inicio AND :fin
            GROUP BY p.id, p.sku, p.nombre
            ORDER BY SUM(d.cantidad) DESC
            """)
    List<ProductoMasMovidoDto> productosMasMovidosEntre(@Param("inicio") LocalDateTime inicio,
                                                        @Param("fin") LocalDateTime fin,
                                                        Pageable pageable);
}
