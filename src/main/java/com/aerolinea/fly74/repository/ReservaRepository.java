package com.aerolinea.fly74.repository;

import com.aerolinea.fly74.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // Reservas de un cliente específico (para su perfil)
    List<Reserva> findByClienteIdOrderByFechaReservaDesc(Long clienteId);

    // Todas las reservas ordenadas por fecha (panel admin)
    List<Reserva> findAllByOrderByFechaReservaDesc();

    // Verificar si un vuelo ya tiene reserva activa
    boolean existsByVueloIdAndEstadoNot(Long vueloId, Reserva.EstadoReserva estado);

    // Buscar reserva por vuelo (para el pago)
    Optional<Reserva> findByVueloId(Long vueloId);
}