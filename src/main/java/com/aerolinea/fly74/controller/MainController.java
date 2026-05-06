package com.aerolinea.fly74.controller;

import com.aerolinea.fly74.service.AeronaveService;
import com.aerolinea.fly74.service.AeropuertoService;
import com.aerolinea.fly74.service.PilotoService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class MainController {

        private final AeropuertoService aeropuertoService;
        private final AeronaveService aeronaveService;
        private final PilotoService pilotoService;

        @GetMapping("/")
        public String home(Model model) {
                model.addAttribute("aeropuertos",
                                aeropuertoService.obtenerTodos());

                model.addAttribute("destinos",
                                aeropuertoService.obtenerTodos());

                model.addAttribute("aeronaves",
                                aeronaveService.obtenerTodas());

                model.addAttribute("pilotos",
                                pilotoService.obtenerTodos());
                return "public/home";
        }
}