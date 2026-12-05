package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.CiudadRequestDto;
import com.k4.logitrack.dto.response.CiudadResponseDto;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.exception.ResourceNotFoundException;
import com.k4.logitrack.mapper.CiudadMapper;
import com.k4.logitrack.model.Ciudad;
import com.k4.logitrack.model.Departamento;
import com.k4.logitrack.repository.BodegaRepository;
import com.k4.logitrack.repository.CiudadRepository;
import com.k4.logitrack.repository.DepartamentoRepository;
import com.k4.logitrack.service.CiudadService;
import com.k4.logitrack.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CRUD de ciudades. Evita nombres repetidos dentro del mismo departamento y no borra ciudades con
 * bodegas.
 */
@Service
@RequiredArgsConstructor
public class CiudadServiceImpl implements CiudadService {
    private final UsuarioActual usuarioActual;
    private final CiudadRepository ciudadRepository;
    private final DepartamentoRepository departamentoRepository;
    private final BodegaRepository bodegaRepository;
    private final CiudadMapper ciudadMapper;

    @Override
    @Transactional
    public CiudadResponseDto guardar(CiudadRequestDto dto) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        Departamento departamento = buscarDepartamento(dto.departamentoId());
        //La misma ciudad no se repite dentro del mismo departamento
        if (ciudadRepository.existsByNombreIgnoreCaseAndDepartamentoId(dto.nombre().trim(), dto.departamentoId()))
            throw new BusinessException("La ciudad " + dto.nombre() + " ya existe en " + departamento.getNombre());
        Ciudad ciudad = ciudadRepository.save(ciudadMapper.dtoToEntity(dto, departamento));
        return ciudadMapper.entityToDto(ciudad);
    }

    @Override
    @Transactional
    public CiudadResponseDto actualizar(CiudadRequestDto dto, Long id) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        Ciudad ciudad = buscarEntidad(id);
        Departamento departamento = buscarDepartamento(dto.departamentoId());
        boolean cambioNombreODepartamento = !ciudad.getNombre().equalsIgnoreCase(dto.nombre().trim())
                || !ciudad.getDepartamento().getId().equals(dto.departamentoId());
        if (cambioNombreODepartamento
                && ciudadRepository.existsByNombreIgnoreCaseAndDepartamentoId(dto.nombre().trim(), dto.departamentoId()))
            throw new BusinessException("La ciudad " + dto.nombre() + " ya existe en " + departamento.getNombre());
        ciudadMapper.updateEntityFromDto(dto, ciudad, departamento);
        return ciudadMapper.entityToDto(ciudadRepository.save(ciudad));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CiudadResponseDto> listar() {
        return ciudadRepository.findAll().stream().map(ciudadMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CiudadResponseDto buscarId(Long id) {
        return ciudadMapper.entityToDto(buscarEntidad(id));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        usuarioActual.exigirAdmin(); //Solo el ADMIN modifica el catalogo
        Ciudad ciudad = buscarEntidad(id);
        if (bodegaRepository.existsByCiudadId(id))
            throw new BusinessException("No se puede eliminar: la ciudad tiene bodegas registradas");
        ciudadRepository.delete(ciudad);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CiudadResponseDto> listarPorDepartamento(Long departamentoId) {
        buscarDepartamento(departamentoId); //404 si el departamento no existe
        return ciudadRepository.findByDepartamentoId(departamentoId).stream()
                .map(ciudadMapper::entityToDto).toList();
    }

    //Metodos de apoyo: buscan o lanzan 404
    private Ciudad buscarEntidad(Long id) {
        return ciudadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ciudad", id));
    }

    private Departamento buscarDepartamento(Long id) {
        return departamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Departamento", id));
    }
}
