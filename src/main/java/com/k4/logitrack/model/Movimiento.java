package com.k4.logitrack.model;

import com.k4.logitrack.model.enums.TipoMovimiento;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Encabezado de un movimiento de inventario: tipo (ENTRADA, SALIDA, TRANSFERENCIA), fecha,
 * bodegas origen/destino, usuario responsable y observación.
 *
 * Movimiento de inventario:
 */
//ENTRADA -> solo bodegaDestino (suma) | SALIDA -> solo bodegaOrigen (resta)
//TRANSFERENCIA -> bodegaOrigen (resta) y bodegaDestino (suma)
@Entity
@Table(name = "movimiento")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Movimiento extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private LocalDateTime fecha;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimiento tipo;
    //Usuario logueado que registra el movimiento
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_origen_id")
    private Bodega bodegaOrigen;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_destino_id")
    private Bodega bodegaDestino;
    @Column(length = 250)
    private String observacion;
    //Productos y cantidades del movimiento
    @OneToMany(mappedBy = "movimiento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MovimientoDetalle> detalles = new ArrayList<>();
}
