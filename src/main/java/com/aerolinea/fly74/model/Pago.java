package com.aerolinea.fly74.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "pagos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pago {

    // Enums
    public enum MetodoPago {
        TARJETA_CREDITO, TARJETA_DEBITO, TRANSFERENCIA
    }

    public enum EstadoPago {
        PENDIENTE, APROBADO, RECHAZADO, REEMBOLSADO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(name = "fecha_pago")
    private LocalDateTime fechaPago;

    @Column(unique = true, length = 50)
    private String referencia;

    @Column(name = "ultimos_4_digitos", length = 4)
    private String ultimos4Digitos;

    @Column(name = "nombre_tarjeta", length = 100)
    private String nombreTarjeta;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pago", nullable = false, length = 25)
    private MetodoPago metodoPago;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPago estado;

    // Cada pago pertenece a una reserva
    @OneToOne
    @JoinColumn(name = "reserva_id", nullable = false)
    private Reserva reserva;

    @PrePersist
    public void prePersist() {
        this.fechaPago = LocalDateTime.now();
        // Genera referencia única simulada: FLY-XXXXXXXX
        if (this.referencia == null) {
            this.referencia = "FLY-" + UUID.randomUUID()
                    .toString().toUpperCase().replace("-", "").substring(0, 8);
        }
        if (this.estado == null)
            this.estado = EstadoPago.PENDIENTE;
    }
}