package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.MovimientoRequestDto;
import com.k4.logitrack.dto.response.MovimientoDetalleResponseDto;
import com.k4.logitrack.dto.response.MovimientoResponseDto;
import com.k4.logitrack.model.*;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Convierte Movimiento y sus detalles en MovimientoResponseDto.
 */
@Component
public class MovimientoMapper {

    //Las bodegas y el usuario ya vienen buscados desde el service; los detalles se agregan alla
    public Movimiento dtoToEntity(MovimientoRequestDto dto, Usuario usuario, Bodega origen, Bodega destino) {
        if (dto == null) return null;
        Movimiento movimiento = new Movimiento();
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setTipo(dto.tipo());
        movimiento.setUsuario(usuario);
        movimiento.setBodegaOrigen(origen);
        movimiento.setBodegaDestino(destino);
        movimiento.setObservacion(dto.observacion());
        return movimiento;
    }

    public MovimientoDetalle detalleToEntity(Movimiento movimiento, Producto producto, Integer cantidad) {
        MovimientoDetalle detalle = new MovimientoDetalle();
        detalle.setMovimiento(movimiento);
        detalle.setProducto(producto);
        detalle.setCantidad(cantidad);
        return detalle;
    }

    public MovimientoResponseDto entityToDto(Movimiento m) {
        if (m == null) return null;
        List<MovimientoDetalleResponseDto> detalles = m.getDetalles().stream()
                .map(d -> new MovimientoDetalleResponseDto(d.getId(),
                        d.getProducto().getId(), d.getProducto().getSku(), d.getProducto().getNombre(),
                        d.getCantidad()))
                .toList();
        int totalUnidades = detalles.stream().mapToInt(MovimientoDetalleResponseDto::cantidad).sum();
        Bodega origen = m.getBodegaOrigen();
        Bodega destino = m.getBodegaDestino();
        return new MovimientoResponseDto(
                m.getId(),
                m.getFecha(),
                m.getTipo(),
                m.getUsuario().getNombre() + " " + m.getUsuario().getApellido(),
                m.getUsuario().getCorreo(),
                origen != null ? origen.getId() : null,
                origen != null ? origen.getNombre() : null,
                destino != null ? destino.getId() : null,
                destino != null ? destino.getNombre() : null,
                m.getObservacion(),
                totalUnidades,
                detalles);
    }
}
