package com.aerolinea.fly74.controller.admin;

import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/perfil")
@RequiredArgsConstructor
public class AdminPerfilController {

    private final UsuarioService usuarioService;
    private final FileStorageService fileStorageService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public String perfil(Model model, Authentication auth) {
        model.addAttribute("usuario",
                usuarioService.buscarPorEmail(auth.getName()));
        return "perfil/admin";
    }

    @PostMapping("/actualizar")
    public String actualizar(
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
        return "redirect:/admin/perfil";
    }

    @PostMapping("/foto")
    public String actualizarFoto(
            @RequestParam MultipartFile foto,
            Authentication auth,
            RedirectAttributes flash) {
        try {
            Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
            if (usuario.getFotoPerfil() != null) {
                fileStorageService.eliminar(usuario.getFotoPerfil());
            }
            usuario.setFotoPerfil(
                    fileStorageService.guardar(foto, "usuarios"));
            usuarioService.guardarActualizado(usuario);
            flash.addFlashAttribute("exito", "Foto actualizada.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/perfil";
    }

    @PostMapping("/password")
    public String cambiarPassword(
            @RequestParam String passwordActual,
            @RequestParam String passwordNueva,
            @RequestParam String passwordConfirm,
            Authentication auth,
            RedirectAttributes flash) {

        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());

        if (!passwordEncoder.matches(passwordActual,
                usuario.getPassword())) {
            flash.addFlashAttribute("errorPassword",
                    "Contraseña actual incorrecta.");
            return "redirect:/admin/perfil";
        }
        if (!passwordNueva.equals(passwordConfirm)) {
            flash.addFlashAttribute("errorPassword",
                    "Las contraseñas no coinciden.");
            return "redirect:/admin/perfil";
        }
        if (passwordNueva.length() < 8) {
            flash.addFlashAttribute("errorPassword",
                    "Mínimo 8 caracteres.");
            return "redirect:/admin/perfil";
        }

        usuario.setPassword(passwordEncoder.encode(passwordNueva));
        usuarioService.guardarActualizado(usuario);
        flash.addFlashAttribute("exitoPassword",
                "Contraseña cambiada correctamente.");
        return "redirect:/admin/perfil";
    }
}