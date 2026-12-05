package com.k4.logitrack.model.enums;

/**
 * Estado de la cuenta: PENDIENTE (recién registrado), ACTIVO (puede entrar) o INACTIVO
 * (despedido).
 *
 * Estado del usuario: se registra PENDIENTE, el ADMIN lo acepta (ACTIVO) o lo despide (INACTIVO)
 */
public enum EstadoUsuario {
    PENDIENTE,
    ACTIVO,
    INACTIVO
}
