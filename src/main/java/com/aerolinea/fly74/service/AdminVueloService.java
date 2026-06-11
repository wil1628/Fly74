package com.aerolinea.fly74.service;

import com.aerolinea.fly74.model.Vuelo;
import com.aerolinea.fly74.repository.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminVueloService {

    private final VueloRepository vueloRepository;

    // El admin ve todos los vuelos sin importar el estado
    public List<Vuelo> obtenerTodos() {
        actualizarEstadosVuelosPasados();
        return vueloRepository.findAll();
    }

    public Vuelo obtenerPorId(Long id) {
        actualizarEstadosVuelosPasados();
        return vueloRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Vuelo no encontrado: " + id));
    }

    public void guardar(Vuelo vuelo) {
        vueloRepository.save(vuelo);
    }

    public void eliminar(Long id) {
        vueloRepository.deleteById(id);
    }

    public void cambiarEstado(Long id, Vuelo.EstadoVuelo estado) {
        Vuelo vuelo = obtenerPorId(id);
        vuelo.setEstado(estado);
        vueloRepository.save(vuelo);
    }

    // Vuelos asignados a un piloto específico (para su perfil)
    public List<Vuelo> obtenerPorPiloto(Long pilotoId) {
        return vueloRepository.findByPilotoId(pilotoId);
    }

    public void actualizarEstadosVuelosPasados() {
        LocalDateTime ahora = LocalDateTime.now();
        List<Vuelo> vuelosPasados = vueloRepository
                .findVuelosPasadosConEstados(
                        ahora,
                        List.of(Vuelo.EstadoVuelo.DISPONIBLE,
                                Vuelo.EstadoVuelo.RESERVADO));
        if (!vuelosPasados.isEmpty()) {
            vuelosPasados.forEach(v -> v.setEstado(Vuelo.EstadoVuelo.CANCELADO));
            vueloRepository.saveAll(vuelosPasados);
        }
    }
}