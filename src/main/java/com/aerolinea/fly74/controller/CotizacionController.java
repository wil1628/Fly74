package com.aerolinea.fly74.controller;

import com.aerolinea.fly74.model.Cotizacion;
import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.service.CotizacionService;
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
@RequestMapping("/cotizacion")
@RequiredArgsConstructor
public class CotizacionController {

    private final CotizacionService cotizacionService;
    private final UsuarioService usuarioService;

    // Formulario de cotización
    @GetMapping
    public String mostrarFormulario(Model model, Authentication auth) {

        Cotizacion cotizacion = new Cotizacion();

        // Si hay sesión activa, pre-llenamos los datos del cliente
        if (auth != null && auth.isAuthenticated()) {
            Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
            cotizacion.setNombreSolicitante(usuario.getNombre());
            cotizacion.setApellidosSolicitante(usuario.getApellidos());
            cotizacion.setEmailSolicitante(usuario.getEmail());
            cotizacion.setTelefonoSolicitante(usuario.getTelefono());
        }

        model.addAttribute("cotizacion", cotizacion);
        return "public/cotizacion";
    }

    // Procesar el envio del formulario
    @PostMapping("/enviar")
    public String enviarCotizacion(
            @Valid @ModelAttribute("cotizacion") Cotizacion cotizacion,
            BindingResult resultado,
            Authentication auth,
            RedirectAttributes flash) {

        if (resultado.hasErrors()) {
            return "public/cotizacion";
        }

        // Buscamos el usuario logueado si existe
        Usuario usuarioLogueado = null;
        if (auth != null && auth.isAuthenticated()) {
            usuarioLogueado = usuarioService.buscarPorEmail(auth.getName());
        }

        cotizacionService.guardar(cotizacion, usuarioLogueado);

        flash.addFlashAttribute("exito",
                "¡Cotización enviada! Revisa tu correo, te responderemos pronto.");
        return "redirect:/cotizacion";
    }
}