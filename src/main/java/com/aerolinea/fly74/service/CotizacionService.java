package com.aerolinea.fly74.service;

import com.aerolinea.fly74.model.Cotizacion;
import com.aerolinea.fly74.model.Usuario;
import com.aerolinea.fly74.repository.CotizacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CotizacionService {

    private final CotizacionRepository cotizacionRepository;
    private final EmailService emailService;

    // El usuario solicita una cotización. Si esta logueado, asocia su usuario y datos personales
    public void guardar(Cotizacion cotizacion, Usuario usuarioLogueado) {

        // Si había sesión activa, asociamos el usuario a la cotización
        if (usuarioLogueado != null) {
            cotizacion.setUsuario(usuarioLogueado);

            // Si el solicitante no llenó sus datos, los jalamos del usuario
            if (cotizacion.getNombreSolicitante() == null
                    || cotizacion.getNombreSolicitante().isBlank()) {
                cotizacion.setNombreSolicitante(usuarioLogueado.getNombre());
                cotizacion.setApellidosSolicitante(usuarioLogueado.getApellidos());
                cotizacion.setEmailSolicitante(usuarioLogueado.getEmail());
                cotizacion.setTelefonoSolicitante(usuarioLogueado.getTelefono());
            }
        }

        cotizacionRepository.save(cotizacion);

        // Enviamos confirmación automática al solicitante
        emailService.enviarConfirmacionCotizacion(
                cotizacion.getEmailSolicitante(),
                cotizacion.getNombreSolicitante(),
                cotizacion.getDestinoDeseado());
    }

    // Respuesta del admin a una cotización
    public void responder(Long id, String respuesta, BigDecimal precioOfertado) {

        Cotizacion cotizacion = obtenerPorId(id);

        cotizacion.setRespuestaAdmin(respuesta);
        cotizacion.setPrecioOfertado(precioOfertado);
        cotizacion.setFechaRespuesta(LocalDateTime.now());
        cotizacion.setEstado(Cotizacion.EstadoCotizacion.RESPONDIDA);

        cotizacionRepository.save(cotizacion);

        // Enviamos el email de respuesta al solicitante
        emailService.enviarRespuestaCotizacion(
                cotizacion.getEmailSolicitante(),
                cotizacion.getNombreSolicitante(),
                cotizacion.getDestinoDeseado(),
                respuesta,
                precioOfertado != null ? precioOfertado.toPlainString() : null);
    }

    // Todas las cotizaciones para el panel admin
    public List<Cotizacion> obtenerTodas() {
        return cotizacionRepository.findAllByOrderByFechaSolicitudDesc();
    }

    // Cotizaciones filtradas por estado
    public List<Cotizacion> obtenerPorEstado(Cotizacion.EstadoCotizacion estado) {
        return cotizacionRepository.findByEstadoOrderByFechaSolicitudDesc(estado);
    }

    // Cotizaciones de un usuario específico (para su perfil)
    public List<Cotizacion> obtenerPorUsuario(Long usuarioId) {
        return cotizacionRepository.findByUsuarioIdOrderByFechaSolicitudDesc(usuarioId);
    }

    public Cotizacion obtenerPorId(Long id) {
        return cotizacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cotización no encontrada con ID: " + id));
    }

    public void cancelar(Long id) {
        Cotizacion cotizacion = obtenerPorId(id);
        cotizacion.setEstado(Cotizacion.EstadoCotizacion.CANCELADA);
        cotizacionRepository.save(cotizacion);
    }
}