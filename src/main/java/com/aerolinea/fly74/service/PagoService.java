package com.aerolinea.fly74.service;

import com.aerolinea.fly74.model.Pago;
import com.aerolinea.fly74.model.Reserva;
import com.aerolinea.fly74.repository.PagoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository pagoRepository;
    private final ReservaService reservaService;

    // Procesa un pago para una reserva dada.
    @Transactional
    public Pago procesarPago(
            Reserva reserva,
            String numeroTarjeta,
            String nombreTarjeta,
            Pago.MetodoPago metodoPago) {

        // Extraemos solo los últimos 4 dígitos (nunca guardar el número completo)
        String ultimos4 = numeroTarjeta.replaceAll("\\s+", "");
        ultimos4 = ultimos4.substring(ultimos4.length() - 4);

        // Simulamos la aprobación o rechazo del pago
        boolean aprobado = !ultimos4.equals("0000");

        Pago pago = Pago.builder()
                .reserva(reserva)
                .monto(reserva.getVuelo().getPrecioTrayecto())
                .ultimos4Digitos(ultimos4)
                .nombreTarjeta(nombreTarjeta.toUpperCase())
                .metodoPago(metodoPago)
                .estado(aprobado
                        ? Pago.EstadoPago.APROBADO
                        : Pago.EstadoPago.RECHAZADO)
                .build();

        pagoRepository.save(pago);

        if (aprobado) {
            // Pago exitoso: confirmamos la reserva
            reservaService.confirmar(reserva);
        } else {
            // Pago rechazado: cancelamos la reserva y liberamos el vuelo
            reservaService.cancelar(reserva.getId());
        }

        return pago;
    }

    public Pago obtenerPorReserva(Long reservaId) {
        return pagoRepository.findByReservaId(reservaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Pago no encontrado para la reserva: " + reservaId));
    }
}