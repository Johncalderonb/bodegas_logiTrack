package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.BodegaRequestDto;
import com.k4.logitrack.dto.response.BodegaResponseDto;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.exception.ResourceNotFoundException;
import com.k4.logitrack.mapper.BodegaMapper;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.Ciudad;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.repository.*;
import com.k4.logitrack.service.BodegaService;
import com.k4.logitrack.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CRUD de bodegas. Solo ADMIN escribe; no deja borrar una bodega con stock, movimientos o
 * empleados.
 */
@Service
@RequiredArgsConstructor
public class BodegaServiceImpl implements BodegaService {
    private final UsuarioActual usuarioActual;
    private final BodegaRepository bodegaRepository;
    private final CiudadRepository ciudadRepository;
    private final UsuarioRepository usuarioRepository;
    private final BodegaProductoRepository bodegaProductoRepository;
    private final MovimientoRepository movimientoRepository;
    private final BodegaMapper bodegaMapper;

    @Override
    @Transactional
    public BodegaResponseDto guardar(BodegaRequestDto dto) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        if (bodegaRepository.existsByNombreIgnoreCase(dto.nombre().trim()))
            throw new BusinessException("Ya existe una bodega con el nombre " + dto.nombre());
        Bodega bodega = bodegaMapper.dtoToEntity(dto, buscarCiudad(dto.ciudadId()), buscarEncargado(dto.encargadoId()));
        return bodegaMapper.entityToDto(bodegaRepository.save(bodega));
    }

    @Override
    @Transactional
    public BodegaResponseDto actualizar(BodegaRequestDto dto, Long id) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        Bodega bodega = buscarEntidad(id);
        bodegaRepository.findByNombreIgnoreCase(dto.nombre().trim())
                .filter(otra -> !otra.getId().equals(id))
                .ifPresent(otra -> {
                    throw new BusinessException("Ya existe una bodega con el nombre " + dto.nombre());
                });
        bodegaMapper.updateEntityFromDto(dto, bodega, buscarCiudad(dto.ciudadId()), buscarEncargado(dto.encargadoId()));
        return bodegaMapper.entityToDto(bodegaRepository.save(bodega));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BodegaResponseDto> listar(Long ciudadId, Long departamentoId) {
        List<Bodega> bodegas;
        if (ciudadId != null) bodegas = bodegaRepository.findByCiudadId(ciudadId);
        else if (departamentoId != null) bodegas = bodegaRepository.findByCiudadDepartamentoId(departamentoId);
        else bodegas = bodegaRepository.findAll();
        return bodegas.stream().map(bodegaMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BodegaResponseDto buscarId(Long id) {
        return bodegaMapper.entityToDto(buscarEntidad(id));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        Bodega bodega = buscarEntidad(id);
        //Reglas: no se pierde inventario, historial ni empleados asignados
        if (bodegaProductoRepository.existsByBodegaIdAndCantidadGreaterThan(id, 0))
            throw new BusinessException("No se puede eliminar: la bodega tiene inventario");
        if (movimientoRepository.existsByBodegaOrigenIdOrBodegaDestinoId(id, id))
            throw new BusinessException("No se puede eliminar: la bodega tiene historial de movimientos");
        if (usuarioRepository.existsByBodegaId(id))
            throw new BusinessException("No se puede eliminar: la bodega tiene empleados asignados");
        bodegaProductoRepository.deleteByBodegaId(id);
        bodegaRepository.delete(bodega);
    }

    //Metodos de apoyo: buscan o lanzan 404
    private Bodega buscarEntidad(Long id) {
        return bodegaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bodega", id));
    }

    private Ciudad buscarCiudad(Long id) {
        return ciudadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ciudad", id));
    }

    //El encargado es opcional
    private Usuario buscarEncargado(Long id) {
        if (id == null) return null;
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
    }
}
