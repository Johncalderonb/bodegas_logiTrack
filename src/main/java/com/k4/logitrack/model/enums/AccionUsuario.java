package com.k4.logitrack.model.enums;

/**
 * Acciones del panel de administración sobre un usuario: ACEPTAR, DECLINAR o DESPEDIR.
 *
 * Acciones del ADMIN sobre un usuario
 */
public enum AccionUsuario {
    ACEPTAR,   //PENDIENTE -> ACTIVO (tambien reactiva un INACTIVO)
    DECLINAR,  //PENDIENTE -> se elimina el registro
    DESPEDIR   //ACTIVO -> INACTIVO (ya no puede iniciar sesion)
}
