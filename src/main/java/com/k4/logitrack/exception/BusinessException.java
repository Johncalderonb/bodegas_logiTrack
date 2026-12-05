package com.k4.logitrack.exception;

//Excepcion de reglas de negocio, por ejemplo stock insuficiente o nombre repetido (400)
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
