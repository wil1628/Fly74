package com.aerolinea.fly74.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reserva {

    // Enums
    public enum EstadoReserva {
        PENDIENTE,
        CONFIRMADA,
        CANCELADA,
        COMPLETADA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_reserva", updatable = false)
    private LocalDateTime fechaReserva;

    @Column(columnDefinition = "TEXT")
    private String notas;

    // PENDIENTE por defecto; cambia según el flujo de pago
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoReserva estado;

    // Cliente que realizó la reserva
    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Usuario cliente;

    @OneToOne
    @JoinColumn(name = "vuelo_id", unique = true)
    private Vuelo vuelo;

    @PrePersist
    public void prePersist() {
        this.fechaReserva = LocalDateTime.now();
        if (this.estado == null)
            this.estado = EstadoReserva.PENDIENTE;
    }
}