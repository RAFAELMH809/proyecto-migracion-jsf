# Changelog

Historial de cambios de `develop`, organizado en las fases reflejadas por sus commits respecto de `main`.

## Fase 1: Migración a Maven y Jakarta EE — 2026-12-02

- `f875a21` — Migrar estructura del proyecto a Maven WAR.
- `0fe976b` — Migrar acceso a datos y beans a Jakarta.
- `c935ea1` — Actualizar descriptores, vistas y scripts SQL.
- `1d8438b` — Asegurar carga del controlador PostgreSQL.

## Fase 2: Estabilización de la aplicación y Java 17 — 2026-12-05 a 2026-12-06

- `a950bd0` — Corregir rutas de imágenes bajo `/faces`.
- `ab21bda` — Restablecer el formulario al agregar artículos.
- `9956cb7` — Preservar fechas de artículos con `LocalDate`.
- `f6c0eba` — Reforzar autorización de operaciones administrativas.
- `8865a52` — Corregir globalmente las rutas de imágenes Faces.
- `aa19263` — Integrar migracion a Java 17.

## Fase 3: Automatización de pruebas — 2026-12-06

- `6b94ff0` — Configurar herramientas de pruebas automatizadas.
- `e17cc6a` — Añadir pruebas unitarias del dominio y acceso.
- `5353d82` — Añadir pruebas de integración para PostgreSQL.
- `339d875` — Integrar pruebas unitarias y de integracion.

## Fase 4: Filtros, paginación y ampliación del catálogo — 2026-12-06

- `7130a97` — Implementar filtros y paginación del catálogo.
- `7e77237` — Añadir pruebas de filtros y paginación del catálogo.
- `ef72816` — Agregar script de 21 productos para el catálogo.
- `998ebb9` — Añadir portadas optimizadas para los nuevos productos.
- `93f84fa` — Integrar filtros, paginacion y ampliacion del catalogo.

## Fase 5: Aislamiento de integración y cobertura — 2026-12-13 a 2026-12-15

- `6d29218` — Agrega ejecución aislada de PostgreSQL para pruebas.
- `7f31b0f` — Amplía cobertura unitaria de modelo y sesiones.
- `902c064` — Integrar mejora de cobertura y automatizacion de pruebas.
