package com.aerolinea.fly74.service;

import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.repository.TokenRestablecerContrasenaRepository;
import com.aerolinea.fly74.repository.UsuarioRepository;
import com.aerolinea.fly74.util.PasswordStrengthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final TokenRestablecerContrasenaRepository tokenRestablecerContrasenaRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    // Registra un nuevo usuario con rol CLIENTE y contraseña encriptada.
    public void registrar(Usuario usuario) {

        if (!PasswordStrengthUtil.isStrong(usuario.getPassword())) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 8 caracteres e incluir mayúsculas, minúsculas, números y símbolos.");
        }

        // Verificamos si el email ya existe antes de guardar
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }

        // Encriptamos la contraseña antes de persistir
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        // Asignamos rol CLIENTE por defecto a los nuevos usuarios registrados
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

    @Transactional
    public void eliminarDesdeAdmin(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario no encontrado: " + id));

        tokenRestablecerContrasenaRepository.deleteByUsuarioId(id);

        try {
            usuarioRepository.delete(usuario);
            usuarioRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    "No se puede eliminar: el usuario tiene registros asociados.",
                    e);
        }

        fileStorageService.eliminar(usuario.getFotoPerfil());
    }
}
