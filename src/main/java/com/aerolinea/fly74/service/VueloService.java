package com.aerolinea.fly74.service;

import com.aerolinea.fly74.model.Vuelo;
import com.aerolinea.fly74.repository.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VueloService {

    private final VueloRepository vueloRepository;

    public List<Vuelo> obtenerDisponibles() {
        List<Vuelo> vuelos = vueloRepository
                .findByEstado(Vuelo.EstadoVuelo.DISPONIBLE);
        System.out.println(">>> Service - vuelos disponibles: "
                + vuelos.size());
        return vuelos;
    }

    public List<Vuelo> buscar(Long origenId, Long destinoId) {
        if (origenId == null && destinoId == null) {
            return obtenerDisponibles();
        }
        return vueloRepository.buscarDisponibles(
                Vuelo.EstadoVuelo.DISPONIBLE, origenId, destinoId);
    }

    public Vuelo obtenerPorId(Long id) {
        return vueloRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Vuelo no encontrado: " + id));
    }
}