package com.aerolinea.fly74.repository;

import com.aerolinea.fly74.model.TokenRestablecerContrasena;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface TokenRestablecerContrasenaRepository extends JpaRepository<TokenRestablecerContrasena, Long> {

    Optional<TokenRestablecerContrasena> findByToken(String token);

    @Modifying
    @Transactional
    @Query("DELETE FROM TokenRestablecerContrasena t WHERE t.usuario.id = :usuarioId")
    void deleteByUsuarioId(@Param("usuarioId") Long usuarioId);
}
