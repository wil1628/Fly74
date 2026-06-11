package com.aerolinea.fly74.controller;

import com.aerolinea.fly74.model.Piloto;
import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.repository.PilotoRepository;
import com.aerolinea.fly74.util.PasswordStrengthUtil;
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
@RequestMapping("/piloto")
@RequiredArgsConstructor
public class PilotoPerfilController {

        private final UsuarioService usuarioService;
        private final PilotoService pilotoService;
        private final PilotoRepository pilotoRepository;
        private final FileStorageService fileStorageService;
        private final PasswordEncoder passwordEncoder;
        private final AdminVueloService adminVueloService;

        // Perfil piloto: muestra sus datos y vuelos asignados
        @GetMapping("/perfil")
        public String perfil(Model model, Authentication auth) {

                Usuario usuario = usuarioService.buscarPorEmail(auth.getName());

                // Buscamos el registro de piloto vinculado a este usuario
                Piloto piloto = pilotoRepository
                                .findByUsuarioId(usuario.getId())
                                .orElse(null);

                model.addAttribute("usuario", usuario);
                model.addAttribute("piloto", piloto);

                if (piloto != null) {
                        model.addAttribute("vuelos",
                                        adminVueloService.obtenerPorPiloto(piloto.getId()));
                } else {
                        // Lista vacía para que la vista no falle
                        model.addAttribute("vuelos", java.util.List.of());
                }

                return "perfil/piloto";
        }

        // Actualiza la biografía y teléfono del piloto
        @PostMapping("/perfil/actualizar")
        public String actualizarBiografia(
                        @RequestParam String biografia,
                        @RequestParam String telefono,
                        Authentication auth,
                        RedirectAttributes flash) {

                Usuario usuario = usuarioService.buscarPorEmail(auth.getName());

                Piloto piloto = pilotoRepository
                                .findByUsuarioId(usuario.getId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Piloto no encontrado."));

                piloto.setBiografia(biografia);
                piloto.setTelefono(telefono);
                pilotoRepository.save(piloto);

                flash.addFlashAttribute("exito",
                                "Perfil actualizado correctamente.");
                return "redirect:/piloto/perfil";
        }

        // Actualiza la foto de perfil
        @PostMapping("/perfil/foto")
        public String actualizarFoto(
                        @RequestParam MultipartFile foto,
                        Authentication auth,
                        RedirectAttributes flash) {

                try {
                        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());

                        Piloto piloto = pilotoRepository
                                        .findByUsuarioId(usuario.getId())
                                        .orElseThrow();

                        if (piloto.getFotoPerfil() != null) {
                                fileStorageService.eliminar(piloto.getFotoPerfil());
                        }

                        piloto.setFotoPerfil(
                                        fileStorageService.guardar(foto, "pilotos"));
                        pilotoRepository.save(piloto);

                        flash.addFlashAttribute("exito",
                                        "Foto actualizada correctamente.");

                } catch (Exception e) {
                        flash.addFlashAttribute("error",
                                        "Error al subir la foto: " + e.getMessage());
                }
                return "redirect:/piloto/perfil";
        }

        // Camnbio de contraseña
        @PostMapping("/perfil/password")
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
                                        "La contraseña actual es incorrecta.");
                        return "redirect:/piloto/perfil";
                }

                if (!passwordNueva.equals(passwordConfirm)) {
                        flash.addFlashAttribute("errorPassword",
                                        "Las contraseñas nuevas no coinciden.");
                        return "redirect:/piloto/perfil";
                }

                if (!PasswordStrengthUtil.isStrong(passwordNueva)) {
                        flash.addFlashAttribute("errorPassword",
                                        "La contraseña debe tener al menos 8 caracteres e incluir mayúsculas, minúsculas, números y símbolos.");
                        return "redirect:/piloto/perfil";
                }

                usuario.setPassword(passwordEncoder.encode(passwordNueva));
                usuarioService.guardarActualizado(usuario);

                flash.addFlashAttribute("exitoPassword",
                                "Contraseña cambiada correctamente.");
                return "redirect:/piloto/perfil";
        }
}