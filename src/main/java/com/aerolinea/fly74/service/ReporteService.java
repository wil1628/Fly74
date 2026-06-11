package com.aerolinea.fly74.service;

import com.aerolinea.fly74.model.*;
import com.aerolinea.fly74.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteService {

        private final PagoRepository pagoRepository;
        private final ReservaRepository reservaRepository;
        private final VueloRepository vueloRepository;
        private final UsuarioRepository usuarioRepository;
        private final CotizacionRepository cotizacionRepository;

        // Ingresos por mes de los últimos 6 meses.
        public Map<String, BigDecimal> ingresosPorMes() {
                Map<String, BigDecimal> mapa = new LinkedHashMap<>();
                LocalDateTime ahora = LocalDateTime.now();

                for (int i = 5; i >= 0; i--) {
                        LocalDateTime mes = ahora.minusMonths(i);
                        String nombreMes = mes.getMonth()
                                        .getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("es"));

                        // Suma de pagos APROBADOS en ese mes
                        BigDecimal total = pagoRepository.findAllByOrderByFechaPagoDesc()
                                        .stream()
                                        .filter(p -> p.getEstado() == Pago.EstadoPago.APROBADO
                                                        && p.getFechaPago() != null
                                                        && p.getFechaPago().getMonth() == mes.getMonth()
                                                        && p.getFechaPago().getYear() == mes.getYear())
                                        .map(Pago::getMonto)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                        mapa.put(nombreMes, total);
                }
                return mapa;
        }

        // Reservas por mes de los últimos 6 meses.
        public Map<String, Long> reservasPorMes() {
                Map<String, Long> mapa = new LinkedHashMap<>();
                LocalDateTime ahora = LocalDateTime.now();

                for (int i = 5; i >= 0; i--) {
                        LocalDateTime mes = ahora.minusMonths(i);
                        String nombre = mes.getMonth()
                                        .getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("es"));

                        long count = reservaRepository.findAllByOrderByFechaReservaDesc()
                                        .stream()
                                        .filter(r -> r.getFechaReserva() != null
                                                        && r.getFechaReserva().getMonth() == mes.getMonth()
                                                        && r.getFechaReserva().getYear() == mes.getYear())
                                        .count();

                        mapa.put(nombre, count);
                }
                return mapa;
        }

        // Distribución de vuelos por destino (top 5).
        public Map<String, Long> vuelosPorDestino() {
                return vueloRepository.findAll().stream()
                                .collect(Collectors.groupingBy(
                                                v -> v.getDestino().getNombre(),
                                                Collectors.counting()))
                                .entrySet().stream()
                                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                                .limit(5)
                                .collect(Collectors.toMap(
                                                Map.Entry::getKey,
                                                Map.Entry::getValue,
                                                (e1, e2) -> e1,
                                                LinkedHashMap::new));
        }

        // Distribución de estados de reservas.
        public Map<String, Long> reservasPorEstado() {
                Map<String, Long> mapa = new LinkedHashMap<>();
                for (Reserva.EstadoReserva estado : Reserva.EstadoReserva.values()) {
                        long count = reservaRepository.findAllByOrderByFechaReservaDesc()
                                        .stream()
                                        .filter(r -> r.getEstado() == estado)
                                        .count();
                        mapa.put(estado.name(), count);
                }
                return mapa;
        }

        // Distribución de pagos por método.
        public Map<String, Long> pagosPorMetodo() {
                Map<String, Long> mapa = new LinkedHashMap<>();
                for (Pago.MetodoPago metodo : Pago.MetodoPago.values()) {
                        long count = pagoRepository.findAllByOrderByFechaPagoDesc()
                                        .stream()
                                        .filter(p -> p.getMetodoPago() == metodo)
                                        .count();
                        mapa.put(metodo.name().replace("_", " "), count);
                }
                return mapa;
        }

        // Estadísticas generales del sistema
        public Map<String, Object> estadisticasGenerales() {
                Map<String, Object> stats = new LinkedHashMap<>();

                // Usuarios por rol
                long clientes = usuarioRepository.findByRol(Usuario.Rol.CLIENTE).size();
                long pilotos = usuarioRepository.findByRol(Usuario.Rol.PILOTO).size();
                long admins = usuarioRepository.findByRol(Usuario.Rol.ADMIN).size();

                stats.put("totalClientes", clientes);
                stats.put("totalPilotos", pilotos);
                stats.put("totalAdmins", admins);
                stats.put("totalUsuarios", clientes + pilotos + admins);

                // Vuelos por estado
                stats.put("vuelosDisponibles",
                                vueloRepository.findByEstado(Vuelo.EstadoVuelo.DISPONIBLE).size());
                stats.put("vuelosReservados",
                                vueloRepository.findByEstado(Vuelo.EstadoVuelo.RESERVADO).size());
                stats.put("vuelosCompletados",
                                vueloRepository.findByEstado(Vuelo.EstadoVuelo.COMPLETADO).size());

                // Finanzas
                stats.put("totalRecaudado",
                                pagoRepository.totalRecaudado());
                stats.put("pagosAprobados",
                                pagoRepository.countByEstado(Pago.EstadoPago.APROBADO));
                stats.put("pagosRechazados",
                                pagoRepository.countByEstado(Pago.EstadoPago.RECHAZADO));
                stats.put("pagosReembolsados",
                                pagoRepository.countByEstado(Pago.EstadoPago.REEMBOLSADO));

                // Cotizaciones
                stats.put("cotizacionesPendientes",
                                cotizacionRepository
                                                .findByEstadoOrderByFechaSolicitudDesc(
                                                                Cotizacion.EstadoCotizacion.PENDIENTE)
                                                .size());
                stats.put("cotizacionesRespondidas",
                                cotizacionRepository
                                                .findByEstadoOrderByFechaSolicitudDesc(
                                                                Cotizacion.EstadoCotizacion.RESPONDIDA)
                                                .size());

                return stats;
        }
}