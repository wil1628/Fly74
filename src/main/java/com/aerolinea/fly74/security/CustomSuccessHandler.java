package com.aerolinea.fly74.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

// Manejador personalizado para redirigir a los usuarios según su rol después de iniciar sesión
@Component
public class CustomSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        String role = authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority();

        switch (role) {
            case "ROLE_ADMIN":
                response.sendRedirect("/admin/dashboard");
                break;

            case "ROLE_CLIENTE":
                response.sendRedirect("/perfil");
                break;

            case "ROLE_PILOTO":
                response.sendRedirect("/piloto/perfil");
                break;

            default:
                response.sendRedirect("/");
        }
    }
}
