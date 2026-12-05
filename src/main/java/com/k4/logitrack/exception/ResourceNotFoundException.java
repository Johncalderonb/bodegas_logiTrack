package com.k4.logitrack.exception;

/**
 * Se lanza cuando un id no existe. Responde 404 RESOURCE_NOT_FOUND con el mensaje 'X con id N no
 * encontrado'.
 *
 * Excepcion para cuando no existe un registro (404)
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    //Atajo: new ResourceNotFoundException("Departamento", 5) -> "Departamento con id 5 no encontrado"
    public ResourceNotFoundException(String entidad, Long id) {
        super(entidad + " con id " + id + " no encontrado");
    }
}
