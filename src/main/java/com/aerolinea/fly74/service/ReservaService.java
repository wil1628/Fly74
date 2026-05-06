package com.aerolinea.fly74.service;

import com.aerolinea.fly74.model.*;
import com.aerolinea.fly74.repository.ReservaRepository;
import com.aerolinea.fly74.repository.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final VueloRepository vueloRepository;
    private final EmailService emailService;

    // Crea una reserva para un vuelo especifico y cliente dado.
    @Transactional
    public Reserva crear(Vuelo vuelo, Usuario cliente, String notas) {

        // Verificamos que el vuelo siga disponible antes de reservar
        if (vuelo.getEstado() != Vuelo.EstadoVuelo.DISPONIBLE) {
            throw new IllegalStateException(
                    "Este vuelo ya no está disponible.");
        }

        reservaRepository.findByVueloId(vuelo.getId()).ifPresent(reservaExistente -> {
            if (reservaExistente.getEstado() != Reserva.EstadoReserva.CANCELADA) {
                throw new IllegalStateException(
                        "Este vuelo ya tiene una reserva activa.");
            }

            reservaExistente.setVuelo(null);
            reservaRepository.saveAndFlush(reservaExistente);
        });

        // Creamos la reserva en estado PENDIENTE
        Reserva reserva = Reserva.builder()
                .vuelo(vuelo)
                .cliente(cliente)
                .notas(notas)
                .estado(Reserva.EstadoReserva.PENDIENTE)
                .build();

        try {
            reservaRepository.saveAndFlush(reserva);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    "Este vuelo ya fue reservado. Elige otro vuelo disponible.", e);
        }

        // Bloqueamos el vuelo mientras se procesa el pago
        vuelo.setEstado(Vuelo.EstadoVuelo.RESERVADO);
        vueloRepository.save(vuelo);

        return reserva;
    }

    // Confirma reserva si el pago es exitoso y envia email
    @Transactional
    public void confirmar(Reserva reserva) {
        reserva.setEstado(Reserva.EstadoReserva.CONFIRMADA);
        reservaRepository.save(reserva);

        // Email de confirmación al cliente
        emailService.enviarConfirmacionReserva(
                reserva.getCliente().getEmail(),
                reserva.getCliente().getNombre(),
                reserva.getVuelo().getOrigen().getNombre(),
                reserva.getVuelo().getDestino().getNombre(),
                reserva.getVuelo().getFechaSalida().toString(),
                reserva.getVuelo().getPrecioTrayecto().toPlainString());
    }

    // Cancela la reserva, libera el vuelo y envia email de cancelacion
    @Transactional
    public void cancelar(Long reservaId) {
        Reserva reserva = obtenerPorId(reservaId);

        // Liberar el vuelo ANTES de guardar la reserva
        Vuelo vuelo = reserva.getVuelo();
        reserva.setVuelo(null);
        reserva.setEstado(Reserva.EstadoReserva.CANCELADA);
        reservaRepository.save(reserva);

        // El vuelo vuelve a estar disponible
        vuelo.setEstado(Vuelo.EstadoVuelo.DISPONIBLE);
        vueloRepository.save(vuelo);
    }

    // Reservas del cliente para su perfil
    public List<Reserva> obtenerPorCliente(Long clienteId) {
        return reservaRepository.findByClienteIdOrderByFechaReservaDesc(clienteId);
    }

    // Todas las reservas para el panel admin
    public List<Reserva> obtenerTodas() {
        return reservaRepository.findAllByOrderByFechaReservaDesc();
    }

    public Reserva obtenerPorId(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Reserva no encontrada con ID: " + id));
    }

    public void guardar(Reserva reserva) {
        reservaRepository.save(reserva);
    }

    @Transactional
    public void completar(Long reservaId) {
        Reserva reserva = obtenerPorId(reservaId);
        reserva.setEstado(Reserva.EstadoReserva.COMPLETADA);
        reservaRepository.save(reserva);

        // También marcamos el vuelo como completado
        Vuelo vuelo = reserva.getVuelo();
        vuelo.setEstado(Vuelo.EstadoVuelo.COMPLETADO);
        vueloRepository.save(vuelo);
    }
}
