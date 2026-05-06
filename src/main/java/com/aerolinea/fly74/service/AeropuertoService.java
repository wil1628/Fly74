package com.aerolinea.fly74.service;

import com.aerolinea.fly74.model.Aeropuerto;
import com.aerolinea.fly74.repository.AeropuertoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AeropuertoService {

    private final AeropuertoRepository aeropuertoRepository;
    private final FileStorageService fileStorageService;

    public List<Aeropuerto> obtenerTodos() {
        return aeropuertoRepository.findAll();
    }

    public Aeropuerto obtenerPorId(Long id) {
        return aeropuertoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aeropuerto no encontrado: " + id));
    }

    public void guardar(Aeropuerto aeropuerto, MultipartFile foto)
            throws IOException {

        // Si se subió una foto nueva, guardamos y asignamos la ruta
        if (foto != null && !foto.isEmpty()) {
            // Si ya tenía foto, eliminamos la anterior del disco
            if (aeropuerto.getFoto() != null) {
                fileStorageService.eliminar(aeropuerto.getFoto());
            }
            String ruta = fileStorageService.guardar(foto, "aeropuertos");
            aeropuerto.setFoto(ruta);
        }
        aeropuertoRepository.save(aeropuerto);
    }

    public void eliminar(Long id) {
        Aeropuerto aeropuerto = obtenerPorId(id);
        // Eliminamos la foto del disco antes de borrar el registro
        fileStorageService.eliminar(aeropuerto.getFoto());
        aeropuertoRepository.deleteById(id);
    }
}