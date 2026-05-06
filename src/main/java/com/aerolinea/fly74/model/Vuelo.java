package com.aerolinea.fly74.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "vuelos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vuelo {

    // Enums
    public enum EstadoVuelo {
        DISPONIBLE,
        RESERVADO,
        COMPLETADO,
        CANCELADO
    }

    public enum TipoVuelo {
        IDA, IDA_Y_REGRESO, PRIVADO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_salida", nullable = false)
    private LocalDateTime fechaSalida;

    @Column(name = "fecha_llegada", nullable = false)
    private LocalDateTime fechaLlegada;

    @Column(name = "precio_trayecto", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioTrayecto;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoVuelo estado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoVuelo tipo;

    @ManyToOne
    @JoinColumn(name = "aeropuerto_origen_id", nullable = false)
    private Aeropuerto origen;

    @ManyToOne
    @JoinColumn(name = "aeropuerto_destino_id", nullable = false)
    private Aeropuerto destino;

    @ManyToOne
    @JoinColumn(name = "aeronave_id", nullable = false)
    private Aeronave aeronave;

    @ManyToOne
    @JoinColumn(name = "piloto_id", nullable = false)
    private Piloto piloto;

    @PrePersist
    public void prePersist() {
        // Vuelo nuevo arranca disponible
        if (this.estado == null) {
            this.estado = EstadoVuelo.DISPONIBLE;
        }
    }
}