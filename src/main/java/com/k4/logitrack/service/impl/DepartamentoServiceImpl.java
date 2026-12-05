package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.DepartamentoRequestDto;
import com.k4.logitrack.dto.response.DepartamentoResponseDto;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.exception.ResourceNotFoundException;
import com.k4.logitrack.mapper.DepartamentoMapper;
import com.k4.logitrack.model.Departamento;
import com.k4.logitrack.repository.CiudadRepository;
import com.k4.logitrack.repository.DepartamentoRepository;
import com.k4.logitrack.service.DepartamentoService;
import com.k4.logitrack.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CRUD de departamentos. No borra un departamento con ciudades.
 */
@Service
@RequiredArgsConstructor
public class DepartamentoServiceImpl implements DepartamentoService {
    private final UsuarioActual usuarioActual;
    private final DepartamentoRepository departamentoRepository;
    private final CiudadRepository ciudadRepository;
    private final DepartamentoMapper departamentoMapper;

    @Override
    @Transactional
    public DepartamentoResponseDto guardar(DepartamentoRequestDto dto) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        if (departamentoRepository.existsByNombreIgnoreCase(dto.nombre().trim()))
            throw new BusinessException("Ya existe el departamento " + dto.nombre());
        Departamento departamento = departamentoRepository.save(departamentoMapper.dtoToEntity(dto));
        return departamentoMapper.entityToDto(departamento);
    }

    @Override
    @Transactional
    public DepartamentoResponseDto actualizar(DepartamentoRequestDto dto, Long id) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        Departamento departamento = buscarEntidad(id);
        //Solo es repetido si el nombre lo tiene OTRO departamento
        departamentoRepository.findByNombreIgnoreCase(dto.nombre().trim())
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new BusinessException("Ya existe el departamento " + dto.nombre());
                });
        departamentoMapper.updateEntityFromDto(dto, departamento);
        return departamentoMapper.entityToDto(departamentoRepository.save(departamento));
    }

    @Override
    public List<DepartamentoResponseDto> listar() {
        return departamentoRepository.findAll().stream().map(departamentoMapper::entityToDto).toList();
    }

    @Override
    public DepartamentoResponseDto buscarId(Long id) {
        return departamentoMapper.entityToDto(buscarEntidad(id));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        Departamento departamento = buscarEntidad(id);
        if (ciudadRepository.existsByDepartamentoId(id))
            throw new BusinessException("No se puede eliminar: el departamento tiene ciudades registradas");
        departamentoRepository.delete(departamento);
    }

    //Metodo de apoyo: busca o lanza 404
    private Departamento buscarEntidad(Long id) {
        return departamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Departamento", id));
    }
}
