package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.CategoriaRequestDto;
import com.k4.logitrack.dto.response.CategoriaResponseDto;
import com.k4.logitrack.model.Categoria;
import org.springframework.stereotype.Component;

/**
 * Convierte entre CategoriaRequestDto, Categoria y CategoriaResponseDto.
 */
@Component
public class CategoriaMapper {

    public Categoria dtoToEntity(CategoriaRequestDto dto) {
        if (dto == null) return null;
        Categoria categoria = new Categoria();
        categoria.setNombre(dto.nombre().trim());
        categoria.setDescripcion(dto.descripcion());
        return categoria;
    }

    public CategoriaResponseDto entityToDto(Categoria categoria) {
        if (categoria == null) return null;
        return new CategoriaResponseDto(categoria.getId(), categoria.getNombre(), categoria.getDescripcion());
    }

    public void updateEntityFromDto(CategoriaRequestDto dto, Categoria categoria) {
        if (dto == null || categoria == null) return;
        categoria.setNombre(dto.nombre().trim());
        categoria.setDescripcion(dto.descripcion());
    }
}
