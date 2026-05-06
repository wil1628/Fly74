package com.aerolinea.fly74.controller;

import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;

    // LOGIN
    @GetMapping("/login")
    public String login(Authentication authentication) {

        // Si ya tiene sesión activa, no mostramos el login
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/admin/dashboard";
        }
        return "auth/login";
    }

    // REGISTRO
    @GetMapping("/registro")
    public String mostrarRegistro(Model model, Authentication authentication) {

        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/admin/dashboard";
        }

        // El objeto vacío es necesario para th:object en el formulario
        model.addAttribute("usuario", new Usuario());
        return "auth/registro";
    }

    @Valid // activa las validaciones de Bean Validation definidas en Usuario.
           // BindingResult captura los errores de validación sin lanzar excepción.
    @PostMapping("/registro/guardar")
    public String guardarRegistro(
            @Valid @ModelAttribute("usuario") Usuario usuario,
            BindingResult resultado,
            RedirectAttributes flash) {

        // Si hay errores de validación, regresamos al formulario con los mensajes
        if (resultado.hasErrors()) {
            return "auth/registro";
        }

        try {
            usuarioService.registrar(usuario);
            // Mensaje de éxito que se muestra una sola vez tras el redirect
            flash.addFlashAttribute("exito",
                    "¡Cuenta creada exitosamente! Ya puedes iniciar sesión.");
            return "redirect:/auth/login";

        } catch (IllegalArgumentException e) {
            // Email duplicado u otro error de negocio
            resultado.rejectValue("email", "error.usuario", e.getMessage());
            return "auth/registro";
        }
    }

    // DASHBOARD
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean esPiloto = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PILOTO"));

        if (esAdmin)
            return "redirect:/admin/dashboard";
        if (esPiloto)
            return "redirect:/piloto/perfil";
        return "redirect:/perfil";
    }
}