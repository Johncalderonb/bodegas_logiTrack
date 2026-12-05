package com.k4.logitrack.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Error de autenticación con su propio código y estado HTTP: BAD_CREDENTIALS (401), USER_PENDING
 * (403) o USER_INACTIVE (403).
 *
 * Errores del login: credenciales incorrectas (401), solicitud PENDIENTE de aprobacion (403) o
 * usuario INACTIVO / desvinculado (403)
 */
@Getter
public class LoginException extends RuntimeException {

    //BAD_CREDENTIALS, USER_PENDING o USER_INACTIVE: el frontend lo usa para saber que mensaje mostrar
    private final String errorCode;
    private final HttpStatus status;

    public LoginException(String message, String errorCode, HttpStatus status) {
        super(message);
        this.errorCode = errorCode;
        this.status = status;
    }
}
