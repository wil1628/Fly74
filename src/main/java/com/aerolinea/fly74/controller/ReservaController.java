package com.aerolinea.fly74.controller;

import com.aerolinea.fly74.model.*;
import com.aerolinea.fly74.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reservas")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService reservaService;
    private final VueloService vueloService;
    private final PagoService pagoService;
    private final UsuarioService usuarioService;

    // Muestra el resumen de la reserva antes de crearla
    @GetMapping("/nueva/{vueloId}")
    public String mostrarResumen(
            @PathVariable Long vueloId,
            Model model,
            Authentication auth) {

        Vuelo vuelo = vueloService.obtenerPorId(vueloId);

        // Verificamos que el vuelo siga disponible
        if (vuelo.getEstado() != Vuelo.EstadoVuelo.DISPONIBLE) {
            return "redirect:/vuelos?noDisponible=true";
        }

        model.addAttribute("vuelo", vuelo);
        return "reservas/resumen";
    }

    // Crea la reserva y redirige al pago
    @PostMapping("/crear/{vueloId}")
    public String crearReserva(
            @PathVariable Long vueloId,
            @RequestParam(required = false) String notas,
            Authentication auth,
            RedirectAttributes flash) {

        try {
            Vuelo vuelo = vueloService.obtenerPorId(vueloId);
            Usuario cliente = usuarioService.buscarPorEmail(auth.getName());

            Reserva reserva = reservaService.crear(vuelo, cliente, notas);

            // Redirigimos al formulario de pago con el ID de la reserva
            return "redirect:/reservas/pago/" + reserva.getId();

        } catch (IllegalStateException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/vuelos";
        }
    }

    // Muestra el formulario de pago para una reserva específica
    @GetMapping("/pago/{reservaId}")
    public String mostrarPago(
            @PathVariable Long reservaId,
            Model model,
            Authentication auth) {

        Reserva reserva = reservaService.obtenerPorId(reservaId);

        // Seguridad: solo el dueño de la reserva puede pagar
        if (!reserva.getCliente().getEmail().equals(auth.getName())) {
            return "redirect:/perfil";
        }

        model.addAttribute("reserva", reserva);
        model.addAttribute("metodosPago", Pago.MetodoPago.values());
        return "reservas/pago";
    }

    // Procesa el pago de la reserva
    @PostMapping("/pago/{reservaId}/procesar")
    public String procesarPago(
            @PathVariable Long reservaId,
            @RequestParam String numeroTarjeta,
            @RequestParam String nombreTarjeta,
            @RequestParam String vencimiento,
            @RequestParam String cvv,
            @RequestParam Pago.MetodoPago metodoPago,
            Authentication auth,
            Model model) {

        Reserva reserva = reservaService.obtenerPorId(reservaId);

        // Seguridad: verificamos que sea el dueño
        if (!reserva.getCliente().getEmail().equals(auth.getName())) {
            return "redirect:/perfil";
        }

        // Procesamos el pago simulado
        Pago pago = pagoService.procesarPago(
                reserva, numeroTarjeta, nombreTarjeta, metodoPago);

        model.addAttribute("pago", pago);
        model.addAttribute("reserva", reserva);
        return "reservas/resultado-pago";
    }
}