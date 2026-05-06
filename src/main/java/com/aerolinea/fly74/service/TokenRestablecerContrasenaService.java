package com.aerolinea.fly74.service;

import com.aerolinea.fly74.model.TokenRestablecerContrasena;
import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.repository.TokenRestablecerContrasenaRepository;
import com.aerolinea.fly74.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenRestablecerContrasenaService {

    private final TokenRestablecerContrasenaRepository tokenRestablecerContrasenaRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void solicitarRecuperacion(String email) {

        usuarioRepository.findByEmail(email).ifPresent(usuario -> {

            // Eliminar tokens anteriores del usuario
            tokenRestablecerContrasenaRepository.deleteByUsuarioId(usuario.getId());

            // Crear nuevo token
            String tokenStr = UUID.randomUUID().toString();

            TokenRestablecerContrasena token = TokenRestablecerContrasena.builder()
                    .token(tokenStr)
                    .usuario(usuario)
                    .usado(false)
                    .build();

            tokenRestablecerContrasenaRepository.save(token);

            // Enviar email con el enlace
            emailService.enviarRecuperacionPassword(
                    usuario.getEmail(),
                    usuario.getNombre(),
                    tokenStr);
        });
    }

    /**
     * Valida que el token exista, no haya expirado y no haya sido usado.
     */
    public TokenRestablecerContrasena validarToken(String tokenStr) {

        TokenRestablecerContrasena token = tokenRestablecerContrasenaRepository.findByToken(tokenStr)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El enlace de recuperación no es válido."));

        if (token.isUsado()) {
            throw new IllegalArgumentException(
                    "Este enlace ya fue utilizado. Solicita uno nuevo.");
        }

        if (token.isExpirado()) {
            throw new IllegalArgumentException(
                    "El enlace ha expirado. Solicita uno nuevo (válido 30 minutos).");
        }

        return token;
    }

    /**
     * Cambia la contraseña usando el token validado.
     */
    @Transactional
    public void resetearPassword(String tokenStr, String nuevaPassword) {

        TokenRestablecerContrasena token = validarToken(tokenStr);

        // Actualizar contraseña del usuario
        Usuario usuario = token.getUsuario();
        usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        usuarioRepository.save(usuario);

        // Marcar el token como usado
        token.setUsado(true);
        tokenRestablecerContrasenaRepository.save(token);
    }
}