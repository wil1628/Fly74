package com.aerolinea.fly74.controller.admin;

import com.aerolinea.fly74.model.*;
import com.aerolinea.fly74.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/vuelos")
@RequiredArgsConstructor
public class AdminVueloController {

    private final AdminVueloService adminVueloService;
    private final AeropuertoService aeropuertoService;
    private final AeronaveService aeronaveService;
    private final PilotoService pilotoService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("vuelos", adminVueloService.obtenerTodos());
        return "admin/vuelos/lista";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("vuelo", new Vuelo());
        poblarSelectores(model);
        return "admin/vuelos/formulario";
    }

    @GetMapping("/editar/{id}")
    public String formularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("vuelo", adminVueloService.obtenerPorId(id));
        poblarSelectores(model);
        return "admin/vuelos/formulario";
    }

    // Guardar nuevo vuelo o actualizar existente
    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Vuelo vuelo,
            @RequestParam Long origenId,
            @RequestParam Long destinoId,
            @RequestParam Long aeronaveId,
            @RequestParam Long pilotoId,
            RedirectAttributes flash) {
        try {
            // Asigna las entidades relacionadas
            vuelo.setOrigen(aeropuertoService.obtenerPorId(origenId));
            vuelo.setDestino(aeropuertoService.obtenerPorId(destinoId));
            vuelo.setAeronave(aeronaveService.obtenerPorId(aeronaveId));
            vuelo.setPiloto(pilotoService.obtenerPorId(pilotoId));

            adminVueloService.guardar(vuelo);
            flash.addFlashAttribute("exito",
                    "Vuelo guardado correctamente.");
        } catch (Exception e) {
            flash.addFlashAttribute("error",
                    "Error al guardar: " + e.getMessage());
        }
        return "redirect:/admin/vuelos";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
            RedirectAttributes flash) {
        try {
            adminVueloService.eliminar(id);
            flash.addFlashAttribute("exito", "Vuelo eliminado.");
        } catch (Exception e) {
            flash.addFlashAttribute("error",
                    "No se puede eliminar: tiene reservas asociadas.");
        }
        return "redirect:/admin/vuelos";
    }

    @PostMapping("/estado/{id}")
    public String cambiarEstado(
            @PathVariable Long id,
            @RequestParam Vuelo.EstadoVuelo estado,
            RedirectAttributes flash) {
        adminVueloService.cambiarEstado(id, estado);
        flash.addFlashAttribute("exito", "Estado actualizado.");
        return "redirect:/admin/vuelos";
    }

    private void poblarSelectores(Model model) {
        model.addAttribute("aeropuertos",
                aeropuertoService.obtenerTodos());
        model.addAttribute("aeronaves",
                aeronaveService.obtenerTodas());
        model.addAttribute("pilotos",
                pilotoService.obtenerTodos());
        model.addAttribute("tiposVuelo",
                Vuelo.TipoVuelo.values());
        model.addAttribute("estadosVuelo",
                Vuelo.EstadoVuelo.values());
    }
}