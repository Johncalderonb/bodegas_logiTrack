package com.k4.logitrack.model;

import com.k4.logitrack.model.enums.Plataforma;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Formula;

import java.math.BigDecimal;

/**
 * Producto del catálogo: SKU único, nombre, plataforma, categoría y precio. El stock total se
 * calcula con @Formula sumando bodega_producto.
 *
 * Producto que se crea una sola vez. Las cantidades por bodega van en BodegaProducto
 */
@Entity
@Table(name = "producto")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Producto extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    //Codigo unico del producto (ej: PS5-SLIM-1TB)
    @Column(nullable = false, unique = true, length = 30)
    private String sku;
    @Column(nullable = false, length = 100)
    private String nombre;
    @Column(length = 250)
    private String descripcion;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Plataforma plataforma;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;
    //Stock total: suma de las cantidades en todas las bodegas (solo lectura, no es columna)
    @Formula("(SELECT COALESCE(SUM(bp.cantidad), 0) FROM bodega_producto bp WHERE bp.producto_id = id)")
    private Integer stock;
}
