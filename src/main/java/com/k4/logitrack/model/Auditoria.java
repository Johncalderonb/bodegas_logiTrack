package com.k4.logitrack.model;

import com.k4.logitrack.model.enums.TipoOperacion;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Registro de auditoría: entidad afectada, id, tipo de operación, usuario, fecha y los valores
 * anterior/nuevo en columnas JSON. No hereda de EntidadAuditable para no auditarse a sí misma.
 *
 * Registro automatico de cada INSERT, UPDATE y DELETE del sistema
 */
//INSERT: antes = null, despues = JSON | DELETE: antes = JSON, despues = null | UPDATE: ambos
@Entity
@Table(name = "auditoria")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_operacion", nullable = false, length = 10)
    private TipoOperacion tipoOperacion;
    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;
    //Correo del usuario que hizo la accion ("sistema" si no hay sesion, por ejemplo el registro)
    @Column(nullable = false, length = 100)
    private String usuario;
    //Nombre de la entidad afectada (Bodega, Producto, Movimiento...)
    @Column(nullable = false, length = 50)
    private String entidad;
    @Column(name = "entidad_id")
    private Long entidadId;
    @Column(name = "valores_anteriores", columnDefinition = "JSON")
    private String valoresAnteriores;
    @Column(name = "valores_nuevos", columnDefinition = "JSON")
    private String valoresNuevos;
}
