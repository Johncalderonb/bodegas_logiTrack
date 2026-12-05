package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Departamento de Colombia; primer nivel de la jerarquía de sedes.
 *
 * Departamento de Colombia donde hay sedes (ej: Cundinamarca, Antioquia, Santander)
 */
@Entity
@Table(name = "departamento")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Departamento extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 60)
    private String nombre;
}
