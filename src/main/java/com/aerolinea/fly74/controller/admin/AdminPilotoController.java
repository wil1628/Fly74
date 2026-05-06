package com.aerolinea.fly74.controller.admin;

import com.aerolinea.fly74.model.Piloto;
import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.repository.UsuarioRepository;
import com.aerolinea.fly74.service.PilotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/pilotos")
@RequiredArgsConstructor
public class AdminPilotoController {

    private final PilotoService pilotoService;
    private final UsuarioRepository usuarioRepository;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("pilotos", pilotoService.obtenerTodos());
        return "admin/pilotos/lista";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("piloto", new Piloto());
        model.addAttribute("licencias", Piloto.Licencia.values());
        model.addAttribute("estados", Piloto.EstadoPiloto.values());
        // Usuarios con rol PILOTO para vincular
        model.addAttribute("usuariosPiloto",
                usuarioRepository.findByRol(Usuario.Rol.PILOTO));
        return "admin/pilotos/formulario";
    }

    @GetMapping("/editar/{id}")
    public String formularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("piloto", pilotoService.obtenerPorId(id));
        model.addAttribute("licencias", Piloto.Licencia.values());
        model.addAttribute("estados", Piloto.EstadoPiloto.values());
        model.addAttribute("usuariosPiloto",
                usuarioRepository.findByRol(Usuario.Rol.PILOTO));
        return "admin/pilotos/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Piloto piloto,
            @RequestParam(value = "foto", required = false) MultipartFile foto,
            @RequestParam(value = "usuarioId", required = false) Long usuarioId,
            RedirectAttributes flash) {
        try {
            // Asigna el usuario si se selecciono uno en el formulario
            if (usuarioId != null) {
                usuarioRepository.findById(usuarioId)
                        .ifPresent(piloto::setUsuario);
            }
            pilotoService.guardar(piloto, foto);
            flash.addFlashAttribute("exito",
                    "Piloto guardado correctamente.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/pilotos";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
            RedirectAttributes flash) {
        try {
            pilotoService.eliminar(id);
            flash.addFlashAttribute("exito", "Piloto eliminado.");
        } catch (Exception e) {
            flash.addFlashAttribute("error",
                    "No se puede eliminar: tiene vuelos asociados.");
        }
        return "redirect:/admin/pilotos";
    }
}