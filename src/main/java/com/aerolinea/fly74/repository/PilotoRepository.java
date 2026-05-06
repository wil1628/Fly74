package com.aerolinea.fly74.repository;

import com.aerolinea.fly74.model.Piloto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PilotoRepository extends JpaRepository<Piloto, Long> {
    boolean existsByEmail(String email);

    Optional<Piloto> findByUsuarioId(Long usuarioId);
}