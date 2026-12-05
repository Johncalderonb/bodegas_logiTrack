package com.k4.logitrack.exception;

/**
 * Violación de una regla de negocio (stock insuficiente, capacidad superada, borrado con datos
 * relacionados...). Responde 400 BUSINESS_RULE_VIOLATION.
 *
 * Excepcion de reglas de negocio, por ejemplo stock insuficiente o nombre repetido (400)
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
