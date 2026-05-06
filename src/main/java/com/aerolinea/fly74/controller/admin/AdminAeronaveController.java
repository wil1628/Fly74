package com.aerolinea.fly74.controller.admin;

import com.aerolinea.fly74.model.Aeronave;
import com.aerolinea.fly74.service.AeronaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/aeronaves")
@RequiredArgsConstructor
public class AdminAeronaveController {

    private final AeronaveService aeronaveService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("aeronaves",
                aeronaveService.obtenerTodas());
        return "admin/aeronaves/lista";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("aeronave", new Aeronave());
        model.addAttribute("estados",
                Aeronave.EstadoAeronave.values());
        return "admin/aeronaves/formulario";
    }

    @GetMapping("/editar/{id}")
    public String formularioEditar(@PathVariable Long id,
            Model model) {
        model.addAttribute("aeronave",
                aeronaveService.obtenerPorId(id));
        model.addAttribute("estados",
                Aeronave.EstadoAeronave.values());
        return "admin/aeronaves/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Aeronave aeronave,
            @RequestParam(value = "fotoFile", required = false) MultipartFile foto,
            RedirectAttributes flash) {
        try {
            aeronaveService.guardar(aeronave, foto);
            flash.addFlashAttribute("exito",
                    "Aeronave guardada correctamente.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/aeronaves";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
            RedirectAttributes flash) {
        try {
            aeronaveService.eliminar(id);
            flash.addFlashAttribute("exito", "Aeronave eliminada.");
        } catch (Exception e) {
            flash.addFlashAttribute("error",
                    "No se puede eliminar: tiene vuelos asociados.");
        }
        return "redirect:/admin/aeronaves";
    }
}
