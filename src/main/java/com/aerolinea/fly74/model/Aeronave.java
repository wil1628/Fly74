package com.aerolinea.fly74.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "aeronaves")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Aeronave {

    // Enums
    public enum EstadoAeronave {
        DISPONIBLE, EN_MANTENIMIENTO, EN_VUELO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String modelo;

    // Matrícula única de la aeronave
    @Column(nullable = false, unique = true, length = 20)
    private String matricula;

    @Column(name = "capacidad_pasajeros", nullable = false)
    private Integer capacidadPasajeros;

    // Capacidad de carga en kg
    @Column(name = "capacidad_carga_kg")
    private Double capacidadCargaKg;

    @Column(length = 300)
    private String foto;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoAeronave estado;
}