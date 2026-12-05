package com.k4.logitrack.auditoria;

import com.k4.logitrack.model.EntidadAuditable;
import com.k4.logitrack.model.enums.TipoOperacion;
import jakarta.persistence.*;
import org.hibernate.Hibernate;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * EntityListener JPA: toma la foto del estado anterior al cargar (@PostLoad) y registra INSERT,
 * UPDATE y DELETE.
 *
 * EntityListener de JPA: se ejecuta solo cada vez que Hibernate guarda, actualiza o elimina una
 * entidad.
 */
//  INSERT -> antes = null,  despues = JSON
//  UPDATE -> antes = JSON (foto de @PostLoad), despues = JSON
//  DELETE -> antes = JSON,  despues = null
//Spring Boot le inyecta los beans porque Hibernate usa el contenedor de Spring para crear los listeners
@Component
public class AuditoriaListener {
    private final AuditoriaSnapshot snapshot;
    private final AuditoriaRegistrador registrador;

    //@Lazy: evita un ciclo al arrancar (Hibernate crea el listener mientras se arma el EntityManager)
    public AuditoriaListener(@Lazy AuditoriaSnapshot snapshot, @Lazy AuditoriaRegistrador registrador) {
        this.snapshot = snapshot;
        this.registrador = registrador;
    }

    //Al cargar la entidad desde la BD se guarda la foto del "antes"
    @PostLoad
    public void alCargar(EntidadAuditable entidad) {
        entidad.setEstadoAnterior(snapshot.tomar(entidad));
    }

    @PostPersist
    public void alInsertar(EntidadAuditable entidad) {
        Map<String, Object> despues = snapshot.tomar(entidad);
        registrador.registrar(TipoOperacion.INSERT, nombre(entidad), snapshot.idDe(entidad), null, despues);
        entidad.setEstadoAnterior(despues);
    }

    @PostUpdate
    public void alActualizar(EntidadAuditable entidad) {
        Map<String, Object> antes = entidad.getEstadoAnterior();
        Map<String, Object> despues = snapshot.tomar(entidad);
        //Si nada cambio realmente, no se audita
        if (Objects.equals(antes, despues)) return;
        registrador.registrar(TipoOperacion.UPDATE, nombre(entidad), snapshot.idDe(entidad), antes, despues);
        entidad.setEstadoAnterior(despues);
    }

    @PreRemove
    public void alEliminar(EntidadAuditable entidad) {
        Map<String, Object> antes = entidad.getEstadoAnterior() != null
                ? entidad.getEstadoAnterior() : snapshot.tomar(entidad);
        registrador.registrar(TipoOperacion.DELETE, nombre(entidad), snapshot.idDe(entidad), antes, null);
    }

    private String nombre(Object entidad) {
        return Hibernate.getClass(entidad).getSimpleName();
    }
}
