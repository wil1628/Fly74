package com.aerolinea.fly74.repository;

import com.aerolinea.fly74.model.Vuelo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VueloRepository extends JpaRepository<Vuelo, Long> {

    @Query("""
                SELECT v FROM Vuelo v
                LEFT JOIN FETCH v.origen
                LEFT JOIN FETCH v.destino
                LEFT JOIN FETCH v.aeronave
                LEFT JOIN FETCH v.piloto
                WHERE v.estado = :estado
                ORDER BY v.fechaSalida ASC
            """)
    List<Vuelo> findByEstado(@Param("estado") Vuelo.EstadoVuelo estado);

    List<Vuelo> findByPilotoId(Long pilotoId);

    @Query("""
                SELECT v FROM Vuelo v
                LEFT JOIN FETCH v.origen
                LEFT JOIN FETCH v.destino
                LEFT JOIN FETCH v.aeronave
                LEFT JOIN FETCH v.piloto
                WHERE v.estado = :estado
                AND v.fechaSalida >= :ahora
                AND (:origenId IS NULL OR v.origen.id = :origenId)
                AND (:destinoId IS NULL OR v.destino.id = :destinoId)
                ORDER BY v.fechaSalida ASC
            """)
    List<Vuelo> buscarDisponibles(
            @Param("estado") Vuelo.EstadoVuelo estado,
            @Param("ahora") java.time.LocalDateTime ahora,
            @Param("origenId") Long origenId,
            @Param("destinoId") Long destinoId);

    @Query("""
                SELECT v FROM Vuelo v
                WHERE v.fechaSalida < :ahora
                AND v.estado IN :estados
            """)
    List<Vuelo> findVuelosPasadosConEstados(
            @Param("ahora") java.time.LocalDateTime ahora,
            @Param("estados") java.util.List<Vuelo.EstadoVuelo> estados);
}