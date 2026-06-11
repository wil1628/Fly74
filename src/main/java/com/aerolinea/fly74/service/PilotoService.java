package com.aerolinea.fly74.service;

import com.aerolinea.fly74.model.Piloto;
import com.aerolinea.fly74.repository.PilotoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PilotoService {

    private final PilotoRepository pilotoRepository;
    private final FileStorageService fileStorageService;

    public List<Piloto> obtenerTodos() {
        return pilotoRepository.findAll();
    }

    public Piloto obtenerPorId(Long id) {
        return pilotoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Piloto no encontrado: " + id));
    }

    public void guardar(Piloto piloto, MultipartFile foto)
            throws IOException {

        if (piloto.getId() == null
                && pilotoRepository.existsByEmail(piloto.getEmail())) {
            throw new IllegalArgumentException(
                    "Ya existe un piloto con ese email.");
        }

        if (foto != null && !foto.isEmpty()) {
            if (piloto.getFotoPerfil() != null) {
                fileStorageService.eliminar(piloto.getFotoPerfil());
            }
            piloto.setFotoPerfil(
                    fileStorageService.guardar(foto, "pilotos"));
        }
        pilotoRepository.save(piloto);
    }

    public void eliminar(Long id) {
        Piloto piloto = obtenerPorId(id);
        pilotoRepository.deleteById(id);
        fileStorageService.eliminar(piloto.getFotoPerfil());
    }
}
