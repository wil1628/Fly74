package com.aerolinea.fly74.config;

import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // crea el admin si no existe todavía
        if (!usuarioRepository.existsByEmail("admin@fly74.com")) {

            Usuario admin = Usuario.builder()
                    .nombre("Admin")
                    .apellidos("Fly74")
                    .email("admin@fly74.com")
                    .password(passwordEncoder.encode("admin123"))
                    .telefono("8888-0000")
                    .rol(Usuario.Rol.ADMIN)
                    .estado(Usuario.EstadoCuenta.ACTIVA)
                    .build();

            usuarioRepository.save(admin);
            System.out.println(">>> Usuario admin creado: admin@fly74.com");
        }
    }
}