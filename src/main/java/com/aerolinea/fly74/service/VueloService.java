package com.aerolinea.fly74.service;

import com.aerolinea.fly74.model.Vuelo;
import com.aerolinea.fly74.repository.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VueloService {

    private final VueloRepository vueloRepository;

    public List<Vuelo> obtenerDisponibles() {
        actualizarEstadosVuelosPasados();
        List<Vuelo> vuelos = vueloRepository
                .findByEstado(Vuelo.EstadoVuelo.DISPONIBLE);
        System.out.println(">>> Service - vuelos disponibles: "
                + vuelos.size());
        return vuelos;
    }

    public List<Vuelo> buscar(Long origenId, Long destinoId) {
        actualizarEstadosVuelosPasados();
        if (origenId == null && destinoId == null) {
            return obtenerDisponibles();
        }
        return vueloRepository.buscarDisponibles(
                Vuelo.EstadoVuelo.DISPONIBLE,
                LocalDateTime.now(),
                origenId,
                destinoId);
    }

    public Vuelo obtenerPorId(Long id) {
        actualizarEstadosVuelosPasados();
        return vueloRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Vuelo no encontrado: " + id));
    }

    public void actualizarEstadosVuelosPasados() {
        LocalDateTime ahora = LocalDateTime.now();
        List<Vuelo> vuelosPasados = vueloRepository
                .findVuelosPasadosConEstados(
                        ahora,
                        List.of(Vuelo.EstadoVuelo.DISPONIBLE,
                                Vuelo.EstadoVuelo.RESERVADO));
        if (!vuelosPasados.isEmpty()) {
            vuelosPasados.forEach(v -> v.setEstado(Vuelo.EstadoVuelo.COMPLETADO));
            vueloRepository.saveAll(vuelosPasados);
        }
    }
}