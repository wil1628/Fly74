package com.aerolinea.fly74.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "cotizaciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cotizacion {

    // Enums
    public enum TipoVueloCot {
        IDA, IDA_Y_REGRESO
    }

    public enum EstadoCotizacion {
        PENDIENTE, RESPONDIDA, CANCELADA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Datos del solicitante (no requiere login)
    @NotBlank(message = "El nombre es obligatorio")
    private String nombreSolicitante;

    @NotBlank(message = "Los apellidos son obligatorios")
    private String apellidosSolicitante;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingresa un correo válido")
    private String emailSolicitante;

    @Column(name = "telefono_solicitante", length = 20)
    private String telefonoSolicitante;

    // Detalles del vuelo solicitado 
    @NotBlank(message = "Indica el destino deseado")
    private String destinoDeseado;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fechaDeseada;

    @Column(name = "fecha_regreso")
    private LocalDate fechaRegreso;

    @NotNull(message = "Indica la cantidad de adultos")
    @Min(value = 1, message = "Debe haber al menos 1 adulto")
    private Integer cantidadAdultos;

    @Column(name = "cantidad_ninos")
    private Integer cantidadNinos;

    @Column(name = "cantidad_bebes")
    private Integer cantidadBebes;

    @Column(name = "cantidad_mascotas")
    private Integer cantidadMascotas;

    // Mensaje libre del solicitante
    @Column(columnDefinition = "TEXT")
    private String mensaje;

    // Respuesta del administrador
    @Column(name = "respuesta_admin", columnDefinition = "TEXT")
    private String respuestaAdmin;

    @Column(name = "precio_ofertado", precision = 10, scale = 2)
    private BigDecimal precioOfertado;

    @Column(name = "fecha_respuesta")
    private LocalDateTime fechaRespuesta;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Seleccione el tipo de vuelo")
    @Column(name = "tipo_vuelo", nullable = false, length = 20)
    private TipoVueloCot tipoVuelo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCotizacion estado;

    @Column(name = "fecha_solicitud", updatable = false)
    private LocalDateTime fechaSolicitud;

    // Si el usuario estaba logueado al cotizar
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @PrePersist
    public void prePersist() {
        this.fechaSolicitud = LocalDateTime.now();
        if (this.estado == null)
            this.estado = EstadoCotizacion.PENDIENTE;
        if (this.cantidadAdultos == null)
            this.cantidadAdultos = 1;
        if (this.cantidadNinos == null)
            this.cantidadNinos = 0;
        if (this.cantidadBebes == null)
            this.cantidadBebes = 0;
        if (this.cantidadMascotas == null)
            this.cantidadMascotas = 0;
    }
}
