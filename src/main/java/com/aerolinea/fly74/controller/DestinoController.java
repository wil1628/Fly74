package com.aerolinea.fly74.controller;

import com.aerolinea.fly74.service.AeropuertoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor
public class DestinoController {

    private final AeropuertoService aeropuertoService;

    // Listado de destinos
    @GetMapping("/destinos")
    public String destinos(Model model) {
        model.addAttribute("aeropuertos",
                aeropuertoService.obtenerTodos());
        return "public/destinos";
    }

    // Detalle de un destino
    @GetMapping("/destinos/{id}")
    public String detalleDestino(@PathVariable Long id, Model model) {
        model.addAttribute("aeropuerto",
                aeropuertoService.obtenerPorId(id));
        return "public/destino-detalle";
    }
}