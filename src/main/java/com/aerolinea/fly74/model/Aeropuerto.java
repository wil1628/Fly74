package com.aerolinea.fly74.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "aeropuertos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Aeropuerto {

    // Enums
    public enum TipoAeropuerto {
        INTERNACIONAL, NACIONAL, PRIVADO
    }

    public enum Provincia {
        SAN_JOSE, ALAJUELA, CARTAGO, HEREDIA,
        GUANACASTE, PUNTARENAS, LIMON
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(name = "codigo_iata", length = 10, unique = true)
    private String codigoIATA;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(length = 300)
    private String foto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoAeropuerto tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Provincia provincia;
}