package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Línea de un movimiento: producto y cantidad. Un movimiento puede tener varios productos.
 *
 * Un producto y su cantidad dentro de un movimiento
 */
@Entity
@Table(name = "movimiento_detalle")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class MovimientoDetalle extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movimiento_id", nullable = false)
    private Movimiento movimiento;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;
    @Column(nullable = false)
    private Integer cantidad;
}
