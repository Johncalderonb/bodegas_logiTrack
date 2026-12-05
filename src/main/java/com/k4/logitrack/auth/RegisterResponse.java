package com.k4.logitrack.auth;

import com.k4.logitrack.dto.response.UsuarioResponseDto;

/**
 * Respuesta del registro: el usuario creado en estado PENDIENTE y un mensaje.
 *
 * Respuesta del registro: mensaje y los datos del usuario (sin contrasena)
 */
public record RegisterResponse(
        String mensaje,
        UsuarioResponseDto usuario
) {
}
