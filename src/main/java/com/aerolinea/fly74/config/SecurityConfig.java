package com.aerolinea.fly74.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        // Encoder de contraseñas con BCrypt
        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder(12);
        }

        // Autenticación basada en el AutenticationManager de Spring Security
        @Bean
        public AuthenticationManager authenticationManager(
                        AuthenticationConfiguration config) throws Exception {
                return config.getAuthenticationManager();
        }

        // Configuración de seguridad HTTP
        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

                http
                                .authorizeHttpRequests(auth -> auth

                                                .requestMatchers(
                                                                "/css/**", "/js/**", "/uploads/**",
                                                                "/images/**", "/favicon.ico", "/img/**",
                                                                "/",
                                                                "/auth/login",
                                                                "/auth/registro",
                                                                "/auth/registro/guardar",
                                                                "/auth/forgot-password",
                                                                "/auth/reset-password",
                                                                "/vuelos",
                                                                "/vuelos/buscar",
                                                                "/vuelos/{id}",
                                                                "/destinos",
                                                                "/destinos/**",
                                                                "/cotizacion",
                                                                "/cotizacion/enviar")
                                                .permitAll()

                                                // Solo ADMIN
                                                .requestMatchers("/admin/**").hasRole("ADMIN")

                                                // Solo PILOTO o ADMIN
                                                .requestMatchers("/piloto/**")
                                                .hasAnyRole("PILOTO", "ADMIN")

                                                // Cualquier autenticado
                                                .anyRequest().authenticated())

                                .formLogin(form -> form
                                                .loginPage("/auth/login")
                                                .loginProcessingUrl("/auth/login")
                                                .usernameParameter("email")
                                                .passwordParameter("password")
                                                .defaultSuccessUrl("/auth/dashboard", true)
                                                .failureUrl("/auth/login?error=true")
                                                .permitAll())

                                .logout(logout -> logout
                                                .logoutUrl("/auth/logout")
                                                .logoutSuccessUrl("/auth/login?logout=true")
                                                .invalidateHttpSession(true)
                                                .deleteCookies("JSESSIONID")
                                                .permitAll());

                return http.build();
        }
}