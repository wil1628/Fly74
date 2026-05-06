package com.aerolinea.fly74.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {

    // Carpeta base configurada en application.properties
    @Value("${app.upload.dir}")
    private String uploadDir;

    /**
     * Guarda un archivo subido en una subcarpeta específica.
     * Retorna la ruta pública para usar en <img th:src>.
     *
     * @param archivo    archivo subido desde el formulario
     * @param subcarpeta ej: "pilotos", "aeronaves", "aeropuertos"
     * @return ruta pública ej: /uploads/pilotos/abc123.jpg
     */
    public String guardar(MultipartFile archivo, String subcarpeta)
            throws IOException {

        // Validamos que el archivo no esté vacío
        if (archivo == null || archivo.isEmpty()) {
            return null;
        }

        // Validamos que sea una imagen
        String contentType = archivo.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException(
                    "Solo se permiten archivos de imagen.");
        }

        // Obtenemos la extensión del archivo original
        String nombreOriginal = archivo.getOriginalFilename();
        String extension = "";
        if (nombreOriginal != null && nombreOriginal.contains(".")) {
            extension = nombreOriginal
                    .substring(nombreOriginal.lastIndexOf("."));
        }

        // Generamos un nombre único para evitar colisiones
        String nombreArchivo = UUID.randomUUID().toString() + extension;

        // Creamos la carpeta si no existe
        Path carpeta = Paths.get(uploadDir, subcarpeta);
        Files.createDirectories(carpeta);

        // Guardamos el archivo en disco
        Path destino = carpeta.resolve(nombreArchivo);
        Files.copy(archivo.getInputStream(), destino,
                StandardCopyOption.REPLACE_EXISTING);

        // Retornamos la ruta pública accesible desde el navegador
        return "/uploads/" + subcarpeta + "/" + nombreArchivo;
    }

    // Elimina el archivo dado su ruta publica
    public void eliminar(String rutaPublica) {
        if (rutaPublica == null || rutaPublica.isBlank())
            return;
        try {
            // Convertimos la ruta pública a ruta del sistema de archivos
            String rutaRelativa = rutaPublica.replace("/uploads/", "");
            Path archivo = Paths.get(uploadDir, rutaRelativa);
            Files.deleteIfExists(archivo);
        } catch (IOException e) {
            System.err.println("No se pudo eliminar el archivo: "
                    + rutaPublica);
        }
    }
}