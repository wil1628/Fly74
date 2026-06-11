package com.aerolinea.fly74.controller;

import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.service.*;
import com.aerolinea.fly74.util.PasswordStrengthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/perfil")
@RequiredArgsConstructor
public class PerfilController {

    private final UsuarioService usuarioService;
    private final ReservaService reservaService;
    private final CotizacionService cotizacionService;
    private final FileStorageService fileStorageService;
    private final PasswordEncoder passwordEncoder;

    // Perfil del cliente: muestra sus datos, reservas y cotizaciones
    @GetMapping
    public String perfil(Model model, Authentication auth) {

        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());

        model.addAttribute("usuario", usuario);
        model.addAttribute("reservas",
                reservaService.obtenerPorCliente(usuario.getId()));
        model.addAttribute("cotizaciones",
                cotizacionService.obtenerPorUsuario(usuario.getId()));

        return "perfil/cliente";
    }

    // Actualiza los datos del cliente
    @PostMapping("/actualizar")
    public String actualizarDatos(
            @RequestParam String nombre,
            @RequestParam String apellidos,
            @RequestParam String telefono,
            Authentication auth,
            RedirectAttributes flash) {

        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
        usuario.setNombre(nombre);
        usuario.setApellidos(apellidos);
        usuario.setTelefono(telefono);
        usuarioService.guardarActualizado(usuario);

        flash.addFlashAttribute("exito",
                "Datos actualizados correctamente.");
        return "redirect:/perfil";
    }

    // Actualiza foto de perfil
    @PostMapping("/foto")
    public String actualizarFoto(
            @RequestParam MultipartFile foto,
            Authentication auth,
            RedirectAttributes flash) {

        try {
            Usuario usuario = usuarioService.buscarPorEmail(auth.getName());

            // Eliminamos la foto anterior si existía
            if (usuario.getFotoPerfil() != null) {
                fileStorageService.eliminar(usuario.getFotoPerfil());
            }

            String ruta = fileStorageService.guardar(foto, "usuarios");
            usuario.setFotoPerfil(ruta);
            usuarioService.guardarActualizado(usuario);

            flash.addFlashAttribute("exito",
                    "Foto actualizada correctamente.");

        } catch (Exception e) {
            flash.addFlashAttribute("error",
                    "Error al subir la foto: " + e.getMessage());
        }
        return "redirect:/perfil";
    }

    // Cambio de contraseña
    @PostMapping("/password")
    public String cambiarPassword(
            @RequestParam String passwordActual,
            @RequestParam String passwordNueva,
            @RequestParam String passwordConfirm,
            Authentication auth,
            RedirectAttributes flash) {

        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());

        // Verificamos que la contraseña actual sea correcta
        if (!passwordEncoder.matches(passwordActual, usuario.getPassword())) {
            flash.addFlashAttribute("errorPassword",
                    "La contraseña actual es incorrecta.");
            return "redirect:/perfil";
        }

        // Verificamos que las nuevas contraseñas coincidan
        if (!passwordNueva.equals(passwordConfirm)) {
            flash.addFlashAttribute("errorPassword",
                    "Las contraseñas nuevas no coinciden.");
            return "redirect:/perfil";
        }

        if (!PasswordStrengthUtil.isStrong(passwordNueva)) {
            flash.addFlashAttribute("errorPassword",
                    "La contraseña debe tener al menos 8 caracteres e incluir mayúsculas, minúsculas, números y símbolos.");
            return "redirect:/perfil";
        }

        usuario.setPassword(passwordEncoder.encode(passwordNueva));
        usuarioService.guardarActualizado(usuario);

        flash.addFlashAttribute("exitoPassword",
                "Contraseña cambiada correctamente.");
        return "redirect:/perfil";
    }
}