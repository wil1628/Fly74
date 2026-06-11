package com.aerolinea.fly74.controller.admin;

import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.repository.UsuarioRepository;
import com.aerolinea.fly74.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/usuarios")
@RequiredArgsConstructor
public class AdminUsuarioController {

        private final UsuarioRepository usuarioRepository;
        private final UsuarioService usuarioService;

        @GetMapping
        public String listar(Model model) {
                model.addAttribute("usuarios",
                                usuarioRepository.findAll());
                return "admin/usuarios/lista";
        }

        // El admin puede cambiar el rol y estado de cualquier usuario
        @PostMapping("/{id}/estado")
        public String cambiarEstado(
                        @PathVariable Long id,
                        @RequestParam Usuario.EstadoCuenta estado,
                        RedirectAttributes flash) {

                Usuario usuario = usuarioRepository.findById(id)
                                .orElseThrow();
                usuario.setEstado(estado);
                usuarioRepository.save(usuario);

                flash.addFlashAttribute("exito",
                                "Estado del usuario actualizado.");
                return "redirect:/admin/usuarios";
        }

        @PostMapping("/{id}/rol")
        public String cambiarRol(
                        @PathVariable Long id,
                        @RequestParam Usuario.Rol rol,
                        RedirectAttributes flash) {

                Usuario usuario = usuarioRepository.findById(id)
                                .orElseThrow();
                usuario.setRol(rol);
                usuarioRepository.save(usuario);

                flash.addFlashAttribute("exito",
                                "Rol del usuario actualizado.");
                return "redirect:/admin/usuarios";
        }

        @PostMapping("/{id}/eliminar")
        public String eliminar(@PathVariable Long id,
                        RedirectAttributes flash) {
                try {
                        usuarioService.eliminarDesdeAdmin(id);
                        flash.addFlashAttribute("exito", "Usuario eliminado.");
                } catch (Exception e) {
                        flash.addFlashAttribute("error", e.getMessage());
                }
                return "redirect:/admin/usuarios";
        }
}
