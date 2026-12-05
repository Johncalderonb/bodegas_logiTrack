package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.BodegaRequestDto;
import com.k4.logitrack.dto.response.BodegaResponseDto;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.Ciudad;
import com.k4.logitrack.model.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Convierte entre BodegaRequestDto, Bodega y BodegaResponseDto.
 */
@Component
@RequiredArgsConstructor
public class BodegaMapper {
    private final CiudadMapper ciudadMapper;

    //La ciudad y el encargado ya vienen buscados desde el service
    public Bodega dtoToEntity(BodegaRequestDto dto, Ciudad ciudad, Usuario encargado) {
        if (dto == null) return null;
        Bodega bodega = new Bodega();
        llenar(dto, bodega, ciudad, encargado);
        return bodega;
    }

    public BodegaResponseDto entityToDto(Bodega bodega) {
        if (bodega == null) return null;
        Usuario encargado = bodega.getEncargado();
        return new BodegaResponseDto(
                bodega.getId(),
                bodega.getNombre(),
                bodega.getDireccion(),
                bodega.getCapacidad(),
                ciudadMapper.entityToDto(bodega.getCiudad()),
                encargado != null ? encargado.getId() : null,
                encargado != null ? encargado.getNombre() + " " + encargado.getApellido() : null);
    }

    public void updateEntityFromDto(BodegaRequestDto dto, Bodega bodega, Ciudad ciudad, Usuario encargado) {
        if (dto == null || bodega == null) return;
        llenar(dto, bodega, ciudad, encargado);
    }

    //Metodo de apoyo: crear y actualizar asignan los mismos campos
    private void llenar(BodegaRequestDto dto, Bodega bodega, Ciudad ciudad, Usuario encargado) {
        bodega.setNombre(dto.nombre().trim());
        bodega.setDireccion(dto.direccion().trim());
        bodega.setCapacidad(dto.capacidad());
        bodega.setCiudad(ciudad);
        bodega.setEncargado(encargado);
    }
}
