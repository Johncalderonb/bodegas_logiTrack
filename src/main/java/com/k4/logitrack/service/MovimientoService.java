package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.MovimientoRequestDto;
import com.k4.logitrack.dto.response.MovimientoResponseDto;
import com.k4.logitrack.model.enums.TipoMovimiento;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrato de registro, consulta, edición de observación y anulación de movimientos.
 *
 * Contrato de la capa de negocio de Movimiento
 */
public interface MovimientoService {
    /** ENTRADA, SALIDA o TRANSFERENCIA: actualiza el inventario en la misma transaccion */
    MovimientoResponseDto registrar(MovimientoRequestDto dto);

    /** Devuelve un movimiento por id. */
    MovimientoResponseDto buscarId(Long id);

    /** Historial con filtros opcionales (tipo, bodega, rango de fechas) */
    List<MovimientoResponseDto> listar(TipoMovimiento tipo, Long bodegaId, LocalDate desde, LocalDate hasta);

    /** Solo se puede corregir la observacion; las cantidades no se editan (se anula y se registra de nuevo) */
    MovimientoResponseDto actualizarObservacion(Long id, String observacion);

    /** Anula el movimiento devolviendo el inventario a como estaba (solo ADMIN) */
    void anular(Long id);
}
