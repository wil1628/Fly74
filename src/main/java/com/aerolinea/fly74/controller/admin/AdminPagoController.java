package com.aerolinea.fly74.controller.admin;

import com.aerolinea.fly74.model.Pago;
import com.aerolinea.fly74.repository.PagoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/pagos")
@RequiredArgsConstructor
public class AdminPagoController {

        private final PagoRepository pagoRepository;

        @GetMapping
        public String listar(
                        @RequestParam(required = false) String estado,
                        Model model) {

                // Estadísticas generales
                model.addAttribute("totalRecaudado",
                                pagoRepository.totalRecaudado());
                model.addAttribute("totalAprobados",
                                pagoRepository.countByEstado(Pago.EstadoPago.APROBADO));
                model.addAttribute("totalRechazados",
                                pagoRepository.countByEstado(Pago.EstadoPago.RECHAZADO));
                model.addAttribute("totalReembolsados",
                                pagoRepository.countByEstado(Pago.EstadoPago.REEMBOLSADO));
                model.addAttribute("totalPendientes",
                                pagoRepository.countByEstado(Pago.EstadoPago.PENDIENTE));

                // Lista filtrada o completa
                if (estado != null && !estado.isBlank()) {
                        model.addAttribute("pagos",
                                        pagoRepository.findByEstadoOrderByFechaPagoDesc(
                                                        Pago.EstadoPago.valueOf(estado)));
                        model.addAttribute("estadoFiltro", estado);
                } else {
                        model.addAttribute("pagos",
                                        pagoRepository.findAllByOrderByFechaPagoDesc());
                        model.addAttribute("estadoFiltro", "TODOS");
                }

                model.addAttribute("estados", Pago.EstadoPago.values());
                return "admin/pagos/lista";
        }

        @GetMapping("/{id}")
        public String detalle(@PathVariable Long id, Model model) {
                Pago pago = pagoRepository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Pago no encontrado: " + id));
                model.addAttribute("pago", pago);
                return "admin/pagos/detalle";
        }

        // Acción para reembolsar un pago aprobado
        @PostMapping("/{id}/reembolsar")
        public String reembolsar(@PathVariable Long id,
                        RedirectAttributes flash) {
                Pago pago = pagoRepository.findById(id)
                                .orElseThrow();

                if (pago.getEstado() != Pago.EstadoPago.APROBADO) {
                        flash.addFlashAttribute("error",
                                        "Solo se pueden reembolsar pagos aprobados.");
                        return "redirect:/admin/pagos";
                }

                pago.setEstado(Pago.EstadoPago.REEMBOLSADO);
                pagoRepository.save(pago);

                flash.addFlashAttribute("exito",
                                "Pago #" + pago.getReferencia()
                                                + " marcado como reembolsado.");
                return "redirect:/admin/pagos";
        }
}