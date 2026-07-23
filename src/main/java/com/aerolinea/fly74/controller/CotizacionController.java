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

import java.time.LocalDate;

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

        // Si hay sesión activa, se rellenan los datos del usuario
        if (auth != null && auth.isAuthenticated()) {
            Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
            cotizacion.setNombreSolicitante(usuario.getNombre());
            cotizacion.setApellidosSolicitante(usuario.getApellidos());
            cotizacion.setEmailSolicitante(usuario.getEmail());
            cotizacion.setTelefonoSolicitante(usuario.getTelefono());
        }

        model.addAttribute("cotizacion", cotizacion);
        model.addAttribute("fechaMinima", LocalDate.now());
        return "public/cotizacion";
    }

    // Procesar el envio del formulario
    @PostMapping("/enviar")
    public String enviarCotizacion(
            @Valid @ModelAttribute("cotizacion") Cotizacion cotizacion,
            BindingResult resultado,
            Model model,
            Authentication auth,
            RedirectAttributes flash) {

        // El formulario es público (sin login) y bindea la entidad completa: forzamos a null
        // los campos de gestión interna para que no puedan ser forjados vía parámetros extra
        // en la petición (ej. "id" de otra cotización, "estado", "respuestaAdmin", etc.).
        cotizacion.setId(null);
        cotizacion.setEstado(null);
        cotizacion.setUsuario(null);
        cotizacion.setRespuestaAdmin(null);
        cotizacion.setPrecioOfertado(null);
        cotizacion.setFechaRespuesta(null);

        LocalDate hoy = LocalDate.now();

        if (cotizacion.getFechaDeseada() != null && cotizacion.getFechaDeseada().isBefore(hoy)) {
            resultado.rejectValue("fechaDeseada", "fechaDeseada.past",
                    "La fecha de ida no puede ser anterior a hoy");
        }

        if (cotizacion.getTipoVuelo() == Cotizacion.TipoVueloCot.IDA_Y_REGRESO) {
            if (cotizacion.getFechaRegreso() == null) {
                resultado.rejectValue("fechaRegreso", "fechaRegreso.required",
                        "La fecha de regreso es obligatoria");
            } else if (cotizacion.getFechaRegreso().isBefore(hoy)) {
                resultado.rejectValue("fechaRegreso", "fechaRegreso.past",
                        "La fecha de regreso no puede ser anterior a hoy");
            } else if (cotizacion.getFechaDeseada() != null
                    && cotizacion.getFechaRegreso().isBefore(cotizacion.getFechaDeseada())) {
                resultado.rejectValue("fechaRegreso", "fechaRegreso.invalid",
                        "La fecha de regreso no puede ser anterior a la fecha de ida");
            }
        } else {
            cotizacion.setFechaRegreso(null);
        }

        if (resultado.hasErrors()) {
            model.addAttribute("fechaMinima", hoy);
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
