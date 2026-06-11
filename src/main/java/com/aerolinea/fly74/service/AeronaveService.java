package com.aerolinea.fly74.service;

import com.aerolinea.fly74.model.Aeronave;
import com.aerolinea.fly74.repository.AeronaveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AeronaveService {

    private final AeronaveRepository aeronaveRepository;
    private final FileStorageService fileStorageService;

    public List<Aeronave> obtenerTodas() {
        return aeronaveRepository.findAll();
    }

    public Aeronave obtenerPorId(Long id) {
        return aeronaveRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aeronave no encontrada: " + id));
    }

    public void guardar(Aeronave aeronave, MultipartFile foto)
            throws IOException {

        // Validamos matrícula duplicada solo en creación
        if (aeronave.getId() == null
                && aeronaveRepository.existsByMatricula(aeronave.getMatricula())) {
            throw new IllegalArgumentException(
                    "Ya existe una aeronave con esa matrícula.");
        }

        if (foto != null && !foto.isEmpty()) {
            if (aeronave.getFoto() != null) {
                fileStorageService.eliminar(aeronave.getFoto());
            }
            aeronave.setFoto(fileStorageService.guardar(foto, "aeronaves"));
        }
        aeronaveRepository.save(aeronave);
    }

    public void eliminar(Long id) {
        Aeronave aeronave = obtenerPorId(id);
        aeronaveRepository.deleteById(id);
        fileStorageService.eliminar(aeronave.getFoto());
    }
}
