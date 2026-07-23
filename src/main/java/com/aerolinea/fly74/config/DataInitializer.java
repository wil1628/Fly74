package com.aerolinea.fly74.config;

import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final String ADMIN_EMAIL = "admin@fly74.com";
    private static final String PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // Contraseña inicial del admin: se toma de la variable de entorno ADMIN_PASSWORD.
    // Si no se define, se genera una aleatoria y se imprime una sola vez en consola,
    // para no dejar una contraseña fija y conocida en el código fuente.
    @Value("${app.admin.initial-password:}")
    private String adminInitialPassword;

    @Override
    public void run(String... args) {

        // crea el admin si no existe todavía
        if (!usuarioRepository.existsByEmail(ADMIN_EMAIL)) {

            String password = adminInitialPassword != null && !adminInitialPassword.isBlank()
                    ? adminInitialPassword
                    : generarPasswordAleatoria();

            Usuario admin = Usuario.builder()
                    .nombre("Admin")
                    .apellidos("Fly74")
                    .email(ADMIN_EMAIL)
                    .password(passwordEncoder.encode(password))
                    .telefono("8888-0000")
                    .rol(Usuario.Rol.ADMIN)
                    .estado(Usuario.EstadoCuenta.ACTIVA)
                    .build();

            usuarioRepository.save(admin);

            System.out.println(">>> Usuario admin creado: " + ADMIN_EMAIL);
            if (adminInitialPassword == null || adminInitialPassword.isBlank()) {
                System.out.println(">>> Contraseña inicial generada (guárdala, no se volverá a mostrar): " + password);
                System.out.println(">>> Para fijar tu propia contraseña, define la variable de entorno ADMIN_PASSWORD.");
            }
        }
    }

    private String generarPasswordAleatoria() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(16);
        for (int i = 0; i < 16; i++) {
            sb.append(PASSWORD_CHARS.charAt(random.nextInt(PASSWORD_CHARS.length())));
        }
        return sb.toString();
    }
}