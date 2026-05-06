package com.aerolinea.fly74.controller.admin;

import com.aerolinea.fly74.service.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/reservas")
@RequiredArgsConstructor
public class AdminReservaController {

    private final ReservaService reservaService;

    // Listar todas las reservas
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("reservas",
                reservaService.obtenerTodas());
        return "admin/reservas/lista";
    }

    // Detalle de una reserva
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("reserva",
                reservaService.obtenerPorId(id));
        return "admin/reservas/detalle";
    }

    // Cancelar una reserva
    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id,
            RedirectAttributes flash) {
        try {
            reservaService.cancelar(id);
            flash.addFlashAttribute("exito",
                    "Reserva cancelada y vuelo liberado.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/reservas";
    }

    // Marcar la reserva como completada
    @PostMapping("/{id}/completar")
    public String completar(@PathVariable Long id,
            RedirectAttributes flash) {
        try {
            reservaService.completar(id);
            flash.addFlashAttribute("exito",
                    "Reserva marcada como completada.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/reservas";
    }
}