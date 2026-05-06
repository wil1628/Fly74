package com.aerolinea.fly74.controller;

import com.aerolinea.fly74.model.TokenRestablecerContrasena;
import com.aerolinea.fly74.service.TokenRestablecerContrasenaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class TokenRestablecerContrasenaController {

    private final TokenRestablecerContrasenaService tokenRestablecerContrasenaService;

    // ── Paso 1: formulario para ingresar el email ──────────
    @GetMapping("/forgot-password")
    public String mostrarFormularioSolicitud() {
        return "auth/olvido-contrasena";
    }

    @PostMapping("/forgot-password")
    public String procesarSolicitud(
            @RequestParam String email,
            RedirectAttributes flash) {
        try {
            // Siempre mostramos éxito por seguridad
            // (no revelar si el email existe o no)
            tokenRestablecerContrasenaService.solicitarRecuperacion(email);
        } catch (Exception e) {
            // Silenciamos el error intencionalmente
            System.err.println("Error en recuperación: " + e.getMessage());
        }

        flash.addFlashAttribute("exito",
                "Si el correo está registrado, recibirás un enlace "
                        + "en los próximos minutos. Revisa también tu carpeta de spam.");
        return "redirect:/auth/forgot-password";
    }

    // ── Paso 2: formulario para ingresar la nueva contraseña ──
    @GetMapping("/reset-password")
    public String mostrarFormularioReset(
            @RequestParam String token,
            Model model) {
        try {
            // Validamos el token antes de mostrar el formulario
            tokenRestablecerContrasenaService.validarToken(token);
            model.addAttribute("token", token);
            return "auth/resetear-contrasena";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/resetear-contrasena-error";
        }
    }

    @PostMapping("/reset-password")
    public String procesarReset(
            @RequestParam String token,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            RedirectAttributes flash,
            Model model) {

        // Verificar que las contraseñas coincidan
        if (!password.equals(confirmPassword)) {
            model.addAttribute("token", token);
            model.addAttribute("error",
                    "Las contraseñas no coinciden.");
            return "auth/resetear-contrasena";
        }

        if (password.length() < 8) {
            model.addAttribute("token", token);
            model.addAttribute("error",
                    "La contraseña debe tener al menos 8 caracteres.");
            return "auth/resetear-contrasena";
        }

        try {
            tokenRestablecerContrasenaService.resetearPassword(token, password);
            flash.addFlashAttribute("exito",
                    "¡Contraseña actualizada! Ya puedes iniciar sesión.");
            return "redirect:/auth/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("token", token);
            return "auth/resetear-contrasena-error";
        }
    }
}
