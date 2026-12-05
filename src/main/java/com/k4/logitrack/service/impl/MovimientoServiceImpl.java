package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.MovimientoDetalleRequestDto;
import com.k4.logitrack.dto.request.MovimientoRequestDto;
import com.k4.logitrack.dto.response.MovimientoResponseDto;
import com.k4.logitrack.exception.AccesoDenegadoException;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.exception.ResourceNotFoundException;
import com.k4.logitrack.mapper.MovimientoMapper;
import com.k4.logitrack.model.*;
import com.k4.logitrack.model.enums.TipoMovimiento;
import com.k4.logitrack.repository.BodegaProductoRepository;
import com.k4.logitrack.repository.BodegaRepository;
import com.k4.logitrack.repository.MovimientoRepository;
import com.k4.logitrack.repository.ProductoRepository;
import com.k4.logitrack.security.UsuarioActual;
import com.k4.logitrack.service.InventarioService;
import com.k4.logitrack.service.MovimientoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Registra movimientos todo-o-nada: valida bodegas según el tipo, productos repetidos, bodega del
 * empleado y capacidad, y actualiza bodega_producto. Anular revierte el stock (solo ADMIN).
 */
@Service
@RequiredArgsConstructor
public class MovimientoServiceImpl implements MovimientoService {
    private final MovimientoRepository movimientoRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final BodegaProductoRepository bodegaProductoRepository;
    private final InventarioService inventarioService;
    private final MovimientoMapper movimientoMapper;
    private final UsuarioActual usuarioActual;

    //@Transactional: si un producto falla (ej. stock insuficiente) se deshace TODO el movimiento
    @Override
    @Transactional
    public MovimientoResponseDto registrar(MovimientoRequestDto dto) {
        Usuario usuario = usuarioActual.obtener();
        validarBodegasSegunTipo(dto);
        validarProductosNoRepetidos(dto.detalles());

        Bodega origen = dto.bodegaOrigenId() == null ? null : buscarBodega(dto.bodegaOrigenId());
        Bodega destino = dto.bodegaDestinoId() == null ? null : buscarBodega(dto.bodegaDestinoId());
        validarBodegaDelEmpleado(usuario, dto.tipo(), origen, destino);

        //Capacidad: lo que entra no puede superar el espacio libre de la bodega destino
        if (destino != null) {
            int entrante = dto.detalles().stream().mapToInt(MovimientoDetalleRequestDto::cantidad).sum();
            long ocupado = bodegaProductoRepository.unidadesEnBodega(destino.getId());
            if (ocupado + entrante > destino.getCapacidad())
                throw new BusinessException("La bodega " + destino.getNombre() + " no tiene capacidad: ocupadas "
                        + ocupado + " de " + destino.getCapacidad() + ", intenta ingresar " + entrante);
        }

        Movimiento movimiento = movimientoMapper.dtoToEntity(dto, usuario, origen, destino);
        for (MovimientoDetalleRequestDto linea : dto.detalles()) {
            Producto producto = buscarProducto(linea.productoId());
            aplicar(dto.tipo(), origen, destino, producto, linea.cantidad());
            movimiento.getDetalles().add(movimientoMapper.detalleToEntity(movimiento, producto, linea.cantidad()));
        }
        return movimientoMapper.entityToDto(movimientoRepository.save(movimiento));
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoResponseDto buscarId(Long id) {
        Movimiento movimiento = buscarEntidad(id);
        Usuario usuario = usuarioActual.obtener();
        if (!usuarioActual.esAdmin(usuario) && !participaBodega(movimiento, usuario.getBodega()))
            throw new AccesoDenegadoException("Solo puede consultar movimientos de su bodega");
        return movimientoMapper.entityToDto(movimiento);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponseDto> listar(TipoMovimiento tipo, Long bodegaId, LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta))
            throw new BusinessException("La fecha 'desde' no puede ser posterior a 'hasta'");
        //El EMPLEADO siempre ve solo su bodega
        Usuario usuario = usuarioActual.obtener();
        if (!usuarioActual.esAdmin(usuario)) {
            if (usuario.getBodega() == null) throw new BusinessException("El empleado no tiene una bodega asignada");
            bodegaId = usuario.getBodega().getId();
        }
        LocalDateTime inicio = desde == null ? null : desde.atStartOfDay();
        LocalDateTime fin = hasta == null ? null : hasta.atTime(LocalTime.MAX);
        return movimientoRepository.filtrar(tipo, bodegaId, inicio, fin).stream()
                .map(movimientoMapper::entityToDto).toList();
    }

    @Override
    @Transactional
    public MovimientoResponseDto actualizarObservacion(Long id, String observacion) {
        Movimiento movimiento = buscarEntidad(id);
        movimiento.setObservacion(observacion);
        return movimientoMapper.entityToDto(movimientoRepository.save(movimiento));
    }

    //Anular = aplicar el movimiento al reves. Si la mercancia ya salio de la bodega, no se puede anular
    @Override
    @Transactional
    public void anular(Long id) {
        usuarioActual.exigirAdmin();
        Movimiento movimiento = buscarEntidad(id);
        for (MovimientoDetalle d : movimiento.getDetalles()) {
            switch (movimiento.getTipo()) {
                case ENTRADA -> inventarioService.restar(movimiento.getBodegaDestino(), d.getProducto(), d.getCantidad());
                case SALIDA -> inventarioService.sumar(movimiento.getBodegaOrigen(), d.getProducto(), d.getCantidad());
                case TRANSFERENCIA -> {
                    inventarioService.restar(movimiento.getBodegaDestino(), d.getProducto(), d.getCantidad());
                    inventarioService.sumar(movimiento.getBodegaOrigen(), d.getProducto(), d.getCantidad());
                }
            }
        }
        movimientoRepository.delete(movimiento);
    }

    //Regla principal del inventario
    private void aplicar(TipoMovimiento tipo, Bodega origen, Bodega destino, Producto producto, int cantidad) {
        switch (tipo) {
            case ENTRADA -> inventarioService.sumar(destino, producto, cantidad);
            case SALIDA -> inventarioService.restar(origen, producto, cantidad);
            case TRANSFERENCIA -> {
                inventarioService.restar(origen, producto, cantidad);
                inventarioService.sumar(destino, producto, cantidad);
            }
        }
    }

    //ENTRADA: solo destino | SALIDA: solo origen | TRANSFERENCIA: ambas y distintas
    private void validarBodegasSegunTipo(MovimientoRequestDto dto) {
        Long origen = dto.bodegaOrigenId();
        Long destino = dto.bodegaDestinoId();
        switch (dto.tipo()) {
            case ENTRADA -> {
                if (destino == null) throw new BusinessException("Una ENTRADA requiere bodegaDestinoId");
                if (origen != null) throw new BusinessException("Una ENTRADA no lleva bodegaOrigenId");
            }
            case SALIDA -> {
                if (origen == null) throw new BusinessException("Una SALIDA requiere bodegaOrigenId");
                if (destino != null) throw new BusinessException("Una SALIDA no lleva bodegaDestinoId");
            }
            case TRANSFERENCIA -> {
                if (origen == null || destino == null)
                    throw new BusinessException("Una TRANSFERENCIA requiere bodegaOrigenId y bodegaDestinoId");
                if (origen.equals(destino))
                    throw new BusinessException("La bodega de origen y destino deben ser diferentes");
            }
        }
    }

    //Un producto aparece una sola vez por movimiento (se suma la cantidad en una sola linea)
    private void validarProductosNoRepetidos(List<MovimientoDetalleRequestDto> detalles) {
        Set<Long> vistos = new HashSet<>();
        for (MovimientoDetalleRequestDto d : detalles) {
            if (!vistos.add(d.productoId()))
                throw new BusinessException("El producto " + d.productoId() + " esta repetido en el movimiento");
        }
    }

    //El EMPLEADO solo registra movimientos de su bodega: ENTRADA a su bodega, SALIDA o TRANSFERENCIA desde su bodega
    private void validarBodegaDelEmpleado(Usuario usuario, TipoMovimiento tipo, Bodega origen, Bodega destino) {
        if (usuarioActual.esAdmin(usuario)) return;
        Bodega suBodega = usuario.getBodega();
        if (suBodega == null) throw new BusinessException("El empleado no tiene una bodega asignada");
        Bodega propia = (tipo == TipoMovimiento.ENTRADA) ? destino : origen;
        if (!suBodega.getId().equals(propia.getId()))
            throw new AccesoDenegadoException("Solo puede registrar movimientos de su bodega: " + suBodega.getNombre());
    }

    private boolean participaBodega(Movimiento m, Bodega bodega) {
        if (bodega == null) return false;
        return (m.getBodegaOrigen() != null && m.getBodegaOrigen().getId().equals(bodega.getId()))
                || (m.getBodegaDestino() != null && m.getBodegaDestino().getId().equals(bodega.getId()));
    }

    //Metodos de apoyo: buscan o lanzan 404
    private Movimiento buscarEntidad(Long id) {
        return movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento", id));
    }

    private Bodega buscarBodega(Long id) {
        return bodegaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bodega", id));
    }

    private Producto buscarProducto(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));
    }
}
