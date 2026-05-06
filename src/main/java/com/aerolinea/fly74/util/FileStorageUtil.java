package com.aerolinea.fly74.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID; // genera nombres unicos a los archivos que se subiran

@Component
public class FileStorageUtil {

    @Value("${app.upload.dir}")
    private String uploadDir;

    // Guarda un archivo en la subcarpeta especificada (ej: pilotos, aviones) y
    // retorna la ruta relativa para accederlo por web
    public String guardar(MultipartFile file, String subcarpeta) throws IOException {

        // Crear la subcarpeta si no existe
        Path dirPath = Paths.get(uploadDir, subcarpeta).toAbsolutePath();
        Files.createDirectories(dirPath);

        // Generar nombre único para evitar colisiones
        String extension = obtenerExtension(file.getOriginalFilename());
        String nombreArchivo = UUID.randomUUID() + "." + extension;

        // Guardar el archivo físicamente
        Path destino = dirPath.resolve(nombreArchivo);
        Files.copy(file.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

        // Retorna la ruta relativa accesible por web
        return "/uploads/" + subcarpeta + "/" + nombreArchivo;
    }

    // Elimina un archivo dado su ruta relativa
    public void eliminar(String rutaRelativa) {
        if (rutaRelativa == null || rutaRelativa.isBlank())
            return;
        try {
            Path filePath = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .resolve(rutaRelativa.replaceFirst("^/uploads/", ""));
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // Log el error pero no detiene el flujo
            System.err.println("No se pudo eliminar el archivo: " + rutaRelativa);
        }
    }

    // Extrae la extensión del nombre de archivo original
    private String obtenerExtension(String nombreOriginal) {
        if (nombreOriginal == null || !nombreOriginal.contains("."))
            return "jpg";
        return nombreOriginal.substring(nombreOriginal.lastIndexOf(".") + 1).toLowerCase();
    }
}