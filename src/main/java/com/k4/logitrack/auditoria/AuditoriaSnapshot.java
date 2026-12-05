package com.k4.logitrack.auditoria;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import org.hibernate.Hibernate;
import org.hibernate.annotations.Formula;
import org.hibernate.proxy.HibernateProxy;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Construye por reflexión un mapa con los campos de la entidad: relaciones como xId, contraseña
 * enmascarada y números/fechas normalizados.
 *
 * Convierte una entidad en un Map simple (campo -> valor) que luego Jackson pasa a JSON.
 */
//- Las relaciones (@ManyToOne) se guardan solo como su id: bodega -> "bodegaId": 3
//- Las listas (@OneToMany), los campos @Transient y @Formula no se incluyen
//- La contrasena nunca se guarda en la auditoria
@Component
public class AuditoriaSnapshot {

    private static final String OCULTO = "******";

    public Map<String, Object> tomar(Object entidad) {
        Map<String, Object> valores = new LinkedHashMap<>();
        Class<?> clase = Hibernate.getClass(entidad);
        for (Field campo : clase.getDeclaredFields()) {
            if (Modifier.isStatic(campo.getModifiers())
                    || campo.isAnnotationPresent(Transient.class)
                    || campo.isAnnotationPresent(Formula.class)
                    || Collection.class.isAssignableFrom(campo.getType())) continue;
            campo.setAccessible(true);
            Object valor = leer(campo, entidad);
            if (campo.getName().toLowerCase().contains("contrasena")) {
                valores.put(campo.getName(), valor == null ? null : OCULTO);
            } else if (campo.getType().isAnnotationPresent(Entity.class)) {
                valores.put(campo.getName() + "Id", idDe(valor));
            } else {
                valores.put(campo.getName(), normalizar(valor));
            }
        }
        return valores;
    }

    //Evita falsos cambios: 2899000 y 2899000.00 son el mismo precio; MySQL guarda la hora hasta microsegundos
    private Object normalizar(Object valor) {
        if (valor instanceof BigDecimal numero) return numero.stripTrailingZeros().toPlainString();
        if (valor instanceof LocalDateTime fecha) return fecha.truncatedTo(ChronoUnit.MICROS).toString();
        if (valor instanceof Enum<?> e) return e.name();
        return valor;
    }

    public Object idDe(Object entidad) {
        if (entidad == null) return null;
        //Si la relacion es LAZY llega un proxy: se pide el id sin cargar la entidad
        if (entidad instanceof HibernateProxy proxy)
            return proxy.getHibernateLazyInitializer().getIdentifier();
        for (Field campo : Hibernate.getClass(entidad).getDeclaredFields()) {
            if (campo.isAnnotationPresent(Id.class)) {
                campo.setAccessible(true);
                return leer(campo, entidad);
            }
        }
        return null;
    }

    private Object leer(Field campo, Object entidad) {
        try {
            return campo.get(entidad);
        } catch (IllegalAccessException e) {
            return null;
        }
    }
}
