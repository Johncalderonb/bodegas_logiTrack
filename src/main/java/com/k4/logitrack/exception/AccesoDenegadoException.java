package com.k4.logitrack.exception;

/**
 * Se lanza cuando el rol del usuario no permite la operación (por ejemplo, un empleado intentando
 * crear bodegas). Responde 403 ACCESS_DENIED.
 *
 * El usuario esta autenticado pero no tiene permiso (ej. un EMPLEADO intentando aprobar usuarios)
 * (403)
 */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String message) {
        super(message);
    }
}
