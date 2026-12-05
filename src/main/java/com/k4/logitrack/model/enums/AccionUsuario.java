package com.k4.logitrack.model.enums;

//Acciones del ADMIN sobre un usuario
public enum AccionUsuario {
    ACEPTAR,   //PENDIENTE -> ACTIVO (tambien reactiva un INACTIVO)
    DECLINAR,  //PENDIENTE -> se elimina el registro
    DESPEDIR   //ACTIVO -> INACTIVO (ya no puede iniciar sesion)
}
