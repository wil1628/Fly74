package com.aerolinea.fly74.service;

import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // Registra un nuevo usuario con rol CLIENTE y contraseña encriptada.
    public void registrar(Usuario usuario) {

        // Verificamos si el email ya existe antes de guardar
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }

        // Encriptamos la contraseña antes de persistir
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        // Todo registro público es CLIENTE por defecto
        usuario.setRol(Usuario.Rol.CLIENTE);

        // El estado se asigna en @PrePersist, pero lo dejamos explícito
        usuario.setEstado(Usuario.EstadoCuenta.ACTIVA);

        usuarioRepository.save(usuario);
    }

    // Busca un usuario por email
    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario no encontrado: " + email));
    }

    public void guardarActualizado(Usuario usuario) {
        usuarioRepository.save(usuario);
    }
}