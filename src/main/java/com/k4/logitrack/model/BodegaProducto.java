package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Tabla intermedia bodega_producto: cuántas unidades de un producto hay en una bodega. Es la
 * única fuente del stock; los movimientos la suman o restan.
 *
 * Tabla intermedia: cuantas unidades de un producto hay en una bodega
 */
@Entity
@Table(name = "bodega_producto",
        uniqueConstraints = @UniqueConstraint(columnNames = {"bodega_id", "producto_id"}))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class BodegaProducto extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_id", nullable = false)
    private Bodega bodega;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;
    @Column(nullable = false)
    private Integer cantidad;
}
