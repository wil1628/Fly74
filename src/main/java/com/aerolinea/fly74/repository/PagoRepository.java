package com.aerolinea.fly74.repository;

import com.aerolinea.fly74.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PagoRepository extends JpaRepository<Pago, Long> {

        Optional<Pago> findByReservaId(Long reservaId);

        // Todos los pagos ordenados por fecha
        List<Pago> findAllByOrderByFechaPagoDesc();

        // Pagos por estado
        List<Pago> findByEstadoOrderByFechaPagoDesc(Pago.EstadoPago estado);

        // Total recaudado (solo aprobados)
        @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Pago p " +
                        "WHERE p.estado = 'APROBADO'")
        BigDecimal totalRecaudado();

        // Conteo por estado
        long countByEstado(Pago.EstadoPago estado);

        // Últimos N pagos aprobados
        @Query("SELECT p FROM Pago p WHERE p.estado = 'APROBADO' " +
                        "ORDER BY p.fechaPago DESC")
        List<Pago> ultimosPagosAprobados();
}