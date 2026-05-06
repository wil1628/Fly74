package com.aerolinea.fly74.controller.admin;

import com.aerolinea.fly74.model.Aeropuerto;
import com.aerolinea.fly74.service.AeropuertoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/aeropuertos")
@RequiredArgsConstructor
public class AdminAeropuertoController {

    private final AeropuertoService aeropuertoService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("aeropuertos",
                aeropuertoService.obtenerTodos());
        return "admin/aeropuertos/lista";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("aeropuerto", new Aeropuerto());
        model.addAttribute("tipos",
                Aeropuerto.TipoAeropuerto.values());
        model.addAttribute("provincias",
                Aeropuerto.Provincia.values());
        return "admin/aeropuertos/formulario";
    }

    @GetMapping("/editar/{id}")
    public String formularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("aeropuerto",
                aeropuertoService.obtenerPorId(id));
        model.addAttribute("tipos",
                Aeropuerto.TipoAeropuerto.values());
        model.addAttribute("provincias",
                Aeropuerto.Provincia.values());
        return "admin/aeropuertos/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Aeropuerto aeropuerto,
            @RequestParam(value = "fotoFile", required = false) MultipartFile fotoFile,
            RedirectAttributes flash) {
        try {
            aeropuertoService.guardar(aeropuerto, fotoFile);
            flash.addFlashAttribute("exito",
                    "Aeropuerto guardado correctamente.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/aeropuertos";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
            RedirectAttributes flash) {
        try {
            aeropuertoService.eliminar(id);
            flash.addFlashAttribute("exito",
                    "Aeropuerto eliminado.");
        } catch (Exception e) {
            flash.addFlashAttribute("error",
                    "No se puede eliminar: tiene vuelos asociados.");
        }
        return "redirect:/admin/aeropuertos";
    }
}