package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Ciudad perteneciente a un departamento; agrupa bodegas (Departamento → Ciudad → Bodega).
 *
 * Ciudad donde puede haber una o varias bodegas (sedes)
 */
@Entity
@Table(name = "ciudad")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Ciudad extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 60)
    private String nombre;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departamento_id", nullable = false)
    private Departamento departamento;
}
