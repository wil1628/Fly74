package com.aerolinea.fly74.repository;

import com.aerolinea.fly74.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Para el login y validación de email duplicado
    Optional<Usuario> findByEmail(String email);

    // Para saber si un email ya está registrado (registro)
    boolean existsByEmail(String email);

    List<Usuario> findByRol(Usuario.Rol rol);
}