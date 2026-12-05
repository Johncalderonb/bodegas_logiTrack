package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Categoría de producto (consolas, videojuegos, accesorios...), normalizada en su propia tabla.
 *
 * Categoria del producto (ej: Consolas, Videojuegos, Controles, Accesorios)
 */
@Entity
@Table(name = "categoria")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Categoria extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String nombre;
    @Column(length = 200)
    private String descripcion;
}
