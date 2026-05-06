package com.aerolinea.fly74.repository;

import com.aerolinea.fly74.model.Aeronave;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AeronaveRepository extends JpaRepository<Aeronave, Long> {
    boolean existsByMatricula(String matricula);
}