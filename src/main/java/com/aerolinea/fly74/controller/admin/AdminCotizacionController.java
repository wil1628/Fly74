package com.aerolinea.fly74.controller.admin;

import com.aerolinea.fly74.model.Cotizacion;
import com.aerolinea.fly74.service.CotizacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin/cotizaciones")
@RequiredArgsConstructor
public class AdminCotizacionController {

        private final CotizacionService cotizacionService;

        @GetMapping
        public String listar(
                        @RequestParam(required = false) String estado,
                        Model model) {

                if (estado != null && !estado.isBlank()) {
                        model.addAttribute("cotizaciones",
                                        cotizacionService.obtenerPorEstado(
                                                        Cotizacion.EstadoCotizacion.valueOf(estado)));
                        model.addAttribute("estadoFiltro", estado);
                } else {
                        model.addAttribute("cotizaciones",
                                        cotizacionService.obtenerTodas());
                        model.addAttribute("estadoFiltro", "TODAS");
                }

                model.addAttribute("estados",
                                Cotizacion.EstadoCotizacion.values());
                return "admin/cotizaciones/lista";
        }

        @GetMapping("/{id}")
        public String detalle(@PathVariable Long id, Model model) {
                model.addAttribute("cotizacion",
                                cotizacionService.obtenerPorId(id));
                return "admin/cotizaciones/detalle";
        }

        @PostMapping("/{id}/responder")
        public String responder(
                        @PathVariable Long id,
                        @RequestParam String respuestaAdmin,
                        @RequestParam(required = false) BigDecimal precioOfertado,
                        RedirectAttributes flash) {

                cotizacionService.responder(id, respuestaAdmin, precioOfertado);
                flash.addFlashAttribute("exito",
                                "Respuesta enviada al solicitante por correo.");
                return "redirect:/admin/cotizaciones";
        }

        @PostMapping("/{id}/cancelar")
        public String cancelar(@PathVariable Long id,
                        RedirectAttributes flash) {
                cotizacionService.cancelar(id);
                flash.addFlashAttribute("exito",
                                "Cotización cancelada.");
                return "redirect:/admin/cotizaciones";
        }
}