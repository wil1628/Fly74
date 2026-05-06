package com.aerolinea.fly74.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
public class EmailService {

        private final JavaMailSender mailSender;

        @Value("${spring.mail.username}")
        private String remitente;

        // Método base
        public void enviarEmail(String destinatario,
                        String asunto,
                        String cuerpoHtml) {
                try {
                        MimeMessage mensaje = mailSender.createMimeMessage();
                        MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");
                        helper.setTo(destinatario);
                        helper.setSubject(asunto);
                        helper.setText(cuerpoHtml, true);
                        helper.setFrom(remitente);
                        mailSender.send(mensaje);
                } catch (Exception e) {
                        System.err.println("Error enviando email a "
                                        + destinatario + ": " + e.getMessage());
                }
        }

        // Confirmación de cotización
        public void enviarConfirmacionCotizacion(
                        String emailSolicitante,
                        String nombreSolicitante,
                        String destino) {

                String asunto = "Fly74 — Recibimos tu cotización";

                // Cuerpo del email
                String cuerpo = baseLayout(
                                "¡Gracias, " + nombreSolicitante + "!",
                                "<p style='color:#555;margin:0 0 12px;'>"
                                                + "Recibimos tu solicitud de cotización para "
                                                + "<strong>" + destino + "</strong>. "
                                                + "Nuestro equipo la revisará y te responderemos "
                                                + "a la brevedad posible.</p>"
                                                + "<p style='color:#555;margin:0;'>"
                                                + "Puedes explorar nuestros vuelos disponibles "
                                                + "mientras tanto.</p>",
                                "Ver vuelos disponibles",
                                "http://localhost:8080/vuelos");

                enviarEmail(emailSolicitante, asunto, cuerpo);
        }

        // Respuesta de cotización
        public void enviarRespuestaCotizacion(
                        String emailSolicitante,
                        String nombreSolicitante,
                        String destino,
                        String respuesta,
                        String precioOfertado) {

                String asunto = "Fly74 — Respuesta a tu cotización";

                // Bloque de precio solo si existe
                String bloqueP = "";
                if (precioOfertado != null && !precioOfertado.isBlank()) {
                        bloqueP = "<div style='text-align:center;margin:24px 0;'>"
                                        + "<p style='color:#555;margin:0 0 4px;font-size:13px;'>"
                                        + "Precio ofertado para el trayecto:</p>"
                                        + "<span style='font-size:32px;font-weight:bold;"
                                        + "color:#386641;'>"
                                        + "$" + precioOfertado
                                        + "</span></div>";
                }

                String contenido = "<p style='color:#555;margin:0 0 12px;'>"
                                + "Hemos revisado tu solicitud para el destino "
                                + "<strong>" + destino + "</strong>:</p>"
                                + "<div style='background:#f8f9fa;border-left:4px solid"
                                + " #a7c957;padding:16px;border-radius:4px;"
                                + "margin:16px 0;'>"
                                + "<p style='margin:0;color:#333;'>"
                                + respuesta + "</p></div>"
                                + bloqueP
                                + "<p style='color:#555;margin:0;'>"
                                + "Si tienes preguntas o quieres proceder con la reserva,"
                                + " no dudes en contactarnos.</p>";

                String cuerpo = baseLayout(
                                "Hola, " + nombreSolicitante,
                                contenido,
                                "Ver vuelos disponibles",
                                "http://localhost:8080/vuelos");

                enviarEmail(emailSolicitante, asunto, cuerpo);
        }

        // Confirmación de reserva
        public void enviarConfirmacionReserva(
                        String emailCliente,
                        String nombreCliente,
                        String origen,
                        String destino,
                        String fechaSalida,
                        String precioTrayecto) {

                String asunto = "Fly74 — ¡Reserva confirmada!";

                String tabla = "<div style='background:#f8f9fa;border-radius:8px;"
                                + "padding:20px;margin:20px 0;'>"
                                + "<table style='width:100%;border-collapse:collapse;'>"
                                + fila("Origen", origen)
                                + fila("Destino", destino)
                                + fila("Fecha de salida", fechaSalida)
                                + "<tr style='border-top:2px solid #a7c957;'>"
                                + "<td style='padding:12px 0;font-weight:bold;"
                                + "color:#333;'>Total pagado</td>"
                                + "<td style='padding:12px 0;font-weight:bold;"
                                + "color:#386641;text-align:right;font-size:20px;'>"
                                + "$" + precioTrayecto + "</td>"
                                + "</tr></table></div>"
                                + "<p style='color:#555;margin:0;'>"
                                + "Guarda este correo como comprobante. "
                                + "Nos pondremos en contacto para coordinar "
                                + "los detalles finales.</p>";

                String cuerpo = baseLayout(
                                "¡Tu reserva está confirmada, " + nombreCliente + "!",
                                tabla,
                                "Ver mis reservas",
                                "http://localhost:8080/perfil");

                enviarEmail(emailCliente, asunto, cuerpo);
        }

        // Helpers privados

        // Fila de tabla para la confirmación de la reserva
        private String fila(String label, String valor) {
                return "<tr>"
                                + "<td style='padding:8px 0;color:#555;'>"
                                + label + "</td>"
                                + "<td style='padding:8px 0;font-weight:bold;"
                                + "text-align:right;'>"
                                + valor + "</td>"
                                + "</tr>";
        }

        // Layout base para los emails, con header y footer consistentes
        private String baseLayout(String titulo,
                        String contenido,
                        String botonTexto,
                        String botonUrl) {
                return "<!DOCTYPE html><html><body>"
                                + "<div style='font-family:Arial,sans-serif;"
                                + "max-width:600px;margin:auto;"
                                + "border:1px solid #ddd;"
                                + "border-radius:8px;overflow:hidden;'>"

                                // Header
                                + "<div style='background-color:#1a2e1b;"
                                + "padding:24px;text-align:center;'>"
                                + "<h1 style='color:#a7c957;margin:0;font-size:28px;'>"
                                + "✈️ Fly74</h1>"
                                + "<p style='color:#aaa;margin:4px 0 0;font-size:13px;'>"
                                + "Vuelos Charter en Costa Rica</p>"
                                + "</div>"

                                // Cuerpo
                                + "<div style='padding:32px;'>"
                                + "<h2 style='color:#1a2e1b;margin:0 0 16px;'>"
                                + titulo + "</h2>"
                                + contenido

                                // Botón
                                + "<div style='text-align:center;margin-top:32px;'>"
                                + "<a href='" + botonUrl + "'"
                                + " style='background-color:#a7c957;"
                                + "color:#1a2e1b;"
                                + "padding:12px 28px;"
                                + "border-radius:6px;"
                                + "text-decoration:none;"
                                + "font-weight:bold;"
                                + "display:inline-block;'>"
                                + botonTexto + "</a>"
                                + "</div></div>"

                                // Footer
                                + "<div style='background:#f8f9fa;"
                                + "padding:16px;text-align:center;"
                                + "color:#aaa;font-size:13px;'>"
                                + "© 2024 Fly74 · San José, Costa Rica · "
                                + "<a href='mailto:info@fly74.com'"
                                + " style='color:#a7c957;'>"
                                + "info@fly74.com</a>"
                                + "</div></div>"
                                + "</body></html>";
        }

        /**
         * Email para recuperación de contraseña.
         * El enlace incluye el token y expira en 30 minutos.
         */
        public void enviarRecuperacionPassword(
                        String emailUsuario,
                        String nombreUsuario,
                        String token) {

                String asunto = "Fly74 — Recuperación de contraseña";

                String enlace = "http://localhost:8080/auth/reset-password?token=" + token;

                String cuerpo = baseLayout(
                                "Hola, " + nombreUsuario,
                                "<p style='color:#555;margin:0 0 12px;'>"
                                                + "Recibimos una solicitud para restablecer la contraseña "
                                                + "de tu cuenta en Fly74.</p>"
                                                + "<p style='color:#555;margin:0 0 20px;'>"
                                                + "Haz clic en el botón de abajo para crear una nueva contraseña. "
                                                + "Este enlace es válido por <strong>30 minutos</strong>.</p>"
                                                + "<div style='background:#f8f9fa;border-radius:8px;"
                                                + "padding:16px;margin:20px 0;text-align:center;'>"
                                                + "<p style='margin:0 0 8px;color:#555;font-size:13px;'>"
                                                + "O copia este enlace en tu navegador:</p>"
                                                + "<code style='font-size:11px;color:#386641;word-break:break-all;'>"
                                                + enlace + "</code></div>"
                                                + "<p style='color:#999;font-size:12px;margin:20px 0 0;'>"
                                                + "Si no solicitaste este cambio, ignora este correo. "
                                                + "Tu contraseña no será modificada.</p>",
                                "Restablecer mi contraseña",
                                enlace);

                enviarEmail(emailUsuario, asunto, cuerpo);
        }
}
