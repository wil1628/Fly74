package com.aerolinea.fly74.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "token_restablecer_contrasena")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenRestablecerContrasena {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String token;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime expiracion;

    @Column(nullable = false)
    private boolean usado = false;

    @PrePersist
    public void prePersist() {
        this.expiracion = LocalDateTime.now().plusMinutes(30);
    }

    public boolean isExpirado() {
        return LocalDateTime.now().isAfter(this.expiracion);
    }
}
