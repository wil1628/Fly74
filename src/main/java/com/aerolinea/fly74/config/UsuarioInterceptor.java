package com.aerolinea.fly74.config;

import com.aerolinea.fly74.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class UsuarioInterceptor implements HandlerInterceptor {

    private final UsuarioRepository usuarioRepository;

    public UsuarioInterceptor(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
            Object handler, ModelAndView modelAndView) {

        if (modelAndView != null) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();

            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
                String email = auth.getName();

                usuarioRepository.findByEmail(email).ifPresent(usuario -> {
                    String nombreMostrar = usuario.getNombre() + " " + usuario.getApellidos();
                    modelAndView.addObject("nombreUsuario", nombreMostrar);
                });
            }
        }
    }
}