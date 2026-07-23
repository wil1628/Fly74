package com.aerolinea.fly74.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    // Tipos y extensiones de imagen permitidos. El content-type que envía el navegador
    // es fácil de falsificar, así que además validamos la extensión contra una lista blanca.
    private static final Set<String> CONTENT_TYPES_PERMITIDOS = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif");
    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of(
            "jpg", "jpeg", "png", "webp", "gif");

    // Carpeta base configurada en application.properties
    @Value("${app.upload.dir}")
    private String uploadDir;

    // Guarda el archivo y retorna la ruta pública para acceder a él
    public String guardar(MultipartFile archivo, String subcarpeta)
            throws IOException {

        // Validamos que el archivo no esté vacío
        if (archivo == null || archivo.isEmpty()) {
            return null;
        }

        // Validamos que sea una imagen (content-type + extensión del nombre original)
        String contentType = archivo.getContentType();
        if (contentType == null || !CONTENT_TYPES_PERMITIDOS.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException(
                    "Solo se permiten archivos de imagen (JPG, PNG, WEBP o GIF).");
        }

        // Obtenemos la extensión del archivo original
        String nombreOriginal = archivo.getOriginalFilename();
        String extension = "";
        if (nombreOriginal != null && nombreOriginal.contains(".")) {
            extension = nombreOriginal
                    .substring(nombreOriginal.lastIndexOf("."))
                    .toLowerCase();
        }

        if (!EXTENSIONES_PERMITIDAS.contains(extension.replace(".", ""))) {
            throw new IllegalArgumentException(
                    "Extensión de archivo no permitida.");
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