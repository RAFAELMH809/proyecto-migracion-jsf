-- Productos SW00005 a SW00025 para ampliar el catálogo inicial de 4 a 25.
-- Ejecutar después de creacion.sql y llenado.sql en la base de datos de la aplicación.
-- El conflicto de clave primaria se ignora para que una segunda ejecución no duplique filas.

BEGIN;

INSERT INTO articulo (
    clave, nombre, marca, fechasalida, tipo, precio, existencia,
    requisitosHW, requisitosSW, descripcion, imagen, bajaLogica
)
VALUES
(
    'SW00005', 'Suite Aurora', 'Nubelia Software', '2024-02-15', 'Ofimática', 1190.00, 18,
    'Procesador de 2 núcleos; 4 GB de RAM; 2 GB de espacio disponible.',
    'Windows 10 o posterior, macOS 12 o posterior, o una distribución Linux actual.',
    'Suite de oficina para redactar documentos, crear hojas de cálculo y preparar presentaciones.',
    'SW00005', 0
),
(
    'SW00006', 'Escudo Digital', 'Protege Labs', '2024-06-05', 'Seguridad', 890.00, 25,
    'Procesador de 1.5 GHz; 4 GB de RAM; 1 GB de espacio disponible.',
    'Windows 10 o posterior; conexión a Internet para actualizar las definiciones.',
    'Herramienta de seguridad con análisis programados y protección local en tiempo real.',
    'SW00006', 0
),
(
    'SW00007', 'Pixel Taller', 'Lumen Labs', '2024-10-10', 'Diseño', 1490.00, 12,
    'Procesador de 4 núcleos; 8 GB de RAM; pantalla con resolución de 1280 x 800.',
    'Windows 10 o posterior, macOS 12 o posterior, o Linux con soporte gráfico.',
    'Editor creativo para ilustración, composición de imágenes y retoque fotográfico.',
    'SW00007', 0
),
(
    'SW00008', 'Vector Vivo', 'Lumen Labs', '2025-01-20', 'Diseño', 1790.00, 9,
    'Procesador de 4 núcleos; 8 GB de RAM; 2 GB de espacio disponible.',
    'Windows 10 o posterior o macOS 12 o posterior; controlador gráfico actualizado.',
    'Aplicación de dibujo vectorial para crear iconos, diagramas y material para impresión.',
    'SW00008', 0
),
(
    'SW00009', 'Aula de Idiomas', 'LinguaNova', '2023-08-12', 'Educación', 990.00, 16,
    'Procesador de doble núcleo; 4 GB de RAM; auriculares con micrófono.',
    'Windows 10 o posterior, macOS 11 o posterior, o navegador web actualizado.',
    'Curso interactivo de idiomas con ejercicios de lectura, escucha y pronunciación.',
    'SW00009', 0
),
(
    'SW00010', 'Código Claro', 'Nube Código', '2025-03-08', 'Desarrollo', 1290.00, 14,
    'Procesador de 4 núcleos; 8 GB de RAM; 2 GB de espacio disponible.',
    'Windows 10 o posterior, macOS 12 o posterior, o Linux de 64 bits.',
    'Entorno de trabajo para editar proyectos, organizar archivos y ejecutar herramientas de desarrollo.',
    'SW00010', 0
),
(
    'SW00011', 'Base Serena', 'Dato Norte', '2024-09-11', 'Negocios', 1590.00, 8,
    'Procesador de 2 núcleos; 8 GB de RAM; 3 GB de espacio disponible.',
    'Windows 10 o posterior; PostgreSQL 14 o posterior para conexión a bases de datos.',
    'Cliente de escritorio para consultar y organizar información de bases de datos de forma visual.',
    'SW00011', 0
),
(
    'SW00012', 'Nube Segura', 'Protege Labs', '2025-05-21', 'Seguridad', 760.00, 30,
    'Procesador de doble núcleo; 4 GB de RAM; conexión de red estable.',
    'Windows 10 o posterior, macOS 12 o posterior, o Linux actual.',
    'Utilidad para sincronizar archivos cifrados y administrar copias remotas.',
    'SW00012', 0
),
(
    'SW00013', 'Ritmo Estudio', 'Sonora Digital', '2024-03-01', 'Multimedia', 1090.00, 7,
    'Procesador de 4 núcleos; 8 GB de RAM; tarjeta de sonido compatible.',
    'Windows 10 o posterior o macOS 12 o posterior; controlador de audio actualizado.',
    'Estudio de audio para grabar pistas, ajustar niveles y crear mezclas sencillas.',
    'SW00013', 0
),
(
    'SW00014', 'Cine Breve', 'Sonora Digital', '2025-06-14', 'Multimedia', 890.00, 11,
    'Procesador de 4 núcleos; 8 GB de RAM; 4 GB de espacio disponible.',
    'Windows 10 o posterior o macOS 12 o posterior; soporte para aceleración de video.',
    'Editor de video para recortar clips, ordenar escenas y añadir títulos básicos.',
    'SW00014', 0
),
(
    'SW00015', 'Mapa Abierto', 'Rumbo Tech', '2023-11-07', 'Utilidades', 640.00, 20,
    'Procesador de doble núcleo; 4 GB de RAM; conexión a Internet opcional.',
    'Windows 10 o posterior, macOS 11 o posterior, o navegador moderno.',
    'Planificador de rutas con marcadores personales y consulta de mapas guardados.',
    'SW00015', 0
),
(
    'SW00016', 'Finanzas Hogar', 'Cuenta Clara', '2024-04-19', 'Negocios', 720.00, 17,
    'Procesador de doble núcleo; 4 GB de RAM; 500 MB de espacio disponible.',
    'Windows 10 o posterior o macOS 11 o posterior.',
    'Organizador de presupuesto doméstico para registrar ingresos, gastos y metas de ahorro.',
    'SW00016', 0
),
(
    'SW00017', 'Copia Fiel', 'Nubelia Software', '2022-10-30', 'Utilidades', 550.00, 22,
    'Procesador de doble núcleo; 4 GB de RAM; unidad de destino con espacio suficiente.',
    'Windows 10 o posterior, macOS 11 o posterior, o Linux de 64 bits.',
    'Herramienta de respaldo para programar copias de carpetas en unidades locales.',
    'SW00017', 0
),
(
    'SW00018', 'Equipo Conecta', 'Enlace Digital', '2024-12-03', 'Utilidades', 780.00, 15,
    'Procesador de 2 núcleos; 4 GB de RAM; cámara y micrófono opcionales.',
    'Windows 10 o posterior, macOS 12 o posterior, o navegador actualizado.',
    'Aplicación de comunicación para organizar reuniones y compartir documentos de equipo.',
    'SW00018', 0
),
(
    'SW00019', 'Ciencia Viva', 'Aula Abierta', '2025-02-16', 'Educación', 970.00, 13,
    'Procesador de doble núcleo; 4 GB de RAM; pantalla de 1280 x 720.',
    'Windows 10 o posterior, macOS 11 o posterior, o navegador actualizado.',
    'Colección educativa de laboratorios interactivos de ciencias para aprendizaje autónomo.',
    'SW00019', 0
),
(
    'SW00020', 'Lectura Plus', 'Aula Abierta', '2023-05-09', 'Educación', 480.00, 28,
    'Procesador de doble núcleo; 2 GB de RAM; 300 MB de espacio disponible.',
    'Windows 10 o posterior, macOS 11 o posterior, o lector web compatible.',
    'Biblioteca digital para organizar lecturas, notas y marcadores personales.',
    'SW00020', 0
),
(
    'SW00021', 'Agenda Serena', 'Plan Norte', '2026-01-22', 'Ofimática', 620.00, 19,
    'Procesador de doble núcleo; 2 GB de RAM; 300 MB de espacio disponible.',
    'Windows 10 o posterior, macOS 11 o posterior, o navegador actualizado.',
    'Agenda de escritorio para administrar citas, recordatorios y listas de tareas.',
    'SW00021', 0
),
(
    'SW00022', 'Foto Luz', 'Lumen Labs', '2025-08-30', 'Diseño', 1390.00, 6,
    'Procesador de 4 núcleos; 8 GB de RAM; pantalla con resolución de 1280 x 800.',
    'Windows 10 o posterior o macOS 12 o posterior; formatos JPEG, PNG y TIFF.',
    'Editor fotográfico con herramientas de exposición, color y recorte.',
    'SW00022', 0
),
(
    'SW00023', 'Web Creador', 'Nube Código', '2024-07-26', 'Desarrollo', 1690.00, 10,
    'Procesador de 4 núcleos; 8 GB de RAM; 2 GB de espacio disponible.',
    'Windows 10 o posterior, macOS 12 o posterior, o Linux de 64 bits.',
    'Herramienta de autoría para diseñar páginas web y revisar su estructura localmente.',
    'SW00023', 0
),
(
    'SW00024', 'Archivo Ágil', 'Dato Norte', '2023-02-13', 'Utilidades', 590.00, 24,
    'Procesador de doble núcleo; 2 GB de RAM; 250 MB de espacio disponible.',
    'Windows 10 o posterior, macOS 11 o posterior, o Linux actual.',
    'Utilidad para clasificar documentos por etiquetas y localizar archivos rápidamente.',
    'SW00024', 0
),
(
    'SW00025', 'Cálculo Brillante', 'Nubelia Software', '2025-09-17', 'Ofimática', 840.00, 21,
    'Procesador de doble núcleo; 4 GB de RAM; 500 MB de espacio disponible.',
    'Windows 10 o posterior, macOS 12 o posterior, o navegador moderno.',
    'Aplicación de hojas de cálculo para fórmulas, tablas y gráficos de uso general.',
    'SW00025', 0
)
ON CONFLICT (clave) DO NOTHING;

COMMIT;
