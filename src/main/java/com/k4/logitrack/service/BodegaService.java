package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.BodegaRequestDto;
import com.k4.logitrack.dto.response.BodegaResponseDto;

import java.util.List;

//Contrato de la capa de negocio de Bodega
public interface BodegaService {
    BodegaResponseDto guardar(BodegaRequestDto dto);
    BodegaResponseDto actualizar(BodegaRequestDto dto, Long id);
    BodegaResponseDto buscarId(Long id);
    void eliminar(Long id);

    //Filtro por sede: si llega ciudadId filtra por ciudad, si llega departamentoId por departamento, si no, todas
    List<BodegaResponseDto> listar(Long ciudadId, Long departamentoId);
}
