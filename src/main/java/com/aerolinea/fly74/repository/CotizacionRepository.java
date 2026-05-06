package com.aerolinea.fly74.repository;

import com.aerolinea.fly74.model.Cotizacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CotizacionRepository extends JpaRepository<Cotizacion, Long> {

    // Para el panel admin: cotizaciones por estado
    List<Cotizacion> findByEstadoOrderByFechaSolicitudDesc(
            Cotizacion.EstadoCotizacion estado);

    // Todas ordenadas por fecha (más reciente primero)
    List<Cotizacion> findAllByOrderByFechaSolicitudDesc();

    // Cotizaciones de un usuario registrado
    List<Cotizacion> findByUsuarioIdOrderByFechaSolicitudDesc(Long usuarioId);
}