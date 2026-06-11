package com.aerolinea.fly74.controller.admin;

import com.aerolinea.fly74.model.Pago;
import com.aerolinea.fly74.model.Reserva;
import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.model.Vuelo;
import com.aerolinea.fly74.repository.PagoRepository;
import com.aerolinea.fly74.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/admin/pagos")
@RequiredArgsConstructor
public class AdminPagoController {

        private final PagoRepository pagoRepository;
        private final ReservaRepository reservaRepository;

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
                                pagoRepository.countByEstado(Pago.EstadoPago.PENDIENTE)
                                                + reservaRepository.findPendientesSinPagoOrderByFechaReservaDesc()
                                                                .size());

                String estadoFiltro = estado != null && !estado.isBlank()
                                ? estado
                                : "TODOS";

                model.addAttribute("pagos", obtenerFilas(estadoFiltro));
                model.addAttribute("estadoFiltro", estadoFiltro);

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

        private List<PagoFila> obtenerFilas(String estadoFiltro) {
                List<PagoFila> filas = new ArrayList<>();

                if ("TODOS".equals(estadoFiltro)) {
                        pagoRepository.findAllByOrderByFechaPagoDesc()
                                        .forEach(pago -> filas.add(PagoFila.desdePago(pago)));
                        reservaRepository.findPendientesSinPagoOrderByFechaReservaDesc()
                                        .forEach(reserva -> filas.add(PagoFila.desdeReservaPendiente(reserva)));
                } else if (Pago.EstadoPago.PENDIENTE.name().equals(estadoFiltro)) {
                        pagoRepository.findByEstadoOrderByFechaPagoDesc(Pago.EstadoPago.PENDIENTE)
                                        .forEach(pago -> filas.add(PagoFila.desdePago(pago)));
                        reservaRepository.findPendientesSinPagoOrderByFechaReservaDesc()
                                        .forEach(reserva -> filas.add(PagoFila.desdeReservaPendiente(reserva)));
                } else {
                        Pago.EstadoPago estado = Pago.EstadoPago.valueOf(estadoFiltro);
                        pagoRepository.findByEstadoOrderByFechaPagoDesc(estado)
                                        .forEach(pago -> filas.add(PagoFila.desdePago(pago)));
                }

                filas.sort(Comparator.comparing(PagoFila::getFechaOrden,
                                Comparator.nullsLast(Comparator.reverseOrder())));
                return filas;
        }

        public static class PagoFila {
                private final Long pagoId;
                private final Long reservaId;
                private final String referencia;
                private final String clienteNombre;
                private final String clienteEmail;
                private final String origen;
                private final String destino;
                private final String metodo;
                private final String tarjeta;
                private final BigDecimal monto;
                private final LocalDateTime fecha;
                private final String estado;
                private final boolean tienePago;
                private final boolean reembolsable;

                private PagoFila(Long pagoId, Long reservaId, String referencia,
                                String clienteNombre, String clienteEmail,
                                String origen, String destino, String metodo,
                                String tarjeta, BigDecimal monto, LocalDateTime fecha,
                                String estado, boolean tienePago, boolean reembolsable) {
                        this.pagoId = pagoId;
                        this.reservaId = reservaId;
                        this.referencia = referencia;
                        this.clienteNombre = clienteNombre;
                        this.clienteEmail = clienteEmail;
                        this.origen = origen;
                        this.destino = destino;
                        this.metodo = metodo;
                        this.tarjeta = tarjeta;
                        this.monto = monto;
                        this.fecha = fecha;
                        this.estado = estado;
                        this.tienePago = tienePago;
                        this.reembolsable = reembolsable;
                }

                static PagoFila desdePago(Pago pago) {
                        Reserva reserva = pago.getReserva();
                        Usuario cliente = reserva != null ? reserva.getCliente() : null;
                        Vuelo vuelo = reserva != null ? reserva.getVuelo() : null;

                        return new PagoFila(
                                        pago.getId(),
                                        reserva != null ? reserva.getId() : null,
                                        pago.getReferencia(),
                                        nombreCliente(cliente),
                                        cliente != null ? cliente.getEmail() : "",
                                        origen(vuelo),
                                        destino(vuelo),
                                        pago.getMetodoPago() != null
                                                        ? pago.getMetodoPago().name().replace('_', ' ')
                                                        : "-",
                                        pago.getUltimos4Digitos() != null
                                                        ? "**** " + pago.getUltimos4Digitos()
                                                        : "-",
                                        pago.getMonto(),
                                        pago.getFechaPago(),
                                        pago.getEstado().name(),
                                        true,
                                        pago.getEstado() == Pago.EstadoPago.APROBADO);
                }

                static PagoFila desdeReservaPendiente(Reserva reserva) {
                        Usuario cliente = reserva.getCliente();
                        Vuelo vuelo = reserva.getVuelo();

                        return new PagoFila(
                                        null,
                                        reserva.getId(),
                                        "RES-" + reserva.getId(),
                                        nombreCliente(cliente),
                                        cliente != null ? cliente.getEmail() : "",
                                        origen(vuelo),
                                        destino(vuelo),
                                        "PENDIENTE",
                                        "-",
                                        vuelo != null ? vuelo.getPrecioTrayecto() : null,
                                        reserva.getFechaReserva(),
                                        Pago.EstadoPago.PENDIENTE.name(),
                                        false,
                                        false);
                }

                private static String nombreCliente(Usuario cliente) {
                        return cliente != null
                                        ? cliente.getNombre() + " " + cliente.getApellidos()
                                        : "Sin cliente";
                }

                private static String origen(Vuelo vuelo) {
                        return vuelo != null && vuelo.getOrigen() != null
                                        ? vuelo.getOrigen().getCodigoIATA()
                                        : "-";
                }

                private static String destino(Vuelo vuelo) {
                        return vuelo != null && vuelo.getDestino() != null
                                        ? vuelo.getDestino().getCodigoIATA()
                                        : "-";
                }

                LocalDateTime getFechaOrden() {
                        return fecha;
                }

                public Long getPagoId() {
                        return pagoId;
                }

                public Long getReservaId() {
                        return reservaId;
                }

                public String getReferencia() {
                        return referencia;
                }

                public String getClienteNombre() {
                        return clienteNombre;
                }

                public String getClienteEmail() {
                        return clienteEmail;
                }

                public String getOrigen() {
                        return origen;
                }

                public String getDestino() {
                        return destino;
                }

                public String getMetodo() {
                        return metodo;
                }

                public String getTarjeta() {
                        return tarjeta;
                }

                public BigDecimal getMonto() {
                        return monto;
                }

                public LocalDateTime getFecha() {
                        return fecha;
                }

                public String getEstado() {
                        return estado;
                }

                public boolean isTienePago() {
                        return tienePago;
                }

                public boolean isReembolsable() {
                        return reembolsable;
                }
        }
}
