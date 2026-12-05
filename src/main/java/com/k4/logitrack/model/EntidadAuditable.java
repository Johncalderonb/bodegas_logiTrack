package com.k4.logitrack.model;

import com.k4.logitrack.auditoria.AuditoriaListener;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * Superclase (@MappedSuperclass) de las entidades auditadas. Registra AuditoriaListener y guarda
 * en un campo @Transient el estado anterior de la entidad para comparar en los UPDATE.
 *
 * Clase padre de todas las entidades que se auditan.
 */
//@MappedSuperclass: no crea tabla, solo hereda el listener y el campo temporal.
@MappedSuperclass
@EntityListeners(AuditoriaListener.class)
@Getter @Setter
public abstract class EntidadAuditable {

    //Foto de los valores al cargarse de la BD: es el "antes" de un UPDATE o DELETE.
    //@Transient: no es columna, solo vive en memoria
    @Transient
    private Map<String, Object> estadoAnterior;
}
