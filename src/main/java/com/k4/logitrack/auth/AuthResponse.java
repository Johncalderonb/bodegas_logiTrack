package com.k4.logitrack.auth;

import com.k4.logitrack.model.enums.Rol;

/**
 * Respuesta del login: token JWT, tipo Bearer, minutos de expiración, mensaje y datos del usuario
 * (rol y bodega).
 *
 * Respuesta del login: token, mensaje, nombre, rol y bodega (el frontend arma el menu segun el
 * rol)
 */
public record AuthResponse(
        String token,
        String tipo,
        long expiraEnMinutos,
        String mensaje,
        Long usuarioId,
        String nombre,
        String correo,
        Rol rol,
        Long bodegaId,
        String bodega
) {
}
