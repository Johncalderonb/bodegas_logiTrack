package com.k4.logitrack.mapper;

import com.k4.logitrack.auth.RegisterRequest;
import com.k4.logitrack.dto.response.UsuarioResponseDto;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.EstadoUsuario;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Convierte RegisterRequest en Usuario y Usuario en UsuarioResponseDto.
 */
@Component
public class UsuarioMapper {

    //La contrasena llega ya encriptada desde el service. Todo registro nuevo queda PENDIENTE
    public Usuario dtoToEntity(RegisterRequest dto, String contrasenaEncriptada) {
        if (dto == null) return null;
        Usuario usuario = new Usuario();
        usuario.setNombre(dto.nombre().trim());
        usuario.setApellido(dto.apellido().trim());
        usuario.setDireccion(dto.direccion().trim());
        usuario.setRol(dto.rol());
        usuario.setCorreo(dto.correo().trim().toLowerCase());
        usuario.setContrasena(contrasenaEncriptada);
        usuario.setEstado(EstadoUsuario.PENDIENTE);
        usuario.setFechaRegistro(LocalDateTime.now());
        return usuario;
    }

    public UsuarioResponseDto entityToDto(Usuario u) {
        if (u == null) return null;
        Bodega bodega = u.getBodega();
        return new UsuarioResponseDto(u.getId(), u.getNombre(), u.getApellido(), u.getDireccion(), u.getRol(),
                u.getCorreo(), u.getEstado(),
                bodega != null ? bodega.getId() : null,
                bodega != null ? bodega.getNombre() : null,
                u.getFechaRegistro());
    }
}
