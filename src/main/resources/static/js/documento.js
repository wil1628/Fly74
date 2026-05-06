const {
    Document, Packer, Paragraph, TextRun, Table, TableRow, TableCell,
    Header, Footer, AlignmentType, HeadingLevel, BorderStyle, WidthType,
    ShadingType, VerticalAlign, PageNumber, PageBreak, LevelFormat,
    TableOfContents, ExternalHyperlink, UnderlineType
} = require('docx');
const fs = require('fs');

// ── Colores corporativos Fly74 ─────────────────────────────────
const HUNTER = "386641";
const SAGE = "6a994e";
const LIME = "a7c957";
const CREAM = "f2e8cf";
const BRICK = "bc4749";
const DARK = "1a2e1b";
const WHITE = "FFFFFF";
const LIGHTBG = "f8f4ea";
const GRAY = "6c757d";

// ── Helpers de borde de tabla ──────────────────────────────────
const border = { style: BorderStyle.SINGLE, size: 1, color: "CCCCCC" };
const borders = { top: border, bottom: border, left: border, right: border };
const noBorder = { style: BorderStyle.NONE, size: 0, color: "FFFFFF" };
const noBorders = { top: noBorder, bottom: noBorder, left: noBorder, right: noBorder };

// ── Estilos de párrafo helpers ─────────────────────────────────
const h1 = (text) => new Paragraph({
    heading: HeadingLevel.HEADING_1,
    spacing: { before: 400, after: 200 },
    children: [new TextRun({ text, bold: true, size: 36, color: DARK, font: "Arial" })]
});

const h2 = (text) => new Paragraph({
    heading: HeadingLevel.HEADING_2,
    spacing: { before: 300, after: 150 },
    border: { bottom: { style: BorderStyle.SINGLE, size: 4, color: LIME, space: 4 } },
    children: [new TextRun({ text, bold: true, size: 28, color: HUNTER, font: "Arial" })]
});

const h3 = (text) => new Paragraph({
    heading: HeadingLevel.HEADING_3,
    spacing: { before: 240, after: 120 },
    children: [new TextRun({ text, bold: true, size: 24, color: SAGE, font: "Arial" })]
});

const h4 = (text) => new Paragraph({
    spacing: { before: 200, after: 100 },
    children: [new TextRun({ text, bold: true, size: 22, color: HUNTER, font: "Arial" })]
});

const p = (text, opts = {}) => new Paragraph({
    spacing: { before: 80, after: 80 },
    children: [new TextRun({
        text,
        size: opts.size || 22,
        color: opts.color || "333333",
        bold: opts.bold || false,
        italics: opts.italic || false,
        font: "Arial"
    })]
});

const pSpace = () => new Paragraph({ spacing: { before: 100, after: 100 }, children: [new TextRun("")] });

const bullet = (text, level = 0) => new Paragraph({
    spacing: { before: 60, after: 60 },
    numbering: { reference: "bullets", level },
    children: [new TextRun({ text, size: 22, color: "333333", font: "Arial" })]
});

const numbered = (text, level = 0) => new Paragraph({
    spacing: { before: 60, after: 60 },
    numbering: { reference: "numbers", level },
    children: [new TextRun({ text, size: 22, color: "333333", font: "Arial" })]
});

const code = (text) => new Paragraph({
    spacing: { before: 80, after: 80 },
    indent: { left: 720 },
    shading: { fill: "F4F4F4", type: ShadingType.CLEAR },
    children: [new TextRun({ text, size: 18, font: "Courier New", color: "1a2e1b" })]
});

const pageBreak = () => new Paragraph({
    children: [new PageBreak()]
});

// ── Tabla de 2 columnas genérica ───────────────────────────────
const tabla2col = (headers, rows, colWidths = [4680, 4680]) => {
    const headerRow = new TableRow({
        tableHeader: true,
        children: headers.map((h, i) => new TableCell({
            borders,
            width: { size: colWidths[i], type: WidthType.DXA },
            shading: { fill: HUNTER, type: ShadingType.CLEAR },
            margins: { top: 100, bottom: 100, left: 150, right: 150 },
            children: [new Paragraph({
                children: [new TextRun({ text: h, bold: true, color: WHITE, size: 20, font: "Arial" })]
            })]
        }))
    });

    const dataRows = rows.map((row, ri) => new TableRow({
        children: row.map((cell, ci) => new TableCell({
            borders,
            width: { size: colWidths[ci], type: WidthType.DXA },
            shading: { fill: ri % 2 === 0 ? "FFFFFF" : LIGHTBG, type: ShadingType.CLEAR },
            margins: { top: 80, bottom: 80, left: 150, right: 150 },
            children: [new Paragraph({
                children: [new TextRun({ text: String(cell), size: 20, color: "333333", font: "Arial" })]
            })]
        }))
    }));

    return new Table({
        width: { size: colWidths.reduce((a, b) => a + b, 0), type: WidthType.DXA },
        columnWidths: colWidths,
        rows: [headerRow, ...dataRows]
    });
};

// ── Info box (cuadro destacado) ────────────────────────────────
const infoBox = (titulo, texto, color = SAGE) => new Table({
    width: { size: 9360, type: WidthType.DXA },
    columnWidths: [400, 8960],
    rows: [new TableRow({
        children: [
            new TableCell({
                borders: noBorders,
                width: { size: 400, type: WidthType.DXA },
                shading: { fill: color, type: ShadingType.CLEAR },
                margins: { top: 100, bottom: 100, left: 100, right: 100 },
                children: [new Paragraph({ children: [new TextRun("")] })]
            }),
            new TableCell({
                borders: noBorders,
                width: { size: 8960, type: WidthType.DXA },
                shading: { fill: "f0f7ee", type: ShadingType.CLEAR },
                margins: { top: 150, bottom: 150, left: 200, right: 200 },
                children: [
                    new Paragraph({
                        children: [new TextRun({ text: titulo, bold: true, size: 22, color: HUNTER, font: "Arial" })]
                    }),
                    new Paragraph({
                        children: [new TextRun({ text: texto, size: 20, color: "333333", font: "Arial" })]
                    })
                ]
            })
        ]
    })]
});

// ─────────────────────────────────────────────────────────────────
// DOCUMENTO
// ─────────────────────────────────────────────────────────────────
const doc = new Document({

    numbering: {
        config: [
            {
                reference: "bullets",
                levels: [{
                    level: 0, format: LevelFormat.BULLET, text: "\u2022",
                    alignment: AlignmentType.LEFT,
                    style: { paragraph: { indent: { left: 720, hanging: 360 } } }
                }, {
                    level: 1, format: LevelFormat.BULLET, text: "-",
                    alignment: AlignmentType.LEFT,
                    style: { paragraph: { indent: { left: 1080, hanging: 360 } } }
                }]
            },
            {
                reference: "numbers",
                levels: [{
                    level: 0, format: LevelFormat.DECIMAL, text: "%1.",
                    alignment: AlignmentType.LEFT,
                    style: { paragraph: { indent: { left: 720, hanging: 360 } } }
                }]
            }
        ]
    },

    styles: {
        default: {
            document: { run: { font: "Arial", size: 22, color: "333333" } }
        },
        paragraphStyles: [
            {
                id: "Heading1", name: "Heading 1", basedOn: "Normal", next: "Normal", quickFormat: true,
                run: { size: 36, bold: true, font: "Arial", color: DARK },
                paragraph: { spacing: { before: 400, after: 200 }, outlineLevel: 0 }
            },
            {
                id: "Heading2", name: "Heading 2", basedOn: "Normal", next: "Normal", quickFormat: true,
                run: { size: 28, bold: true, font: "Arial", color: HUNTER },
                paragraph: { spacing: { before: 300, after: 150 }, outlineLevel: 1 }
            },
            {
                id: "Heading3", name: "Heading 3", basedOn: "Normal", next: "Normal", quickFormat: true,
                run: { size: 24, bold: true, font: "Arial", color: SAGE },
                paragraph: { spacing: { before: 240, after: 120 }, outlineLevel: 2 }
            }
        ]
    },

    sections: [{
        properties: {
            page: {
                size: { width: 12240, height: 15840 },
                margin: { top: 1440, right: 1080, bottom: 1440, left: 1080 }
            }
        },

        headers: {
            default: new Header({
                children: [
                    new Table({
                        width: { size: 10080, type: WidthType.DXA },
                        columnWidths: [6000, 4080],
                        rows: [new TableRow({
                            children: [
                                new TableCell({
                                    borders: noBorders,
                                    width: { size: 6000, type: WidthType.DXA },
                                    margins: { top: 60, bottom: 60, left: 0, right: 0 },
                                    children: [new Paragraph({
                                        children: [
                                            new TextRun({ text: "✈ FLY74", bold: true, size: 24, color: HUNTER, font: "Arial" }),
                                            new TextRun({ text: "  —  Documentación Técnica", size: 20, color: GRAY, font: "Arial" })
                                        ]
                                    })]
                                }),
                                new TableCell({
                                    borders: noBorders,
                                    width: { size: 4080, type: WidthType.DXA },
                                    margins: { top: 60, bottom: 60, left: 0, right: 0 },
                                    children: [new Paragraph({
                                        alignment: AlignmentType.RIGHT,
                                        children: [new TextRun({ text: "Versión 1.0  |  2024", size: 18, color: GRAY, font: "Arial" })]
                                    })]
                                })
                            ]
                        })]
                    }),
                    new Paragraph({
                        border: { bottom: { style: BorderStyle.SINGLE, size: 6, color: LIME, space: 4 } },
                        children: [new TextRun("")]
                    })
                ]
            })
        },

        footers: {
            default: new Footer({
                children: [
                    new Paragraph({
                        border: { top: { style: BorderStyle.SINGLE, size: 4, color: LIME, space: 4 } },
                        children: [new TextRun("")]
                    }),
                    new Table({
                        width: { size: 10080, type: WidthType.DXA },
                        columnWidths: [5040, 5040],
                        rows: [new TableRow({
                            children: [
                                new TableCell({
                                    borders: noBorders,
                                    width: { size: 5040, type: WidthType.DXA },
                                    children: [new Paragraph({
                                        children: [new TextRun({ text: "Fly74 — Plataforma Charter Costa Rica", size: 18, color: GRAY, font: "Arial" })]
                                    })]
                                }),
                                new TableCell({
                                    borders: noBorders,
                                    width: { size: 5040, type: WidthType.DXA },
                                    children: [new Paragraph({
                                        alignment: AlignmentType.RIGHT,
                                        children: [
                                            new TextRun({ text: "Página ", size: 18, color: GRAY, font: "Arial" }),
                                            PageNumber.CURRENT,
                                        ]
                                    })]
                                })
                            ]
                        })]
                    })
                ]
            })
        },

        children: [

            // ─── PORTADA ─────────────────────────────────────────────
            new Table({
                width: { size: 10080, type: WidthType.DXA },
                columnWidths: [10080],
                rows: [new TableRow({
                    children: [new TableCell({
                        borders: noBorders,
                        width: { size: 10080, type: WidthType.DXA },
                        shading: { fill: DARK, type: ShadingType.CLEAR },
                        margins: { top: 1440, bottom: 1440, left: 720, right: 720 },
                        children: [
                            new Paragraph({
                                alignment: AlignmentType.CENTER,
                                spacing: { before: 400, after: 200 },
                                children: [new TextRun({ text: "✈  FLY74", bold: true, size: 72, color: LIME, font: "Arial" })]
                            }),
                            new Paragraph({
                                alignment: AlignmentType.CENTER,
                                spacing: { before: 100, after: 200 },
                                children: [new TextRun({ text: "Plataforma de Vuelos Charter en Costa Rica", size: 32, color: CREAM, font: "Arial" })]
                            }),
                            new Paragraph({
                                alignment: AlignmentType.CENTER,
                                spacing: { before: 200, after: 400 },
                                children: [new TextRun({ text: "─────────────────────────────────────────", size: 20, color: SAGE, font: "Arial" })]
                            }),
                            new Paragraph({
                                alignment: AlignmentType.CENTER,
                                spacing: { before: 100, after: 80 },
                                children: [new TextRun({ text: "DOCUMENTACIÓN TÉCNICA COMPLETA", bold: true, size: 28, color: WHITE, font: "Arial" })]
                            }),
                            new Paragraph({
                                alignment: AlignmentType.CENTER,
                                spacing: { before: 80, after: 80 },
                                children: [new TextRun({ text: "Backend · Frontend · Arquitectura · Diagramas", size: 22, color: "aaaaaa", font: "Arial" })]
                            }),
                            new Paragraph({
                                alignment: AlignmentType.CENTER,
                                spacing: { before: 300, after: 200 },
                                children: [new TextRun({ text: "Stack: Java 17  ·  Spring Boot 3  ·  MySQL 8  ·  Thymeleaf  ·  Bootstrap 5", size: 20, color: LIME, font: "Arial" })]
                            }),
                            new Paragraph({
                                alignment: AlignmentType.CENTER,
                                spacing: { before: 200, after: 100 },
                                children: [new TextRun({ text: "Versión 1.0  —  2024", size: 20, color: "888888", font: "Arial" })]
                            }),
                        ]
                    })]
                })]
            }),

            pageBreak(),

            // ─── TABLA DE CONTENIDOS ─────────────────────────────────
            h1("Tabla de Contenidos"),
            new TableOfContents("Contenido", {
                hyperlink: true,
                headingStyleRange: "1-3",
            }),
            pageBreak(),

            // ─── 1. RESUMEN EJECUTIVO ─────────────────────────────────
            h1("1. Resumen Ejecutivo"),

            p("Fly74 es una plataforma web full-stack para la gestión y reserva de vuelos charter privados en Costa Rica. El sistema permite a clientes buscar y reservar vuelos disponibles, solicitar cotizaciones personalizadas y realizar pagos simulados de forma segura. Simultáneamente, ofrece a los administradores un panel de control completo para gestionar todos los recursos operativos de la empresa."),
            pSpace(),

            infoBox("Objetivo del Proyecto",
                "Desarrollar un sistema web profesional que digitalice completamente la operación de una aerolínea charter costarricense: desde la publicación de vuelos hasta la confirmación del pago, pasando por la gestión de pilotos, aeronaves y aeropuertos.",
                SAGE),

            pSpace(),
            h3("Características Principales"),
            bullet("Reserva de vuelos charter con pago simulado integrado"),
            bullet("Sistema de cotizaciones con respuesta por email (Gmail SMTP)"),
            bullet("Autenticación y autorización por roles (Admin, Cliente, Piloto)"),
            bullet("Panel administrativo con CRUD completo de todas las entidades"),
            bullet("Subida de fotos para aeropuertos, aeronaves y pilotos"),
            bullet("Diseño responsivo con paleta de colores corporativa"),
            bullet("Confirmaciones automáticas por correo electrónico"),

            pageBreak(),

            // ─── 2. STACK TECNOLÓGICO ─────────────────────────────────
            h1("2. Stack Tecnológico"),
            pSpace(),

            h2("2.1 Backend"),
            tabla2col(
                ["Tecnología", "Versión / Detalle"],
                [
                    ["Java", "17 LTS (JDK)"],
                    ["Spring Boot", "3.x — Framework principal"],
                    ["Spring Security", "6.x — Autenticación y autorización"],
                    ["Spring Data JPA", "Persistencia con Hibernate ORM"],
                    ["Spring Mail", "Integración Gmail SMTP (STARTTLS)"],
                    ["Spring MVC", "Patrón MVC para controladores"],
                    ["MySQL", "8.0 — Base de datos relacional"],
                    ["Hibernate", "Dialecto MySQL8Dialect"],
                    ["Lombok", "Reducción de boilerplate (@Data, @Builder)"],
                    ["Bean Validation", "Validaciones con @Valid, @NotBlank, @Email"],
                    ["BCrypt", "Encriptación de contraseñas (factor 12)"],
                    ["Maven", "Gestión de dependencias y build"],
                ],
                [5200, 4160]
            ),

            pSpace(),
            h2("2.2 Frontend"),
            tabla2col(
                ["Tecnología", "Uso"],
                [
                    ["Thymeleaf 3", "Motor de plantillas server-side"],
                    ["Thymeleaf Spring Security", "Integración th:sec en vistas"],
                    ["Bootstrap 5.3", "Framework CSS responsivo"],
                    ["Bootstrap Icons 1.11", "Librería de iconos SVG"],
                    ["Google Fonts", "Playfair Display + DM Sans"],
                    ["CSS Variables", "Sistema de diseño con paleta corporativa"],
                    ["JavaScript Vanilla", "Animaciones, scroll reveal, preview fotos"],
                    ["IntersectionObserver API", "Animaciones de entrada al hacer scroll"],
                ],
                [5200, 4160]
            ),

            pSpace(),
            h2("2.3 Infraestructura y Herramientas"),
            tabla2col(
                ["Herramienta", "Propósito"],
                [
                    ["IntelliJ IDEA", "IDE de desarrollo principal"],
                    ["Spring Initializr", "Generación del proyecto base"],
                    ["MySQL Workbench", "Administración de base de datos"],
                    ["Gmail SMTP", "Envío de correos transaccionales"],
                    ["Sistema de archivos local", "Almacenamiento de imágenes subidas"],
                    ["Git", "Control de versiones"],
                ],
                [5200, 4160]
            ),

            pageBreak(),

            // ─── 3. ARQUITECTURA ──────────────────────────────────────
            h1("3. Arquitectura del Sistema"),
            pSpace(),

            h2("3.1 Patrón Arquitectónico"),
            p("Fly74 sigue una arquitectura en capas basada en el patrón MVC (Model-View-Controller) implementado con Spring Boot. La separación de responsabilidades se organiza en las siguientes capas:"),
            pSpace(),

            tabla2col(
                ["Capa", "Responsabilidad"],
                [
                    ["Presentación (Views)", "Plantillas Thymeleaf que renderizan HTML dinámico"],
                    ["Controladores (Controllers)", "Reciben requests HTTP, invocan servicios, retornan vistas"],
                    ["Servicios (Services)", "Lógica de negocio, transacciones, envío de emails"],
                    ["Repositorios (Repositories)", "Acceso a datos mediante Spring Data JPA"],
                    ["Modelos (Models/Entities)", "Entidades JPA mapeadas a tablas MySQL"],
                    ["Seguridad (Security)", "Spring Security con autenticación por sesión"],
                    ["Configuración (Config)", "SecurityConfig, WebMvcConfig, DataInitializer"],
                ],
                [4000, 5360]
            ),

            pSpace(),
            h2("3.2 Estructura de Paquetes"),
            code("com.aerolinea.fly74/"),
            code("├── config/"),
            code("│   ├── SecurityConfig.java"),
            code("│   ├── WebMvcConfig.java"),
            code("│   └── DataInitializer.java"),
            code("├── controller/"),
            code("│   ├── AuthController.java"),
            code("│   ├── MainController.java"),
            code("│   ├── VueloController.java"),
            code("│   ├── ReservaController.java"),
            code("│   ├── CotizacionController.java"),
            code("│   ├── DestinoController.java"),
            code("│   ├── PerfilController.java"),
            code("│   ├── PilotoPerfilController.java"),
            code("│   └── admin/"),
            code("│       ├── AdminDashboardController.java"),
            code("│       ├── AdminVueloController.java"),
            code("│       ├── AdminAeropuertoController.java"),
            code("│       ├── AdminAeronaveController.java"),
            code("│       ├── AdminPilotoController.java"),
            code("│       ├── AdminUsuarioController.java"),
            code("│       ├── AdminCotizacionController.java"),
            code("│       ├── AdminReservaController.java"),
            code("│       ├── AdminPagoController.java"),
            code("│       └── AdminPerfilController.java"),
            code("├── model/"),
            code("│   ├── Usuario.java"),
            code("│   ├── Piloto.java"),
            code("│   ├── Vuelo.java"),
            code("│   ├── Aeronave.java"),
            code("│   ├── Aeropuerto.java"),
            code("│   ├── Reserva.java"),
            code("│   ├── Cotizacion.java"),
            code("│   └── Pago.java"),
            code("├── repository/"),
            code("│   └── [8 repositorios JPA]"),
            code("├── service/"),
            code("│   └── [10 servicios de negocio]"),
            code("└── resources/"),
            code("    ├── templates/          ← Plantillas Thymeleaf"),
            code("    ├── static/css/         ← Estilos CSS"),
            code("    └── application.properties"),

            pSpace(),
            h2("3.3 Flujo de una Petición HTTP"),
            numbered("El navegador envía una petición HTTP al servidor (puerto 8080)"),
            numbered("Spring Security intercepta la petición y verifica autenticación/autorización"),
            numbered("El DispatcherServlet enruta al Controller correspondiente"),
            numbered("El Controller invoca los Services necesarios"),
            numbered("Los Services ejecutan la lógica de negocio y llaman a los Repositories"),
            numbered("Los Repositories ejecutan consultas JPA/SQL contra MySQL"),
            numbered("Los datos suben por las capas hasta el Controller"),
            numbered("El Controller popula el Model y retorna el nombre del template"),
            numbered("Thymeleaf renderiza el HTML con los datos del Model"),
            numbered("El HTML resultante se envía como respuesta al navegador"),

            pageBreak(),

            // ─── 4. MODELOS DE DATOS ──────────────────────────────────
            h1("4. Modelos de Datos"),
            pSpace(),

            h2("4.1 Entidad: Usuario"),
            tabla2col(
                ["Campo", "Tipo / Restricción"],
                [
                    ["id", "BIGINT, PK, AUTO_INCREMENT"],
                    ["nombre", "VARCHAR(100), NOT NULL"],
                    ["apellidos", "VARCHAR(100), NOT NULL"],
                    ["email", "VARCHAR(150), UNIQUE, NOT NULL"],
                    ["password", "VARCHAR(255), NOT NULL — BCrypt hash"],
                    ["telefono", "VARCHAR(20), nullable"],
                    ["foto_perfil", "VARCHAR(300) — ruta relativa"],
                    ["rol", "ENUM: ADMIN | CLIENTE | PILOTO"],
                    ["estado", "ENUM: ACTIVA | SUSPENDIDA | INACTIVA"],
                    ["fecha_registro", "DATETIME, auto-asignado en @PrePersist"],
                ],
                [4000, 5360]
            ),

            pSpace(),
            h2("4.2 Entidad: Piloto"),
            tabla2col(
                ["Campo", "Tipo / Restricción"],
                [
                    ["id", "BIGINT, PK, AUTO_INCREMENT"],
                    ["nombre", "VARCHAR(100), NOT NULL"],
                    ["apellidos", "VARCHAR(100), NOT NULL"],
                    ["email", "VARCHAR(150), UNIQUE, NOT NULL"],
                    ["telefono", "VARCHAR(20)"],
                    ["foto_perfil", "VARCHAR(300) — ruta relativa"],
                    ["horas_vuelo", "INT"],
                    ["biografia", "TEXT"],
                    ["licencia", "ENUM: PPL | CPL | ATPL"],
                    ["estado", "ENUM: DISPONIBLE | EN_VUELO | INACTIVO"],
                    ["usuario_id", "BIGINT, FK → usuarios.id, UNIQUE"],
                ],
                [4000, 5360]
            ),

            pSpace(),
            h2("4.3 Entidad: Aeropuerto"),
            tabla2col(
                ["Campo", "Tipo / Restricción"],
                [
                    ["id", "BIGINT, PK, AUTO_INCREMENT"],
                    ["nombre", "VARCHAR(150), NOT NULL"],
                    ["codigo_iata", "VARCHAR(10), UNIQUE"],
                    ["descripcion", "TEXT"],
                    ["foto", "VARCHAR(300)"],
                    ["latitud", "DOUBLE"],
                    ["longitud", "DOUBLE"],
                    ["tipo", "ENUM: INTERNACIONAL | NACIONAL | PRIVADO"],
                    ["provincia", "ENUM: SAN_JOSE | ALAJUELA | CARTAGO | HEREDIA | GUANACASTE | PUNTARENAS | LIMON"],
                ],
                [4000, 5360]
            ),

            pSpace(),
            h2("4.4 Entidad: Aeronave"),
            tabla2col(
                ["Campo", "Tipo / Restricción"],
                [
                    ["id", "BIGINT, PK, AUTO_INCREMENT"],
                    ["modelo", "VARCHAR(100), NOT NULL"],
                    ["matricula", "VARCHAR(20), UNIQUE, NOT NULL"],
                    ["capacidad_pasajeros", "INT, NOT NULL"],
                    ["capacidad_carga_kg", "DOUBLE"],
                    ["foto", "VARCHAR(300)"],
                    ["descripcion", "TEXT"],
                    ["tipo", "ENUM: HELICOPTERO | AVION_LIVIANO | TURBOPROP | JET_PRIVADO"],
                    ["estado", "ENUM: DISPONIBLE | EN_MANTENIMIENTO | EN_VUELO"],
                ],
                [4000, 5360]
            ),

            pSpace(),
            h2("4.5 Entidad: Vuelo"),
            tabla2col(
                ["Campo", "Tipo / Restricción"],
                [
                    ["id", "BIGINT, PK, AUTO_INCREMENT"],
                    ["fecha_salida", "DATETIME, NOT NULL"],
                    ["fecha_llegada", "DATETIME, NOT NULL"],
                    ["precio_trayecto", "DECIMAL(10,2), NOT NULL — precio del vuelo completo"],
                    ["descripcion", "TEXT"],
                    ["estado", "ENUM: DISPONIBLE | RESERVADO | COMPLETADO | CANCELADO"],
                    ["tipo", "ENUM: IDA | IDA_Y_REGRESO | PRIVADO"],
                    ["aeropuerto_origen_id", "BIGINT, FK → aeropuertos.id, NOT NULL"],
                    ["aeropuerto_destino_id", "BIGINT, FK → aeropuertos.id, NOT NULL"],
                    ["aeronave_id", "BIGINT, FK → aeronaves.id, NOT NULL"],
                    ["piloto_id", "BIGINT, FK → pilotos.id, NOT NULL"],
                ],
                [4000, 5360]
            ),

            pSpace(),
            h2("4.6 Entidad: Reserva"),
            tabla2col(
                ["Campo", "Tipo / Restricción"],
                [
                    ["id", "BIGINT, PK, AUTO_INCREMENT"],
                    ["fecha_reserva", "DATETIME, auto @PrePersist"],
                    ["notas", "TEXT, nullable"],
                    ["estado", "ENUM: PENDIENTE | CONFIRMADA | CANCELADA | COMPLETADA"],
                    ["cliente_id", "BIGINT, FK → usuarios.id, NOT NULL"],
                    ["vuelo_id", "BIGINT, FK → vuelos.id, NOT NULL, UNIQUE"],
                ],
                [4000, 5360]
            ),

            pSpace(),
            h2("4.7 Entidad: Pago"),
            tabla2col(
                ["Campo", "Tipo / Restricción"],
                [
                    ["id", "BIGINT, PK, AUTO_INCREMENT"],
                    ["monto", "DECIMAL(10,2), NOT NULL"],
                    ["fecha_pago", "DATETIME, auto @PrePersist"],
                    ["referencia", "VARCHAR(50), UNIQUE — formato: FLY-XXXXXXXX"],
                    ["ultimos_4_digitos", "VARCHAR(4) — nunca el número completo"],
                    ["nombre_tarjeta", "VARCHAR(100)"],
                    ["metodo_pago", "ENUM: TARJETA_CREDITO | TARJETA_DEBITO | TRANSFERENCIA"],
                    ["estado", "ENUM: PENDIENTE | APROBADO | RECHAZADO | REEMBOLSADO"],
                    ["reserva_id", "BIGINT, FK → reservas.id, NOT NULL, UNIQUE"],
                ],
                [4000, 5360]
            ),

            pSpace(),
            h2("4.8 Entidad: Cotizacion"),
            tabla2col(
                ["Campo", "Tipo / Restricción"],
                [
                    ["id", "BIGINT, PK, AUTO_INCREMENT"],
                    ["nombre_solicitante", "VARCHAR(100), NOT NULL"],
                    ["apellidos_solicitante", "VARCHAR(100), NOT NULL"],
                    ["email_solicitante", "VARCHAR(150), NOT NULL"],
                    ["telefono_solicitante", "VARCHAR(20)"],
                    ["destino_deseado", "VARCHAR(150), NOT NULL"],
                    ["fecha_deseada", "DATE, NOT NULL"],
                    ["cantidad_adultos", "INT, default 1"],
                    ["cantidad_ninos", "INT, default 0"],
                    ["cantidad_bebes", "INT, default 0"],
                    ["cantidad_mascotas", "INT, default 0"],
                    ["mensaje", "TEXT"],
                    ["respuesta_admin", "TEXT"],
                    ["precio_ofertado", "DECIMAL(10,2)"],
                    ["fecha_respuesta", "DATETIME"],
                    ["fecha_solicitud", "DATETIME, auto @PrePersist"],
                    ["tipo_vuelo", "ENUM: IDA | IDA_Y_REGRESO, NOT NULL"],
                    ["estado", "ENUM: PENDIENTE | RESPONDIDA | CANCELADA"],
                    ["usuario_id", "BIGINT, FK → usuarios.id, NULLABLE"],
                ],
                [4000, 5360]
            ),

            pageBreak(),

            // ─── 5. SEGURIDAD ─────────────────────────────────────────
            h1("5. Seguridad"),
            pSpace(),

            h2("5.1 Spring Security — Roles y Permisos"),
            tabla2col(
                ["Rol", "Rutas accesibles"],
                [
                    ["Anónimo (sin login)", "/, /vuelos, /vuelos/buscar, /vuelos/{id}, /destinos/**, /cotizacion, /cotizacion/enviar, /auth/login, /auth/registro"],
                    ["CLIENTE", "Todo lo anterior + /perfil/**, /reservas/**"],
                    ["PILOTO", "Todo lo anterior + /piloto/**"],
                    ["ADMIN", "Todo + /admin/**"],
                ],
                [2500, 6860]
            ),

            pSpace(),
            h2("5.2 Mecanismos de Seguridad Implementados"),
            bullet("BCryptPasswordEncoder con factor de costo 12 para contraseñas"),
            bullet("CSRF protection habilitado por defecto en Spring Security"),
            bullet("Sesiones HTTP con invalidación al hacer logout"),
            bullet("DaoAuthenticationProvider conectado a UserDetailsServiceImpl"),
            bullet("Verificación de propiedad en reservas: solo el dueño puede pagar"),
            bullet("Acceso a rutas de admin solo con ROLE_ADMIN"),
            bullet("Solo últimos 4 dígitos de tarjeta almacenados (nunca el número completo)"),

            pSpace(),
            h2("5.3 Flujo de Autenticación"),
            numbered("Usuario envía POST /auth/login con email y password"),
            numbered("Spring Security invoca UserDetailsServiceImpl.loadUserByUsername(email)"),
            numbered("Se busca el usuario en BD por email"),
            numbered("BCrypt.matches() compara la contraseña con el hash almacenado"),
            numbered("Si coincide, se crea la sesión con el rol del usuario"),
            numbered("AuthController.dashboard() redirige según el rol detectado"),

            pageBreak(),

            // ─── 6. MÓDULOS DEL SISTEMA ───────────────────────────────
            h1("6. Módulos del Sistema"),
            pSpace(),

            h2("6.1 Módulo de Autenticación"),
            h4("AuthController.java"),
            bullet("GET /auth/login — Muestra formulario de login"),
            bullet("GET /auth/registro — Muestra formulario de registro"),
            bullet("POST /auth/registro/guardar — Procesa registro con validación Bean Validation"),
            bullet("GET /auth/dashboard — Redirige por rol (ADMIN, PILOTO, CLIENTE)"),
            pSpace(),
            h4("UserDetailsServiceImpl.java"),
            p("Implementa UserDetailsService de Spring Security. Carga usuario por email y construye un UserDetails con el rol en formato ROLE_ADMIN, ROLE_CLIENTE, ROLE_PILOTO."),

            pSpace(),
            h2("6.2 Módulo de Vuelos (Público)"),
            bullet("GET /vuelos — Lista todos los vuelos con estado=DISPONIBLE"),
            bullet("GET /vuelos/buscar?origenId=&destinoId= — Búsqueda con filtros opcionales"),
            bullet("GET /vuelos/{id} — Detalle completo: ruta, piloto, aeronave, aeropuertos"),
            bullet("El botón Reservar solo aparece para usuarios autenticados"),
            bullet("Usuarios anónimos ven el botón pero son redirigidos al login"),

            pSpace(),
            h2("6.3 Módulo de Destinos (Público)"),
            bullet("GET /destinos — Grid de aeropuertos cargados desde BD"),
            bullet("GET /destinos/{id} — Detalle con foto y enlace a vuelos disponibles"),
            bullet("Las fotos se suben desde el panel admin y se muestran aquí"),

            pSpace(),
            h2("6.4 Módulo de Cotizaciones"),
            p("El módulo de cotizaciones es accesible sin login. Si el usuario está autenticado, el formulario pre-llena sus datos personales automáticamente."),
            bullet("POST /cotizacion/enviar — Guarda cotización y envía email de confirmación"),
            bullet("Admin puede responder desde /admin/cotizaciones/{id} con precio ofertado"),
            bullet("Al responder, se envía email automático al solicitante con la respuesta"),
            bullet("Las cotizaciones se vinculan al usuario si estaba logueado al solicitarlas"),

            pSpace(),
            h2("6.5 Módulo de Reservas"),
            p("El flujo de reserva es: seleccionar vuelo → resumen → pago → resultado. Un vuelo charter es reservado de forma completa (no por asientos individuales)."),
            bullet("GET /reservas/nueva/{vueloId} — Muestra resumen del vuelo antes de confirmar"),
            bullet("POST /reservas/crear/{vueloId} — Crea reserva PENDIENTE y marca vuelo RESERVADO"),
            bullet("GET /reservas/pago/{reservaId} — Formulario de pago simulado"),
            bullet("POST /reservas/pago/{reservaId}/procesar — Procesa el pago"),

            pSpace(),
            h2("6.6 Módulo de Pago Simulado"),
            p("El pago es completamente simulado. En producción real se reemplazaría por una pasarela como Stripe o SINPE."),
            infoBox("Lógica de Simulación",
                "Si los últimos 4 dígitos de la tarjeta son '0000' → Pago RECHAZADO. Cualquier otro número → Pago APROBADO. Solo se almacenan los últimos 4 dígitos, nunca el número completo.",
                BRICK),
            pSpace(),
            bullet("Pago APROBADO: Reserva pasa a CONFIRMADA, se envía email de confirmación"),
            bullet("Pago RECHAZADO: Reserva se CANCELA, vuelo vuelve a DISPONIBLE"),
            bullet("Se genera referencia única: FLY-XXXXXXXX con UUID"),
            bullet("Admin puede marcar pagos como REEMBOLSADOS desde el panel"),

            pageBreak(),

            // ─── 7. PANEL ADMINISTRADOR ───────────────────────────────
            h1("7. Panel Administrador"),
            pSpace(),

            h2("7.1 Dashboard"),
            p("El dashboard muestra estadísticas en tiempo real del sistema:"),
            bullet("Total de usuarios registrados"),
            bullet("Vuelos disponibles actualmente"),
            bullet("Total de reservas"),
            bullet("Cotizaciones pendientes de respuesta"),
            bullet("Total recaudado (suma de pagos aprobados)"),
            bullet("Pagos aprobados y rechazados"),
            bullet("Últimas 5 cotizaciones pendientes con acceso directo"),
            bullet("Últimos 5 pagos aprobados"),

            pSpace(),
            h2("7.2 CRUD de Entidades"),
            tabla2col(
                ["Entidad", "Operaciones disponibles"],
                [
                    ["Vuelos", "Crear, editar, eliminar, cambiar estado, asignar piloto/aeronave/aeropuertos"],
                    ["Aeropuertos", "Crear, editar, eliminar, subir foto, seleccionar provincia y tipo"],
                    ["Aeronaves", "Crear, editar, eliminar, subir foto, gestionar capacidad"],
                    ["Pilotos", "Crear, editar, eliminar, subir foto, vincular a usuario, gestionar licencia"],
                    ["Usuarios", "Listar, cambiar rol inline, cambiar estado inline, eliminar"],
                ],
                [3500, 5860]
            ),

            pSpace(),
            h2("7.3 Gestión de Cotizaciones"),
            bullet("Lista con filtros por estado: TODAS, PENDIENTE, RESPONDIDA, CANCELADA"),
            bullet("Vista detalle con todos los datos del solicitante y pasajeros"),
            bullet("Formulario de respuesta con campo de precio ofertado opcional"),
            bullet("Al responder, se envía automáticamente un email HTML al solicitante"),
            bullet("Opción de cancelar cotizaciones pendientes"),

            pSpace(),
            h2("7.4 Gestión de Reservas"),
            bullet("Lista completa con estado, cliente, ruta, fecha y precio"),
            bullet("Vista detalle con información del cliente, vuelo, piloto y aeronave"),
            bullet("Acción de completar reservas (tras el vuelo) → actualiza vuelo a COMPLETADO"),
            bullet("Acción de cancelar reservas → libera el vuelo (vuelve a DISPONIBLE)"),

            pSpace(),
            h2("7.5 Gestión de Pagos"),
            bullet("Lista con estadísticas visuales: total recaudado, aprobados, rechazados, reembolsados"),
            bullet("Filtros por estado de pago"),
            bullet("Vista detalle con comprobante visual tipo tarjeta de crédito"),
            bullet("Acción de reembolso: solo disponible para pagos APROBADOS"),

            pSpace(),
            h2("7.6 Subida de Fotos"),
            p("El sistema de subida de fotos usa FileStorageService con las siguientes características:"),
            bullet("Carpeta de uploads fuera del classpath: /uploads/ en la raíz del proyecto"),
            bullet("WebMvcConfig mapea /uploads/** como recurso estático accesible desde el navegador"),
            bullet("Subcarpetas por entidad: /uploads/pilotos/, /uploads/aeronaves/, /uploads/aeropuertos/"),
            bullet("Nombres únicos generados con UUID para evitar colisiones"),
            bullet("Validación de tipo de archivo: solo imágenes (image/*)"),
            bullet("Al editar, la foto anterior se elimina del disco antes de guardar la nueva"),
            bullet("Límite: 5MB por archivo, 10MB por request"),

            pageBreak(),

            // ─── 8. SERVICIOS DE CORREO ───────────────────────────────
            h1("8. Servicios de Correo Electrónico"),
            pSpace(),

            h2("8.1 Configuración SMTP"),
            code("spring.mail.host=smtp.gmail.com"),
            code("spring.mail.port=587"),
            code("spring.mail.username=tu_correo@gmail.com"),
            code("spring.mail.password=tu_app_password"),
            code("spring.mail.properties.mail.smtp.auth=true"),
            code("spring.mail.properties.mail.smtp.starttls.enable=true"),

            pSpace(),
            infoBox("Importante",
                "Se requiere una App Password de Google (no la contraseña normal de Gmail). Se genera en: Google Account → Seguridad → Verificación en 2 pasos → Contraseñas de aplicación.",
                SAGE),

            pSpace(),
            h2("8.2 Emails Enviados por el Sistema"),
            tabla2col(
                ["Evento", "Destinatario", "Contenido"],
                [
                    ["Cotización enviada", "Solicitante", "Confirmación de recepción con datos de la cotización"],
                    ["Admin responde cotización", "Solicitante", "Respuesta y precio ofertado en HTML estilizado"],
                    ["Pago aprobado", "Cliente", "Comprobante con referencia, ruta, fecha y monto"],
                ],
                [3000, 2500, 4000]  // 3 columnas
            ),

            pSpace(),
            h2("8.3 Diseño de Emails"),
            p("Todos los emails se construyen con HTML puro por concatenación de strings (no con String.formatted()) para evitar que los punto y coma del CSS sean interpretados como especificadores de formato por Java (UnknownFormatConversionException). El diseño sigue la paleta corporativa de Fly74 con fondo oscuro, acentos en verde lima y botones de acción."),

            pageBreak(),

            // ─── 9. FRONTEND ─────────────────────────────────────────
            h1("9. Frontend — Sistema de Diseño"),
            pSpace(),

            h2("9.1 Paleta de Colores Corporativos"),
            tabla2col(
                ["Variable CSS", "Hex", "Uso principal"],
                [
                    ["--hunter", "#386641", "Color primario: headers, textos destacados, badges"],
                    ["--sage", "#6a994e", "Color secundario: hovers, iconos, bordes activos"],
                    ["--lime", "#a7c957", "Acento principal: botones CTA, gradientes, iconos"],
                    ["--cream", "#f2e8cf", "Texto sobre fondos oscuros, fondos claros secundarios"],
                    ["--brick", "#bc4749", "Alertas de error, acciones destructivas, badges críticos"],
                    ["--dark", "#1a2e1b", "Fondos navbar, hero, sidebar admin"],
                    ["--light", "#f8f4ea", "Fondo general de páginas"],
                ],
                [2800, 1800, 4760]
            ),

            pSpace(),
            h2("9.2 Tipografía"),
            bullet("Display/Títulos: Playfair Display (Google Fonts) — serif elegante"),
            bullet("Cuerpo/UI: DM Sans (Google Fonts) — sans-serif moderna y legible"),
            bullet("Código/Matrículas: Courier New — monospace para datos técnicos"),

            pSpace(),
            h2("9.3 Sistema de Componentes CSS"),
            tabla2col(
                ["Componente", "Descripción"],
                [
                    ["btn-primary-fly", "Botón principal con gradiente lime→sage y hover con elevación"],
                    ["btn-outline-fly", "Botón secundario transparente para fondos oscuros"],
                    ["btn-hunter", "Botón verde oscuro para acciones secundarias"],
                    ["btn-brick", "Botón rojo para acciones destructivas"],
                    ["card-fly", "Tarjeta base con hover lift y borde sutil"],
                    ["card-vuelo", "Tarjeta de vuelo con borde superior animado al hover"],
                    ["search-bar", "Barra de búsqueda flotante con sombra"],
                    ["sidebar-admin", "Sidebar fijo oscuro con navegación categorizada"],
                    ["table-fly", "Tabla con headers verdes y filas alternadas"],
                    ["stat-card", "Tarjeta de estadística con icono y valor grande"],
                    ["alert-fly-success/error/info", "Alertas con borde izquierdo de color"],
                    ["badge-disponible/pendiente/cancelado", "Badges de estado con colores semánticos"],
                    ["profile-avatar", "Avatar circular con borde verde lima"],
                    ["payment-card", "Tarjeta visual de pago estilo credit card"],
                ],
                [3200, 6160]
            ),

            pSpace(),
            h2("9.4 Animaciones CSS"),
            bullet("@keyframes fadeUp — entrada desde abajo con opacidad"),
            bullet("@keyframes fadeIn — aparición con opacidad"),
            bullet("@keyframes slideLeft/Right — entrada lateral"),
            bullet("@keyframes float — flotación suave (avión en hero)"),
            bullet("@keyframes planeFloat — movimiento 3D del avión en navbar"),
            bullet("@keyframes pulse-green — pulso de sombra verde"),
            bullet("Scroll Reveal — IntersectionObserver activa clase .visible al entrar al viewport"),
            bullet("Clases de delay: .delay-1 a .delay-5 para animaciones encadenadas"),

            pSpace(),
            h2("9.5 Páginas Implementadas"),
            tabla2col(
                ["Ruta", "Template", "Descripción"],
                [
                    ["/", "public/home.html", "Home completo: hero, búsqueda, destinos, vuelos, aeronaves, pilotos, testimonios, CTA"],
                    ["/vuelos", "public/vuelos.html", "Grid de tarjetas con búsqueda flotante y botones reservar/login"],
                    ["/vuelos/{id}", "public/vuelo-detalle.html", "Detalle con piloto, aeronave, fotos de aeropuertos, precio sticky"],
                    ["/destinos", "public/destinos.html", "Grid de aeropuertos con fotos desde BD"],
                    ["/destinos/{id}", "public/destino-detalle.html", "Detalle del aeropuerto con link a vuelos"],
                    ["/cotizacion", "public/cotizacion.html", "Formulario con datos pre-llenados si hay login"],
                    ["/auth/login", "auth/login.html", "Login con card oscura, toggle de contraseña"],
                    ["/auth/registro", "auth/registro.html", "Registro con validaciones en tiempo real"],
                    ["/perfil", "perfil/cliente.html", "Perfil con reservas, cotizaciones, foto, contraseña"],
                    ["/piloto/perfil", "perfil/piloto.html", "Perfil profesional con vuelos asignados y stats"],
                    ["/admin/perfil", "perfil/admin.html", "Perfil admin con accesos rápidos"],
                    ["/reservas/nueva/{id}", "reservas/resumen.html", "Resumen del vuelo antes de pagar"],
                    ["/reservas/pago/{id}", "reservas/pago.html", "Formulario con tarjeta animada en tiempo real"],
                    ["/reservas/resultado-pago", "reservas/resultado-pago.html", "Resultado con comprobante o mensaje de rechazo"],
                    ["/admin/dashboard", "admin/dashboard.html", "Dashboard con stats, cotizaciones y pagos recientes"],
                    ["/admin/vuelos", "admin/vuelos/lista.html", "Tabla de vuelos con acciones inline"],
                    ["/admin/aeropuertos", "admin/aeropuertos/lista.html", "Grid con fotos y acciones"],
                    ["/admin/aeronaves", "admin/aeronaves/lista.html", "Grid con fotos, matrícula y capacidad"],
                    ["/admin/pilotos", "admin/pilotos/lista.html", "Grid con fotos, licencia y horas de vuelo"],
                    ["/admin/usuarios", "admin/usuarios/lista.html", "Tabla con selectores de rol/estado inline"],
                    ["/admin/cotizaciones", "admin/cotizaciones/lista.html", "Grid con filtros por estado"],
                    ["/admin/cotizaciones/{id}", "admin/cotizaciones/detalle.html", "Detalle con formulario de respuesta"],
                    ["/admin/reservas", "admin/reservas/lista.html", "Tabla con acciones completar/cancelar"],
                    ["/admin/reservas/{id}", "admin/reservas/detalle.html", "Detalle completo de la reserva"],
                    ["/admin/pagos", "admin/pagos/lista.html", "Lista con stats financieras y filtros"],
                    ["/admin/pagos/{id}", "admin/pagos/detalle.html", "Comprobante visual tipo tarjeta"],
                ],
                [2800, 3000, 3560]
            ),

            pageBreak(),

            // ─── 10. CONFIGURACIÓN ────────────────────────────────────
            h1("10. Configuración del Proyecto"),
            pSpace(),

            h2("10.1 application.properties"),
            code("# Base de datos"),
            code("spring.datasource.url=jdbc:mysql://localhost:3306/fly74_db"),
            code("  ?useSSL=false&serverTimezone=America/Costa_Rica"),
            code("spring.datasource.username=root"),
            code("spring.datasource.password=TU_PASSWORD"),
            code("spring.jpa.hibernate.ddl-auto=update"),
            code("spring.jpa.properties.hibernate.dialect="),
            code("  org.hibernate.dialect.MySQL8Dialect"),
            code(""),
            code("# Thymeleaf"),
            code("spring.thymeleaf.cache=false"),
            code("spring.thymeleaf.encoding=UTF-8"),
            code(""),
            code("# Uploads"),
            code("spring.servlet.multipart.max-file-size=5MB"),
            code("spring.servlet.multipart.max-request-size=10MB"),
            code("app.upload.dir=uploads"),
            code(""),
            code("# Email"),
            code("spring.mail.host=smtp.gmail.com"),
            code("spring.mail.port=587"),
            code("spring.mail.username=tu_correo@gmail.com"),
            code("spring.mail.password=tu_app_password"),
            code("spring.mail.properties.mail.smtp.starttls.enable=true"),

            pSpace(),
            h2("10.2 Dependencias Maven (pom.xml)"),
            tabla2col(
                ["Dependencia", "Propósito"],
                [
                    ["spring-boot-starter-web", "MVC, DispatcherServlet, Tomcat embebido"],
                    ["spring-boot-starter-thymeleaf", "Motor de plantillas"],
                    ["thymeleaf-extras-springsecurity6", "Integración Thymeleaf + Security (sec:authorize)"],
                    ["spring-boot-starter-security", "Autenticación y autorización"],
                    ["spring-boot-starter-data-jpa", "Persistencia con Hibernate"],
                    ["mysql-connector-j", "Driver JDBC para MySQL"],
                    ["spring-boot-starter-validation", "Bean Validation (@Valid, @NotBlank)"],
                    ["spring-boot-starter-mail", "JavaMailSender para emails"],
                    ["lombok", "Generación automática de getters, setters, constructores"],
                ],
                [4500, 4860]
            ),

            pSpace(),
            h2("10.3 Inicialización de Datos"),
            p("El componente DataInitializer implementa CommandLineRunner y se ejecuta al arrancar la aplicación. Crea el usuario admin por defecto si no existe:"),
            bullet("Email: admin@fly74.com"),
            bullet("Password: admin123 (codificado con BCrypt)"),
            bullet("Rol: ADMIN"),
            bullet("Estado: ACTIVA"),

            pageBreak(),

            // ─── 11. FLUJOS DE NEGOCIO ───────────────────────────────
            h1("11. Flujos de Negocio"),
            pSpace(),

            h2("11.1 Flujo Completo de Reserva y Pago"),
            numbered("Cliente visita /vuelos (no necesita login para ver)"),
            numbered("Filtra por origen/destino usando la barra de búsqueda"),
            numbered("Selecciona un vuelo y ve el detalle completo"),
            numbered("Hace clic en 'Reservar este vuelo'"),
            numbered("Si no está logueado, se redirige al login"),
            numbered("Tras el login, llega a /reservas/nueva/{vueloId}"),
            numbered("Revisa el resumen y agrega notas opcionales"),
            numbered("Confirma → se crea Reserva(PENDIENTE) y Vuelo pasa a RESERVADO"),
            numbered("Llega a /reservas/pago/{reservaId} con formulario de tarjeta"),
            numbered("Ingresa datos de tarjeta (simulado)"),
            numbered("POST procesar: si no termina en 0000 → APROBADO"),
            numbered("Reserva → CONFIRMADA, email de confirmación enviado"),
            numbered("Muestra comprobante con referencia FLY-XXXXXXXX"),

            pSpace(),
            h2("11.2 Flujo de Cotización"),
            numbered("Cualquier persona (con o sin login) visita /cotizacion"),
            numbered("Si tiene sesión activa, sus datos se pre-llenan automáticamente"),
            numbered("Completa: destino, fecha, tipo de vuelo, cantidad de pasajeros"),
            numbered("Envía el formulario"),
            numbered("Se crea Cotizacion(PENDIENTE) en la BD"),
            numbered("Se envía email de confirmación al solicitante"),
            numbered("Admin ve la cotización en /admin/cotizaciones"),
            numbered("Admin abre el detalle y redacta su respuesta con precio opcional"),
            numbered("Al guardar, Cotizacion → RESPONDIDA y se envía email al solicitante"),

            pSpace(),
            h2("11.3 Gestión de Pilotos"),
            numbered("Admin crea usuario y le asigna rol PILOTO desde /admin/usuarios"),
            numbered("Admin va a /admin/pilotos/nuevo"),
            numbered("Selecciona el usuario del dropdown — datos personales se auto-completan"),
            numbered("Completa datos profesionales: licencia, horas de vuelo, biografía"),
            numbered("Sube una foto de perfil"),
            numbered("Guarda → piloto vinculado al usuario"),
            numbered("Piloto inicia sesión → Spring Security detecta ROLE_PILOTO"),
            numbered("Redirige a /piloto/perfil con sus datos y vuelos asignados"),

            pageBreak(),

            // ─── 12. DIAGRAMAS ───────────────────────────────────────
            h1("12. Resumen de Diagramas"),
            pSpace(),

            p("El proyecto incluye los siguientes diagramas técnicos en formato Mermaid (.mermaid):"),
            pSpace(),

            tabla2col(
                ["Diagrama", "Descripción"],
                [
                    ["01 — Entidad-Relación (ERD)", "Modelo completo de BD con 8 entidades, relaciones y cardinalidades"],
                    ["02 — Casos de Uso", "Actores (Anónimo, Cliente, Piloto, Admin) y sus casos de uso"],
                    ["03 — Clases", "Entidades, servicios y relaciones con atributos y métodos"],
                    ["04 — Objetos", "Instancia concreta de ejemplo: vuelo SJO→XQP"],
                    ["05 — Actividades (Reserva)", "Flujo completo de reserva y pago con bifurcaciones"],
                    ["06 — Actividades (Cotización)", "Flujo de cotización desde envío hasta respuesta del admin"],
                    ["07 — Componentes", "Arquitectura de capas: Controllers, Services, Repos, BD, SMTP"],
                    ["08 — Secuencia (Reserva)", "Interacciones entre Actor, Controllers, Services, BD y SMTP"],
                    ["09 — Secuencia (Login/Cotización)", "Registro, autenticación y flujo de cotización"],
                    ["10 — Transición de Estados", "Estados de Vuelo, Reserva, Pago, Cotización, Usuario, Piloto, Aeronave"],
                    ["11 — Navegación", "Mapa completo del sitio con rutas públicas, privadas y admin"],
                ],
                [4000, 5360]
            ),

            pageBreak(),

            // ─── 13. GUÍA DE DESPLIEGUE ──────────────────────────────
            h1("13. Guía de Instalación y Despliegue"),
            pSpace(),

            h2("13.1 Requisitos Previos"),
            bullet("Java 17 LTS instalado"),
            bullet("MySQL 8.0 instalado y corriendo"),
            bullet("Maven 3.8+ instalado"),
            bullet("IntelliJ IDEA (recomendado) o cualquier IDE Java"),
            bullet("Cuenta de Gmail con App Password configurada"),

            pSpace(),
            h2("13.2 Pasos de Instalación"),
            numbered("Clonar el repositorio del proyecto"),
            numbered("Crear la base de datos: CREATE DATABASE fly74_db CHARACTER SET utf8mb4"),
            numbered("Configurar application.properties con credenciales de MySQL y Gmail"),
            numbered("Crear la carpeta uploads/ en la raíz del proyecto"),
            numbered("Ejecutar desde IntelliJ: Run → Fly74Application"),
            numbered("Hibernate creará las tablas automáticamente (ddl-auto=update)"),
            numbered("DataInitializer creará el usuario admin (admin@fly74.com / admin123)"),
            numbered("Acceder a http://localhost:8080"),

            pSpace(),
            h2("13.3 Orden de Creación de Datos"),
            p("Para probar el sistema completo, crear datos en este orden desde el panel admin:"),
            numbered("Aeropuertos (al menos 2 para crear un vuelo)"),
            numbered("Aeronaves (al menos 1)"),
            numbered("Usuarios con rol PILOTO (desde /admin/usuarios)"),
            numbered("Pilotos vinculados a esos usuarios (desde /admin/pilotos)"),
            numbered("Vuelos con estado DISPONIBLE (desde /admin/vuelos)"),
            numbered("Ahora los vuelos aparecen en la página pública /vuelos"),

            pageBreak(),

            // ─── 14. SEGURIDAD Y BUENAS PRÁCTICAS ────────────────────
            h1("14. Seguridad y Buenas Prácticas Implementadas"),
            pSpace(),

            tabla2col(
                ["Práctica", "Implementación"],
                [
                    ["Contraseñas seguras", "BCrypt con factor 12 — imposible revertir"],
                    ["CSRF Protection", "Token CSRF en todos los formularios POST"],
                    ["No almacenar datos sensibles", "Solo últimos 4 dígitos de tarjeta"],
                    ["Validación del lado del servidor", "Bean Validation en todos los formularios"],
                    ["Verificación de propiedad", "Se verifica que el cliente sea dueño de la reserva antes de pagar"],
                    ["Separación de roles", "Cada rol tiene rutas y vistas distintas"],
                    ["Logout completo", "Invalida sesión HTTP y elimina cookie JSESSIONID"],
                    ["Email HTML seguro", "Concatenación de strings en vez de formatted() para evitar errores de formato"],
                    ["Rutas estáticas de uploads", "Carpeta fuera del classpath, mapeada explícitamente"],
                    ["Manejo de errores en email", "try-catch que loguea sin interrumpir el flujo de negocio"],
                ],
                [4000, 5360]
            ),

            pageBreak(),

            // ─── 15. CONSIDERACIONES PARA PRODUCCIÓN ─────────────────
            h1("15. Consideraciones para Producción"),
            pSpace(),

            infoBox("Advertencia",
                "Este sistema fue desarrollado con fines académicos/demostrativos. Las siguientes mejoras son necesarias antes de un despliegue productivo real.",
                BRICK),

            pSpace(),
            h2("15.1 Seguridad"),
            bullet("Implementar pasarela de pago real (Stripe, PayPal, SINPE Móvil)"),
            bullet("Nunca almacenar datos de tarjeta, ni siquiera los últimos 4 dígitos en producción"),
            bullet("Implementar HTTPS con certificado SSL/TLS"),
            bullet("Mover credenciales a variables de entorno (no en application.properties)"),
            bullet("Implementar rate limiting para prevenir ataques de fuerza bruta"),
            bullet("Agregar captcha en formularios públicos"),

            pSpace(),
            h2("15.2 Infraestructura"),
            bullet("Usar almacenamiento en la nube para imágenes (AWS S3, Cloudinary)"),
            bullet("Configurar un servidor de aplicaciones (Tomcat externo o contenedor Docker)"),
            bullet("Implementar base de datos en servidor dedicado con backups automáticos"),
            bullet("Configurar CDN para recursos estáticos"),
            bullet("Implementar logging con Logback/SLF4J"),

            pSpace(),
            h2("15.3 Funcionalidades Adicionales Sugeridas"),
            bullet("Recuperación de contraseña por email"),
            bullet("Historial de vuelos completados en perfil de cliente"),
            bullet("Notificaciones push para cambios de estado de reserva"),
            bullet("Sistema de calificaciones y reseñas de vuelos"),
            bullet("Panel de reportes con gráficas de ingresos mensuales"),
            bullet("Integración con APIs de clima y NOTAM aeronáuticos"),
            bullet("Aplicación móvil con React Native"),

            pageBreak(),

            // ─── APÉNDICE ─────────────────────────────────────────────
            h1("Apéndice — Resumen de Endpoints"),
            pSpace(),

            h2("A. Endpoints Públicos (Sin autenticación)"),
            tabla2col(
                ["Método", "URL", "Descripción"],
                [
                    ["GET", "/", "Página de inicio con toda la información"],
                    ["GET", "/vuelos", "Lista de vuelos disponibles"],
                    ["GET", "/vuelos/buscar", "Búsqueda con filtros ?origenId=&destinoId="],
                    ["GET", "/vuelos/{id}", "Detalle de un vuelo"],
                    ["GET", "/destinos", "Lista de aeropuertos/destinos"],
                    ["GET", "/destinos/{id}", "Detalle de un aeropuerto"],
                    ["GET", "/cotizacion", "Formulario de cotización"],
                    ["POST", "/cotizacion/enviar", "Procesa cotización"],
                    ["GET", "/auth/login", "Formulario de login"],
                    ["POST", "/auth/login", "Procesa login (Spring Security)"],
                    ["GET", "/auth/registro", "Formulario de registro"],
                    ["POST", "/auth/registro/guardar", "Procesa registro"],
                    ["POST", "/auth/logout", "Cierra sesión"],
                ],
                [1500, 4000, 3860]
            ),

            pSpace(),
            h2("B. Endpoints de Cliente (ROLE_CLIENTE)"),
            tabla2col(
                ["Método", "URL", "Descripción"],
                [
                    ["GET", "/perfil", "Perfil del cliente"],
                    ["POST", "/perfil/actualizar", "Actualiza datos personales"],
                    ["POST", "/perfil/foto", "Actualiza foto de perfil"],
                    ["POST", "/perfil/password", "Cambia contraseña"],
                    ["GET", "/reservas/nueva/{vueloId}", "Resumen antes de reservar"],
                    ["POST", "/reservas/crear/{vueloId}", "Crea la reserva"],
                    ["GET", "/reservas/pago/{reservaId}", "Formulario de pago"],
                    ["POST", "/reservas/pago/{reservaId}/procesar", "Procesa el pago"],
                ],
                [1500, 4000, 3860]
            ),

            pSpace(),
            h2("C. Endpoints de Administrador (ROLE_ADMIN)"),
            tabla2col(
                ["Método", "URL", "Descripción"],
                [
                    ["GET", "/admin/dashboard", "Dashboard con estadísticas"],
                    ["GET/POST", "/admin/vuelos/**", "CRUD de vuelos"],
                    ["GET/POST", "/admin/aeropuertos/**", "CRUD de aeropuertos"],
                    ["GET/POST", "/admin/aeronaves/**", "CRUD de aeronaves"],
                    ["GET/POST", "/admin/pilotos/**", "CRUD de pilotos"],
                    ["GET/POST", "/admin/usuarios/**", "Gestión de usuarios"],
                    ["GET/POST", "/admin/cotizaciones/**", "Gestión y respuesta de cotizaciones"],
                    ["GET/POST", "/admin/reservas/**", "Gestión de reservas"],
                    ["GET/POST", "/admin/pagos/**", "Gestión y reembolso de pagos"],
                    ["GET/POST", "/admin/perfil/**", "Perfil del administrador"],
                ],
                [1500, 4000, 3860]
            ),

            pSpace(),
            pageBreak(),

            // ─── CIERRE ──────────────────────────────────────────────
            new Table({
                width: { size: 10080, type: WidthType.DXA },
                columnWidths: [10080],
                rows: [new TableRow({
                    children: [new TableCell({
                        borders: noBorders,
                        width: { size: 10080, type: WidthType.DXA },
                        shading: { fill: DARK, type: ShadingType.CLEAR },
                        margins: { top: 800, bottom: 800, left: 720, right: 720 },
                        children: [
                            new Paragraph({
                                alignment: AlignmentType.CENTER,
                                children: [new TextRun({ text: "✈  FLY74", bold: true, size: 48, color: LIME, font: "Arial" })]
                            }),
                            new Paragraph({
                                alignment: AlignmentType.CENTER,
                                spacing: { before: 200, after: 200 },
                                children: [new TextRun({ text: "Vuelos Charter · Costa Rica", size: 24, color: CREAM, font: "Arial" })]
                            }),
                            new Paragraph({
                                alignment: AlignmentType.CENTER,
                                children: [new TextRun({ text: "Documentación Técnica v1.0  —  2024", size: 20, color: "888888", font: "Arial" })]
                            }),
                            new Paragraph({
                                alignment: AlignmentType.CENTER,
                                spacing: { before: 200 },
                                children: [new TextRun({ text: "Java 17  ·  Spring Boot 3  ·  MySQL 8  ·  Thymeleaf  ·  Bootstrap 5", size: 18, color: SAGE, font: "Arial" })]
                            }),
                        ]
                    })]
                })]
            }),

        ]
    }]
});

// Generar el archivo
Packer.toBuffer(doc).then(buffer => {
    fs.writeFileSync("Fly74_Documentacion_Tecnica.docx", buffer);
    console.log("Documento generado exitosamente.");
});
