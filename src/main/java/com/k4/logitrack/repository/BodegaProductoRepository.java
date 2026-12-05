package com.k4.logitrack.repository;

import com.k4.logitrack.dto.response.StockBodegaDto;
import com.k4.logitrack.dto.response.UnidadesPorPlataformaDto;
import com.k4.logitrack.model.BodegaProducto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Inventario: búsqueda con bloqueo pesimista para actualizar stock, stock bajo, stock por bodega,
 * unidades por plataforma y validaciones de borrado.
 */
@Repository
public interface BodegaProductoRepository extends JpaRepository<BodegaProducto, Long> {

    //Clave para los movimientos: ENTRADA suma (o crea la fila), SALIDA resta
    Optional<BodegaProducto> findByBodegaIdAndProductoId(Long bodegaId, Long productoId);

    //Misma busqueda pero bloqueando la fila hasta terminar la transaccion:
    //evita que dos salidas al mismo tiempo dejen el stock en negativo
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT bp FROM BodegaProducto bp WHERE bp.bodega.id = :bodegaId AND bp.producto.id = :productoId")
    Optional<BodegaProducto> buscarParaActualizar(@Param("bodegaId") Long bodegaId,
                                                  @Param("productoId") Long productoId);

    //Unidades ocupadas en una bodega (para validar la capacidad en ENTRADA y TRANSFERENCIA)
    @Query("SELECT COALESCE(SUM(bp.cantidad), 0) FROM BodegaProducto bp WHERE bp.bodega.id = :bodegaId")
    Long unidadesEnBodega(@Param("bodegaId") Long bodegaId);

    //Inventario de una bodega (el empleado solo ve la suya)
    List<BodegaProducto> findByBodegaId(Long bodegaId);

    //En que bodegas esta un producto y cuantas unidades hay en cada una
    List<BodegaProducto> findByProductoId(Long productoId);

    //No se elimina una bodega o un producto que tenga unidades (las filas en 0 no cuentan)
    boolean existsByBodegaIdAndCantidadGreaterThan(Long bodegaId, Integer cantidad);

    boolean existsByProductoIdAndCantidadGreaterThan(Long productoId, Integer cantidad);

    //Limpia las filas en 0 antes de eliminar la bodega o el producto
    void deleteByBodegaId(Long bodegaId);

    void deleteByProductoId(Long productoId);

    //Consulta avanzada: productos con stock bajo (por defecto limite = 10)
    @Query("""
            SELECT bp FROM BodegaProducto bp
            WHERE bp.cantidad < :limite
            ORDER BY bp.cantidad ASC
            """)
    List<BodegaProducto> findStockBajo(@Param("limite") Integer limite);

    //Stock bajo filtrado por bodega
    @Query("""
            SELECT bp FROM BodegaProducto bp
            WHERE bp.bodega.id = :bodegaId AND bp.cantidad < :limite
            ORDER BY bp.cantidad ASC
            """)
    List<BodegaProducto> findStockBajoPorBodega(@Param("bodegaId") Long bodegaId,
                                                @Param("limite") Integer limite);

    //Reporte: stock por bodega, incluye las bodegas vacias (LEFT JOIN) y el valor en pesos (cantidad x precio)
    @Query("""
            SELECT new com.k4.logitrack.dto.response.StockBodegaDto(
                b.id, b.nombre, c.nombre, b.capacidad,
                COUNT(p.id),
                COALESCE(SUM(bp.cantidad), 0L),
                COALESCE(SUM(bp.cantidad * p.precio), 0))
            FROM Bodega b
            JOIN b.ciudad c
            LEFT JOIN BodegaProducto bp ON bp.bodega = b AND bp.cantidad > 0
            LEFT JOIN bp.producto p
            GROUP BY b.id, b.nombre, c.nombre, b.capacidad
            ORDER BY b.nombre
            """)
    List<StockBodegaDto> stockPorBodega();

    //Reporte: unidades por plataforma (PlayStation, Nintendo, Xbox...)
    @Query("""
            SELECT new com.k4.logitrack.dto.response.UnidadesPorPlataformaDto(p.plataforma, SUM(bp.cantidad))
            FROM BodegaProducto bp JOIN bp.producto p
            GROUP BY p.plataforma
            ORDER BY SUM(bp.cantidad) DESC
            """)
    List<UnidadesPorPlataformaDto> unidadesPorPlataforma();

    //Indicador: cuantas filas de inventario estan por debajo del limite
    long countByCantidadLessThan(Integer limite);
}
