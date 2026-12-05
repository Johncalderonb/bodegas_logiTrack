package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.CiudadRequestDto;
import com.k4.logitrack.dto.response.CiudadResponseDto;

import java.util.List;

//Contrato de la capa de negocio de Ciudad
public interface CiudadService {
    CiudadResponseDto guardar(CiudadRequestDto dto);
    CiudadResponseDto actualizar(CiudadRequestDto dto, Long id);
    List<CiudadResponseDto> listar();
    CiudadResponseDto buscarId(Long id);
    void eliminar(Long id);

    //Filtro por sede: ciudades de un departamento
    List<CiudadResponseDto> listarPorDepartamento(Long departamentoId);
}
