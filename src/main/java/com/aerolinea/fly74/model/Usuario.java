package com.aerolinea.fly74.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    // Enums
    public enum Rol {
        ADMIN, CLIENTE, PILOTO
    }

    public enum EstadoCuenta {
        ACTIVA, SUSPENDIDA, INACTIVA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "Máximo 100 caracteres")
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 100, message = "Máximo 100 caracteres")
    private String apellidos;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingresa un correo válido")
    @Size(max = 150)
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "Mínimo 8 caracteres")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d]).{8,}$", message = "La contraseña debe incluir mayúsculas, minúsculas, números y caracteres especiales.")
    private String password;

    @Pattern(regexp = "^[0-9\\-\\+\\s]{7,20}$|^$", message = "Teléfono inválido")
    private String telefono;

    @Column(name = "foto_perfil")
    private String fotoPerfil;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCuenta estado;

    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro;

    // Se ejecuta automáticamente antes de persistir
    @PrePersist
    public void prePersist() {
        this.fechaRegistro = LocalDateTime.now();
        // Si no se asigna estado, por defecto ACTIVA
        if (this.estado == null)
            this.estado = EstadoCuenta.ACTIVA;
    }
}