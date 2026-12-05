package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.DepartamentoRequestDto;
import com.k4.logitrack.dto.response.DepartamentoResponseDto;

import java.util.List;

//Contrato de la capa de negocio de Departamento
public interface DepartamentoService {
    DepartamentoResponseDto guardar(DepartamentoRequestDto dto);
    DepartamentoResponseDto actualizar(DepartamentoRequestDto dto, Long id);
    List<DepartamentoResponseDto> listar();
    DepartamentoResponseDto buscarId(Long id);
    void eliminar(Long id);
}
