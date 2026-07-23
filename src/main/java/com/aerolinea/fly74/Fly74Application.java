package com.aerolinea.fly74;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@SpringBootApplication
public class Fly74Application {

	public static void main(String[] args) {
		cargarVariablesDeEntorno();
		SpringApplication.run(Fly74Application.class, args);
	}

	// Carga las variables del archivo ".env" (no versionado) como propiedades del
	// sistema, para que application.properties las resuelva con ${VAR}. Las variables
	// de entorno reales del sistema operativo siempre tienen prioridad sobre el .env.
	private static void cargarVariablesDeEntorno() {
		Path envFile = Path.of(".env");
		if (!Files.exists(envFile)) {
			return;
		}

		try {
			List<String> lineas = Files.readAllLines(envFile);
			for (String linea : lineas) {
				String texto = linea.strip();
				if (texto.isEmpty() || texto.startsWith("#")) {
					continue;
				}

				int separador = texto.indexOf('=');
				if (separador <= 0) {
					continue;
				}

				String clave = texto.substring(0, separador).strip();
				String valor = texto.substring(separador + 1);

				if (System.getenv(clave) == null && System.getProperty(clave) == null) {
					System.setProperty(clave, valor);
				}
			}
		} catch (IOException e) {
			System.err.println("No se pudo leer el archivo .env: " + e.getMessage());
		}
	}
}
