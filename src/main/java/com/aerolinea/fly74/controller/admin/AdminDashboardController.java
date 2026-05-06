package com.aerolinea.fly74.controller.admin;

import com.aerolinea.fly74.model.Cotizacion;
import com.aerolinea.fly74.model.Pago;
import com.aerolinea.fly74.model.Vuelo;
import com.aerolinea.fly74.repository.*;
import com.aerolinea.fly74.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

        private final UsuarioRepository usuarioRepository;
        private final VueloRepository vueloRepository;
        private final ReservaRepository reservaRepository;
        private final CotizacionRepository cotizacionRepository;
        private final PagoRepository pagoRepository;

        // Los dos beans nuevos — Spring los inyecta automáticamente
        private final ReporteService reporteService;

        @GetMapping("/dashboard")
        public String dashboard(Model model) {

                // ── Stats que ya tenías ────────────────────────────────
                model.addAttribute("totalUsuarios",
                                usuarioRepository.count());
                model.addAttribute("vuelosDisponibles",
                                vueloRepository.findByEstado(
                                                Vuelo.EstadoVuelo.DISPONIBLE).size());
                model.addAttribute("totalReservas",
                                reservaRepository.count());
                model.addAttribute("cotizacionesPendientes",
                                cotizacionRepository
                                                .findByEstadoOrderByFechaSolicitudDesc(
                                                                Cotizacion.EstadoCotizacion.PENDIENTE)
                                                .size());

                // ── Stats de pagos que ya tenías ──────────────────────
                model.addAttribute("totalRecaudado",
                                pagoRepository.totalRecaudado());
                model.addAttribute("pagosAprobados",
                                pagoRepository.countByEstado(Pago.EstadoPago.APROBADO));
                model.addAttribute("pagosRechazados",
                                pagoRepository.countByEstado(Pago.EstadoPago.RECHAZADO));

                // ── Listas que ya tenías ───────────────────────────────
                model.addAttribute("ultimasCotizaciones",
                                cotizacionRepository
                                                .findByEstadoOrderByFechaSolicitudDesc(
                                                                Cotizacion.EstadoCotizacion.PENDIENTE)
                                                .stream().limit(5).toList());

                model.addAttribute("ultimosPagos",
                                pagoRepository.ultimosPagosAprobados()
                                                .stream().limit(5).toList());

                // ── NUEVO: Datos para gráficas Chart.js ───────────────
                // Ingresos por mes (últimos 6 meses)
                Map<String, java.math.BigDecimal> ingresos = reporteService.ingresosPorMes();
                model.addAttribute("mesesLabels", ingresos.keySet().toArray());
                model.addAttribute("mesesIngresos", ingresos.values().toArray());

                // Reservas por mes (últimos 6 meses)
                Map<String, Long> reservasMes = reporteService.reservasPorMes();
                model.addAttribute("reservasMesLabels", reservasMes.keySet().toArray());
                model.addAttribute("reservasMesValores", reservasMes.values().toArray());

                // Top 5 destinos más solicitados
                Map<String, Long> destinos = reporteService.vuelosPorDestino();
                model.addAttribute("destinosLabels", destinos.keySet().toArray());
                model.addAttribute("destinosValores", destinos.values().toArray());

                // Reservas por estado (donut)
                Map<String, Long> estadosReserva = reporteService.reservasPorEstado();
                model.addAttribute("estadosReservaLabels", estadosReserva.keySet().toArray());
                model.addAttribute("estadosReservaValores", estadosReserva.values().toArray());

                // Métodos de pago (pie)
                Map<String, Long> metodosPago = reporteService.pagosPorMetodo();
                model.addAttribute("metodosPagoLabels", metodosPago.keySet().toArray());
                model.addAttribute("metodosPagoValores", metodosPago.values().toArray());

                // Stats generales para tarjetas de usuarios y vuelos
                model.addAttribute("statsGenerales",
                                reporteService.estadisticasGenerales());

                return "admin/dashboard";
        }
}
