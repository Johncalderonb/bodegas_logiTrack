package com.k4.logitrack.repository;

import com.k4.logitrack.dto.response.MovimientosPorMesDto;
import com.k4.logitrack.model.Movimiento;
import com.k4.logitrack.model.enums.TipoMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Movimientos filtrados por tipo, bodega y fechas, y conteo por mes para el dashboard.
 */
@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    //Consulta avanzada: movimientos entre dos fechas
    List<Movimiento> findByFechaBetweenOrderByFechaDesc(LocalDateTime inicio, LocalDateTime fin);

    List<Movimiento> findByTipo(TipoMovimiento tipo);

    List<Movimiento> findByUsuarioId(Long usuarioId);

    //No se elimina una bodega que ya tenga historial de movimientos
    boolean existsByBodegaOrigenIdOrBodegaDestinoId(Long bodegaOrigenId, Long bodegaDestinoId);

    //Movimientos donde participa una bodega (como origen o como destino)
    @Query("""
            SELECT m FROM Movimiento m
            WHERE m.bodegaOrigen.id = :bodegaId OR m.bodegaDestino.id = :bodegaId
            ORDER BY m.fecha DESC
            """)
    List<Movimiento> findByBodega(@Param("bodegaId") Long bodegaId);

    //Movimientos de una bodega entre fechas (vista del empleado)
    @Query("""
            SELECT m FROM Movimiento m
            WHERE (m.bodegaOrigen.id = :bodegaId OR m.bodegaDestino.id = :bodegaId)
              AND m.fecha BETWEEN :inicio AND :fin
            ORDER BY m.fecha DESC
            """)
    List<Movimiento> findByBodegaAndFechas(@Param("bodegaId") Long bodegaId,
                                           @Param("inicio") LocalDateTime inicio,
                                           @Param("fin") LocalDateTime fin);

    //Dashboard: cantidad de movimientos por mes y tipo dentro de un rango
    @Query("""
            SELECT new com.k4.logitrack.dto.response.MovimientosPorMesDto(
                YEAR(m.fecha), MONTH(m.fecha), m.tipo, COUNT(m.id))
            FROM Movimiento m
            WHERE m.fecha BETWEEN :inicio AND :fin
            GROUP BY YEAR(m.fecha), MONTH(m.fecha), m.tipo
            ORDER BY YEAR(m.fecha), MONTH(m.fecha)
            """)
    List<MovimientosPorMesDto> movimientosPorMes(@Param("inicio") LocalDateTime inicio,
                                                 @Param("fin") LocalDateTime fin);

    //Filtro combinado del historial: los parametros null se ignoran
    @Query("""
            SELECT m FROM Movimiento m
            WHERE (:tipo IS NULL OR m.tipo = :tipo)
              AND (:bodegaId IS NULL OR m.bodegaOrigen.id = :bodegaId OR m.bodegaDestino.id = :bodegaId)
              AND (:inicio IS NULL OR m.fecha >= :inicio)
              AND (:fin IS NULL OR m.fecha <= :fin)
            ORDER BY m.fecha DESC
            """)
    List<Movimiento> filtrar(@Param("tipo") TipoMovimiento tipo,
                             @Param("bodegaId") Long bodegaId,
                             @Param("inicio") LocalDateTime inicio,
                             @Param("fin") LocalDateTime fin);

    long countByFechaBetween(LocalDateTime inicio, LocalDateTime fin);
}
