package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Bodega física: nombre, ubicación, capacidad máxima, ciudad y encargado (usuario). Agrupa el
 * inventario de bodega_producto.
 *
 * Bodega (sede) donde se almacenan las consolas, videojuegos y accesorios
 */
@Entity
@Table(name = "bodega")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Bodega extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 80)
    private String nombre;
    @Column(nullable = false, length = 120)
    private String direccion;
    //Capacidad maxima en unidades
    @Column(nullable = false)
    private Integer capacidad;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ciudad_id", nullable = false)
    private Ciudad ciudad;
    //Usuario responsable de la bodega
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encargado_id")
    private Usuario encargado;
}
