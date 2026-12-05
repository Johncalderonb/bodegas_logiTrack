package com.k4.logitrack.exception;

//El usuario esta autenticado pero no tiene permiso (ej. un EMPLEADO intentando aprobar usuarios) (403)
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String message) {
        super(message);
    }
}
