# Fly74

Fly74 es una aplicacion web para la gestion de vuelos charter, reservas, pagos, cotizaciones y administracion operativa de una aerolinea. El proyecto esta construido con Spring Boot, Thymeleaf, Spring Security y MySQL.

## Caracteristicas principales

- Sitio publico con inicio, destinos, vuelos disponibles y formulario de cotizacion.
- Registro e inicio de sesion de usuarios.
- Roles de usuario: `ADMIN`, `CLIENTE` y `PILOTO`.
- Reserva de vuelos y flujo de pago simulado.
- Panel administrativo para gestionar vuelos, aeronaves, aeropuertos, pilotos, usuarios, reservas, pagos y cotizaciones.
- Dashboard administrativo con metricas y graficas.
- Carga de imagenes en carpeta local `uploads/`.
- Recuperacion de contrasena mediante correo.

## Tecnologias

- Java 21
- Spring Boot 4.0.5
- Spring MVC
- Spring Security
- Spring Data JPA
- Thymeleaf
- MySQL
- Maven
- Lombok

## Seguridad

- Spring Security protege todas las rutas y gestiona la autenticacion de usuarios.
- Se usa `BCryptPasswordEncoder(12)` para cifrar contraseñas antes de guardarlas en la base de datos.
- La autenticación se realiza por email y contraseña con un `UserDetailsService` personalizado que carga el usuario desde la base de datos.
- Se usan roles para controlar acceso: `ADMIN`, `PILOTO` y `CLIENTE`.
- Rutas protegidas:
  - `/admin/**` solo para `ADMIN`
  - `/piloto/**` para `PILOTO` y `ADMIN`
  - otras rutas requieren usuario autenticado
- Login por formulario en `/auth/login` y logout seguro en `/auth/logout`.
- Recuperación de contraseña mediante token único enviado por email y marcado como usado tras el restablecimiento.
- Registro de usuarios con validación de fuerza de contraseña y verificación de email único.

## Requisitos previos

Antes de ejecutar el proyecto necesitas tener instalado:

- JDK 21
- MySQL Server
- Maven, o usar el wrapper incluido: `mvnw` / `mvnw.cmd`

## Configuracion

La configuracion principal esta en:

```text
src/main/resources/application.properties
```

Por defecto el proyecto usa MySQL en `localhost:3306` y crea la base de datos automaticamente si no existe:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/fly74_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=America/Costa_Rica&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=tu_password
```

Ajusta `spring.datasource.username` y `spring.datasource.password` segun tu instalacion local.

Tambien se configuran credenciales SMTP para el envio de correos. Antes de subir el proyecto a GitHub o desplegarlo, reemplaza cualquier credencial real por variables de entorno o valores seguros de tu ambiente.

## Ejecucion local

En Windows:

```bash
mvnw.cmd spring-boot:run
```

En Linux o macOS:

```bash
./mvnw spring-boot:run
```

Luego abre la aplicacion en:

```text
http://localhost:8080
```

## Usuario administrador inicial

Al iniciar la aplicacion, `DataInitializer` crea un usuario administrador si no existe:

```text
Correo: admin@fly74.com
Contrasena: admin123
```

Se recomienda cambiar esta contrasena despues del primer inicio de sesion.

## Rutas principales

### Publicas

- `/` - Pagina de inicio
- `/vuelos` - Listado de vuelos
- `/destinos` - Listado de destinos
- `/cotizacion` - Formulario de cotizacion
- `/auth/login` - Inicio de sesion
- `/auth/registro` - Registro de usuario

### Usuarios autenticados

- `/perfil` - Perfil del cliente
- `/reservas/nueva/{vueloId}` - Resumen de reserva
- `/reservas/pago/{reservaId}` - Pago de reserva

### Administracion

- `/admin/dashboard` - Dashboard administrativo
- `/admin/vuelos` - Gestion de vuelos
- `/admin/aeronaves` - Gestion de aeronaves
- `/admin/aeropuertos` - Gestion de aeropuertos
- `/admin/pilotos` - Gestion de pilotos
- `/admin/usuarios` - Gestion de usuarios
- `/admin/reservas` - Gestion de reservas
- `/admin/pagos` - Gestion de pagos
- `/admin/cotizaciones` - Gestion de cotizaciones

## Estructura del proyecto

```text
src/
  main/
    java/com/aerolinea/fly74/
      config/       Configuracion de seguridad, MVC e inicializacion de datos
      controller/   Controladores web publicos, autenticacion y administracion
      model/        Entidades JPA
      repository/   Repositorios Spring Data JPA
      security/     Manejo personalizado de autenticacion
      service/      Logica de negocio
      util/         Utilidades para archivos
    resources/
      static/       CSS, JavaScript e imagenes
      templates/    Vistas Thymeleaf
      application.properties
  test/
```

## Compilar y probar

Para ejecutar las pruebas:

```bash
mvnw.cmd test
```

Para generar el archivo `.jar`:

```bash
mvnw.cmd clean package
```

El artefacto generado queda en:

```text
target/fly74-0.0.1-SNAPSHOT.jar
```

Puedes ejecutarlo con:

```bash
java -jar target/fly74-0.0.1-SNAPSHOT.jar
```

## Notas de seguridad para GitHub

- No subas contrasenas reales, tokens ni claves SMTP al repositorio.
- Usa variables de entorno o perfiles separados para produccion.
- Cambia el usuario administrador inicial en ambientes reales.
- Revisa la carpeta `uploads/` antes de versionarla, ya que puede contener archivos subidos por usuarios.

## Estado del proyecto

Proyecto academico o de gestion interna para una plataforma de vuelos charter, con enfoque en administracion de vuelos, reservas, pagos y cotizaciones.
