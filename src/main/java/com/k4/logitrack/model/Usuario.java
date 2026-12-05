package com.k4.logitrack.model;

import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.model.enums.Rol;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Usuario del sistema: datos personales, correo único, contraseña cifrada con BCrypt, rol, estado
 * y bodega asignada.
 *
 * Usuario del sistema. Se registra desde el login y queda PENDIENTE hasta que el ADMIN lo acepte
 */
@Entity
@Table(name = "usuario")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Usuario extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 50)
    private String nombre;
    @Column(nullable = false, length = 50)
    private String apellido;
    @Column(length = 100)
    private String direccion;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;
    @Column(nullable = false, unique = true, length = 100)
    private String correo;
    //Se guarda encriptada (BCrypt), nunca en texto plano
    @Column(nullable = false)
    private String contrasena;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoUsuario estado;
    //Bodega donde trabaja el EMPLEADO (solo ve su bodega). El ADMIN puede no tener bodega
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_id")
    private Bodega bodega;
    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;
}
