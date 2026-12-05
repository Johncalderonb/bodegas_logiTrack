package com.k4.logitrack.repository;

import com.k4.logitrack.model.Auditoria;
import com.k4.logitrack.model.enums.TipoOperacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Consultas de auditoría con filtros opcionales (usuario, entidad, tipo, fechas) e historial de
 * una entidad.
 */
@Repository
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    //Consulta avanzada: auditorias por usuario (correo)
    List<Auditoria> findByUsuarioOrderByFechaHoraDesc(String usuario);

    //Consulta avanzada: auditorias por tipo de operacion (INSERT, UPDATE, DELETE)
    List<Auditoria> findByTipoOperacionOrderByFechaHoraDesc(TipoOperacion tipoOperacion);

    //Por entidad: Bodega, Producto, Movimiento...
    List<Auditoria> findByEntidadOrderByFechaHoraDesc(String entidad);

    //Historial de cambios de un registro puntual
    List<Auditoria> findByEntidadAndEntidadIdOrderByFechaHoraDesc(String entidad, Long entidadId);

    //Filtro combinado: los parametros null se ignoran
    @Query("""
            SELECT a FROM Auditoria a
            WHERE (:usuario IS NULL OR a.usuario = :usuario)
              AND (:entidad IS NULL OR a.entidad = :entidad)
              AND (:tipo IS NULL OR a.tipoOperacion = :tipo)
              AND (:inicio IS NULL OR a.fechaHora >= :inicio)
              AND (:fin IS NULL OR a.fechaHora <= :fin)
            ORDER BY a.fechaHora DESC
            """)
    List<Auditoria> filtrar(@Param("usuario") String usuario,
                            @Param("entidad") String entidad,
                            @Param("tipo") TipoOperacion tipo,
                            @Param("inicio") LocalDateTime inicio,
                            @Param("fin") LocalDateTime fin);
}
