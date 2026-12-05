package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.CiudadRequestDto;
import com.k4.logitrack.dto.response.CiudadResponseDto;
import com.k4.logitrack.model.Ciudad;
import com.k4.logitrack.model.Departamento;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Convierte entre CiudadRequestDto, Ciudad y CiudadResponseDto.
 */
@Component
@RequiredArgsConstructor
public class CiudadMapper {
    //Se reutiliza el mapper del departamento para armar la respuesta anidada
    private final DepartamentoMapper departamentoMapper;

    //El departamento ya viene buscado desde el service
    public Ciudad dtoToEntity(CiudadRequestDto dto, Departamento departamento) {
        if (dto == null) return null;
        Ciudad ciudad = new Ciudad();
        ciudad.setNombre(dto.nombre().trim());
        ciudad.setDepartamento(departamento);
        return ciudad;
    }

    public CiudadResponseDto entityToDto(Ciudad ciudad) {
        if (ciudad == null) return null;
        return new CiudadResponseDto(ciudad.getId(), ciudad.getNombre(),
                departamentoMapper.entityToDto(ciudad.getDepartamento()));
    }

    public void updateEntityFromDto(CiudadRequestDto dto, Ciudad ciudad, Departamento departamento) {
        if (dto == null || ciudad == null) return;
        ciudad.setNombre(dto.nombre().trim());
        ciudad.setDepartamento(departamento);
    }
}
