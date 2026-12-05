package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.response.*;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.mapper.BodegaProductoMapper;
import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.repository.*;
import com.k4.logitrack.security.UsuarioActual;
import com.k4.logitrack.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Arma el dashboard (por defecto el mes actual): totales, stock por bodega, top de productos,
 * movimientos por mes y unidades por plataforma.
 */
@Service
@RequiredArgsConstructor
public class ReporteServiceImpl implements ReporteService {
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final BodegaProductoRepository bodegaProductoRepository;
    private final MovimientoRepository movimientoRepository;
    private final MovimientoDetalleRepository movimientoDetalleRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioActual usuarioActual;

    @Override
    @Transactional(readOnly = true)
    public ReporteResumenDto resumen(LocalDate desde, LocalDate hasta) {
        usuarioActual.exigirAdmin(); //El dashboard es del administrador
        //Sin fechas: mes actual (el filtro por mes del dashboard envia el primer y ultimo dia)
        LocalDate inicio = desde != null ? desde : LocalDate.now().withDayOfMonth(1);
        LocalDate fin = hasta != null ? hasta : inicio.withDayOfMonth(inicio.lengthOfMonth());
        validarRango(inicio, fin);

        List<StockBodegaDto> stock = bodegaProductoRepository.stockPorBodega();
        long totalUnidades = stock.stream().mapToLong(StockBodegaDto::totalUnidades).sum();
        BigDecimal valor = stock.stream().map(StockBodegaDto::valorInventario).reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ReporteResumenDto(
                inicio, fin,
                bodegaRepository.count(),
                productoRepository.count(),
                totalUnidades,
                valor,
                bodegaProductoRepository.countByCantidadLessThan(BodegaProductoMapper.LIMITE_STOCK_BAJO),
                movimientoRepository.countByFechaBetween(inicio.atStartOfDay(), fin.atTime(LocalTime.MAX)),
                usuarioRepository.countByEstado(EstadoUsuario.PENDIENTE),
                stock,
                productosMasMovidos(5, inicio, fin),
                //Tendencia: los ultimos 6 meses hasta la fecha final
                movimientosPorMes(fin.minusMonths(5).withDayOfMonth(1), fin),
                bodegaProductoRepository.unidadesPorPlataforma());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockBodegaDto> stockPorBodega() {
        usuarioActual.exigirAdmin();
        return bodegaProductoRepository.stockPorBodega();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoMasMovidoDto> productosMasMovidos(int top, LocalDate desde, LocalDate hasta) {
        usuarioActual.exigirAdmin();
        if (top < 1 || top > 50) throw new BusinessException("El top debe estar entre 1 y 50");
        PageRequest limite = PageRequest.of(0, top);
        if (desde == null && hasta == null) return movimientoDetalleRepository.productosMasMovidos(limite);
        LocalDate inicio = desde != null ? desde : LocalDate.of(2000, 1, 1);
        LocalDate fin = hasta != null ? hasta : LocalDate.now();
        validarRango(inicio, fin);
        return movimientoDetalleRepository.productosMasMovidosEntre(inicio.atStartOfDay(), fin.atTime(LocalTime.MAX), limite);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientosPorMesDto> movimientosPorMes(LocalDate desde, LocalDate hasta) {
        usuarioActual.exigirAdmin();
        LocalDate fin = hasta != null ? hasta : LocalDate.now();
        LocalDate inicio = desde != null ? desde : fin.minusMonths(11).withDayOfMonth(1);
        validarRango(inicio, fin);
        LocalDateTime i = inicio.atStartOfDay();
        LocalDateTime f = fin.atTime(LocalTime.MAX);
        return movimientoRepository.movimientosPorMes(i, f);
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) throw new BusinessException("La fecha 'desde' no puede ser posterior a 'hasta'");
    }
}
