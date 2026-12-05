package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.response.BodegaProductoResponseDto;
import com.k4.logitrack.exception.AccesoDenegadoException;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.exception.ResourceNotFoundException;
import com.k4.logitrack.mapper.BodegaProductoMapper;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.BodegaProducto;
import com.k4.logitrack.model.Producto;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.repository.BodegaProductoRepository;
import com.k4.logitrack.repository.BodegaRepository;
import com.k4.logitrack.repository.ProductoRepository;
import com.k4.logitrack.security.UsuarioActual;
import com.k4.logitrack.service.InventarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Consulta de stock (el empleado solo ve su bodega). sumar/restar se ejecutan dentro de la
 * transacción del movimiento (Propagation.MANDATORY) y restar valida stock suficiente.
 */
@Service
@RequiredArgsConstructor
public class InventarioServiceImpl implements InventarioService {
    private final BodegaProductoRepository bodegaProductoRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final BodegaProductoMapper bodegaProductoMapper;
    private final UsuarioActual usuarioActual;

    @Override
    @Transactional(readOnly = true)
    public List<BodegaProductoResponseDto> inventarioPorBodega(Long bodegaId) {
        if (!bodegaRepository.existsById(bodegaId)) throw new ResourceNotFoundException("Bodega", bodegaId);
        validarAccesoBodega(bodegaId);
        return bodegaProductoRepository.findByBodegaId(bodegaId).stream()
                .map(bodegaProductoMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BodegaProductoResponseDto> inventarioPorProducto(Long productoId) {
        if (!productoRepository.existsById(productoId)) throw new ResourceNotFoundException("Producto", productoId);
        return bodegaProductoRepository.findByProductoId(productoId).stream()
                .map(bodegaProductoMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BodegaProductoResponseDto> stockBajo(Integer limite, Long bodegaId) {
        int tope = (limite == null || limite <= 0) ? BodegaProductoMapper.LIMITE_STOCK_BAJO : limite;
        //El EMPLEADO solo ve su bodega aunque no envie el filtro
        Usuario usuario = usuarioActual.obtener();
        if (!usuarioActual.esAdmin(usuario)) bodegaId = bodegaDelEmpleado(usuario);
        List<BodegaProducto> lista = (bodegaId == null)
                ? bodegaProductoRepository.findStockBajo(tope)
                : bodegaProductoRepository.findStockBajoPorBodega(bodegaId, tope);
        return lista.stream().map(bodegaProductoMapper::entityToDto).toList();
    }

    //ENTRADA y destino de TRANSFERENCIA: suma, y si el producto no estaba en la bodega crea la fila
    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void sumar(Bodega bodega, Producto producto, int cantidad) {
        BodegaProducto bp = bodegaProductoRepository.buscarParaActualizar(bodega.getId(), producto.getId())
                .orElseGet(() -> {
                    BodegaProducto nuevo = new BodegaProducto();
                    nuevo.setBodega(bodega);
                    nuevo.setProducto(producto);
                    nuevo.setCantidad(0);
                    return nuevo;
                });
        bp.setCantidad(bp.getCantidad() + cantidad);
        bodegaProductoRepository.save(bp);
    }

    //SALIDA y origen de TRANSFERENCIA: resta validando que haya stock suficiente.
    //Si queda en 0 la fila se conserva para no perder la relacion historica bodega-producto
    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void restar(Bodega bodega, Producto producto, int cantidad) {
        BodegaProducto bp = bodegaProductoRepository.buscarParaActualizar(bodega.getId(), producto.getId())
                .orElseThrow(() -> new BusinessException("La bodega " + bodega.getNombre()
                        + " no tiene el producto " + producto.getSku()));
        if (bp.getCantidad() < cantidad)
            throw new BusinessException("Stock insuficiente de " + producto.getSku() + " en " + bodega.getNombre()
                    + ": disponible " + bp.getCantidad() + ", solicitado " + cantidad);
        bp.setCantidad(bp.getCantidad() - cantidad);
        bodegaProductoRepository.save(bp);
    }

    //El EMPLEADO solo puede consultar el inventario de su propia bodega
    private void validarAccesoBodega(Long bodegaId) {
        Usuario usuario = usuarioActual.obtener();
        if (!usuarioActual.esAdmin(usuario) && !bodegaId.equals(bodegaDelEmpleado(usuario)))
            throw new AccesoDenegadoException("Solo puede consultar el inventario de su bodega");
    }

    private Long bodegaDelEmpleado(Usuario usuario) {
        if (usuario.getBodega() == null)
            throw new BusinessException("El empleado no tiene una bodega asignada");
        return usuario.getBodega().getId();
    }
}
