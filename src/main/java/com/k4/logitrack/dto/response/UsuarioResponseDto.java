package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.model.enums.Rol;

import java.time.LocalDateTime;

/**
 * Usuario devuelto por la API, sin la contraseña.
 *
 * Respuesta de un usuario (sin la contrasena)
 */
public record UsuarioResponseDto(
        Long id,
        String nombre,
        String apellido,
        String direccion,
        Rol rol,
        String correo,
        EstadoUsuario estado,
        Long bodegaId,
        String bodega,
        LocalDateTime fechaRegistro
) {
}
