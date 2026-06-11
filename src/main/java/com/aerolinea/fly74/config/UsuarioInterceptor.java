package com.aerolinea.fly74.config;

import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.repository.PilotoRepository;
import com.aerolinea.fly74.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Interceptor para agregar información del usuario autenticado
@Component
public class UsuarioInterceptor implements HandlerInterceptor {

    private final UsuarioRepository usuarioRepository;
    private final PilotoRepository pilotoRepository;

    public UsuarioInterceptor(UsuarioRepository usuarioRepository, PilotoRepository pilotoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.pilotoRepository = pilotoRepository;
    }

    // Método que se ejecuta después de que el controlador ha procesado la solicitud, pero antes de que se renderice la vista
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
            Object handler, ModelAndView modelAndView) {

        if (modelAndView != null) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();

            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
                String email = auth.getName();

                usuarioRepository.findByEmail(email).ifPresent(usuario -> {
                    String nombreMostrar = usuario.getNombre() + " " + usuario.getApellidos();
                    String fotoPerfil = usuario.getFotoPerfil();

                    if (usuario.getRol() == Usuario.Rol.PILOTO) {
                        fotoPerfil = pilotoRepository.findByUsuarioId(usuario.getId())
                                .map(piloto -> piloto.getFotoPerfil() != null
                                        ? piloto.getFotoPerfil()
                                        : usuario.getFotoPerfil())
                                .orElse(usuario.getFotoPerfil());
                    }

                    modelAndView.addObject("nombreUsuario", nombreMostrar);
                    modelAndView.addObject("fotoPerfilUsuario", fotoPerfil);
                });
            }
        }
    }
}
