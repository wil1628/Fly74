package com.aerolinea.fly74.controller;

import com.aerolinea.fly74.service.AeropuertoService;
import com.aerolinea.fly74.service.VueloService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class VueloController {

        private final VueloService vueloService;
        private final AeropuertoService aeropuertoService;

        @GetMapping("/vuelos")
        public String listarVuelos(Model model) {
                model.addAttribute("vuelos",
                                vueloService.obtenerDisponibles());
                model.addAttribute("aeropuertos",
                                aeropuertoService.obtenerTodos());
                model.addAttribute("origenId", null);
                model.addAttribute("destinoId", null);
                return "public/vuelos";
        }

        @GetMapping("/vuelos/buscar")
        public String buscarVuelos(
                        @RequestParam(required = false) Long origenId,
                        @RequestParam(required = false) Long destinoId,
                        Model model) {
                model.addAttribute("vuelos",
                                vueloService.buscar(origenId, destinoId));
                model.addAttribute("aeropuertos",
                                aeropuertoService.obtenerTodos());
                model.addAttribute("origenId", origenId);
                model.addAttribute("destinoId", destinoId);
                return "public/vuelos";
        }

        @GetMapping("/vuelos/{id}")
        public String detalleVuelo(
                        @PathVariable Long id, Model model) {
                model.addAttribute("vuelo",
                                vueloService.obtenerPorId(id));
                return "public/vuelo-detalle";
        }
}