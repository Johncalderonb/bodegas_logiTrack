package com.k4.logitrack.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * {@code @RestControllerAdvice} que captura todas las excepciones y las convierte en ErrorResponse con el
 * código HTTP correcto (404, 400, 401, 403, 500), incluido el detalle de cada campo inválido.
 *
 * {@code @RestControllerAdvice}: captura las excepciones de todos los controllers y responde en JSON
 * (400, 401, 404 y 500)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    //Metodo de apoyo para no repetir la construccion del ErrorResponse
    private ResponseEntity<ErrorResponse> armar(HttpStatus status, String message, String errorCode) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(LocalDateTime.now(), status.value(), message, errorCode));
    }

    //404: el registro buscado no existe
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlerNotFound(ResourceNotFoundException ex) {
        return armar(HttpStatus.NOT_FOUND, ex.getMessage(), "RESOURCE_NOT_FOUND");
    }

    //404: la ruta no existe
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handlerRutaNoEncontrada(NoHandlerFoundException ex) {
        return armar(HttpStatus.NOT_FOUND, "Ruta no encontrada o incompleta", "ERROR_NO_HANDLER_FOUND");
    }

    //400: reglas de negocio (stock insuficiente, nombre repetido, no se puede eliminar...)
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handlerBusiness(BusinessException ex) {
        return armar(HttpStatus.BAD_REQUEST, ex.getMessage(), "BUSINESS_RULE_VIOLATION");
    }

    //400: captura los @Valid de los DTO (@NotBlank, @Size, @Positive...) campo por campo
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handlerValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("errorCode", "VALIDATION_FAILED");

        Map<String, String> errors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        response.put("errors", errors);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    //400: el JSON esta mal escrito o un enum no existe (ej. "plataforma": "SEGA")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handlerParsingErrors(HttpMessageNotReadableException ex) {
        return armar(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es valido", "BAD_REQUEST");
    }

    //400: un parametro de la URL tiene el tipo equivocado (ej. /api/departamentos/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handlerTipoParametro(MethodArgumentTypeMismatchException ex) {
        return armar(HttpStatus.BAD_REQUEST,
                "El parametro '" + ex.getName() + "' tiene un valor invalido", "TYPE_MISMATCH");
    }

    //400: la base de datos rechaza el cambio (unique repetido o llave foranea en uso)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handlerIntegridad(DataIntegrityViolationException ex) {
        return armar(HttpStatus.BAD_REQUEST,
                "La operacion viola una restriccion de la base de datos (dato repetido o en uso)",
                "DATA_INTEGRITY_VIOLATION");
    }

    //401 o 403: login fallido (401), solicitud pendiente o usuario desvinculado (403)
    @ExceptionHandler(LoginException.class)
    public ResponseEntity<ErrorResponse> handlerLogin(LoginException ex) {
        return armar(ex.getStatus(), ex.getMessage(), ex.getErrorCode());
    }

    //403: autenticado pero sin permiso para la accion
    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<ErrorResponse> handlerAccesoDenegado(AccesoDenegadoException ex) {
        return armar(HttpStatus.FORBIDDEN, ex.getMessage(), "ACCESS_DENIED");
    }

    //500: cualquier error no controlado
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handlerGenericErrors(Exception ex) {
        return armar(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", "INTERNAL_SERVER_ERROR");
    }
}
