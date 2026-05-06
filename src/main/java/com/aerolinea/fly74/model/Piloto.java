package com.aerolinea.fly74.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "pilotos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Piloto {

    // Enums
    public enum Licencia {
        PPL, // Private Pilot License
        CPL, // Commercial Pilot License
        ATPL // Airline Transport Pilot License
    }

    public enum EstadoPiloto {
        DISPONIBLE, EN_VUELO, INACTIVO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellidos;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(length = 20)
    private String telefono;

    @Column(name = "foto_perfil", length = 300)
    private String fotoPerfil;

    @Column(name = "horas_vuelo")
    private Integer horasVuelo;

    // Presentación pública del piloto
    @Column(columnDefinition = "TEXT")
    private String biografia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Licencia licencia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPiloto estado;

    // Relación con el usuario para el login del piloto
    @OneToOne
    @JoinColumn(name = "usuario_id", unique = true)
    private Usuario usuario;
}