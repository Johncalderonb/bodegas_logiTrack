package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.DepartamentoRequestDto;
import com.k4.logitrack.dto.response.DepartamentoResponseDto;
import com.k4.logitrack.model.Departamento;
import org.springframework.stereotype.Component;

/**
 * Convierte entre DepartamentoRequestDto, Departamento y DepartamentoResponseDto.
 */
@Component
public class DepartamentoMapper {

    public Departamento dtoToEntity(DepartamentoRequestDto dto) {
        if (dto == null) return null;
        Departamento departamento = new Departamento();
        departamento.setNombre(dto.nombre().trim());
        return departamento;
    }

    public DepartamentoResponseDto entityToDto(Departamento departamento) {
        if (departamento == null) return null;
        return new DepartamentoResponseDto(departamento.getId(), departamento.getNombre());
    }

    public void updateEntityFromDto(DepartamentoRequestDto dto, Departamento departamento) {
        if (dto == null || departamento == null) return;
        departamento.setNombre(dto.nombre().trim());
    }
}
